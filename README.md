# Pavlo Car Sharing Service 

Backend service for a car sharing system built with **Spring Boot**.  
Supports **user management**, **rentals**, **payments (Stripe)** and **notifications (Telegram)**.

Repository: https://github.com/Daedrus1/car-sharing-by-Pavlo

---

## Features

✅ User profile management  
✅ Car rentals (create / return / filter)  
✅ Payments integration (Stripe sessions)  
✅ Telegram notifications  
✅ JWT authentication & role-based access  
✅ Database migrations with Liquibase  
✅ Swagger UI documentation  
✅ Integration tests with Testcontainers

---

## Tech Stack

- Java 17
- Spring Boot
- Spring Security (JWT)
- Spring Data JPA + Hibernate
- PostgreSQL
- Liquibase
- Swagger OpenAPI
- Docker / Docker Compose
- Testcontainers

---

## Requirements

To run the project you need:

- **Docker + Docker Compose** (recommended and required for tests)
- Java 17 + Maven (only if running locally without Docker)

---

## Run with Docker (recommended)

### 1) Clone repository
```bash
git clone https://github.com/Daedrus1/car-sharing-by-Pavlo.git
cd car-sharing-by-Pavlo
2) Configure environment variables
Create a file named .env in the project root and add:

JWT_SECRET=your_jwt_secret_here
STRIPE_SECRET_KEY=your_stripe_secret_key_here
TELEGRAM_BOT_TOKEN=your_telegram_bot_token_here
TELEGRAM_CHAT_ID=your_telegram_chat_id_here
3) Build and run containers
docker compose up --build
✅ After startup API will be available at:

API: http://localhost:8081

Swagger UI: http://localhost:8081/swagger-ui/index.html

Run locally (without Docker)
1) Start PostgreSQL
Create database manually:

Database: car_sharing

Username: postgres

Password: postgres

2) Set environment variables
Linux / Mac:

export JWT_SECRET=your_jwt_secret_here
export STRIPE_SECRET_KEY=your_stripe_secret_key_here
export TELEGRAM_BOT_TOKEN=your_telegram_bot_token_here
export TELEGRAM_CHAT_ID=your_telegram_chat_id_here
Windows PowerShell:

$env:JWT_SECRET="your_jwt_secret_here"
$env:STRIPE_SECRET_KEY="your_stripe_secret_key_here"
$env:TELEGRAM_BOT_TOKEN="your_telegram_bot_token_here"
$env:TELEGRAM_CHAT_ID="your_telegram_chat_id_here"
3) Run application
mvn spring-boot:run
✅ After startup:

API: http://localhost:8081

Swagger UI: http://localhost:8081/swagger-ui/index.html

Database migrations (Liquibase)
Liquibase runs automatically on application startup.

Migration files location:

src/main/resources/db/changelog/
Security
Most endpoints require JWT authentication.

Header example:

Authorization: Bearer <token>
Roles used in the project:

CUSTOMER

MANAGER

Running Tests
⚠️ Docker must be running because integration tests use Testcontainers.

Run tests:

mvn test
Main API Endpoints
Users
GET /users/me

PATCH /users/me

Rentals
POST /rentals

GET /rentals/{id}

GET /rentals?user_id=...&is_active=...

POST /rentals/{id}/return

Payments
POST /payments

GET /payments

GET /payments/{id}

GET /payments/success?session_id=...

GET /payments/cancel?session_id=...

Swagger Documentation
Swagger UI is available here:

📌 http://localhost:8081/swagger-ui/index.html

Author
Pavlo Mykhailyk