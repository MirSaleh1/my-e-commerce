package com.ecommerce.notificationservice.kafka;

import com.ecommerce.notificationservice.model.OrderEvent;
import com.ecommerce.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.OrderEvent"}
    )
    public void onOrderCreated(OrderEvent event){
        emailService.sendOrderConfirmation(event);
    }

    @KafkaListener(
            topics = "order-cancelled",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.OrderEvent"}
    )
    public void onOrderCancelled(OrderEvent event){
        emailService.sendOrderCancellation(event);
    }
}
