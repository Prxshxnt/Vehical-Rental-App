# Vehicle Rental System
React 18 (served by Spring Boot), Java 17, Spring Boot 3.5, PostgreSQL 16, Flyway, Spring Security with JWT and refresh tokens.

## Run
Needs Java 17, Maven and Docker.

    export DB_PASSWORD=choose-a-password
    export JWT_SECRET=$(openssl rand -hex 32)
    export ADMIN_EMAIL=admin@example.com
    export ADMIN_PASSWORD=choose-a-strong-password
    docker compose up -d
    mvn spring-boot:run

API docs: http://localhost:8080/swagger-ui.html
Tests: `mvn test`

Open the app: http://localhost:8080 (needs internet to load React from a CDN)

## Run everything in Docker
    docker compose --profile full up -d --build

Emails: http://localhost:8025. RabbitMQ: http://localhost:15672 (guest / guest).
Payments are off until RAZORPAY_KEY_ID and RAZORPAY_SECRET (test keys) are set.
Tests need Docker running: `mvn test`

## Deploy
Push to GitHub, then use a host that runs Dockerfiles. Add PostgreSQL, Redis, RabbitMQ and SMTP
services and set the environment variables above. A real SMTP provider also needs port,
username and password settings. Change default service passwords and do not expose their ports.
