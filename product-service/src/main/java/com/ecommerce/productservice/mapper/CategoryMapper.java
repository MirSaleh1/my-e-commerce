package com.ecommerce.productservice.mapper;


import com.ecommerce.productservice.entity.Category;
import com.ecommerce.productservice.model.CategoryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);
}
