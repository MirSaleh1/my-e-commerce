package com.ecommerce.userservice.model;

public record TokenResponse(
    String accessToken,
    String refreshToken
) {
}