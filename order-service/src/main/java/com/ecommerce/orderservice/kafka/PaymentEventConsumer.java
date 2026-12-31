package com.ecommerce.orderservice.kafka;

import com.ecommerce.orderservice.model.PaymentEvent;
import com.ecommerce.orderservice.service.OrderService;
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
public class PaymentEventConsumer {

    private final OrderService service;

    @KafkaListener(
            topics = "payment-completed",
            groupId = "order-group",
            properties = "spring.json.value.default.type=com.ecommerce.orderservice.model.PaymentEvent")
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-order-dlt",
            retryTopicSuffix = "-order-retry"
    )
    public void onPaymentCompleted(PaymentEvent event){
        service.confirmOrder(event.orderNumber());
    }
    @KafkaListener(
            topics = "payment-failed",
            groupId = "order-group",
            properties = "spring.json.value.default.type=com.ecommerce.orderservice.model.PaymentEvent")
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-order-dlt",
            retryTopicSuffix = "-order-retry"
    )
    public void onPaymentFailed(PaymentEvent event){
        service.handlePaymentFailed(event.orderNumber());
    }
    @DltHandler
    public void handleDlt(PaymentEvent event,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                          @Header(KafkaHeaders.EXCEPTION_MESSAGE) String errorMessage) {
        log.error("DLT message received from topic={}, orderNumber={}, error={}",
                topic, event.orderNumber(), errorMessage);
    }
}
