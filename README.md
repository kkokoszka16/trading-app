# Trading System

A multi-module Maven application for asset trading, order placement, and portfolio management. Built with Java 21 and Spring Boot 3.4, following hexagonal architecture (Clean Architecture x Hexagonal hybrid) with compile-time enforcement via ArchUnit. Backed by Amazon DynamoDB for persistence and Redis for distributed caching.

---

## Overview

Trading System exposes a REST API that allows clients to:

- Browse available trading assets with current prices.
- Place orders containing one or more asset items with automatic price snapshots.
- Retrieve aggregated portfolio positions per user (total quantity, weighted average price).

The system is organized into four Maven modules enforcing strict dependency direction from outer layers toward the domain core. All domain and application logic is framework-free. Infrastructure concerns (Spring, AWS SDK, Redis) are confined to the `adapters` and `app` modules.

### Key Design Decisions

- **Single-table DynamoDB design** for orders: composite keys (PK/SK) with a GSI for user-based portfolio queries.
- **Synchronous order processing**: orders transition from ACCEPTED to COMPLETED within a single request.
- **Cache decorator pattern**: `CachedAssetRepository` wraps the DynamoDB repository using Spring Cache with a Redis backend (60-second TTL).
- **Price snapshots**: each order item stores the asset price at order time for accurate portfolio calculations.

---

## Architecture

The project follows the `clean_hex` variant of hexagonal architecture with four modules:

```
trading-system/
  core/         Domain models, value objects, domain services (framework-free)
  usecases/     Application services, inbound/outbound ports (framework-free)
  adapters/     REST controllers, DynamoDB repositories, Redis cache, configuration
  app/          Spring Boot entry point, ArchUnit architecture tests
```

### Dependency Direction

```
app --> adapters --> usecases --> core
```

`core` and `usecases` have zero Spring dependencies. Framework concerns live exclusively in `adapters` and `app`.

## Prerequisites

- Java 21 (JDK)
- Maven 3.9+
- Docker and Docker Compose

---


## Build

### Local Build

```bash
mvn clean package
```

This compiles all four modules, runs unit tests, enforces JaCoCo coverage thresholds (80% minimum), and produces `app/target/app-1.0.0.jar`.

### Skip Tests

```bash
mvn clean package -DskipTests
```

## Run

### Docker Compose (recommended)

```bash
docker-compose up --build
```

This starts three services:

| Service          | Port | Description                              |
|------------------|------|------------------------------------------|
| `trading-app`    | 8080 | Spring Boot application                  |
| `dynamodb-local` | 8000 | Amazon DynamoDB Local (in-memory, shared) |
| `redis`          | 6379 | Redis 7 Alpine                           |

The application waits for DynamoDB and Redis health checks to pass before starting.

### Verify the Application

```bash
curl http://localhost:8080/actuator/health
```

Expected response:

```json
{
  "status": "UP",
  "components": {
    "dynamodb": { "status": "UP" },
    "redis": { "status": "UP" }
  }
}
```

### Stop

```bash
docker-compose down -v
```

## API Documentation

### Swagger UI

With the application running, open:

```
http://localhost:8080/swagger-ui.html
```

Swagger UI provides interactive documentation for all three endpoints with request/response schemas and the ability to execute requests directly.

### OpenAPI Specification

Machine-readable specification:

```
http://localhost:8080/v3/api-docs
```

The OpenAPI configuration (`OpenApiConfig`) defines:

- Title: Trading System API
- Version: 1.0.0
- Server: http://localhost:8080

---

## API Examples

### List Available Assets

```bash
curl -s http://localhost:8080/assets | jq
```

Response (HTTP 200):

```json
[
  {
    "symbol": "AAPL",
    "name": "Apple Inc.",
    "price": 178.50
  },
  {
    "symbol": "MSFT",
    "name": "Microsoft Corporation",
    "price": 378.90
  }
]
```

### Place an Order

```bash
curl -s -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-001",
    "assets": [
      { "symbol": "AAPL", "quantity": 10 },
      { "symbol": "GOOGL", "quantity": 5 }
    ]
  }' | jq
```

Response (HTTP 201):

```json
{
  "orderId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "status": "COMPLETED",
  "itemsReceived": 2
}
```

Order validation rules:

- `userId` must not be blank.
- `assets` list must contain between 1 and 300 items.
- Each item requires a non-blank `symbol` and a `quantity` of at least 1.
- Duplicate symbols within a single order are rejected.

### Get User Portfolio

```bash
curl -s http://localhost:8080/portfolio/user-001 | jq
```

Response (HTTP 200):

```json
[
  {
    "symbol": "AAPL",
    "totalQuantity": 10,
    "averagePrice": 178.50
  },
  {
    "symbol": "GOOGL",
    "totalQuantity": 5,
    "averagePrice": 140.00
  }
]
```

Portfolio entries are computed from all COMPLETED order items for the given user. The `averagePrice` is the weighted average across all orders, rounded to 2 decimal places (HALF_UP).

### Health Check

```bash
curl -s http://localhost:8080/actuator/health | jq
```

### Prometheus Metrics

```bash
curl -s http://localhost:8080/actuator/prometheus
```

### Error Responses

All errors follow a standardized format via `GlobalExceptionHandler`:

```json
{
  "type": "validation-error",
  "title": "Validation Failed",
  "status": 400,
  "detail": "userId: must not be blank",
  "instance": "/orders",
  "timestamp": "2026-04-02T12:00:00Z"
}
```

Error types:

| Type               | HTTP Status | Trigger                                   |
|--------------------|-------------|-------------------------------------------|
| `validation-error` | 400         | Jakarta validation failure                |
| `invalid-order`    | 400         | Business rule violation (`InvalidOrderException`) |
| `duplicate-symbol` | 400         | Duplicate symbol in order                 |
| `asset-not-found`  | 404         | Unknown asset symbol                      |
| `internal-error`   | 500         | Unhandled exception (includes correlation ID) |

---