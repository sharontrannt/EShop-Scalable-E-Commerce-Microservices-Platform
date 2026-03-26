# EShop — Scalable E-Commerce Microservices Platform

A production-ready e-commerce platform built with Spring Boot 3, MySQL 8, Spring Cloud Netflix Eureka, Spring Cloud Gateway, and a React 18 frontend — all containerised with Docker Compose.

---

## Table of Contents

- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Service Endpoints](#service-endpoints)
- [API Reference](#api-reference)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Local Development](#local-development)
- [Email Notifications](#email-notifications)
- [Security Notes](#security-notes)

---

## Architecture

All client requests enter through a single API Gateway, which routes them to the appropriate microservice registered with Eureka. Each service owns its own MySQL database, ensuring full data isolation.

```
React SPA (3000)
      |
      v
API Gateway (8080) -----> Eureka Discovery Server (8761)
      |
      |-----> user-service         (8081)  MySQL:3307
      |-----> product-service      (8082)  MySQL:3308
      |-----> cart-service         (8083)  MySQL:3309
      |-----> order-service        (8084)  MySQL:3310
      |-----> payment-service      (8085)  MySQL:3311
      '-----> notification-service (8086)  MySQL:3312
```

---

## Prerequisites

- Docker 24+ and Docker Compose v2
- Git

---

## Quick Start

```bash
git clone <repo-url> ecommerce-platform
cd ecommerce-platform
docker compose up --build
```

Services start in dependency order: MySQL → Eureka → Gateway → Microservices → Frontend.

Once all services are healthy, open **http://localhost:3000** in your browser.

---

## Service Endpoints

| Service              | Port | Description                       |
|----------------------|------|-----------------------------------|
| Frontend             | 3000 | React SPA                         |
| API Gateway          | 8080 | Single entry point for all APIs   |
| Eureka Dashboard     | 8761 | Service registry UI               |
| User Service         | 8081 | Authentication and user profiles  |
| Product Service      | 8082 | Product catalog and inventory     |
| Cart Service         | 8083 | Shopping cart management          |
| Order Service        | 8084 | Order creation and tracking       |
| Payment Service      | 8085 | Payment processing (simulated)    |
| Notification Service | 8086 | Email and SMS notifications       |

---

## API Reference

All requests go through the Gateway at `http://localhost:8080`.

### Authentication

| Method | Path                | Request Body                                     |
|--------|---------------------|--------------------------------------------------|
| POST   | /api/auth/register  | `{ email, password, firstName, lastName }`       |
| POST   | /api/auth/login     | `{ email, password }`                            |

### Products

| Method | Path                 | Notes                                                                    |
|--------|----------------------|--------------------------------------------------------------------------|
| GET    | /api/products        | Supports `page`, `size`, `keyword`, `categoryId`, `minPrice`, `maxPrice` |
| GET    | /api/products/{id}   |                                                                          |
| POST   | /api/products        | Admin only                                                               |
| PUT    | /api/products/{id}   | Admin only                                                               |
| DELETE | /api/products/{id}   | Admin only                                                               |

### Cart

| Method | Path                                | Description           |
|--------|-------------------------------------|-----------------------|
| GET    | /api/cart/{userId}                  | Get cart              |
| POST   | /api/cart/{userId}/items            | Add item              |
| PUT    | /api/cart/{userId}/items/{itemId}   | Update item quantity  |
| DELETE | /api/cart/{userId}/items/{itemId}   | Remove item           |
| DELETE | /api/cart/{userId}/clear            | Clear entire cart     |

### Orders

| Method | Path                        | Description          |
|--------|-----------------------------|----------------------|
| POST   | /api/orders                 | Place a new order    |
| GET    | /api/orders/{id}            | Get order by ID      |
| GET    | /api/orders/user/{userId}   | Get orders by user   |
| PUT    | /api/orders/{id}/status     | Update order status  |
| PUT    | /api/orders/{id}/cancel     | Cancel an order      |

### Payments

| Method | Path                          | Description               |
|--------|-------------------------------|---------------------------|
| POST   | /api/payments/process         | Process a payment         |
| POST   | /api/payments/refund          | Issue a refund            |
| GET    | /api/payments/order/{id}      | Get payment for an order  |
| GET    | /api/payments/user/{userId}   | Get payments by user      |

---

## Tech Stack

| Layer            | Technology                                        |
|------------------|---------------------------------------------------|
| Language         | Java 17                                           |
| Framework        | Spring Boot 3.2, Spring Cloud 2023.0              |
| Service Mesh     | Netflix Eureka (discovery), Spring Cloud Gateway  |
| Persistence      | Spring Data JPA, MySQL 8.0                        |
| Security         | Spring Security, JJWT 0.11.5                      |
| Containerisation | Docker, Docker Compose                            |
| Frontend         | React 18, React Router 6, Axios                   |
| Build Tools      | Maven 3.9, Node 18                                |

---

## Project Structure

```
ecommerce-platform/
├── docker-compose.yml
├── eureka-server/
├── api-gateway/
├── user-service/
├── product-service/
├── cart-service/
├── order-service/
├── payment-service/
├── notification-service/
└── frontend/
    ├── src/
    │   ├── components/       # Navbar, Footer, ProductCard
    │   ├── context/          # AuthContext, CartContext
    │   ├── pages/            # Home, Products, Cart, Checkout, Orders, Admin
    │   └── services/         # api.js (Axios client)
    └── public/
```

---

## Local Development

Each service can be run independently without Docker. The example below demonstrates running `user-service` locally:

```bash
cd user-service

# Start a local MySQL instance
docker run -d \
  -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=userdb \
  mysql:8.0

mvn spring-boot:run
```

Refer to each service's `application.yml` for the full list of configurable environment variables.

---

## Email Notifications

By default, all notifications are logged to the console. To enable actual email delivery, update the following in `notification-service/src/main/resources/application.yml`:

```yaml
spring:
  mail:
    username: your-gmail@gmail.com
    password: your-16-char-app-password
```

A Gmail App Password (not your account password) is required when two-step verification is enabled on the account.

---

## Security Notes

- JWT tokens are issued by `user-service` and validated independently at each downstream service.
- All passwords are hashed with BCrypt before storage.
- The default JWT secret must be replaced with a strong, randomly generated value before deploying to production.
- CORS is permissive by default. Restrict allowed origins to your frontend domain in a production environment.