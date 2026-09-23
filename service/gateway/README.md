# API Gateway Service

Central entry point for the YoaDyo Shop e-commerce microservices.

## Responsibilities

- **JWT validation at the edge** — a `GlobalFilter` (`JwtAuthenticationFilter`) validates Bearer tokens before routing
- **Service discovery** — routes via Eureka using `lb://` URIs
- **Request routing** — path-based routes to user, product, order, payment services
- **Identity propagation** — forwards the authenticated user as a Base64 `X-Auth-Context` header to downstream services
- **CORS** — reactive `CorsWebFilter` for the Angular frontend origins

## Routes (port 8222)

| Path | Target |
|---|---|
| `/api/auth/**` | `lb://user-service` |
| `/api/v1/products/**` | `lb://product-service` |
| `/api/v1/categories/**` | `lb://product-service` |
| `/api/v1/orders/**` | `lb://order-service` |
| `/api/v1/payments/**` | `lb://payment-service` |
| `/api/users/**` | `lb://user-service` |

## Authentication Flow

```
1. Client sends request with "Authorization: Bearer <jwt>"
2. JwtAuthenticationFilter (order -1) runs before routing:
   - skips configured public endpoints (/api/auth/**, /actuator/**)
   - validates signature + expiration with the shared JWT secret
3. If valid → builds user context {userName, roles}, Base64-encodes it,
   injects X-Auth-Context header, forwards to the routed service
4. If invalid → 401 JSON error, no forwarding
```

## Run

```bash
mvn spring-boot:run
```

Follow the [root README](../README.md) startup order: Config Server → Discovery → Gateway → business services.

- Routes: `http://localhost:8222/actuator/gateway/routes`
- Health: `http://localhost:8222/actuator/health`

## Notes

- The gateway reads its config (routes, JWT secret, CORS) from the Config Server (`gateway-service.properties`).
- The JWT secret must match the one used by user-service.