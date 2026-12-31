package com.ecommerce.paymentservice.kafka;

import com.ecommerce.paymentservice.model.OrderEvent;
import com.ecommerce.paymentservice.service.PaymentService;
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

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "order-created",
            groupId = "payment-group",
            properties = "spring.json.value.default.type=com.ecommerce.paymentservice.model.OrderEvent"
    )
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-payment-dlt",
            retryTopicSuffix = "-payment-retry"
    )
    public void onOrderCreated(OrderEvent event) {
        paymentService.processPayment(event);
    }

    @DltHandler
    public void handleDlt(OrderEvent event,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                          @Header(KafkaHeaders.EXCEPTION_MESSAGE) String errorMessage) {
        log.error("DLT message received from topic={}, orderNumber={}, error={}",
                topic, event.orderNumber(), errorMessage);
    }
}

