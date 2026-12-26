package com.ecommerce.paymentservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderEvent(
        UUID orderId,
        String orderNumber,
        String customerEmail,
        BigDecimal totalPrice
) {}
