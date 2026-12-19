package com.ecommerce.orderservice.model;

import java.util.List;

public record OrdersFilterResponse(
        List<OrderResponse> orders,
        int currentPage,
        int pageSize,
        long totalElements,
        int totalPages
) {}
