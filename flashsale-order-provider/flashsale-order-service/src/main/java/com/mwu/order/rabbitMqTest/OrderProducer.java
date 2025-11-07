package com.mwu.order.rabbitMqTest;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderProducer {
    private final RabbitTemplate rabbitTemplate;

    public OrderProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderMessage(String orderId) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, orderId);
        System.out.println("Sent order message: " + orderId);
    }
}
