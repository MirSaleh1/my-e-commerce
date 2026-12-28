package com.ecommerce.orderservice.kafka;

import com.ecommerce.orderservice.model.PaymentEvent;
import com.ecommerce.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final OrderService service;

    @KafkaListener(
            topics = "payment-completed",
            groupId = "order-group",
            properties = "spring.json.value.default.type=com.ecommerce.orderservice.model.PaymentEvent")
    public void onPaymentCompleted(PaymentEvent event){
        service.confirmOrder(event.orderNumber());
    }
    @KafkaListener(
            topics = "payment-failed",
            groupId = "order-group",
            properties = "spring.json.value.default.type=com.ecommerce.orderservice.model.PaymentEvent")
    public void onPaymentFailed(PaymentEvent event){
        service.handlePaymentFailed(event.orderNumber());
    }
}
