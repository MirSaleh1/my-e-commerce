package com.ecommerce.productservice.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ExceptionConstants {

    PRODUCT_NOT_FOUND("Product not found", HttpStatus.NOT_FOUND),
    INSUFFICIENT_STOCK("Insufficient product stock", HttpStatus.CONFLICT),
    INVALID_QUANTITY("Quantity must be greater than zero", HttpStatus.BAD_REQUEST),
    CATEGORY_ALREADY_EXISTS("Category already exists", HttpStatus.CONFLICT),
    CATEGORY_NOT_FOUND("Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_HAS_PRODUCTS("Category has products and cannot be deleted", HttpStatus.CONFLICT);

    private final String message;
    private final HttpStatus status;
}
