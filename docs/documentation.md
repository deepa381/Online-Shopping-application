# Online Shopping Application – Microservices Documentation

## 1. Project Objective
Build a modular online shopping backend using **Java 21**, **Spring Boot 3.5.0**, **Spring Cloud 2025.0.0** (Eureka, API Gateway Web MVC, OpenFeign), and **MySQL 8.x**. Each business capability runs as an independent microservice with its own database, registers with Eureka, and is accessed through a single API Gateway on port `8080`.

---

## 2. Architecture Diagram

```mermaid
flowchart TD
  C[Postman / Client] --> G[API Gateway :8080]
  G --> U[User Service :8082]
  G --> P[Product Service :8081]
  G --> O[Order Service :8083]
  G --> Y[Payment Service :8084]
  O -->|OpenFeign| U
  O -->|OpenFeign| P
  O -->|OpenFeign| Y
  U --> UD[(userdb)]
  P --> PD[(productdb)]
  O --> OD[(orderdb)]
  Y --> YD[(paymentdb)]
  E[Eureka Server :8761]
  G -.-> E
  U -.-> E
  P -.-> E
  O -.-> E
  Y -.-> E
```

---

## 3. Setup Steps

### Option A: Docker Compose (Recommended)
1. Ensure `.env` contains `MYSQL_PASSWORD=<your_password>`.
2. Run:
   ```powershell
   docker compose up -d --build
   ```
3. Verify all services on Eureka: `http://localhost:8761`
4. Send requests to the API Gateway: `http://localhost:8080`

### Option B: Local Maven Run
1. Run `database/schema.sql` in MySQL to create `userdb`, `productdb`, `orderdb`, and `paymentdb`.
2. Set `MYSQL_PASSWORD` in each terminal and start services in order:
   1. `eureka-server` (`8761`)
   2. `product-service` (`8081`), `user-service` (`8082`), `payment-service` (`8084`)
   3. `order-service` (`8083`)
   4. `api-gateway` (`8080`)

---

## 4. API List (via `http://localhost:8080`)

### Product Service (`/api/products`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| POST | `/api/products` | Add a product | `201`, `400` |
| GET | `/api/products` | List all products | `200` |
| GET | `/api/products/{id}` | Get product by ID | `200`, `404` |
| PUT | `/api/products/{id}` | Update product | `200`, `400`, `404` |
| DELETE | `/api/products/{id}` | Delete product | `204`, `404` |
| PUT | `/api/products/{id}/reduce-stock?quantity=1` | Reduce stock | `200`, `400`, `404`, `409` |
| PUT | `/api/products/{id}/restore-stock?quantity=1` | Restore stock | `200`, `400`, `404` |

### User Service (`/api/users`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| POST | `/api/users` | Register user (BCrypt password, omitted in response) | `201`, `400`, `409` |
| GET | `/api/users` | List all users | `200` |
| GET | `/api/users/{id}` | Get user by ID | `200`, `404` |
| PUT | `/api/users/{id}` | Update user | `200`, `400`, `404`, `409` |
| DELETE | `/api/users/{id}` | Delete user | `204`, `404` |

### Order Service (`/api/orders`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| POST | `/api/orders` | Place order | `201`, `400`, `404`, `409` |
| GET | `/api/orders` | List all orders | `200` |
| GET | `/api/orders/{id}` | Get order by ID | `200`, `404` |
| GET | `/api/orders/user/{userId}` | Get orders for a user | `200` |
| PUT | `/api/orders/{id}/status?status=CANCELLED` | Update status (`CANCELLED` restores stock) | `200`, `404` |

### Payment Service (`/api/payments`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| POST | `/api/payments` | Process simulated payment (`UPI`, `CARD`, `COD`) | `201`, `400` |
| GET | `/api/payments/{id}` | Get payment by ID | `200`, `404` |
| GET | `/api/payments/order/{orderId}` | Get payment for an order | `200`, `404` |

---

## 5. Order Flow
1. **Validate User**: `order-service` calls `user-service` via OpenFeign (`GET /api/users/{userId}`). Missing user returns `404`.
2. **Validate Product & Stock**: `order-service` calls `product-service` (`GET /api/products/{productId}`). Missing product returns `404`; insufficient stock returns `409`.
3. **Calculate Total**: `totalAmount = product.price * quantity`.
4. **Reserve Stock & Save Order**: `order-service` calls `PUT /api/products/{productId}/reduce-stock` and saves the order with status `PENDING`.
5. **Process Payment**: `order-service` calls `payment-service` (`POST /api/payments`) with `orderId`, `amount`, `method`, and `simulateFailure`.
6. **Finalize Order**:
   - If payment returns `SUCCESS`, the order is updated to `PAID`.
   - If payment returns `FAILED` (or fails), the order is updated to `FAILED` and stock is restored via `PUT /api/products/{productId}/restore-stock`.

---

## 6. Screenshots

### Eureka Dashboard (`http://localhost:8761`)
> *[Insert screenshot of Eureka Dashboard showing all 5 registered services]*

### Postman – Success Cases (via `http://localhost:8080`)
> *[Insert screenshots of Product, User, Order (PAID), and Payment (SUCCESS) responses]*

### Postman – Error Cases (via `http://localhost:8080`)
> *[Insert screenshots of 404 Not Found, 400 Bad Request, and 409 Conflict responses]*

### MySQL Verification
> *[Insert screenshots of `products`, `users`, `orders`, and `payments` tables]*
