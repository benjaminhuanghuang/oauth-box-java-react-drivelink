# drivelink-server

Spring Boot backend for DriveLink: Box OAuth 2.0 flow, encrypted token storage, and a REST API
for browsing, uploading, and downloading files via the Box API.

## Stack

- Java 21, Spring Boot, Maven
- Spring RestClient for direct Box API calls (no Box SDK)
- Spring Security for DriveLink login (session cookies)
- PostgreSQL, Spring Data JPA, Flyway
- AES-GCM token encryption
- JUnit, Testcontainers, WireMock

## Configuration

Copy `.env.example` (at the repo root) and fill in:

- `BOX_CLIENT_ID`, `BOX_CLIENT_SECRET` — from your Box app (OAuth 2.0 with Redirect URI
  `http://localhost:8080/api/connections/callback`)
- `TOKEN_ENCRYPTION_KEY` — 32 random bytes, base64-encoded: `openssl rand -base64 32`

See `src/main/resources/application.yml` for all settings.

## Run

```bash
docker compose up postgres -d   # from the repo root
./mvnw spring-boot:run
```

## Test

```bash
./mvnw test
```

Requires Docker (Testcontainers starts a real PostgreSQL for the row-lock concurrency test).
