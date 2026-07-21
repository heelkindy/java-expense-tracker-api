# Expense Tracker API

A RESTful API for tracking personal expenses, built with **Java** and **Spring Boot**. This project is my solution to the [Expense Tracker API](https://roadmap.sh/projects/expense-tracker-api) challenge from [roadmap.sh](https://roadmap.sh/backend/projects) — the final "beginner" project in the Backend roadmap.

> ✅ **Status: Complete** — All core features from the roadmap.sh spec are implemented, including JWT authentication and per-user data isolation.

## Tech Stack

- **Java 21**
- **Spring Boot 3** (Spring Web, Spring Data JPA, Spring Security)
- **PostgreSQL** (running via Docker)
- **JWT** (`jjwt`) for stateless authentication
- **BCrypt** for password hashing
- **Maven**
- **Bean Validation** (Jakarta Validation)

## Features

- User sign up with hashed passwords (BCrypt)
- Login endpoint issuing JWTs
- Stateless authentication — every `/api/expenses/**` endpoint is protected and requires a valid `Bearer` token
- Each user only sees and manages their own expenses (data is scoped per authenticated user)
- Create, read, update, and delete expenses
- Filter expenses by category (fixed category list: `GROCERIES`, `LEISURE`, `ELECTRONICS`, `UTILITIES`, `CLOTHING`, `HEALTH`, `OTHERS`)
- Filter expenses by custom date range
- Expense summary endpoint with period-based filters:
    - Past week
    - Past month
    - Last 3 months
    - Custom date range
- Centralized error handling (`400` validation/invalid params, `401` unauthorized, `404` not found, `409` conflict)
- Ownership checks on every expense operation, returning `404` (not `403`) when a resource doesn't belong to the requester, to avoid leaking its existence

## Getting Started

### Prerequisites

- JDK 21+
- Maven
- Docker (for running PostgreSQL locally)

### Run the database

```bash
docker compose up -d
```

This starts a PostgreSQL container as defined in `docker-compose.yml`.

### Configure environment

Set the following properties in `application.properties` (or override via environment variables):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expense_tracker
spring.datasource.username=postgres
spring.datasource.password=postgres

jwt.secret=your-secret-key-here
jwt.expiration=86400000
```

> ⚠️ In a real deployment, `jwt.secret` should come from an environment variable, never be committed to version control.

### Run the application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

## API Endpoints

### Auth

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/signup` | Register a new user |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT |

### Expenses

All endpoints below require an `Authorization: Bearer <token>` header.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/expenses` | Create a new expense |
| `GET` | `/api/expenses` | List the authenticated user's expenses (optional filters: `category`, `startDate`, `endDate`) |
| `GET` | `/api/expenses/{id}` | Get a single expense by ID (only if owned by the requester) |
| `PUT` | `/api/expenses/{id}` | Update an existing expense |
| `DELETE` | `/api/expenses/{id}` | Delete an expense |
| `GET` | `/api/expenses/summary` | Get spending summary (`period=week\|month\|3months` or custom `startDate`/`endDate`) |

## Example Requests

**Sign up**

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"tenban","password":"123456"}'
```

**Login**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tenban","password":"123456"}'
```

Response:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

**Create an expense**

```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Groceries run","amount":50000,"date":"2026-07-20","category":"GROCERIES"}'
```

**Filter by category and date range**

```bash
curl "http://localhost:8080/api/expenses?category=GROCERIES&startDate=2026-07-01&endDate=2026-07-31" \
  -H "Authorization: Bearer <token>"
```

**Get monthly summary**

```bash
curl "http://localhost:8080/api/expenses/summary?period=month" \
  -H "Authorization: Bearer <token>"
```

## Architecture Notes

- **Stateless auth**: sessions are disabled (`SessionCreationPolicy.STATELESS`); every request must carry a valid JWT.
- **Password security**: passwords are hashed with BCrypt before being persisted; plaintext is never stored.
- **Authorization boundary**: expense ownership is enforced in the service layer on every read/write operation, preventing one user from accessing another user's data via guessed IDs (IDOR).
- **Enum-backed categories**: stored with `@Enumerated(EnumType.STRING)` rather than ordinal, so the fixed category list stays safe to reorder or extend without corrupting existing data.

## Possible Next Steps

- [ ] Automated tests (unit + integration)
- [ ] Pagination on the expense list endpoint
- [ ] Refresh tokens
- [ ] Database migrations with Flyway instead of `ddl-auto=update`

## About

This project is part of a personal learning path through the [roadmap.sh Backend Projects](https://roadmap.sh/backend/projects), focused on building solid Java/Spring Boot fundamentals (JPA, validation, exception handling, query derivation, and Spring Security) before layering on more advanced architectural patterns.