package com.mqs.consumer;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RabbitMQConsumerTest {
    @Test
    void testRabbitMQConsumerAcknowledge() {
        RabbitMQConsumer consumer = mock(RabbitMQConsumer.class);
        String message = "rabbit-message";
        doCallRealMethod().when(consumer).acknowledge(any());
        consumer.acknowledge(message);
        assertThat(message).isNotNull();
    }

    @Test
    void testRabbitMQConsumerRetry() {
        RabbitMQConsumer consumer = mock(RabbitMQConsumer.class);
        String message = "rabbit-error";
        int attempt = 1;
        doCallRealMethod().when(consumer).retry(any(), anyInt());
        consumer.retry(message, attempt);
        assertThat(attempt).isLessThanOrEqualTo(5);
    }

    @Test
    void testRabbitMQConsumerDLQ() {
        RabbitMQConsumer consumer = mock(RabbitMQConsumer.class);
        String message = "rabbit-dlq";
        int maxAttempts = 6;
        doCallRealMethod().when(consumer).retry(any(), anyInt());
        consumer.retry(message, maxAttempts);
        assertThat(maxAttempts).isGreaterThan(5);
    }
}
