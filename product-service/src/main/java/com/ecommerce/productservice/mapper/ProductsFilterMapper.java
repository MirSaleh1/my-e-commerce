package com.ecommerce.productservice.mapper;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.model.ProductsFilterResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface ProductsFilterMapper {

    @Mapping(target = "products", source = "content")
    @Mapping(target = "currentPage", source = "number")
    @Mapping(target = "pageSize", source = "size")
    ProductsFilterResponse toFilterResponse(Page<Product> page);
}
