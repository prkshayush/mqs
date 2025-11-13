
# Message Queue Consumer Microservice

This project is a reusable Java library and microservice for consuming messages from various queue systems (RabbitMQ, Kafka, AWS SQS) with support for asynchronous operations, retry, acknowledgment, and dead letter queue (DLQ) handling. It is designed to be used as a dependency in other microservices or backend projects.

## How to Use as a Dependency

This app is intended to be included as a dependency in other microservices. It does not auto-start as a standalone application when used as a dependency. Instead, you can:

- Add the JAR to your other project's dependencies (see below).
- Use the provided consumer classes (`KafkaConsumer`, `RabbitMQConsumer`, `SQSConsumer`, etc.) in your own Spring Boot application or service.
- Integrate message consumption logic into your existing microservices by autowiring or instantiating these classes.

### Add as a Maven Dependency

After building this project, install the JAR to your local Maven repository:

```bash
mvn install
```

Then add the following to your other project's `pom.xml`:

```xml
<dependency>
   <groupId>com.mqs</groupId>
   <artifactId>message-queue-consumer</artifactId>
   <version>1.0-SNAPSHOT</version>
</dependency>
```

### Integration Example

In your own Spring Boot microservice, you can autowire and use the consumer classes:

```java
@Autowired
private KafkaConsumer kafkaConsumer;

// Use kafkaConsumer.onMessage(...) or let Spring handle @KafkaListener
```

You can also extend `AbstractQueueConsumer` to implement custom logic for your queues.


## External Libraries Used

This project uses the following major external libraries:

- **Spring Boot** (`spring-boot-starter`, `spring-boot-starter-actuator`, `spring-boot-starter-amqp`, `spring-boot-starter-test`): Core framework for building and testing microservices, including RabbitMQ and application monitoring.
- **Spring Kafka** (`spring-kafka`, `spring-kafka-test`): Kafka integration and testing support.
- **Apache Kafka Clients** (`kafka-clients`): Native Kafka client library for message consumption.
- **AWS SDK for Java v2** (`software.amazon.awssdk:sqs`): AWS SQS client for queue integration.
- **SLF4J** (`slf4j-api`): Logging abstraction used throughout the project.
- **JUnit Jupiter** (`junit-jupiter`): Unit testing framework (JUnit 5).
- **AssertJ** (`assertj-core`): Fluent assertions for unit tests.
- **Mockito**: Used for mocking in unit tests (transitive dependency via Spring Boot Starter Test).

All library versions are kept up to date in the `pom.xml` for compatibility and security.
- Supports RabbitMQ, Kafka, and AWS SQS
- Asynchronous message processing
- Retry and acknowledgment mechanisms
- Dead letter queue (DLQ) handling
- Easily extensible for other queue systems

## Main Classes and Usage

### QueueConsumer (Interface)

Defines the contract for any message queue consumer:

```java
public interface QueueConsumer {
   void consume();
   void acknowledge(Object message);
   void retry(Object message, int attempt);
   void handleDeadLetter(Object message);
}
```

### AbstractQueueConsumer

Base class implementing retry and DLQ logic. Extend this class to create custom consumers for other queue systems:

```java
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
```

### RabbitMQConsumer

Spring component for consuming messages from RabbitMQ queues:

```java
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
```

### KafkaConsumer

Spring component for consuming messages from Kafka topics:

```java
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
```

### SQSConsumer

Spring component for consuming messages from AWS SQS queues:

```java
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
}
```

## How to Use the Classes

- Use the provided consumer classes as-is for RabbitMQ, Kafka, and SQS.
- To add support for another queue, implement the `QueueConsumer` interface or extend `AbstractQueueConsumer` and register your class as a Spring component.
- Integrate this service as a dependency in your own project and use the consumer classes to process messages from your preferred queue system.

## How to Use as a Dependenc

1. Install the JAR to your local Maven repository:

   ```bash
   mvn install
   ```

2. Add the following to your other project's `pom.xml`:

   ```xml
   <dependency>
     <groupId>com.mqs</groupId>
     <artifactId>message-queue-consumer</artifactId>
     <version>1.0-SNAPSHOT</version>
   </dependency>
   ```


## Test Coverage

Unit tests are provided for all key features and consumers:

- **KafkaConsumerTest**: Verifies message consumption, retry logic, DLQ handling, and ConsumerRecord processing for Kafka.
- **RabbitMQConsumerTest**: Verifies acknowledgment, retry, and DLQ handling for RabbitMQ.
- **SQSConsumerTest**: Verifies acknowledgment, retry, DLQ handling, and SQS message consumption logic.
- **AbstractQueueConsumerTest**: Verifies retry and DLQ logic for the abstract base class.

All tests use JUnit 5, AssertJ, and Mockito for mocking and assertions. To run all tests:

```bash
mvn test
```

If you add new consumers or features, create corresponding test classes in `src/test/java/com/mqs/consumer/`.

## Extending the Service

- To support another queue system, implement the `QueueConsumer` interface and register your consumer as a Spring component.
- Customize retry, acknowledgment, and DLQ logic in `AbstractQueueConsumer` as needed.

## Example Use Case

- Add this library as a dependency in your microservice project.
- Other microservices publish messages to a queue.
- Use the provided consumer classes to consume and process those messages asynchronously, handling failures and DLQ automatically within your own service.

---
For questions or contributions, please contact the maintainer or open an issue in your repository.
