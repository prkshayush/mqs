package com.mqs.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer extends AbstractQueueConsumer {
    @KafkaListener(topics = "myTopic")
    public void onMessage(ConsumerRecord<String, String> record) {
        try {
            // Process message
            acknowledge(record.value());
        } catch (Exception e) {
            retry(record.value(), 1);
        }
    }

    @Override
    public void consume() {
        // Kafka consumption handled by @KafkaListener
    }

    @Override
    public void acknowledge(Object message) {
        logger.info("Kafka message acknowledged: {}", message);
    }
}
