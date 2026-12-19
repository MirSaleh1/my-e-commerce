package com.ecommerce.productservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        List<String> imageUrls,
        List<String> videoUrls,
        CategoryResponse category,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}