package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.client.ProductClientResponse;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.model.OrderItemRequest;
import com.ecommerce.orderservice.model.OrderItemResponse;
import com.ecommerce.orderservice.model.OrderRequest;
import com.ecommerce.orderservice.model.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.UUID;

@Mapper(componentModel = "spring", imports = {UUID.class, BigDecimal.class})
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderNumber", expression = "java(\"ORD-\" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "customerEmail", source = "customerEmail")
    @Mapping(target = "shippingAddress", source = "request.shippingAddress")
    @Mapping(target = "status", constant = "CONFIRMED")
    @Mapping(target = "totalPrice", expression = "java(BigDecimal.ZERO)")
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Order toOrder(OrderRequest request, UUID userId, String customerEmail);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "quantity", source = "itemReq.quantity")
    OrderItem toOrderItem(OrderItemRequest itemReq, ProductClientResponse product);

    OrderResponse toResponse(Order order);
    OrderItemResponse toItemResponse(OrderItem item);
}
