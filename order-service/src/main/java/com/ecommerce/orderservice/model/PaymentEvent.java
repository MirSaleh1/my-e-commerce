package com.ecommerce.orderservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentEvent(
        UUID orderId,
        String orderNumber,
        String customerEmail,
        BigDecimal amount,
        String status,
        String transactionId,
        String failureReason
) {}