package com.ecommerce.userservice.kafka;

import com.ecommerce.userservice.entity.PasswordResetToken;
import com.ecommerce.userservice.model.PasswordResetEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventProducer {

    private final KafkaTemplate<String, PasswordResetEvent> kafkaTemplate;


    public void publishPasswordResetEvent(PasswordResetToken passwordResetToken){
        PasswordResetEvent event= PasswordResetEvent.builder()
                .email(passwordResetToken.getUser().getEmail())
                .fullName(passwordResetToken.getUser().getFullName())
                .code(passwordResetToken.getCode())
                .expiryDate(passwordResetToken.getExpiryDate())
                .build();
        kafkaTemplate.send("user-password-reset-requested",event.email(),event);
    }
}
