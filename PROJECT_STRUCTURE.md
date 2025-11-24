# Transfer Service - Project Structure

## Overview
Complete microservice implementation for managing financial transfers with Kafka integration.

## Directory Structure

```
transferservice/
├── src/
│   ├── main/
│   │   ├── java/dev/challenge/exp/transferservice/
│   │   │   ├── TransferserviceApplication.java       # Main Spring Boot application
│   │   │   │
│   │   │   ├── config/
│   │   │   │   └── KafkaConsumerConfig.java          # Kafka consumer configuration
│   │   │   │
│   │   │   ├── controller/                            # REST API Layer
│   │   │   │   ├── TransferController.java           # Transfer query endpoints
│   │   │   │   └── AccountBalanceController.java     # Balance calculation endpoints
│   │   │   │
│   │   │   ├── domain/                                # Domain Model Layer
│   │   │   │   ├── entity/
│   │   │   │   │   └── Transfer.java                 # Transfer JPA entity
│   │   │   │   └── enums/
│   │   │   │       └── TransferState.java            # Transfer state enum
│   │   │   │
│   │   │   ├── dto/                                   # Data Transfer Objects
│   │   │   │   ├── TransferDTO.java                  # Transfer response DTO
│   │   │   │   └── AccountBalanceDTO.java            # Balance response DTO
│   │   │   │
│   │   │   ├── kafka/                                 # Kafka Integration
│   │   │   │   ├── TransferStateUpdateConsumer.java  # Kafka message consumer
│   │   │   │   └── dto/
│   │   │   │       └── TransferStateUpdateMessage.java # Kafka message format
│   │   │   │
│   │   │   ├── repository/                            # Data Access Layer
│   │   │   │   ├── TransferRepository.java           # JPA repository with custom queries
│   │   │   │   └── TransferSpecification.java        # Dynamic query builder
│   │   │   │
│   │   │   └── service/                               # Business Logic Layer
│   │   │       ├── TransferService.java              # Transfer business logic
│   │   │       └── AccountBalanceService.java        # Balance calculation logic
│   │   │
│   │   └── resources/
│   │       ├── application.properties                 # Main configuration (H2 + Kafka)
│   │       ├── application-prod.properties            # Production configuration
│   │       └── db/migration/
│   │           └── V1__create_transfers_table.sql     # Flyway migration script
│   │
│   └── test/
│       └── java/dev/challenge/exp/transferservice/
│           ├── TransferserviceApplicationTests.java   # Application context test
│           ├── controller/
│           │   └── TransferControllerTest.java        # REST API tests
│           ├── repository/
│           │   └── TransferRepositoryTest.java        # Repository integration tests
│           └── service/
│               ├── TransferServiceTest.java           # Transfer service unit tests
│               └── AccountBalanceServiceTest.java     # Balance service unit tests
│
├── pom.xml                                             # Maven dependencies
└── README.md                                           # Comprehensive documentation

```

## Key Components

### 1. Domain Layer (`domain/`)
- **Transfer Entity**: JPA entity with lifecycle callbacks, indexes, and business methods
- **TransferState Enum**: Four states (INITIATED → SIGNED → BROADCASTED → CONFIRMED)

### 2. Repository Layer (`repository/`)
- **TransferRepository**:
  - Custom query methods for filtering by account, state, date range, value
  - Aggregate queries for balance calculations
  - Pagination and sorting support
- **TransferSpecification**: Dynamic query builder for complex filters

### 3. Service Layer (`service/`)
- **TransferService**:
  - CRUD operations for transfers
  - Query orchestration with multiple filters
  - State transition management
- **AccountBalanceService**:
  - Balance calculation from confirmed transfers
  - Incoming/outgoing totals

### 4. Controller Layer (`controller/`)
- **TransferController**:
  - Query transfers with filters (account, state, date, value)
  - Pagination and sorting (by time or value)
  - Multiple endpoint patterns for convenience
- **AccountBalanceController**:
  - Get balance details for any account

### 5. Kafka Integration (`kafka/`)
- **TransferStateUpdateConsumer**:
  - Listens to `transfer-state-updates` topic
  - Manual acknowledgment for reliability
  - Error handling and state validation
  - Processes state transitions asynchronously

### 6. Configuration (`config/`)
- **KafkaConsumerConfig**:
  - Consumer factory setup
  - JSON deserialization
  - Manual commit mode
  - Concurrency configuration

## API Endpoints Summary

### Transfer Endpoints
- `GET /api/v1/transfers` - Query with multiple filters
- `GET /api/v1/transfers/{id}` - Get by ID
- `GET /api/v1/transfers/source/{accountId}` - By source account
- `GET /api/v1/transfers/destination/{accountId}` - By destination account
- `GET /api/v1/transfers/account/{accountId}` - By either source or destination

### Balance Endpoints
- `GET /api/v1/balances/{accountId}` - Get account balance details

## Query Capabilities

### Supported Filters
- Source account ID
- Destination account ID
- Account ID (either source or destination)
- Transfer state (INITIATED, SIGNED, BROADCASTED, CONFIRMED)
- Value range (min/max)
- Date range (start/end)

### Sorting Options
- By creation time (ascending/descending)
- By value (ascending/descending)

### Pagination
- Page number and size
- Total elements and pages
- Efficient database queries with indexes

## Testing Strategy

### Repository Tests (`@DataJpaTest`)
- Integration tests with TestEntityManager
- Verify custom query methods
- Test aggregate functions for balances

### Service Tests (`@ExtendWith(MockitoExtension)`)
- Unit tests with mocked repositories
- Business logic validation
- Error handling scenarios

### Controller Tests (`@WebMvcTest`)
- REST API integration tests
- Request/response validation
- HTTP status code verification

## Database Design

### Transfer Table
```sql
transfers (
  id BIGINT PRIMARY KEY,
  source_account_id VARCHAR(100) NOT NULL,
  destination_account_id VARCHAR(100) NOT NULL,
  value DECIMAL(19,4) NOT NULL,
  fee DECIMAL(19,4) NOT NULL,
  state VARCHAR(20) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  transaction_reference VARCHAR(255),
  description VARCHAR(500)
)
```

### Indexes
- Single-column: source_account, destination_account, created_at, state, value
- Composite: (source_account, created_at), (destination_account, created_at), (state, created_at)

## Design Patterns Applied

1. **Repository Pattern**: Data access abstraction
2. **Service Pattern**: Business logic encapsulation
3. **DTO Pattern**: Decoupling API from domain
4. **Builder Pattern**: Fluent object construction (Lombok)
5. **Specification Pattern**: Dynamic query building
6. **Dependency Injection**: Constructor injection for testability

## SOLID Principles Adherence

- ✅ **Single Responsibility**: Each class has one clear purpose
- ✅ **Open/Closed**: Extensible via Spring configuration
- ✅ **Liskov Substitution**: Proper interface usage
- ✅ **Interface Segregation**: Focused interfaces
- ✅ **Dependency Inversion**: Depend on abstractions (interfaces)

## Technologies Used

- Spring Boot 4.0.0
- Spring Data JPA
- Spring Kafka
- Flyway (database migrations)
- H2 Database (development)
- Lombok (reduce boilerplate)
- JUnit 5 & Mockito (testing)
- Maven (build tool)

## Configuration Files

- `application.properties` - Development (H2 + local Kafka)
- `application-prod.properties` - Production (PostgreSQL + external Kafka)
- `V1__create_transfers_table.sql` - Initial schema migration

## Next Steps for Production

1. Add Spring Security (OAuth2/JWT)
2. Enable Spring Boot Actuator for monitoring
3. Add distributed tracing (Zipkin/Jaeger)
4. Implement rate limiting
5. Add Redis caching
6. Setup CI/CD pipeline
7. Add API documentation (Swagger/OpenAPI)
8. Implement dead letter queue for failed messages
