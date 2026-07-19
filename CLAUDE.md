# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository layout

This is a multi-module microservices system (no root pom/aggregator — each module is built independently):

- **`eureka/`** — Spring Cloud Netflix Eureka service registry (port 8761). Both services register with it.
- **`jwt-common/`** — Shared library (`farid.aghazada:jwt-common`) providing `JwtService` (token generation/validation via JJWT) and a `JwtAutoConfiguration` that both Service-1 and Service-2 pull in via `@ConditionalOnMissingBean`. Must be `mvn install`ed locally before Service-1/Service-2 can resolve it (it's not a runnable jar; repackage is skipped).
- **`Service-1/`** (artifact `core`, package `farid.aghazada.core`, port 8081) — the main "gym" domain service: Trainee/Trainer/Training/User entities, auth, and business logic. Backed by PostgreSQL.
- **`Service-2/`** (artifact `service2`, package `farid.aghazada.service2`, port 8082) — Workload tracking service. Backed by H2 (in-memory).

## Build & test commands

Each module is built independently with its own Maven wrapper. `jwt-common` must be installed to the local repo first since Service-1 and Service-2 depend on it as a regular Maven dependency.

```bash
# 1. Build/install the shared JWT library first
cd jwt-common && ./mvnw install -DskipTests   # (no wrapper here — use system mvn, or run via Service-1/2's wrapper on this dir if added)

# Run a service
cd eureka && ./mvnw spring-boot:run
cd Service-1 && ./mvnw spring-boot:run   # profile defaults to "local" (see application.properties)
cd Service-2 && ./mvnw spring-boot:run

# Run all tests in a module
cd Service-1 && ./mvnw test
cd Service-2 && ./mvnw test
cd jwt-common && ./mvnw test

# Run a single test class
./mvnw test -Dtest=TrainingServiceTest

# Run a single test method
./mvnw test -Dtest=TrainingServiceTest#shouldCreateTraining
```

Startup order for local end-to-end testing: `eureka` → `jwt-common` (install only) → `Service-2` → `Service-1`. `Service-1/test.sh` is a manual curl-based smoke script exercising the Trainee REST flow (register → authenticate → get/update profile → change password → activate → delete) against `http://localhost:8080/api` — note it assumes a gateway/port 8080, not Service-1's own 8081, so update the port if running it directly against Service-1.

## Architecture

**Service-to-service auth**: Both services share the JWT secret (`jwt.secret` in `application*.properties`) via `jwt-common`'s `JwtService`. Tokens carry `subject` (username) and a `tokenVersion` claim, expire after 30 minutes. Each service has its own `JwtAuthFilter` + `SecurityConfig` in its `Security`/`Congif`/`Config` package that validates incoming tokens the same way, but there is no shared filter — the wiring is duplicated per service.

**Service-1 → Service-2 communication**: Service-1 calls Service-2 over Feign (`Feign/Service2Client`, `@FeignClient(name = "SERVICE2")`), resolved via Eureka discovery. Calls are wrapped with Resilience4j circuit breaking (config in `Service-1/application.properties` under `resilience4j.circuitbreaker.instances.SERVICE2.*`); `WorkloadClientFallback` implements the same Feign interface and returns 503s when Service-2 is unavailable, so failure handling there needs to stay in sync with the Feign interface's method signatures. `FeignRequestInterceptor` forwards the caller's auth token onward to Service-2.

**Domain model (Service-1)**: `User` is the base entity for auth; `Trainee` and `Trainer` extend the user concept and are linked to each other (trainer assignment) and to `Training` sessions. `TrainingType` is a lookup entity. `TrainingRepositoryCustom`/`Impl` implements dynamic/criteria-based queries (see the `Training/*CriteriaDto` classes) beyond what Spring Data derives automatically.

**Workload flow**: When Service-1 creates/updates a `Training`, it pushes a `WorkloadCreationDto` to Service-2 via the Feign client, which persists it as `WorkloadEntity` (with `WorkloadMapConverter` for JSON/map column conversion) and aggregates it into monthly/yearly trainer summaries (`MonthSummaryDto`, `YearSummaryDto`, `TrainerSummaryResponseDto`) exposed for Service-1 to query back.

**Cross-cutting concerns**: Both services use AOP (`Aspect/LoggingAspect`) for request/method logging, plus a `TransactionLoggerFilter` servlet filter. Service-1 additionally has `AuthenticationAspect` (likely enforcing auth/authorization via AOP rather than only filters — check before assuming filter-only security) and Caffeine-backed caching (`CacheConfig`, `TokenCacheService`) for JWT/token-version lookups. Service-1 exposes Actuator + Prometheus metrics (`GymMetricsService`, custom `HealthIndicator`s for DB, ping, trainer availability, user store) with per-profile exposure levels (`local`/`dev` expose everything, `stg`/`prod` restrict to health/prometheus/info).

**Profiles (Service-1)**: `local` (default, Postgres on localhost, full actuator exposure), `dev`, `stg`, `prod` (env-var-driven datasource, tightening ddl-auto from `update` → `validate` and reducing actuator exposure as environments get more production-like).
