# Ticket Booking System

A full-stack ticket booking application built with **Java 17, Spring Boot, Spring Security, JWT, PostgreSQL, React, and Vite**. Customers can browse events and reserve tickets, while administrators can create and manage events.

## Ticket booking walkthrough

### Browse events and check availability

![Event listings with dates, ticket prices, and remaining capacity](screenshots/01-event-listing.webp)

### Choose a ticket quantity

![Event details with a quantity selector and Reserve tickets button](screenshots/02-event-details.webp)

### Confirm or cancel a reservation

![Pending booking for Java Tech Fest 2027 with a countdown, mock payment button, and cancel option](screenshots/03-booking-confirmation.webp)

### Review your bookings

![My bookings page showing ticket quantities and booking statuses](screenshots/04-my-bookings.webp)

### Explore the API in Swagger UI

![Swagger UI listing the ticket booking API endpoints](screenshots/05-swagger-api.webp)

## Features

- JWT-based registration and login.
- Role-based authorization for `CUSTOMER` and `ADMIN`.
- Create, list, search, view, and cancel events.
- Create, view, confirm, and cancel bookings.
- Ten-minute pending booking hold.
- Scheduled expiry job that checks for expired pending bookings every 60 seconds.
- Ticket inventory restoration after cancellation or expiry.
- Pagination and event search.
- Database locking to help prevent ticket overselling.
- Swagger UI for interactive API exploration.
- Docker Compose setup for the backend and PostgreSQL.
- React frontend served by Vite during development.

## Technology stack

| Technology | Usage |
|---|---|
| Java 17 | Backend language |
| Spring Boot 3.3.5 | REST API |
| Spring Security | Authentication and authorization |
| JWT | Stateless access tokens |
| BCrypt | Password hashing |
| Spring Data JPA / Hibernate | Persistence |
| PostgreSQL 16 | Database |
| Maven | Build and tests |
| React | Frontend |
| Vite | Frontend development server |
| Docker Compose | Backend and database containers |
| Swagger / OpenAPI | API documentation |

## Architecture

```text
React + Vite (localhost:5173)
          |
          | /api requests
          v
Spring Boot REST API (localhost:8080)
          |
          +-- Spring Security + JWT
          |
          +-- Event and Booking Services
          |
          +-- Booking Expiry Scheduler
          |
          v
     PostgreSQL 16
```

See [deployment and testing](DEPLOY.md) before publishing.

## Getting started

### Prerequisites

- Java 17
- Maven
- Docker Desktop
- Node.js and npm
- Git

### 1. Clone the repository

```bash
git clone https://github.com/<YOUR_GITHUB_USERNAME>/<YOUR_REPOSITORY>.git
cd <YOUR_REPOSITORY>
```

### 2. Start the backend and database

Copy .env.example to .env. Fill in both password fields with the same random password and set JWT_SECRET using the instructions in DEPLOY.md. Start Docker Desktop, then run this from the project root:

```bash
docker compose up --build
```

The API is expected at:

```text
http://localhost:8080
```

Keep this terminal running.

### 3. Start the frontend

Open another terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open:

```text
http://localhost:5173
```

The Vite development server proxies `/api` requests to the backend at `http://localhost:8080`.

### 4. Open Swagger UI

```text
http://localhost:8080/swagger-ui/index.html
```

Use the Authorize control to provide a JWT Bearer token when testing protected endpoints.

## API reference

Base path:

```text
/api/v1
```

### Authentication

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/auth/register` | Register a customer |
| `POST` | `/auth/login` | Log in and obtain a token |

### Events

| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| `GET` | `/events` | List events | Public |
| `GET` | `/events?q=Java&page=0&size=10` | Search and paginate events | Public |
| `GET` | `/events/{id}` | Get event details | Public |
| `POST` | `/events` | Create an event | ADMIN |
| `DELETE` | `/events/{id}` | Cancel an event | ADMIN |

Example event request:

```json
{
  "title": "Java Tech Fest 2027",
  "description": "Annual college technology festival",
  "startsAt": "2027-03-01T18:00:00Z",
  "capacity": 100,
  "price": 250.00
}
```

### Bookings

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/bookings` | Create a booking |
| `GET` | `/bookings/{id}` | Get booking details |
| `GET` | `/bookings/me` | Get the current customer's bookings |
| `POST` | `/bookings/{id}/confirm` | Confirm a booking |
| `POST` | `/bookings/{id}/cancel` | Cancel a booking |

Example booking request:

```json
{
  "eventId": 1,
  "customerEmail": "customer@example.com",
  "quantity": 2
}
```

Send the access token with protected requests:

```http
Authorization: Bearer <JWT_TOKEN>
```

## Booking lifecycle

```text
             Create booking
                   |
                   v
                PENDING
              /         \
     Confirm /           \ Hold expires
            v             v
       CONFIRMED        EXPIRED
            |
            | Customer cancellation
            v
         CANCELLED
```

- A new booking starts as `PENDING`.
- Pending bookings hold ticket inventory for ten minutes.
- The scheduled job checks for expired pending bookings every 60 seconds.
- Cancellation and expiry release the reserved tickets back to inventory.

## Concurrency and validation

The project includes a `BookingConcurrencyTest` intended to exercise simultaneous booking requests and protect ticket inventory from overselling.

Run the automated test suite from the project root:

```bash
mvn test
```

The test command completed with `BUILD SUCCESS` during development. Review the Maven test report to confirm which test classes and test cases were executed.

Manual API checks during development included authentication, role restrictions, event operations, booking creation and confirmation, cancellation, automatic expiry, and rejection of an excessive ticket quantity.

## Configuration and security notes

- Do not commit real passwords, JWT secrets, database credentials, or production environment files.
- Configure secrets through environment variables or a local, untracked configuration file.
- Use HTTPS and production-grade secret management when deploying.
- The frontend's mock payment/confirmation interface is not a real payment gateway.

## Future enhancements

- Integrate a payment provider.
- Add email notifications.
- Add an administrator dashboard and reporting.
- Add deployment configuration and production monitoring.

## Author

**J Srishanth**  
Computer Science and Engineering — Data Science  
Malla Reddy Engineering College
