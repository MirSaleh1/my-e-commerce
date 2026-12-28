package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OutboxEvent;
import com.ecommerce.orderservice.mapper.OutboxMapper;
import com.ecommerce.orderservice.model.OrderEvent;
import com.ecommerce.orderservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final OutboxMapper outboxMapper;

    @Transactional
    public void saveEvent(String topic, String eventType, Order order){
        OrderEvent event =outboxMapper.toOrderEvent(order);
        String json= objectMapper.writeValueAsString(event);
        OutboxEvent outboxEvent=outboxMapper
                .toOutboxEvent(topic,eventType,event.orderNumber(),json);
        outboxEventRepository.save(outboxEvent);
    }
}
