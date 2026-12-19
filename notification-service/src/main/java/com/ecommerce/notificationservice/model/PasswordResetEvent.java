package com.ecommerce.notificationservice.model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PasswordResetEvent(String email,
                                 String fullName,
                                 String code,
                                 LocalDateTime expiryDate) {
}
