package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.ProductClientResponse;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.exception.BusinessException;
import com.ecommerce.orderservice.exception.ExceptionConstants;
import com.ecommerce.orderservice.kafka.OrderEventProducer;
import com.ecommerce.orderservice.mapper.OrderMapper;
import com.ecommerce.orderservice.mapper.OrdersFilterMapper;
import com.ecommerce.orderservice.model.*;
import com.ecommerce.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrdersFilterMapper ordersFilterMapper;
    private final OrderEventProducer eventProducer;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, UUID userId, String email, String idempotencyKey) {
        String redisKey = acquireIdempotencyLock(userId,idempotencyKey);

        try {
            OrderResponse response = processOrderCreation(request, userId, email);
            completeIdempotencyLock(redisKey, response.orderNumber());
            return response;
        } catch (Exception e) {
            releaseIdempotencyLock(redisKey);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public OrdersFilterResponse getAllOrders(OrderFilterRequest filter, PagesRequest pagesRequest) {
        Specification<Order> spec = OrderSpecification.filter(filter);
        Page<Order> page = orderRepository.findAll(spec, pagesRequest.toPageable());
        return ordersFilterMapper.toFilterResponse(page);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.ORDER_NOT_FOUND));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findOrderByOrderNumber(orderNumber)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.ORDER_NOT_FOUND));
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(String orderNumber) {
        Order order = orderRepository.findOrderByOrderNumber(orderNumber)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.ORDER_NOT_FOUND));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException(ExceptionConstants.ORDER_ALREADY_CANCELLED);
        }

        order.getItems()
                .forEach(item -> productClient.increaseStock(item.getProductId(), item.getQuantity()));

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        eventProducer.publishOrderEvent("order-cancelled", saved);
        return orderMapper.toResponse(saved);
    }
    @Transactional
    public void confirmOrder(String orderNumber) {
        Order order = findOrderOrLog(orderNumber);
        if (order == null || order.getStatus() != OrderStatus.PENDING) return;

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        log.info("Order confirmed: {}", orderNumber);
    }

    @Transactional
    public void handlePaymentFailed(String orderNumber) {
        Order order = findOrderOrLog(orderNumber);
        if (order == null || order.getStatus() == OrderStatus.CANCELLED) return;

        order.getItems()
                .forEach(item -> productClient.increaseStock(item.getProductId(), item.getQuantity()));
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order cancelled due to payment failure: {}", orderNumber);
    }

    private OrderResponse processOrderCreation(OrderRequest request, UUID userId, String email){
        Order order = orderMapper.toOrder(request, userId, email);

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.items()) {
            ProductClientResponse product = productClient
                    .reduceStock(itemReq.productId(), itemReq.quantity());
            OrderItem orderItem = orderMapper.toOrderItem(itemReq, product);
            order.addItem(orderItem);
            BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(itemReq.quantity()));
            totalPrice = totalPrice.add(lineTotal);
        }
        order.setTotalPrice(totalPrice);
        Order savedOrder = orderRepository.save(order);
        eventProducer.publishOrderEvent("order-created", savedOrder);
        return orderMapper.toResponse(savedOrder);
    }

    private Order findOrderOrLog(String orderNumber) {
        Order order = orderRepository.findOrderByOrderNumber(orderNumber).orElse(null);
        if (order == null) {
            log.error("Order not found, skipping event for orderNumber: {}", orderNumber);
        }
        return order;
    }

    private String acquireIdempotencyLock(UUID userId, String idempotencyKey) {
        String redisKey = null;
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            redisKey = "idempotency:order:" + userId +":" + idempotencyKey;
            Boolean acquire = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, "PROCESSING", Duration.ofMinutes(10));
            if (!Boolean.TRUE.equals(acquire))
                throw new BusinessException(ExceptionConstants.DUPLICATE_ORDER_REQUEST);
        }
        return redisKey;
    }
    private void completeIdempotencyLock(String redisKey,String orderNumber){
        if (redisKey != null) {
            redisTemplate.opsForValue().set(redisKey,orderNumber, Duration.ofHours(24));
        }
    }
    private void releaseIdempotencyLock(String redisKey){
        if (redisKey != null) {
            redisTemplate.delete(redisKey);
        }
    }
}
