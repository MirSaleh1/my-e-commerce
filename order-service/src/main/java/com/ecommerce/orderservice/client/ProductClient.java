package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(
        name = "product-service",
        path = "/api/products"
)
public interface ProductClient {

    @GetMapping("/{id}")
    ProductClientResponse getProductById(@PathVariable("id") UUID id);

    @PutMapping("/{id}/reduce-stock")
    ProductClientResponse reduceStock(@PathVariable("id") UUID id, @RequestParam("quantity") int quantity);

    @PutMapping("/{id}/increase-stock")
    ProductClientResponse increaseStock(@PathVariable("id") UUID id, @RequestParam("quantity") int quantity);
}
