package com.ecommerce.productservice.mapper;


import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.model.ProductRequest;
import com.ecommerce.productservice.model.ProductResponse;
import com.ecommerce.productservice.service.MinioService;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mapper(componentModel = "spring", uses = CategoryMapper.class)
public abstract class ProductMapper {

    @Autowired
    protected MinioService minioService;

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "imageUrls", expression = "java(minioService.toObjectNames(request.imageUrls()))")
    @Mapping(target = "videoUrls", expression = "java(minioService.toObjectNames(request.videoUrls()))")
    public abstract Product toEntity(ProductRequest request);

    @Mapping(target = "imageUrls", expression = "java(minioService.toFullUrls(product.getImageUrls()))")
    @Mapping(target = "videoUrls", expression = "java(minioService.toFullUrls(product.getVideoUrls()))")
    public abstract ProductResponse toResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "imageUrls", ignore = true)
    @Mapping(target = "videoUrls", ignore = true)
    public abstract void updateEntity(@MappingTarget Product product, ProductRequest request);

    @AfterMapping
    protected void appendMedia(@MappingTarget Product product, ProductRequest request) {
        appendNewMedia(product.getImageUrls(), request.imageUrls(), product::setImageUrls);
        appendNewMedia(product.getVideoUrls(), request.videoUrls(), product::setVideoUrls);
    }

    private void appendNewMedia(
            List<String> existingList,
            List<String> incomingUrls,
            Consumer<List<String>> setter
    ) {
        if (incomingUrls == null || incomingUrls.isEmpty()) {
            return;
        }
        List<String> targetList = existingList;
        if (targetList == null) {
            targetList = new ArrayList<>();
            setter.accept(targetList);
        }
        for (String objectName : minioService.toObjectNames(incomingUrls)) {
            if (!targetList.contains(objectName)) {
                targetList.add(objectName);
            }
        }
    }
}
