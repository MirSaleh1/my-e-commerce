package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.ProductClientResponse;
import com.ecommerce.orderservice.exception.BusinessException;
import com.ecommerce.orderservice.exception.ExceptionConstants;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductClientService {

    private final ProductClient productClient;

    @CircuitBreaker(name = "productService", fallbackMethod = "stockFallback")
    @Retry(name = "productService")
    public ProductClientResponse reduceStock(UUID productId, int quantity) {
        return productClient.reduceStock(productId, quantity);
    }

    @CircuitBreaker(name = "productService", fallbackMethod = "stockFallback")
    @Retry(name = "productService")
    public ProductClientResponse increaseStock(UUID productId, int quantity) {
        return productClient.increaseStock(productId, quantity);
    }

    private ProductClientResponse stockFallback(UUID productId, int quantity, Throwable ex) {
        if (ex instanceof FeignException.BadRequest || ex instanceof FeignException.NotFound) {
            throw (FeignException) ex;
        }
        log.error("Product service fallback triggered for productId={}: {}", productId, ex.getMessage());
        throw new BusinessException(ExceptionConstants.PRODUCT_SERVICE_UNAVAILABLE);
    }
}
