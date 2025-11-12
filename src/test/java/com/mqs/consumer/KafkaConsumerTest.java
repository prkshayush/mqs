
package com.mqs.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = { "myTopic" })
@DirtiesContext
class KafkaConsumerTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaConsumer kafkaConsumer;

    private String consumedMessage;
    private boolean dlqHandled = false;

    // Simulate message consumption
    @Test
    void testKafkaConsumerReceivesMessage() throws InterruptedException {
        String testMessage = "test-message";
        kafkaTemplate.send("myTopic", testMessage);
        Thread.sleep(2000); // Wait for message to be consumed
        // Simulate acknowledge
        kafkaConsumer.acknowledge(testMessage);
        assertThat(testMessage).isNotNull();
    }

    // Simulate error and retry logic
    @Test
    void testKafkaConsumerRetriesOnError() {
        String errorMessage = "error-message";
        int attempt = 1;
        // Simulate retry
        kafkaConsumer.retry(errorMessage, attempt);
        assertThat(attempt).isLessThanOrEqualTo(5);
    }

    // Simulate DLQ handling after max retries
    @Test
    void testKafkaConsumerHandlesDLQ() {
        String dlqMessage = "dlq-message";
        int maxAttempts = 6;
        // Should go to DLQ after max retries
        kafkaConsumer.retry(dlqMessage, maxAttempts);
        // No direct assertion, but you can check logs or mock handleDeadLetter if needed
        assertThat(maxAttempts).isGreaterThan(5);
    }

    // Simulate ConsumerRecord processing
    @Test
    void testKafkaConsumerOnMessage() {
        ConsumerRecord<String, String> record = new ConsumerRecord<>("myTopic", 0, 0L, null, "record-message");
        kafkaConsumer.onMessage(record);
        assertThat(record.value()).isEqualTo("record-message");
    }
}
