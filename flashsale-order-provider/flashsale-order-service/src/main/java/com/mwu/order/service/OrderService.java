package com.mwu.order.service;

import com.mwu.order.entity.Order;
import com.mwu.order.entity.OrderDTO;
import com.mwu.order.rabbitMqTest.OrderProducer;
import com.mwu.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.UUID;

@Slf4j
@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderProducer orderProducer;
    public Boolean deleteRecord(long seckillId) {
        orderRepository.deleteBySeckillId(BigInteger.valueOf(seckillId));
        return true;
    }

    public Boolean saveRecord(OrderDTO orderDTO) {
        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .seckillId(orderDTO.getSeckillId())
                .userPhone(orderDTO.getUserPhone())
                .build();
        orderRepository.insert(order);
        log.info("保存成功,{}", order);
        orderProducer.sendOrderMessage(order.getId());
        return true;
    }

    public Long count(long seckillId) {
        return orderRepository.countBySeckillId(BigInteger.valueOf(seckillId));
    }

}
