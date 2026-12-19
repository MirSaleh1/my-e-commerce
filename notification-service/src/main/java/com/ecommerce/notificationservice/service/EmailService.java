package com.ecommerce.notificationservice.service;

import com.ecommerce.notificationservice.model.OrderEvent;
import com.ecommerce.notificationservice.model.PasswordResetEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@ecommerce.com}")
    private String fromEmail;

    public void sendOrderConfirmation(OrderEvent event) {
        String subject = "Order Confirmed - #" + event.orderNumber();
        String text = """
                Hello,

                Your order #%s has been confirmed!
                Total amount: %s AZN

                Thank you for shopping with us!
                """.formatted(event.orderNumber(), event.totalPrice());

        sendMessage(event.customerEmail(), subject, text);
        log.info("Order confirmation email sent to {} for order {}", event.customerEmail(), event.orderNumber());
    }

    public void sendOrderCancellation(OrderEvent event) {
        String subject = "Order Cancelled - #" + event.orderNumber();
        String text = """
                Hello,

                Your order #%s (Total: %s AZN) has been cancelled.
                If you have any questions, please contact our support team.
                """.formatted(event.orderNumber(), event.totalPrice());

        sendMessage(event.customerEmail(), subject, text);
        log.info("Order cancellation email sent to {} for order {}", event.customerEmail(), event.orderNumber());
    }

    public void sendPasswordResetCode(PasswordResetEvent event) {
        String subject = "Password Reset Code";
        String text = """
                Hello %s,

                Your password reset verification code is: %s
                This code is valid until: %s

                If you did not request this, please ignore this email.
                """.formatted(event.fullName(), event.code(), event.expiryDate());

        sendMessage(event.email(), subject, text);
        log.info("Password reset email sent to {}", event.email());
    }

    public void sendMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
