# YoaDyo Shop — E-Commerce Microservices Platform

An end-to-end e-commerce system built as **9 Spring Cloud microservice modules** with an Angular storefront. It demonstrates service decomposition, discovery and centralized configuration, resilient inter-service communication, event-driven messaging, and an order saga with distributed reservation handling.

## Feature Highlights

- Independent Spring Boot services with dedicated data models and DTOs, all wrapped in a common `ApiResponse` envelope
- Spring Cloud Config Server for centralized per-service configuration
- Eureka service discovery + Spring Cloud Gateway (JWT-filtered, CORS) as the single entry point
- PostgreSQL persistence per service (Hibernate-managed schema)
- Kafka event-driven messaging with idempotent producers and secure type mappings
- **Order saga** with Try–Confirm/Cancel (TCC) inventory reservation, compensation and retries
- Redis-cached product catalog
- Audit pipeline: every important action published to Kafka and stored as an audit log
- Angular 21 storefront (SSR, signals, Tailwind) with JWT + refresh-token auth

## Repository Layout

| Path | Description |
| --- | --- |
| `service/config-server` | Spring Cloud Config Server sourcing shared configuration (port 8888) |
| `service/discovery` | Eureka discovery server so services can locate each other (8761) |
| `service/gateway` | API Gateway routing external requests to downstream services (8222) |
| `service/user` | Identity, authentication (JWT + refresh tokens), and profile service (8090) |
| `service/product` | Catalog, Redis cache, and TCC inventory reservation service (8050) |
| `service/order` | Order lifecycle orchestration and saga management service (8070) |
| `service/payment` | Payment processing, refunds, and reconciliation service (8083) |
| `service/notification` | Notification dispatch, retries, and history service (8084) |
| `service/audit` | Kafka consumer persisting the audit log (8085) |
| `front` | Angular storefront UI |
| `database` | Schema scripts and seed data (PostgreSQL focus) |
| `docs/` | Supplemental architecture notes and sequence diagrams |

## Getting Started

### Prerequisites

- Java 21, Node 20+, Docker + Docker Compose

### 1. Start infrastructure

```bash
docker compose up -d
```

Starts PostgreSQL, pgAdmin, Kafka + Zookeeper, Zipkin, MailDev and Redis.

### 2. Run the services

Start them through your IDE, or:

```bash
cd service/config-server && mvn spring-boot:run
cd service/discovery   && mvn spring-boot:run
cd service/gateway     && mvn spring-boot:run
# then user, product, order, payment, notification, audit (any order)
```

### 3. Run the frontend

```bash
cd front
npm install
npm run start
```

The Angular app proxies API calls to the gateway at `http://localhost:8222`.

### 4. Access

- Frontend: `http://localhost:4200`
- Gateway: `http://localhost:8222`
- Eureka: `http://localhost:8761`
- Swagger per service (e.g. product): `http://localhost:8050/swagger-ui/index.html`

## How the Order Saga works

Order creation is orchestrated by a `SagaManager` (order-service):

```
1. ReserveProductsCommand    (Try)   → product-service reserves inventory (pessimistic lock, 15-min expiry)
2. PersistOrderCommand       (Book)  → order saved in PENDING state
3. ConfirmReservationCommand (Commit)→ product-service confirms reservation
on any failure → rollbackAll(): run compensations LIFO, retry up to 3 times (1s/2s backoff),
                 then flag manual intervention
```

Prices are taken from the reservation response (server-authoritative, never from the client). Compensations (release reservation / delete PENDING order) are idempotent.

## Testing

Run `mvn test` per module. Note: coverage is currently limited to smoke/context-load tests — extending this (Saga unit tests + Kafka integration tests) is the top improvement on the roadmap.

## Roadmap / Known Limits

- Payment gateway and SMS/email delivery are **simulated** (deterministic success rates) and would be replaced by real providers (Razorpay et al.) with webhook verification
- The order→notification Kafka topic wiring needs a contract test (producer and consumer topic names must be kept in sync)
- Committed dev secrets (JWT secret, DB password) must move to a vault / env vars before any shared deployment
- No gateway route is configured for the notification service

## Author

- Youness ADIL