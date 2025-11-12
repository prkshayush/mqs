package com.mqs.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQConsumer extends AbstractQueueConsumer {
    @RabbitListener(queues = "myQueue")
    public void onMessage(String message) {
        try {
            // Process message
            acknowledge(message);
        } catch (Exception e) {
            retry(message, 1);
        }
    }

    @Override
    public void consume() {
        // RabbitMQ consumption handled by @RabbitListener
    }

    @Override
    public void acknowledge(Object message) {
        logger.info("RabbitMQ message acknowledged: {}", message);
    }
}
