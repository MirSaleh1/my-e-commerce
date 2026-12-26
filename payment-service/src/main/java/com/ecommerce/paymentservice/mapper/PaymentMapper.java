package com.ecommerce.paymentservice.mapper;

import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.model.OrderEvent;
import com.ecommerce.paymentservice.model.PaymentEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentEvent toEvent(Payment payment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "amount", source = "totalPrice")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "transactionId", ignore = true)
    @Mapping(target = "failureReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Payment toEntity(OrderEvent event);
}
