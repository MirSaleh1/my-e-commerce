package com.ecommerce.paymentservice.kafka;

import com.ecommerce.paymentservice.model.OrderEvent;
import com.ecommerce.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "order-created",
            groupId = "payment-group",
            properties = "spring.json.value.default.type=com.ecommerce.paymentservice.model.OrderEvent"
    )
    public void onOrderCreated(OrderEvent event) {
        paymentService.processPayment(event);
    }
}
