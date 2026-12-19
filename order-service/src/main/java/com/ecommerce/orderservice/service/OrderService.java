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
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrdersFilterMapper ordersFilterMapper;
    private final OrderEventProducer eventProducer;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, UUID userId, String email) {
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
        eventProducer.publishOrderEvent("order-created",savedOrder);
        return orderMapper.toResponse(savedOrder);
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
        eventProducer.publishOrderEvent("order-cancelled",saved);
        return orderMapper.toResponse(saved);
    }
}
