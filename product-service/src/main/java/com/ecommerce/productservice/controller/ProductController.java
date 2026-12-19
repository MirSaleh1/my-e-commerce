package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.model.PagesRequest;
import com.ecommerce.productservice.model.ProductFilterRequest;
import com.ecommerce.productservice.model.ProductRequest;
import com.ecommerce.productservice.model.ProductResponse;
import com.ecommerce.productservice.model.ProductsFilterResponse;
import com.ecommerce.productservice.service.MinioService;
import com.ecommerce.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final MinioService minioService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    @GetMapping
    public ResponseEntity<ProductsFilterResponse> getAllProducts(
            @ModelAttribute ProductFilterRequest filter,
            @Valid @ModelAttribute PagesRequest pagesRequest
    ) {
        return ResponseEntity.ok(productService.getAllProducts(filter, pagesRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request
    ) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<ProductResponse> reduceStock(
            @PathVariable UUID id,
            @RequestParam int quantity
    ) {
        return ResponseEntity.ok(productService.reduceStock(id, quantity));
    }

    @PutMapping("/{id}/increase-stock")
    public ResponseEntity<ProductResponse> increaseStock(
            @PathVariable UUID id,
            @RequestParam int quantity
    ) {
        return ResponseEntity.ok(productService.increaseStock(id, quantity));
    }

    @PostMapping("/media/upload")
    public ResponseEntity<Map<String, String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        String url = minioService.uploadFile(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url", url));
    }

    @DeleteMapping("/{id}/images")
    public ResponseEntity<Void> deleteProductImage(
            @PathVariable UUID id,
            @RequestParam String imageUrl
    ) {
        productService.deleteProductImage(id, imageUrl);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/videos")
    public ResponseEntity<Void> deleteProductVideo(
            @PathVariable UUID id,
            @RequestParam String videoUrl
    ) {
        productService.deleteProductVideo(id, videoUrl);
        return ResponseEntity.noContent().build();
    }
}
