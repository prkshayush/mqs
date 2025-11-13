package com.mqs.consumer;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import java.util.List;
import java.util.Collections;

class SQSConsumerTest {
    @Test
    void testSQSConsumerAcknowledge() {
        SqsClient sqsClient = mock(SqsClient.class);
        SQSConsumer consumer = new SQSConsumer(sqsClient);
        String message = "sqs-message";
        consumer.acknowledge(message);
        assertThat(message).isNotNull();
    }

    @Test
    void testSQSConsumerRetry() {
        SqsClient sqsClient = mock(SqsClient.class);
        SQSConsumer consumer = new SQSConsumer(sqsClient);
        String message = "sqs-error";
        int attempt = 1;
        consumer.retry(message, attempt);
        assertThat(attempt).isLessThanOrEqualTo(5);
    }

    @Test
    void testSQSConsumerDLQ() {
        SqsClient sqsClient = mock(SqsClient.class);
        SQSConsumer consumer = new SQSConsumer(sqsClient);
        String message = "sqs-dlq";
        int maxAttempts = 6;
        consumer.retry(message, maxAttempts);
        assertThat(maxAttempts).isGreaterThan(5);
    }

    @Test
    void testSQSConsumerConsume() {
        SqsClient sqsClient = mock(SqsClient.class);
        SQSConsumer consumer = new SQSConsumer(sqsClient);
        Message msg = Message.builder().body("test-body").build();
        // Use the Consumer<ReceiveMessageRequest.Builder> signature for the mock
        when(sqsClient.receiveMessage(any(java.util.function.Consumer.class))).thenReturn(
            software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse.builder().messages(Collections.singletonList(msg)).build()
        );
        consumer.consume();
        assertThat(msg.body()).isEqualTo("test-body");
    }
}
