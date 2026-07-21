# Expense Tracker API

A RESTful API for tracking personal expenses, built with **Java** and **Spring Boot**. This project is my solution to the [Expense Tracker API](https://roadmap.sh/projects/expense-tracker-api) challenge from [roadmap.sh](https://roadmap.sh/backend/projects) — the final "beginner" project in the Backend roadmap.

> 🚧 **Status: In Progress** — Core CRUD, filtering, and summary endpoints are complete. Authentication (Sign up / JWT) is currently being implemented. See [Roadmap](#roadmap) below.

## Tech Stack

- **Java 21**
- **Spring Boot 3** (Spring Web, Spring Data JPA, Spring Security)
- **PostgreSQL** (running via Docker)
- **Maven**
- **Bean Validation** (Jakarta Validation)

## Features

### ✅ Implemented

- Create, read, update, and delete expenses
- Filter expenses by category (fixed category list: `GROCERIES`, `LEISURE`, `ELECTRONICS`, `UTILITIES`, `CLOTHING`, `HEALTH`, `OTHERS`)
- Filter expenses by custom date range
- Expense summary endpoint with period-based filters:
    - Past week
    - Past month
    - Last 3 months
    - Custom date range
- Centralized error handling (`404` for not found, `400` for validation/invalid params, `409` for conflicts)
- Input validation on all write endpoints

### 🚧 In Progress

- User sign up (with hashed passwords via BCrypt)
- JWT-based authentication and session handling
- Scoping expenses to the authenticated user (each user manages their own expenses only)
- Protecting all `/api/expenses/**` endpoints behind JWT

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

### Run the application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

## API Endpoints

### Expenses

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/expenses` | Create a new expense |
| `GET` | `/api/expenses` | List expenses (optional filters: `category`, `startDate`, `endDate`) |
| `GET` | `/api/expenses/{id}` | Get a single expense by ID |
| `PUT` | `/api/expenses/{id}` | Update an existing expense |
| `DELETE` | `/api/expenses/{id}` | Delete an expense |
| `GET` | `/api/expenses/summary` | Get spending summary (`period=week\|month\|3months` or custom `startDate`/`endDate`) |

### Auth *(in progress)*

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/signup` | Register a new user |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT *(coming soon)* |

## Example Requests

**Create an expense**

```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -d '{"title":"Groceries run","amount":50000,"date":"2026-07-20","category":"GROCERIES"}'
```

**Filter by category and date range**

```bash
curl "http://localhost:8080/api/expenses?category=GROCERIES&startDate=2026-07-01&endDate=2026-07-31"
```

**Get monthly summary**

```bash
curl "http://localhost:8080/api/expenses/summary?period=month"
```

## Roadmap

- [ ] Implement `User` entity and sign-up flow with BCrypt password hashing
- [ ] Implement login endpoint issuing JWTs
- [ ] Add JWT validation filter to secure `/api/expenses/**`
- [ ] Scope all expense queries to the authenticated user
- [ ] Add automated tests (unit + integration)

## About

This project is part of a personal learning path through the [roadmap.sh Backend Projects](https://roadmap.sh/backend/projects), focused on building solid Java/Spring Boot fundamentals (JPA, validation, exception handling, query derivation, and Spring Security) before layering on more advanced architectural patterns.