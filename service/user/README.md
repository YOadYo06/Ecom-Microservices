# User Service — JWT Authentication API

Authentication and profile microservice of the YoaDyo Shop platform. Built with Java 21, Spring Boot 3.5, Spring Security 6, PostgreSQL and Kafka.

## Features

- Register / login / logout
- JWT access + refresh tokens with **rotation** (a used refresh token is invalidated and replaced)
- BCrypt password encoding (strength 12)
- Spring Security stateless config + method-level security (`@PreAuthorize`)
- Bean validation, standardized `ApiResponse` envelope and a global exception handler
- CORS configuration, MapStruct DTO mapping, OpenAPI/Swagger docs
- Scheduled cleanup of expired refresh tokens
- `@Auditable` AOP: publishes audit events to Kafka on auth actions

## Tech Stack

Java 21 · Spring Boot 3.5.3 · Spring Security 6 · Spring Data JPA · PostgreSQL · jjwt 0.12.6 · MapStruct · Lombok · Maven

## Endpoints

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | No |
| POST | `/api/auth/login` | Login, returns access + refresh tokens | No |
| POST | `/api/auth/refresh` | Rotate tokens (Bearer refresh token in header) | No |
| POST | `/api/auth/logout` | Logout | Yes |
| GET | `/api/users/me` | Current user profile | Yes |
| GET | `/api/users/public/{userId}` | Public profile (inter-service) | Yes |

## Run

This service pulls configuration from the Config Server (port 8888). Start it as part of the full stack — see the [root README](../README.md).

```bash
mvn spring-boot:run
```

- Swagger: `http://localhost:8090/swagger-ui/index.html`

## Notes

- JWT secret and expiration are centralized in the Config Server; the gateway must use the **same** secret to validate tokens at the edge.
- A PBKDF2-based `AdvancedPasswordHasher`/`CustomPasswordEncoder` exists in the codebase but is **not wired** — BCrypt is the active encoder.