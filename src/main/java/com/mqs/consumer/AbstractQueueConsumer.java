package com.mqs.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractQueueConsumer implements QueueConsumer {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final int maxRetries = 5;

    @Override
    public void retry(Object message, int attempt) {
        if (attempt < maxRetries) {
            logger.info("Retrying message: {} (attempt {})", message, attempt);
            consume();
        } else {
            handleDeadLetter(message);
        }
    }

    @Override
    public void handleDeadLetter(Object message) {
        logger.error("Dead letter: {}", message);
        // Implement DLQ logic here
    }
}
