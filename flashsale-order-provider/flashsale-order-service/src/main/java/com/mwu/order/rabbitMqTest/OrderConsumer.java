package com.mwu.order.rabbitMqTest;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveOrderMessage(String orderId) {
        System.out.println("Received order message: " + orderId);
    }
}