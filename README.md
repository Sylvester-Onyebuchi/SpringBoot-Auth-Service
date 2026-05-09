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

## Database Bootstrap

Flyway creates the schema in [`src/main/resources/db/migration/V1__init.sql`](/Users/sylvesteronah/java-code/spring-auth-service/src/main/resources/db/migration/V1__init.sql:1), but it does **not** seed roles.

Registration expects the `USER` role to already exist. Seed the roles before the first registration:

```sql
INSERT INTO roles (role_name) VALUES ('USER');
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


## API Documentation

Swagger UI is available at:

```text
http://localhost:8040/swagger-ui/index.html
```

OpenAPI JSON is available at:

```text
http://localhost:8040/v3/api-docs
```

## Notes

- Access and refresh tokens are stored in Redis and blacklisted on logout.

## Author
- Sylvester Onyebuchi Onah
