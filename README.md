# 🚗 DriveEase: Vehicle Rental System

A full-stack vehicle rental application. Spring Boot serves both the REST API and the React frontend.

## Tech Stack

- **Backend:** Java 17+, Spring Boot 3.5, Spring Security, JWT with refresh tokens, Spring Data JPA
- **Frontend:** React 18 with htm (no build step)
- **Data:** PostgreSQL 16, Flyway, Redis
- **Messaging:** RabbitMQ, Mailpit (local email)
- **Payments:** Razorpay (optional, test mode)
- **Tools:** Maven, Docker Compose, Testcontainers, GitHub Actions, Swagger

## Features

- Registration, login and logout with USER and ADMIN roles
- Vehicle search, type filter and pagination
- Booking by date range with automatic cost calculation
- Overlapping bookings blocked by a PostgreSQL exclusion constraint
- Admin dashboard to add, edit and delete vehicles and view all bookings
- Redis caching and login rate limiting
- Booking emails sent through RabbitMQ
- Razorpay checkout with server-side signature verification

## Getting Started

You need Java (21 recommended), Docker Desktop and IntelliJ IDEA or Maven.

**1. Set the environment variables** (PowerShell):

```powershell
$env:DB_PASSWORD="choose-a-password"
$env:JWT_SECRET="a-random-secret-of-at-least-32-characters"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="choose-a-strong-password"
```

**2. Start the services:**

```powershell
docker compose up -d postgres redis rabbitmq mailpit
```

**3. Run the app** from IntelliJ (`VehicleRentalApplication`) with the same variables, or:

```powershell
mvn spring-boot:run
```

If port 5432 is already in use, map PostgreSQL to `"5433:5432"` in `docker-compose.yml` and set `DB_URL=jdbc:postgresql://localhost:5433/vehicle_rental_db`.

| Service | URL |
|---|---|
| Application | http://localhost:8080 |
| API docs | http://localhost:8080/swagger-ui.html |
| Emails | http://localhost:8025 |
| RabbitMQ | http://localhost:15672 |

Payments stay off until `RAZORPAY_KEY_ID` and `RAZORPAY_SECRET` are set. Without them, bookings are confirmed immediately.

## API Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register`, `/login`, `/refresh`, `/logout` | Public |
| GET | `/api/vehicles`, `/api/vehicles/{id}` | Public |
| POST, PUT, DELETE | `/api/vehicles`, `/api/vehicles/{id}` | Admin |
| POST | `/api/bookings` | User |
| GET | `/api/bookings/my` | User |
| GET | `/api/bookings` | Admin |
| DELETE | `/api/bookings/{id}` | Owner |
| POST | `/api/bookings/{id}/order`, `/verify` | Owner |

## Tests

With Docker running:

```bash
mvn test
```

## Project Structure

```
src/main/java/com/example/vehiclerental/
  auth/  booking/  config/  error/  notify/  security/  user/  vehicle/
src/main/resources/
  db/migration/   # Flyway scripts
  static/         # React frontend
```

## Future Improvements

- Vehicle photos, reviews and location map
- Refunds for cancelled paid bookings
- Live deployment
