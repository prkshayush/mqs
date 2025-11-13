
package com.mqs.consumer;

import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import java.util.List;

@Component
public class SQSConsumer extends AbstractQueueConsumer {
    private final SqsClient sqsClient;
    private final String queueUrl = "<your-queue-url>"; // Replace with actual queue URL

    public SQSConsumer(SqsClient sqsClient) {
        this.sqsClient = sqsClient;
    }

    @Override
    public void consume() {
        List<Message> messages = sqsClient.receiveMessage(r -> r.queueUrl(queueUrl).maxNumberOfMessages(10)).messages();
        for (Message message : messages) {
            try {
                // Process message
                acknowledge(message.body());
            } catch (Exception e) {
                retry(message.body(), 1);
            }
        }
    }

    @Override
    public void acknowledge(Object message) {
        logger.info("SQS message acknowledged: {}", message);
        // Implement SQS message deletion if needed
    }

    @Override
    public void retry(Object message, int attempt) {
        super.retry(message, attempt);
    }

    @Override
    public void handleDeadLetter(Object message) {
        super.handleDeadLetter(message);
    }
}
