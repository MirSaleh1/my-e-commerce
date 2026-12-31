package com.ecommerce.notificationservice.kafka;

import com.ecommerce.notificationservice.model.OrderEvent;
import com.ecommerce.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.OrderEvent"}
    )
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-notification-dlt",
            retryTopicSuffix = "-notification-retry"
    )
    public void onOrderCreated(OrderEvent event){
        emailService.sendOrderConfirmation(event);
    }

    @KafkaListener(
            topics = "order-cancelled",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.OrderEvent"}
    )
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-notification-dlt",
            retryTopicSuffix = "-notification-retry"
    )
    public void onOrderCancelled(OrderEvent event){
        emailService.sendOrderCancellation(event);
    }

    @DltHandler
    public void handleDlt(OrderEvent event,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                          @Header(KafkaHeaders.EXCEPTION_MESSAGE) String errorMessage) {
        log.error("DLT message received from topic={}, orderNumber={}, error={}",
                topic, event.orderNumber(), errorMessage);
    }
}
