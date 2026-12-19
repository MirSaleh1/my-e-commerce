package com.ecommerce.orderservice.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ExceptionConstants {

    ORDER_NOT_FOUND("Order not found", HttpStatus.NOT_FOUND),
    ORDER_ALREADY_CANCELLED("Order is already cancelled", HttpStatus.CONFLICT),
    INVALID_QUANTITY("Quantity must be greater than zero", HttpStatus.BAD_REQUEST),
    PRODUCT_SERVICE_UNAVAILABLE("Product service is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE);

    private final String message;
    private final HttpStatus status;
}
