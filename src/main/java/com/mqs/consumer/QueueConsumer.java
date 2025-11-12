package com.mqs.consumer;

public interface QueueConsumer {
    void consume();
    void acknowledge(Object message);
    void retry(Object message, int attempt);
    void handleDeadLetter(Object message);
}
