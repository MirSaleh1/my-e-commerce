package com.ecommerce.productservice.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public record PagesRequest(
        @Min(value = 0, message = "Page number cannot be negative")
        Integer page,
        @Max(value = 100, message = "Page size cannot exceed 100")
        Integer size,
        String sortBy,
        String sortDirection) {

    public PagesRequest {
        if (page == null) page = 0;
        if (size == null || size < 1) size = 10;
        if (sortBy == null || sortBy.isBlank()) sortBy = "createdAt";
        if (sortDirection == null || sortDirection.isBlank()) sortDirection = "DESC";
    }

    public Pageable toPageable() {
        Sort sort = sortDirection.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        return PageRequest.of(page, size, sort);
    }
}
