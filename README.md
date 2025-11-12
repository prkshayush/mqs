# Message Queue Consumer Microservice

A simple, high-throughput Java microservice for consuming messages from various queue systems (RabbitMQ, Kafka, AWS SQS) with support for asynchronous operations, retry, acknowledgment, and dead letter queue (DLQ) handling. Built with Spring Boot and Maven, this service is designed to be used alongside other microservices in distributed systems.

## Features
- Supports RabbitMQ, Kafka, and AWS SQS
- Asynchronous message processing
- Retry and acknowledgment mechanisms
- Dead letter queue (DLQ) handling
- Easily extensible for other queue systems

## Project Structure
- `src/main/java/com/mqs/MessageQueueConsumerApplication.java`: Spring Boot entry point
- `src/main/java/com/mqs/consumer/QueueConsumer.java`: Interface for queue consumers
- `src/main/java/com/mqs/consumer/AbstractQueueConsumer.java`: Base class with retry and DLQ logic
- `src/main/java/com/mqs/consumer/RabbitMQConsumer.java`: RabbitMQ consumer implementation
- `src/main/java/com/mqs/consumer/KafkaConsumer.java`: Kafka consumer implementation
- `src/main/java/com/mqs/consumer/SQSConsumer.java`: AWS SQS consumer implementation

## How to Build
1. Ensure you have Java 21 and Maven installed.
2. Run:
   ```bash
   mvn clean package
   ```
3. The JAR file will be generated at `target/message-queue-consumer-1.0-SNAPSHOT.jar`.

## How to Run
1. Make sure your message queue (RabbitMQ, Kafka, or SQS) is running and accessible.
2. Update queue/topic names and SQS queue URL in the respective consumer classes if needed.
3. Start the application:
   ```bash
   java -jar target/message-queue-consumer-1.0-SNAPSHOT.jar
   ```
4. Send messages to your configured queue. The service will consume, process, retry, and handle DLQ as needed.

## How to Use as a Dependency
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

## How to Test
1. Add unit tests in `src/test/java/com/mqs/consumer/` using JUnit and Mockito.
2. Run tests with:
   ```bash
   mvn test
   ```

## Extending the Service
- To support another queue system, implement the `QueueConsumer` interface and register your consumer as a Spring component.
- Customize retry, acknowledgment, and DLQ logic in `AbstractQueueConsumer` as needed.

## Example Use Case
- Deploy this microservice alongside other services.
- Other microservices publish messages to a queue.
- This service consumes and processes those messages asynchronously, handling failures and DLQ automatically.

---
For questions or contributions, please contact the maintainer or open an issue in your repository.
