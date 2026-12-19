package com.ecommerce.orderservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderFilterRequest(
        String orderNumber,
        UUID userId,
        String customerEmail,
        OrderStatus status,
        BigDecimal minTotalPrice,
        BigDecimal maxTotalPrice
) {}
