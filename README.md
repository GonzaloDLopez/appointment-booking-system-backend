# Agendify Backend

Agendify is an academic appointment-management platform for professionals, assistants, and clients. This repository contains its REST API, authorization rules, scheduling engine, notifications, simulated payments, and chatbot integration.

> Academic team project. Payments are simulated and the hosted demo is not presented as a production financial service.

## Tech stack

- Kotlin 1.9.24, Java 21, Spring Boot 3.3.1
- Spring MVC, Validation, Data JPA, Actuator
- PostgreSQL 15 and Flyway migrations
- Gradle 8.8, JUnit 5, MockMvc, Kotest, MockK, H2, and JaCoCo
- Docker and GitHub Actions

## Architecture

Controllers expose HTTP contracts, services implement business rules, repositories isolate persistence, DTOs validate inputs, and `AuthGuard` enforces resource-level authorization. Modules cover authentication, agendas, appointments, assistants, clients, notifications, favorites, reviews, payments, and chatbot.

## Local setup

Requirements: JDK 21 and PostgreSQL 15. Configure the variables documented in `.env.example`; never commit `.env`.

```bash
./gradlew bootRun
```

API: `http://localhost:9000` · Swagger: `http://localhost:9000/swagger-ui/index.html` · Health: `http://localhost:9000/actuator/health`.

From the parent integration directory, start the complete stack with `cd ..\docker` and `docker compose up --build`.

## Verification

```bash
./gradlew clean test jacocoTestReport
docker build -t agendify-backend .
```

## Production configuration

The `prod` profile requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `AGENDIFY_AUTH_SECRET`, and `AGENDIFY_CORS_ALLOWED_ORIGINS`. Bootstrap data is disabled by default. Database changes are versioned under `src/main/resources/db/migration`.

## Related repository

[Frontend](https://github.com/GonzaloDLopez/appointment-booking-system-frontend) · [Wiki](https://github.com/GonzaloDLopez/appointment-booking-system-backend/wiki)

## Known limitations

- Payments and invoices are demonstrative mocks.
- Rate limiting is in-memory and intended for one academic demo instance.
- External notifications use best-effort delivery; production should use a persistent outbox.
- A larger production system should use an established OAuth/OIDC provider and refresh-token rotation.
