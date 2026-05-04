# E-Commerce REST API

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&style=flat) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-brightgreen?logo=spring&style=flat) ![Spring Security](https://img.shields.io/badge/Spring_Security-6.2.4-brightgreen?logo=spring&style=flat) ![Hibernate](https://img.shields.io/badge/Hibernate_JPA-6.4.4-59666C?logo=hibernate&style=flat) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&style=flat) ![Springdoc](https://img.shields.io/badge/Springdoc_OpenAPI-2.5.0-85EA2D?logo=openapi-initiative&style=flat) ![Docker](https://img.shields.io/badge/Docker--2496ED?logo=docker&style=flat) ![JUnit](https://img.shields.io/badge/JUnit_5%2FMockito--25A162?logo=junit5&style=flat)

RESTful API for e-commerce management with JWT authentication, role-based access control (ADMIN / USER), interactive OpenAPI documentation, and production deployment via Docker Compose.

**Live instance:** [`https://portfolio-ecommerce.me`](https://portfolio-ecommerce.me)
**Swagger UI:** [`https://portfolio-ecommerce.me/swagger-ui/index.html`](https://portfolio-ecommerce.me/swagger-ui/index.html)

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Default Credentials](#default-credentials)
- [Environment Variables](#environment-variables)
- [API Reference](#api-reference)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Project Structure](#project-structure)

## Features

- **Stateless JWT authentication** with secure token generation and validation
- **Role-based access control** — granular permissions for ADMIN and USER roles
- **Full CRUD** for products, users, roles, and orders
- **Pessimistic locking** (`PESSIMISTIC_WRITE`) to prevent stock overselling during concurrent requests
- **Global exception handler** with standardized RFC 7807 error responses
- **Interactive API documentation** via Swagger UI with built-in JWT support
- **Request tracing** — correlation IDs for end-to-end log traceability
- **Pagination and sorting** on all collection endpoints
- **Input validation** with descriptive error messages
- **Data seeding** — default admin and user accounts on startup
- **Comprehensive test suite** — 55 tests covering controllers and services

---

## Architecture

The application follows a **layered architecture**:

```
Controller → Service → Repository → Database
     ↓
   DTOs (immutable records)
```

- **Controllers** handle HTTP requests, validate input, and delegate to services.
- **Services** contain business logic and manage transactional boundaries.
- **Repositories** handle data access via Spring Data JPA.
- **DTOs** are implemented as immutable Java records for request/response serialization.
- **Security** is enforced at the controller level against the authenticated principal.

---

## Default Credentials

| Username | Password | Roles |
|---|---|---|
| `admin` | `admin123` | ADMIN, USER |
| `user` | `user123` | USER |

---

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `JWT_SECRET` | HMAC-SHA key for JWT signing (min 32 characters) | `AbC123dEf456gHi789jKl012mNo345pQ` |
| `DB_PASSWORD` | PostgreSQL password | `1234` |

Create a `.env` file in the project root (already in `.gitignore`):

```env
JWT_SECRET=your-secure-secret-key-at-least-32-characters-long
DB_PASSWORD=your-secure-database-password
```

---

## API Reference

The full interactive API documentation is available at **[Swagger UI](https://portfolio-ecommerce.me/swagger-ui/index.html)**.

All authenticated endpoints require a `Bearer` token in the `Authorization` header:

```
Authorization: Bearer <your-jwt-token>
```

| Module | Endpoints | Access |
|---|---|---|
| **Authentication** | `POST /api/auth/login`, `POST /api/auth/register` | Public |
| **Products** | `GET /api/products`, `GET /api/products/{id}`, `POST`, `PUT`, `DELETE` | Authenticated / ADMIN |
| **Users** | `GET /api/users`, `GET /api/users/{id}`, `POST`, `PUT`, `DELETE` | ADMIN |
| **Orders** | `GET /api/orders`, `GET /api/orders/{id}`, `GET /api/orders/user/{userId}`, `POST`, `DELETE` | Authenticated (owner or ADMIN) |
| **Roles** | `GET /api/roles`, `GET /api/roles/{id}`, `POST`, `PUT`, `DELETE` | ADMIN |
| **Monitoring** | `GET /actuator/health`, `GET /actuator/info` | Public |

> Stock is automatically deducted when an order is placed using pessimistic locking (`PESSIMISTIC_WRITE`) to prevent race conditions.
> Users can only access their own orders; ADMIN has full visibility.

---

## Getting Started

### Prerequisites

- JDK 17 or later
- Docker (optional, for containerized PostgreSQL)
- Maven (wrapped via `mvnw`)

### Local Development

**1. Start PostgreSQL:**

```bash
docker run --name postgres_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=1234 \
  -e POSTGRES_DB=app_db \
  -p 5432:5432 \
  -d postgres:16
```

**2. Run the application:**

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

**3. Build and run as a JAR:**

```bash
./mvnw clean package -DskipTests
java -jar target/app-0.0.1-SNAPSHOT.jar
```

### Docker Deployment

```bash
docker compose up -d --build
```

This builds the application image and starts both PostgreSQL and the API in isolated containers.

## Deployment

The API is deployed on a self-hosted **Ubuntu** server using **Docker** and **Nginx**:

| Component | Detail |
|---|---|
| **Server** | Ubuntu 22.04 LTS (self-hosted home server) |
| **Containerization** | Docker + Docker Compose |
| **Reverse Proxy** | Nginx (routes traffic from port 80/443 to the application container) |
| **SSL** | Let's Encrypt via Certbot |
| **Domain** | [`portfolio-ecommerce.me`](https://portfolio-ecommerce.me) |

---

## Testing

The test suite comprises **55 tests** covering controllers and services, using MockMvc standalone setup with mocked dependencies. No database or full Spring context required.

| Test Class | Tests | Coverage |
|---|---|---|
| `AuthControllerTest` | 5 | Login, register, validation errors |
| `ProductControllerTest` | 9 | CRUD, pagination, validation |
| `UserControllerTest` | 9 | CRUD, uniqueness, validation |
| `RoleControllerTest` | 8 | CRUD, name uniqueness |
| `OrderControllerTest` | 13 | CRUD, authorization, access denial |
| `ProductServiceTest` | 6 | Service-level business logic |
| `UserServiceTest` | 3 | Service-level business logic |
| `OrderServiceTest` | 2 | Service-level edge cases |

```bash
./mvnw test
```

---

## Project Structure

```
src/main/java/com/example/app/
├── config/              DataInitializer, OpenApiConfig
├── controller/          REST controllers
├── dto/
│   ├── request/         Request records
│   └── response/        Response records
├── entity/              JPA entities
├── exception/           Global exception handler
├── interceptor/         Correlation ID interceptor
├── repository/          Spring Data JPA repositories
├── security/            Security config, JWT filter, token provider
├── service/             Business logic
└── util/                CorrelationIdUtil

---

## License

[![MIT License](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)

Distributed under the MIT License. See `LICENSE` for more information.
```
