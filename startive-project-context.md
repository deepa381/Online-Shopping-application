# Online Shopping Application: Project Context

## 1. Overview
Individual mini project: an online shopping application built with **Java Spring Boot microservices**, to practise developing, integrating and testing them.

**Current target:** run the Product Service with Spring Boot and MySQL.

## 2. Rules for the AI assistant
- Build **one stage at a time** and stop after each one.
- Explain every file in simple words. I must be able to explain all of it at evaluation.
- Keep the code simple. Do not add features not listed here.
- Each service is its own Spring Boot project with its own database. No shared code or tables.

## Priority
Follow this file, which matches the lecturer's step-by-step PDF guide. For Product Service, use the guide's code (in `docs/`) and add only what is listed here.

## 3. Technology
| Item | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5.x (latest patch) |
| Cloud | Spring Cloud 2025.0.x (Eureka, Gateway, OpenFeign) |
| Build tool | Maven |
| Database | MySQL 8.x |
| Tools | VS Code or Antigravity, Postman, Docker |

Dependencies for each business service: Spring Web, Spring Data JPA, MySQL Driver, Validation. Add Eureka Client in Week 4.

## 4. Architecture
```mermaid
flowchart TD
  C[Postman / Web UI] --> G[API Gateway 8080]
  G --> U[User Service 8082]
  G --> P[Product Service 8081]
  G --> O[Order Service 8083]
  G --> Y[Payment Service 8084]
  O --> U
  O --> P
  O --> Y
  U --> UD[(userdb)]
  P --> PD[(productdb)]
  O --> OD[(orderdb)]
  Y --> YD[(paymentdb)]
  E[Eureka Server 8761]
```
All services and the gateway register with Eureka.

## 5. Folder structure
```
online-shopping/
  product-service/
  user-service/
  order-service/
  payment-service/
  discovery-server/
  api-gateway/
  database/        (SQL scripts)
  docs/            (diagram, screenshots, documentation)
  docker-compose.yml
```
Base package: `com.ecommerce.<servicename>` (for example `com.ecommerce.productservice`).
Inside each business service: `controller`, `service`, `repository`, `entity`, `dto`, `exception`.

## 6. Services

### 6.1 Product Service (8081)
Fields, as in the guide: id (Long), name, description, price (double), quantity (stock).
Add a global exception handler so a missing product returns 404 (the guide's code alone returns 500).

| Method | URL | Action |
|---|---|---|
| POST | /api/products | Add |
| GET | /api/products | View all |
| GET | /api/products/{id} | View one |
| PUT | /api/products/{id} | Update |
| DELETE | /api/products/{id} | Delete |
| PUT | /api/products/{id}/reduce-stock?quantity=1 | Used by Order Service |
| PUT | /api/products/{id}/restore-stock?quantity=1 | Used if payment fails |

### 6.2 User Service (8082)
Fields: id, name, email (unique), password (stored hashed with BCrypt), phone, address. Never return the password. Login is not required by the assignment.

| Method | URL | Action |
|---|---|---|
| POST | /api/users | Register |
| GET | /api/users, /api/users/{id} | View |
| PUT | /api/users/{id} | Update |
| DELETE | /api/users/{id} | Delete |

### 6.3 Order Service (8083)
Fields: id, userId, productId, quantity, totalAmount, status (PENDING, PAID, FAILED, CANCELLED), orderDate. One product per order keeps it simple.

| Method | URL | Action |
|---|---|---|
| POST | /api/orders | Place order |
| GET | /api/orders, /api/orders/{id} | View |
| GET | /api/orders/user/{userId} | A user's orders |
| PUT | /api/orders/{id}/status | Update status (CANCELLED restores stock) |

Request: `{"userId":1,"productId":1,"quantity":2,"paymentMethod":"UPI","simulateFailure":false}`

**Order flow**
1. Check that the user exists.
2. Get the product and check stock.
3. Calculate the total from the product's price (never from the request).
4. Reduce stock and save the order as PENDING.
5. Call Payment Service.
6. Success: mark PAID. Failure: mark FAILED and restore stock.

### 6.4 Payment Service (8084)
Simulated only, with no real payment gateway and no card details.
Fields: id, orderId, amount, method (UPI, CARD, COD), status (SUCCESS, FAILED), transactionId (random UUID), paymentDate. `simulateFailure: true` gives FAILED.

| Method | URL | Action |
|---|---|---|
| POST | /api/payments | Process payment |
| GET | /api/payments/{id} | View |
| GET | /api/payments/order/{orderId} | Payment of an order |

### 6.5 Eureka Server (8761)
Service registry with a dashboard at `http://localhost:8761`. It does not register itself.

### 6.6 API Gateway (8080)
Single entry point. Use the Web MVC gateway starter. Route `/api/users/**`, `/api/products/**`, `/api/orders/**` and `/api/payments/**` to the matching service by its Eureka name (`lb://product-service` and so on).

## 7. Common rules
- Validate input (required fields, price above 0, quantity at least 1).
- Return 201 created, 200 success, 204 deleted, 400 bad input, 404 not found, 409 duplicate email or low stock.
- Use one global exception handler per service.
- Read database passwords from environment variables.
- Save table scripts for all four databases in `database/`.

## 8. Schedule
| Week | Work | Done when |
|---|---|---|
| 1 | Set up Java, MySQL, Postman, Docker. Build Product Service | All product APIs work in Postman and data is in MySQL |
| 2 | User Service, Order Service | An order checks user and product (saved as PENDING) |
| 3 | Payment Service, connect with OpenFeign | Both success and failure flows work |
| 4 | Eureka, Gateway, Docker Compose, testing, documentation | Everything works through port 8080 |

Skip the guide's Resilience4j and messaging stage: the assignment does not require it.

Until Week 4, Order Service calls other services by localhost URL.

## 9. Submission checklist
- [ ] Complete Java source code
- [ ] MySQL schema and SQL scripts
- [ ] Postman testing screenshots (success and error cases)
- [ ] Architecture diagram
- [ ] Application execution screenshots (including Eureka dashboard)
- [ ] Project documentation (objective, setup, APIs, flow, screenshots)
- [ ] Working demonstration of all services

## 10. Web UI (optional, only after everything above works)
The assignment does not ask for a front end. If time allows, make a simple HTML, CSS and JavaScript shop that calls the gateway (allow its origin with CORS).

Take only the layout ideas from `design-reference.png`, not its text, brand or photos:
- Top bar: name in the center, menu on the left, main button on the right.
- Large banner with the headline at the bottom left.
- Centered section titles and a 4-column product grid with image, name, price and order button.
- Dark footer.

Pages: products, register, place order (with payment result), my orders, and add/edit product.