# DriveLink

DriveLink is a web app that connects to a user's Box account through OAuth 2.0, so they can browse, upload, and download files without sharing their Box password.

The project focuses on building a secure, reliable third-party integration.

There are two layers of authentication throughout the project:

- Browser to backend: session cookie
- DriveLink backend to Box API: Authorization: Bearer box-access-token

## Features

- Connect and disconnect a Box account
- Browse, upload, and download files
- Encrypted token storage on the server
- Automatic token refresh, safe under concurrent requests
- Reconnect prompt when access is revoked

## Backend

- Java 21, Spring Boot: REST API and OAuth flow
- Maven: build and dependency management
- Spring RestClient: direct calls to the Box API, without the Box SDK
- Spring Security: DriveLink user login and HttpOnly session cookies
- JUnit, Testcontainers: tests row locks on a real PostgreSQL
- WireMock: simulates expired tokens and `invalid_grant` from Box

## Database

- PostgreSQL, Spring Data JPA: users, connections, and encrypted
  tokens, with row locks for safe concurrent refresh
- Flyway: versioned schema changes
- AES-GCM (built into Java): encrypts tokens before storage

## Frontend

- React, TypeScript, Vite: login, connections, and files pages
- Tailwind CSS, shadcn/ui: styling and ready-made components
- React Query: loading, caching, and error states
- Vitest, React Testing Library: component and UI state tests
- MSW (Mock Service Worker): mocks backend API responses
- Playwright: end-to-end tests for the main user flows

## Deployment

- Docker
- GitHub Actions
- Azure: containers

## Project layout

- [drivelink-server/](drivelink-server/) — Spring Boot backend
- [drivelink-frontend/](drivelink-frontend/) — React frontend

## Getting started

```bash
cp .env.example .env   # fill in BOX_CLIENT_ID, BOX_CLIENT_SECRET, TOKEN_ENCRYPTION_KEY
docker compose up
```

Or run each service locally — see each subproject's README.
