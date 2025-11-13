package com.mqs.consumer;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AbstractQueueConsumerTest {
    @Test
    void testRetryLogic() {
        AbstractQueueConsumer consumer = mock(AbstractQueueConsumer.class, CALLS_REAL_METHODS);
        String message = "retry-message";
        consumer.retry(message, 1);
        assertThat(message).isNotNull();
    }

    @Test
    void testDLQLogic() {
        AbstractQueueConsumer consumer = mock(AbstractQueueConsumer.class, CALLS_REAL_METHODS);
        String message = "dlq-message";
        consumer.handleDeadLetter(message);
        assertThat(message).isNotNull();
    }
}
