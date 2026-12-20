package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Category;
import com.ecommerce.productservice.exception.BusinessException;
import com.ecommerce.productservice.exception.ExceptionConstants;
import com.ecommerce.productservice.mapper.CategoryMapper;
import com.ecommerce.productservice.model.CategoryRequest;
import com.ecommerce.productservice.model.CategoryResponse;
import com.ecommerce.productservice.repository.CategoryRepository;
import com.ecommerce.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    @CacheEvict(value = "categories",allEntries = true)
    public CategoryResponse addCategory(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByName(name)) {
            throw new BusinessException(ExceptionConstants.CATEGORY_ALREADY_EXISTS);
        }
        Category category = Category.builder()
                .name(name)
                .slug(toSlug(name))
                .build();
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "categories",key = "'all'")
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "categories",allEntries = true)
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.CATEGORY_NOT_FOUND));

        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByName(name)) {
            throw new BusinessException(ExceptionConstants.CATEGORY_ALREADY_EXISTS);
        }

        category.setName(name);
        category.setSlug(toSlug(name));
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "categories",allEntries = true)
    public void deleteCategory(UUID id) {
        if (!categoryRepository.existsById(id)) {
            throw new BusinessException(ExceptionConstants.CATEGORY_NOT_FOUND);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessException(ExceptionConstants.CATEGORY_HAS_PRODUCTS);
        }
        categoryRepository.deleteById(id);
    }

    private String toSlug(String name) {
        return name.trim().toLowerCase()
                .replace("ə", "e").replace("ı", "i").replace("ö", "o")
                .replace("ü", "u").replace("ş", "s").replace("ç", "c").replace("ğ", "g")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
