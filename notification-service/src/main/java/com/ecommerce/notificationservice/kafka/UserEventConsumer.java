package com.ecommerce.notificationservice.kafka;

import com.ecommerce.notificationservice.model.PasswordResetEvent;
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
public class UserEventConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "user-password-reset-requested",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.PasswordResetEvent"}
    )
    @RetryableTopic(
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-notification-dlt",
            retryTopicSuffix = "-notification-retry"
    )
    public void onUserResetPassword(PasswordResetEvent event){
        emailService.sendPasswordResetCode(event);
    }

    @DltHandler
    public void handleDlt(PasswordResetEvent event,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                          @Header(KafkaHeaders.EXCEPTION_MESSAGE) String errorMessage) {
        log.error("DLT message received from topic={}, email={}, error={}",
                topic, event.email(), errorMessage);
    }
}
