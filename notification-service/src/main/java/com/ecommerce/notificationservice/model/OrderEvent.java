package com.ecommerce.notificationservice.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record OrderEvent(
        UUID orderId,
        String orderNumber,
        String customerEmail,
        BigDecimal totalPrice
) {}