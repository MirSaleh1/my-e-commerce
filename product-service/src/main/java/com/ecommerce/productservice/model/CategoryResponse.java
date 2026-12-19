package com.ecommerce.productservice.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record CategoryResponse(
        UUID id,
        String name,
        String slug
) {
}
