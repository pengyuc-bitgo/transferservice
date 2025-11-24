# Transfer Service

A microservice for managing financial transfers with real-time state updates via Kafka. Built with Spring Boot 4.0, it provides REST APIs for querying transfers and calculating account balances.

## Features

- **Transfer Management**: Track transfers through their lifecycle (INITIATED → SIGNED → BROADCASTED → CONFIRMED)
- **Real-time Updates**: Kafka consumer for receiving transfer state updates
- **Flexible Querying**: Query transfers by user, destination, time range, value, and state
- **Account Balances**: Calculate account balances from confirmed transfers
- **REST API**: Comprehensive REST endpoints with pagination and sorting
- **Database Migrations**: Flyway for version-controlled database schema management
- **Comprehensive Testing**: Unit and integration tests with high coverage

## Architecture

The service follows clean architecture principles with clear separation of concerns:

```
transferservice/
├── domain/          # Domain models and business entities
│   ├── entity/      # JPA entities
│   └── enums/       # Domain enumerations
├── repository/      # Data access layer
├── service/         # Business logic layer
├── controller/      # REST API endpoints
├── kafka/           # Kafka message consumers
├── dto/             # Data Transfer Objects
└── config/          # Spring configuration
```

## Technology Stack

- **Spring Boot 4.0.0** - Application framework
- **Spring Data JPA** - Data persistence
- **Spring Kafka** - Message streaming
- **H2 Database** - In-memory database (dev)
- **Flyway** - Database migrations
- **Lombok** - Reduce boilerplate code
- **JUnit 5 & Mockito** - Testing

## Domain Model

### Transfer Entity
- `id`: Unique identifier
- `sourceAccountId`: Source user account
- `destinationAccountId`: Destination user account
- `value`: Transfer amount (BigDecimal)
- `fee`: Transfer fee (BigDecimal)
- `state`: Transfer state (INITIATED, SIGNED, BROADCASTED, CONFIRMED)
- `createdAt`: Creation timestamp
- `updatedAt`: Last update timestamp
- `transactionReference`: Optional external reference
- `description`: Optional description

### Transfer States
1. **INITIATED**: Transfer has been initiated
2. **SIGNED**: Transfer has been signed by the user
3. **BROADCASTED**: Transfer has been broadcasted to the network
4. **CONFIRMED**: Transfer has been confirmed on the network

## API Endpoints

### Transfer Endpoints

#### Query Transfers
```
GET /api/v1/transfers
```
Query parameters:
- `sourceAccountId`: Filter by source account
- `destinationAccountId`: Filter by destination account
- `accountId`: Filter by account (either source or destination)
- `state`: Filter by state (INITIATED, SIGNED, BROADCASTED, CONFIRMED)
- `minValue`: Filter by minimum value
- `maxValue`: Filter by maximum value
- `startDate`: Filter by start date (ISO format)
- `endDate`: Filter by end date (ISO format)
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)
- `sortBy`: Sort field (createdAt or value, default: createdAt)
- `sortDirection`: Sort direction (ASC or DESC, default: DESC)

#### Get Transfer by ID
```
GET /api/v1/transfers/{id}
```

#### Get Transfers by Source Account
```
GET /api/v1/transfers/source/{sourceAccountId}
```

#### Get Transfers by Destination Account
```
GET /api/v1/transfers/destination/{destinationAccountId}
```

#### Get Transfers by Account
```
GET /api/v1/transfers/account/{accountId}
```
Returns all transfers where the account is either source or destination.

### Balance Endpoints

#### Get Account Balance
```
GET /api/v1/balances/{accountId}
```
Returns:
```json
{
  "accountId": "account1",
  "totalIncoming": 1000.00,
  "totalOutgoing": 500.00,
  "netBalance": 500.00
}
```

## Kafka Integration

### Consumer Configuration
- **Topic**: `transfer-state-updates`
- **Group ID**: `transferservice-consumer-group`
- **Acknowledgment Mode**: Manual

### Message Format
```json
{
  "transferId": 123,
  "newState": "CONFIRMED",
  "previousState": "BROADCASTED",
  "timestamp": "2025-11-24T10:00:00",
  "transactionReference": "tx-12345",
  "reason": "Network confirmation received"
}
```

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.9+
- Kafka (for production use)

### Using asdf (Recommended)
This project includes a `.tool-versions` file for managing tool versions with [asdf](https://asdf-vm.com/).

```bash
# Install asdf plugins (one-time setup)
asdf plugin add java
asdf plugin add maven

# Install versions specified in .tool-versions
asdf install

# Verify installations
java -version
mvn -version
```

### Development Mode
```bash
# Build the application
./mvnw clean package

# Run with embedded H2 database
./mvnw spring-boot:run

# Access H2 Console
http://localhost:8080/h2-console
```

### Running with Kafka
1. Start Kafka:
```bash
# Using Docker
docker-compose up -d kafka zookeeper
```

2. Create the topic:
```bash
kafka-topics --create --topic transfer-state-updates \
  --bootstrap-server localhost:9092 \
  --partitions 3 --replication-factor 1
```

3. Run the application:
```bash
./mvnw spring-boot:run
```

### Testing Kafka Consumer
Send test messages to Kafka:
```bash
kafka-console-producer --topic transfer-state-updates \
  --bootstrap-server localhost:9092

# Enter JSON message:
{"transferId":1,"newState":"CONFIRMED","timestamp":"2025-11-24T10:00:00"}
```

## Configuration

### Application Properties
Key configuration properties in `application.properties`:

```properties
# Server
server.port=8080

# Database (H2)
spring.datasource.url=jdbc:h2:mem:transferdb
spring.h2.console.enabled=true

# Kafka
spring.kafka.bootstrap-servers=localhost:9092
app.kafka.topic.transfer-state-updates=transfer-state-updates
app.kafka.consumer.group-id=transferservice-consumer-group
```

### Production Configuration
Use `application-prod.properties` for production settings:
- PostgreSQL database
- External Kafka cluster
- Production logging levels

## Testing

### Run All Tests
```bash
./mvnw test
```

### Test Coverage
- Repository layer: Integration tests with TestEntityManager
- Service layer: Unit tests with Mockito
- Controller layer: Integration tests with MockMvc
- Kafka consumer: Unit tests with mocked dependencies

## Database Schema

The service uses Flyway for database migrations. Schema is version-controlled in:
```
src/main/resources/db/migration/
└── V1__create_transfers_table.sql
```

### Indexes
Optimized indexes for common query patterns:
- `idx_source_account`: Source account queries
- `idx_destination_account`: Destination account queries
- `idx_created_at`: Time-based queries
- `idx_state`: State-based queries
- `idx_value`: Value-based queries
- Composite indexes for complex queries

## Design Principles

This implementation follows senior software engineering principles:

### SOLID Principles
- **Single Responsibility**: Each class has one clear purpose
- **Open/Closed**: Open for extension via Spring configuration
- **Liskov Substitution**: Proper use of interfaces and inheritance
- **Interface Segregation**: Focused repository and service interfaces
- **Dependency Inversion**: Dependencies injected via constructor

### Best Practices
- **Separation of Concerns**: Clear layering (controller → service → repository)
- **Immutability**: Use of Lombok's `@Builder` and Java records
- **Error Handling**: Proper exception handling with logging
- **Transaction Management**: `@Transactional` for data consistency
- **API Design**: RESTful endpoints with proper HTTP methods
- **Documentation**: JavaDoc for all public APIs
- **Testing**: Comprehensive test coverage with TDD approach

## Monitoring and Observability

### Logging
Configured logging levels:
- Application: DEBUG level for development
- Hibernate SQL: DEBUG with parameter binding
- Kafka: INFO level

### Health Checks
Spring Boot Actuator endpoints (can be enabled):
```properties
management.endpoints.web.exposure.include=health,info,metrics
```

## Future Enhancements

Potential improvements for production readiness:
1. Add security (OAuth2/JWT)
2. Implement dead letter queue (DLQ) for failed messages
3. Add metrics and distributed tracing (Micrometer, Zipkin)
4. Implement caching (Redis) for frequently accessed data
5. Add API rate limiting
6. Implement event sourcing for audit trail
7. Add GraphQL API as alternative to REST
8. Implement CQRS pattern for read/write separation

## License

This project is part of a coding challenge and is provided as-is.

## Contact

For questions or support, please refer to the project documentation.
