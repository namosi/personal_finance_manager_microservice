# Cloud-Native Microservices

This repo contains my Spring Boot microservices system built for the cloud-native microservices assignment.

The system includes:
- `transaction-service`
- `user-service`
- `api-gateway`
- `eureka-server`
- `config-server`
- `config-repo`

## Overview

The project models a simple finance use case:
- `user-service` owns user data
- `transaction-service` owns transaction data
- `transaction-service` calls `user-service` at runtime as part of its business logic
- external clients access the system through the API Gateway

The project also includes:
- service discovery with Eureka
- centralised configuration with Spring Cloud Config
- JWT authentication at the gateway
- resilience with Retry, Circuit Breaker, and fallback logic
- observability with Actuator, tracing, and correlation IDs

## Architecture

Main request flow:
`Client (E.g. Postman) -> API Gateway -> transaction-service -> user-service`

Supporting infrastructure:
- `api-gateway` is the single public entry point
- `eureka-server` allows services to register and discover each other by service name
- `config-server` loads configuration from the external `config-repo`
- each business service owns its own database

## Project Structure

```text
.
├── api-gateway
├── config-repo
├── config-server
├── eureka-server
├── transaction-service
└── user-service
```

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Cloud
- Spring Cloud Gateway
- Eureka
- Spring Cloud Config
- OpenFeign
- Resilience4j
- Spring Security + JWT
- H2 Database
- Micrometer Tracing + Zipkin
- Maven

## Configuration

The services load their configuration from the Config Server.

Important config files are stored in:
- [config-repo/application.yml](./config-repo/application.yml)
- [config-repo/api-gateway.yml](./config-repo/api-gateway.yml)
- [config-repo/transaction-service.yml](./config-repo/transaction-service.yml)
- [config-repo/user-service.yml](./config-repo/user-service.yml)
- [config-repo/eureka-server.yml](./config-repo/eureka-server.yml)

## Default Ports

- `config-server`: `8888`
- `eureka-server`: `8761`
- `api-gateway`: `8080`
- `user-service`: `8082`
- `transaction-service`: dynamic by default, or can be set with `PORT`

## How to Run

Start the services in this order, this is important!

### 1. Config Server

```bash
cd config-server
mvn spring-boot:run
```

Health check:

```bash
curl http://localhost:8888/actuator/health
```

### 2. Eureka Server

```bash
cd ../eureka-server
mvn spring-boot:run
```

Dashboard:

- [http://localhost:8761](http://localhost:8761)

### 3. User Service

```bash
cd ../user-service
mvn spring-boot:run
```

### 4. Transaction Service

Single instance:

```bash
cd ../transaction-service
PORT=8081 TRANSACTION_DB_PATH=./data/transactiondb mvn spring-boot:run
```

### 5. API Gateway

```bash
cd ../api-gateway
mvn spring-boot:run
```

## Running Multiple Transaction-Service Instances

`transaction-service` is configured to support multiple instances and a shared file-based H2 database for demo purposes.

Run two instances like this:

Terminal 1:

```bash
cd transaction-service
PORT=8081 TRANSACTION_DB_PATH=./data/transactiondb mvn spring-boot:run
```

Terminal 2:

```bash
cd transaction-service
PORT=8083 TRANSACTION_DB_PATH=./data/transactiondb mvn spring-boot:run
```

Then check Eureka and confirm that two `TRANSACTION-SERVICE` instances are registered.

## Authentication

JWT authentication is enforced at the API Gateway.

Generate a token:

```bash
curl -X POST "http://localhost:8080/api/auth/token?subject=alice&roles=ROLE_USER"
```

Use the returned token as:

```text
Authorization: Bearer <token>
```

## Example Requests

### Create User

```bash
curl -X POST "http://localhost:8080/api/users" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Alice",
    "monthlyBudgetLimit":500
  }'
```

### Create Transaction

```bash
curl -X POST "http://localhost:8080/api/transactions/users/1" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "amount":120,
    "category":"FOOD",
    "date":"2026-04-11",
    "description":"Groceries"
  }'
```

### Get Transactions

```bash
curl "http://localhost:8080/api/transactions/users/1" \
  -H "Authorization: Bearer <token>"
```

### Unauthenticated Request

```bash
curl -i "http://localhost:8080/api/transactions/users/1"
```

Expected result: `401 Unauthorized`

## Service-to-Service Communication

`transaction-service` calls `user-service` through OpenFeign and Eureka service discovery.

This means:

- no hardcoded `localhost` URL is used for internal service calls
- the gateway is not used for internal service-to-service traffic
- `user-service` is resolved by service name

## Resilience

The project includes:
- Retry
- Circuit Breaker
- Fallback logic

These are configured for the `transaction-service` call to `user-service`.

## Observability

The project includes:

- Actuator health endpoints
- tracing support with Micrometer + Zipkin
- correlation IDs in logs

To run Zipkin via Docker:

```bash
docker run -d -p 9411:9411 openzipkin/zipkin
```

Then open:

- [http://localhost:9411](http://localhost:9411)

This allows a single request to be traced across:

- `api-gateway`
- `transaction-service`
- `user-service`
