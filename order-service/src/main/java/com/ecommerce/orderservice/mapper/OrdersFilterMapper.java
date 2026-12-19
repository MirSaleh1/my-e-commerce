package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.model.OrdersFilterResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring", uses = OrderMapper.class)
public interface OrdersFilterMapper {

    @Mapping(target = "orders", source = "content")
    @Mapping(target = "currentPage", source = "number")
    @Mapping(target = "pageSize", source = "size")
    OrdersFilterResponse toFilterResponse(Page<Order> page);
}
