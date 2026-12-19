package com.ecommerce.orderservice.model;

import com.ecommerce.orderservice.entity.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public interface OrderSpecification {

    static Specification<Order> filter(OrderFilterRequest filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.orderNumber() != null && !filter.orderNumber().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("orderNumber")),
                        "%" + filter.orderNumber().trim().toLowerCase() + "%"
                ));
            }

            if (filter.userId() != null) {
                predicates.add(cb.equal(root.get("userId"), filter.userId()));
            }

            if (filter.customerEmail() != null && !filter.customerEmail().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("customerEmail")),
                        "%" + filter.customerEmail().trim().toLowerCase() + "%"
                ));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            if (filter.minTotalPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalPrice"), filter.minTotalPrice()));
            }

            if (filter.maxTotalPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalPrice"), filter.maxTotalPrice()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
