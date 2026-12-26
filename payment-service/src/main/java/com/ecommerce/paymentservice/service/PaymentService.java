package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.entity.PaymentStatus;
import com.ecommerce.paymentservice.kafka.PaymentEventProducer;
import com.ecommerce.paymentservice.mapper.PaymentMapper;
import com.ecommerce.paymentservice.model.OrderEvent;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Log4j2
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentMapper mapper;
    private final PaymentEventProducer paymentEventProducer;

    @Transactional
    public void processPayment(OrderEvent event) {
        if (repository.existsByOrderNumber(event.orderNumber())) {
            log.warn("Duplicate payment ignored for order: {}", event.orderNumber());
            return;
        }
        Payment payment = executePayment(event);
        Payment saved = repository.save(payment);

        String topic = saved.getStatus() == PaymentStatus.COMPLETED
                ? "payment-completed"
                : "payment-failed";
        paymentEventProducer.publishPaymentEvent(topic, saved);
    }

    private Payment executePayment(OrderEvent event) {
        Payment payment = mapper.toEntity(event);
        if (event.totalPrice().compareTo(new BigDecimal("5000")) <= 0) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            return payment;
        }
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason("Insufficient funds (exceeds 5000 AZN limit)");
        return payment;
    }
}
