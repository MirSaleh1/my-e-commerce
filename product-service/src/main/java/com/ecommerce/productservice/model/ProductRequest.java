package com.ecommerce.productservice.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductRequest(

        @NotBlank(message = "Product name cannot be empty")
        @Size(max = 255, message = "Product name must be at most 255 characters")
        String name,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        @Digits(integer = 8, fraction = 2, message = "Price can have up to 8 digits and 2 decimals")
        BigDecimal price,
        List<String> imageUrls,
        List<String> videoUrls,
        UUID categoryId,
        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock cannot be negative")
        Integer stock
) {}
