# Spring Auth Service

A Spring Boot 4 authentication service with JWT-based auth, email verification, password reset, Redis-backed token storage, RabbitMQ event publishing, rate limiting, and PostgreSQL persistence.

## Features

- User registration with email verification
- Login with access and refresh tokens
- Refresh token flow
- Logout with Redis token invalidation and blacklisting
- Forgot-password and reset-password flow
- Role-based authorization with `ADMIN`, `USER`, and `MANAGER`
- Request rate limiting for `/api/**`
- Flyway database migrations
- OpenAPI / Swagger UI documentation

## Tech Stack

- Java 21
- Spring Boot 4.0.2
- Spring Security
- Spring Data JPA
- PostgreSQL
- Redis
- RabbitMQ
- Flyway
- Spring Mail
- Maven Wrapper

## Prerequisites

- Java 21
- A running PostgreSQL instance
- Redis
- RabbitMQ
- An SMTP account for email delivery

## Configuration

The application loads environment variables from a local `.env.properties` file:

```properties
spring.config.import=optional:file:.env.properties
```

Start by copying the example file:

```bash
cp .env.properties.example .env.properties
```

Minimum variables to set:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/spring_auth
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SPRING_JPA_HIBERNATE_DDL_AUTO=validate

SERVER_PORT=8040

SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=

JWT_EXPIRATION_MS=900000
JWT_REFRESH_EXPIRATION_MS=604800000

EMAIL_PORT=587
EMAIL_USERNAME=your-email@example.com
EMAIL_PASSWORD=your-app-password

RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest

QUEUE_NAME=user.created
QUEUE_EXCHANGE=user.exchange
QUEUE_ROUTING_KEY=user.created

RESET_PASSWORD_QUEUE=user.reset-password
RESET_PASSWORD_EXCHANGE=user.reset-password.exchange
RESET_PASSWORD_ROUTING_KEY=user.reset-password
```

## Database Bootstrap

Flyway creates the schema in [`src/main/resources/db/migration/V1__init.sql`](/Users/sylvesteronah/java-code/spring-auth-service/src/main/resources/db/migration/V1__init.sql:1), but it does **not** seed roles.

Registration expects the `USER` role to already exist. Seed the roles before the first registration:

```sql
INSERT INTO roles (role_name) VALUES ('USER');
INSERT INTO roles (role_name) VALUES ('ADMIN');
INSERT INTO roles (role_name) VALUES ('MANAGER');
```

## Running Locally

Start supporting services first:

```bash
docker compose up -d redis rabbitmq redis-insight
```

Important:

- `compose.yml` does not start PostgreSQL. You must run PostgreSQL separately and point `SPRING_DATASOURCE_URL` to it.
- The application listens on the port defined by `SERVER_PORT`.

Run the app with Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Run tests:

```bash
./mvnw test
```

## Running With Docker Compose

Build and start the application container plus bundled dependencies:

```bash
docker compose up --build
```

Before doing this, make sure:

- `.env.properties` exists in the project root
- PostgreSQL is already available outside the compose stack
- The database is reachable from the app container

## API Overview

Base URL:

```text
http://localhost:8040
```

Public auth endpoints:

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/public/register` | Register a new user |
| `POST` | `/api/auth/public/login` | Authenticate and get tokens |
| `POST` | `/api/auth/public/verify` | Verify email with code |
| `POST` | `/api/auth/public/resend` | Resend verification code |
| `POST` | `/api/auth/public/forgot-password` | Send password reset email |
| `PUT` | `/api/auth/public/reset-password` | Reset password with token |

Protected endpoints:

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/refresh` | Refresh access token |
| `POST` | `/api/auth/logout` | Logout current user |
| `GET` | `/api/auth/users/me` | Get current authenticated user |
| `POST` | `/api/users/user/update/admin-role` | Promote user to `ADMIN` |
| `POST` | `/api/users/users/update/user-role` | Add `MANAGER` role |
| `GET` | `/api/users/all?email=...` | Fetch a user by email |
| `POST` | `/api/users/role` | Create a role |

Example registration payload:

```json
{
  "firstName": "Sylvester",
  "lastName": "Onah",
  "email": "user@example.com",
  "password": "123456"
}
```

## API Documentation

Swagger UI is available at:

```text
http://localhost:8040/swagger-ui/index.html
```

OpenAPI JSON is available at:

```text
http://localhost:8040/v3/api-docs
```

## Project Structure

```text
src/main/java/com/sylvester/auth_implementation
├── config
├── controller
├── dto
├── entity
├── exception
├── jwt
├── rabbitmq
├── redis_and_rate_limiting
├── repository
└── service
```

Useful files:

- [`pom.xml`](/Users/sylvesteronah/java-code/spring-auth-service/pom.xml:1) for dependencies and build settings
- [`compose.yml`](/Users/sylvesteronah/java-code/spring-auth-service/compose.yml:1) for local containers
- [`HttpRequests.http`](/Users/sylvesteronah/java-code/spring-auth-service/HttpRequests.http:1) for sample API requests
- [`.env.properties.example`](/Users/sylvesteronah/java-code/spring-auth-service/.env.properties.example:1) for environment variables

## Notes

- CORS is currently configured to allow `http://localhost:5173`.
- Rate limiting is applied to requests under `/api/**`.
- Access and refresh tokens are stored in Redis and blacklisted on logout.
