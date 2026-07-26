# E-Commerce Microservices Platform

A distributed, event-driven order-processing system built with Spring Boot and Spring Cloud. Independently deployable services communicate through service discovery, a central API gateway, synchronous REST calls, and asynchronous Kafka events.

## Architecture

```
                                   Client
                                     │
                          ┌──────────▼──────────┐
                          │     API Gateway       │  :8085
                          │  routing / auth /      │
                          │  retry / circuit break │
                          └──────────┬──────────┘
                                     │
                         ┌───────────┼───────────┐
             ┌───────────▼──┐ ┌──────▼───────┐ ┌───▼────────────┐
             │ Product Service│ │ Order Service │ │ Payment Service │
             │     :8086       │ │     :8082       │ │     :8083         │
             │ Postgres+Redis  │ │ Postgres        │ │ Postgres          │
             └───────────▲──┘ └──────┬───────┘ └───▲────────────┘
                          │ sync REST │                │
                          │ (product  │  order-events   │
                          │  lookup)  └────(Kafka)──────┘
                          │                             │
                          └───────── payment-events ────┘
                                       (Kafka)

               All services register with Eureka Server (:8761)
```

### Order flow

1. Client calls `POST /orders` through the API gateway.
2. Order Service calls Product Service synchronously (Eureka-resolved, load-balanced `WebClient`, wrapped in a Resilience4j circuit breaker + retry) to validate the product and fetch its price.
3. The order is saved as `CREATED`, and an outbox row is written in the same DB transaction.
4. A scheduled publisher sweeps pending outbox rows and publishes an `OrderCreatedEvent` to the `order-events` Kafka topic.
5. Payment Service consumes `order-events`, processes the payment, saves the result, and publishes a `PaymentProcessedEvent` to `payment-events`.
6. Order Service consumes `payment-events` and updates the order's status to `PAID` or `PAYMENT_FAILED`.
7. Client polls `GET /orders/{id}` to see the status update.

The order→payment handoff is a choreographed saga: each service reacts to events rather than being driven by a central orchestrator.

## Services

| Service | Port | Responsibility | Data store |
|---|---|---|---|
| `api-gateway` | 8085 | Single entry point — routing, auth, retries, circuit breaking | — |
| `eureka-server` | 8761 | Service discovery/registry | — |
| `product-service` | 8086 | Product catalog, pricing | Postgres + Redis |
| `order-service` | 8082 | Order creation, saga coordination, outbox publisher | Postgres |
| `payment-service` | 8083 | Async payment processing | Postgres |

## Tech stack

- Java 17, Spring Boot 4.0, Spring Cloud 2025.1
- Spring Cloud Gateway — routing, retries, circuit breaking at the edge
- Spring Cloud Netflix Eureka — service discovery
- Spring WebFlux `WebClient` — reactive, load-balanced inter-service calls
- Resilience4j — circuit breaker + retry (both at the gateway and inside order-service)
- Apache Kafka — async event bus (`order-events`, `payment-events`), JSON-serialized events
- Spring Data JPA + PostgreSQL — persistence, database-per-service
- Redis — read-through cache for product lookups
- Spring Boot Actuator + Prometheus endpoint — health & metrics
- springdoc-openapi — Swagger UI per service
- JUnit 5 + Mockito — unit tests for core service logic
- Docker / Docker Compose — full local stack

## Running locally

Requires Docker + Docker Compose.

```bash
docker compose up --build
```

This starts Postgres, Redis, Kafka (KRaft mode), Eureka, and all four application services in dependency order with health checks.

| Endpoint | URL |
|---|---|
| Eureka dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8085 |
| Product Service (Swagger) | http://localhost:8086/swagger-ui.html |
| Order Service (Swagger) | http://localhost:8082/swagger-ui.html |
| Payment Service (Swagger) | http://localhost:8083/swagger-ui.html |

### Example flow (through the gateway)

```bash
AUTH="Authorization: Bearer xyz"

# 1. Create a product
curl -X POST http://localhost:8085/product \
  -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"name":"Wireless Mouse","price":25.99}'

# 2. Place an order
curl -X POST http://localhost:8085/orders \
  -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"productId": 1, "quantity": 2}'

# 3. Poll order status
curl http://localhost:8085/orders/1 -H "$AUTH"

# 4. Check the payment record
curl http://localhost:8085/payments/order/1 -H "$AUTH"
```

The gateway's `AuthFilter` requires an `Authorization: Bearer xyz` header on every routed request (health, docs, and fallback endpoints are excluded). It's a placeholder — the natural next step is real JWT validation at the same layer.

### Running without Docker

Each service can run individually (`mvn spring-boot:run`) as long as Postgres, Redis, and Kafka are reachable — every connection value is overridable via environment variable (`DB_HOST`, `KAFKA_BOOTSTRAP_SERVERS`, `EUREKA_URI`, etc). Start `eureka-server` first, then the rest in any order.

## Running tests

```bash
cd product-service && mvn test
cd order-service && mvn test
cd payment-service && mvn test
```

## Project layout

```
api-gateway/       routing, auth, resilience at the edge
eureka-server/      service registry
product-service/    catalog, Redis cache, Kafka producer
order-service/      order orchestration, outbox pattern, saga
payment-service/    async payment processing, Kafka consumer/producer
infra/               Postgres init scripts
docker-compose.yml
```
