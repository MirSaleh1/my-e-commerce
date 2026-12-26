package com.ecommerce.paymentservice.model;

import com.ecommerce.paymentservice.entity.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record PaymentEvent(
        UUID orderId,
        String orderNumber,
        String customerEmail,
        BigDecimal amount,
        PaymentStatus status,
        String transactionId,
        String failureReason
) {}
