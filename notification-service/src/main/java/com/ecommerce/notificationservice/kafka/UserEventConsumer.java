package com.ecommerce.notificationservice.kafka;

import com.ecommerce.notificationservice.model.PasswordResetEvent;
import com.ecommerce.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "user-password-reset-requested",
            groupId = "notification-group",
            properties = {"spring.json.value.default.type=com.ecommerce.notificationservice.model.PasswordResetEvent"}
    )
    public void onUserResetPassword(PasswordResetEvent event){
        emailService.sendPasswordResetCode(event);
    }
}
