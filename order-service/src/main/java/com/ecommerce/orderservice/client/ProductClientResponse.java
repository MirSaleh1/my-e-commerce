package com.ecommerce.orderservice.client;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductClientResponse(
        UUID id,
        String name,
        BigDecimal price,
        Integer stock
) {}