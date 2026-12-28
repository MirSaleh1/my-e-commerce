package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OutboxEvent;
import com.ecommerce.orderservice.model.OrderEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OutboxMapper {

    @Mapping(target = "orderId", source = "id")
    OrderEvent toOrderEvent(Order order);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "aggregateType", source = "topic")
    @Mapping(target = "aggregateId", source = "aggregateId")
    @Mapping(target = "type", source = "eventType")
    @Mapping(target = "payload", source = "payload")
    OutboxEvent toOutboxEvent(String topic, String eventType, String aggregateId, String payload);
}
