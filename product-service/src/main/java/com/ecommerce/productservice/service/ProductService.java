package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Category;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.exception.BusinessException;
import com.ecommerce.productservice.exception.ExceptionConstants;
import com.ecommerce.productservice.mapper.ProductMapper;
import com.ecommerce.productservice.mapper.ProductsFilterMapper;
import com.ecommerce.productservice.model.PagesRequest;
import com.ecommerce.productservice.model.ProductFilterRequest;
import com.ecommerce.productservice.model.ProductRequest;
import com.ecommerce.productservice.model.ProductResponse;
import com.ecommerce.productservice.model.ProductSpecification;
import com.ecommerce.productservice.model.ProductsFilterResponse;
import com.ecommerce.productservice.repository.CategoryRepository;
import com.ecommerce.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductsFilterMapper productsFilterMapper;
    private final CategoryRepository categoryRepository;
    private final MinioService minioService;

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = productMapper.toEntity(request);
        checkAndSetCategoryToProduct(product, request.categoryId());
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional
    @CachePut(value = "products",key = "#id")
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));
        productMapper.updateEntity(product, request);
        checkAndSetCategoryToProduct(product, request.categoryId());
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "products",key = "#id")
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));

        List<String> imagesToDelete = product.getImageUrls() != null ? new ArrayList<>(product.getImageUrls()) : List.of();
        List<String> videosToDelete = product.getVideoUrls() != null ? new ArrayList<>(product.getVideoUrls()) : List.of();

        productRepository.delete(product);
        productRepository.flush();

        imagesToDelete.forEach(minioService::deleteFile);
        videosToDelete.forEach(minioService::deleteFile);
    }

    @Transactional(readOnly = true)
    public ProductsFilterResponse getAllProducts(ProductFilterRequest filter, PagesRequest pagesRequest) {
        Specification<Product> spec = ProductSpecification.filter(filter);
        Page<Product> page = productRepository.findAll(spec, pagesRequest.toPageable());
        return productsFilterMapper.toFilterResponse(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products",key = "#id")
    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));
        return productMapper.toResponse(product);
    }

    @Transactional
    @CachePut(value = "products",key = "#id")
    public ProductResponse reduceStock(UUID id, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException(ExceptionConstants.INVALID_QUANTITY);
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));
        int newStock = product.getStock() - quantity;
        if (newStock < 0) {
            throw new BusinessException(ExceptionConstants.INSUFFICIENT_STOCK);
        }
        product.setStock(newStock);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional
    @CachePut(value = "products",key = "#id")
    public ProductResponse increaseStock(UUID id, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException(ExceptionConstants.INVALID_QUANTITY);
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));
        product.setStock(product.getStock() + quantity);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "products",key = "#id")
    public void deleteProductImage(UUID id, String imageUrl) {
        deleteProductMedia(id, imageUrl, Product::getImageUrls, "This product has no images", "Image not found for this product");
    }

    @Transactional
    @CacheEvict(value = "products",key = "#id")
    public void deleteProductVideo(UUID id, String videoUrl) {
        deleteProductMedia(id, videoUrl, Product::getVideoUrls, "This product has no videos", "Video not found for this product");
    }

    private void deleteProductMedia(
            UUID id,
            String mediaUrl,
            Function<Product, List<String>> mediaExtractor,
            String emptyMessage,
            String notFoundMessage
    ) {
        if (mediaUrl == null || mediaUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Media URL cannot be empty");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.PRODUCT_NOT_FOUND));

        List<String> mediaList = mediaExtractor.apply(product);
        if (mediaList == null || mediaList.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, emptyMessage);
        }

        String objectName = minioService.toObjectName(mediaUrl);
        boolean removed = mediaList.remove(objectName);
        if (!removed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, notFoundMessage);
        }

        productRepository.save(product);
        minioService.deleteFile(objectName);
    }

    private void checkAndSetCategoryToProduct(Product product, UUID categoryId) {
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new BusinessException(ExceptionConstants.CATEGORY_NOT_FOUND));
            product.setCategory(category);
        }
    }
}
