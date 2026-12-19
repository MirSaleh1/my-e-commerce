package com.ecommerce.productservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductFilterRequest(
        String name,
        UUID categoryId,
        String categorySlug,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean isAvailable
) {
}