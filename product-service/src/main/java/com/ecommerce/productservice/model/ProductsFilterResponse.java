package com.ecommerce.productservice.model;

import java.util.List;

public record ProductsFilterResponse(
        List<ProductResponse> products,
        int currentPage,
        int pageSize,
        long totalElements,
        int totalPages
) {
}
