# Online Shopping Application (Microservices)

## 1. Project Title and Objective
**Online Shopping Microservices Application**

The objective of this project is to build a modular online shopping backend using Java Spring Boot microservices. Each business capability runs as an independent service with its own MySQL database, registers with a Eureka discovery server, communicates via OpenFeign, and is accessed through a single API Gateway on port `8080`.

---

## 2. Technology Stack

| Component | Version / Choice |
|---|---|
| Language | Java `21` (Eclipse Temurin JDK `21.0.13.1`) |
| Framework | Spring Boot `3.5.0` |
| Cloud | Spring Cloud `2025.0.0` (Eureka, API Gateway Web MVC, OpenFeign) |
| Build Tool | Maven (`3.10.3` local / `3.9` in Docker) |
| Database | MySQL `8.0` |
| Containers | Docker (`29.9.2`) & Docker Compose (`v5.6.1`) |
| API Testing | Postman (`docs/online-shopping-postman-collection.json`) |

---

## 3. Architecture Diagram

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

## 4. Folder Structure

```text
online shopping application/
├── api-gateway/
├── database/
│   └── schema.sql
├── docs/
│   ├── documentation.md
│   ├── online-shopping-postman-collection.json
│   └── Online_Shopping_Microservices_Spring_Boot_Guide.pdf
├── eureka-server/
├── order-service/
├── payment-service/
├── product-service/
├── user-service/
├── .env
├── .gitignore
├── docker-compose.yml
└── README.md
```

---

## 5. Services, Ports, and Databases

| Service | Folder | Port | Database |
|---|---|---|---|
| Eureka Server | `eureka-server/` | `8761` | None |
| API Gateway | `api-gateway/` | `8080` | None |
| Product Service | `product-service/` | `8081` | `productdb` |
| User Service | `user-service/` | `8082` | `userdb` |
| Order Service | `order-service/` | `8083` | `orderdb` |
| Payment Service | `payment-service/` | `8084` | `paymentdb` |

---

## 6. Prerequisites and Setup

1. **Install tools**:
   - For **Docker**: Docker Desktop (with Docker Compose).
   - For **local run**: Java 21, Maven 3.9+, and MySQL 8.x.
2. **Create MySQL databases** (for local run; Docker Compose runs this automatically on first boot):
   Run `database/schema.sql` in MySQL:
   ```sql
   CREATE DATABASE IF NOT EXISTS userdb;
   CREATE DATABASE IF NOT EXISTS productdb;
   CREATE DATABASE IF NOT EXISTS orderdb;
   CREATE DATABASE IF NOT EXISTS paymentdb;
   ```
3. **Set your MySQL password** as an environment variable (never commit real passwords):
   - In `.env` at the project root (used by Docker Compose):
     ```env
     MYSQL_PASSWORD=your_mysql_root_password
     ```
   - Or in PowerShell before running locally:
     ```powershell
     $env:MYSQL_PASSWORD="your_mysql_root_password"
     ```

---

## 7. How to Run

### Option A: With Docker Compose (Recommended)
From the project root:

```powershell
# Build and start MySQL + all 6 services
docker compose up -d --build

# Check running containers
docker compose ps

# Stop all containers
docker compose down
```

- Docker Compose exposes MySQL on host port `3307` (container port `3306`) and automatically runs `database/schema.sql` on a fresh volume.
- Eureka Dashboard: `http://localhost:8761`
- API Gateway: `http://localhost:8080`

### Option B: Without Docker (Local Maven)
Make sure local MySQL is running on port `3306` with all four databases created, then open **6 separate terminals** and start the services in this exact order:

1. **Eureka Server (`8761`)**:
   ```powershell
   cd eureka-server
   mvn spring-boot:run
   ```
   Wait until `http://localhost:8761` is up.

2. **Product Service (`8081`)**:
   ```powershell
   cd product-service
   $env:MYSQL_PASSWORD="your_mysql_root_password"
   mvn spring-boot:run
   ```

3. **User Service (`8082`)**:
   ```powershell
   cd user-service
   $env:MYSQL_PASSWORD="your_mysql_root_password"
   mvn spring-boot:run
   ```

4. **Payment Service (`8084`)**:
   ```powershell
   cd payment-service
   $env:MYSQL_PASSWORD="your_mysql_root_password"
   mvn spring-boot:run
   ```

5. **Order Service (`8083`)**:
   ```powershell
   cd order-service
   $env:MYSQL_PASSWORD="your_mysql_root_password"
   mvn spring-boot:run
   ```

6. **API Gateway (`8080`)**:
   ```powershell
   cd api-gateway
   mvn spring-boot:run
   ```

---

## 8. API List (via `http://localhost:8080`)

### Product Service (`/api/products`)
- `POST /api/products` — Add a product (`201 Created`, `400 Bad Request`)
  ```json
  {
    "name": "Laptop",
    "description": "Dell Inspiron Laptop",
    "price": 55000,
    "quantity": 10
  }
  ```
- `GET /api/products` — Get all products (`200 OK`)
- `GET /api/products/{id}` — Get one product (`200 OK`, `404 Not Found`)
- `PUT /api/products/{id}` — Update a product (`200 OK`, `400 Bad Request`, `404 Not Found`)
  ```json
  {
    "name": "HP Laptop",
    "description": "HP Pavilion Laptop",
    "price": 60000,
    "quantity": 15
  }
  ```
- `PUT /api/products/{id}/reduce-stock?quantity=1` — Reduce stock (`200 OK`, `400`, `404`, `409 Conflict`)
- `PUT /api/products/{id}/restore-stock?quantity=1` — Restore stock (`200 OK`, `400`, `404`)
- `DELETE /api/products/{id}` — Delete a product (`204 No Content`, `404 Not Found`)

### User Service (`/api/users`)
- `POST /api/users` — Register a user (`201 Created`, `400 Bad Request`, `409 Conflict` on duplicate email; password is stored with BCrypt and never returned)
  ```json
  {
    "name": "Alice",
    "email": "alice@example.com",
    "password": "secret123",
    "phone": "1234567890",
    "address": "123 Main St"
  }
  ```
- `GET /api/users` — Get all users (`200 OK`)
- `GET /api/users/{id}` — Get one user (`200 OK`, `404 Not Found`)
- `PUT /api/users/{id}` — Update a user (`200 OK`, `400`, `404`, `409`)
- `DELETE /api/users/{id}` — Delete a user (`204 No Content`, `404 Not Found`)

### Order Service (`/api/orders`)
- `POST /api/orders` — Place an order (`201 Created`, `400`, `404`, `409`)
  ```json
  {
    "userId": 1,
    "productId": 1,
    "quantity": 2,
    "paymentMethod": "UPI",
    "simulateFailure": false
  }
  ```
- `GET /api/orders` — Get all orders (`200 OK`)
- `GET /api/orders/{id}` — Get one order (`200 OK`, `404 Not Found`)
- `GET /api/orders/user/{userId}` — Get orders for a user (`200 OK`)
- `PUT /api/orders/{id}/status?status=CANCELLED` — Update order status (`CANCELLED` restores stock) (`200 OK`, `404`)

### Payment Service (`/api/payments`)
- `POST /api/payments` — Process simulated payment (`UPI`, `CARD`, `COD`) (`201 Created`, `400 Bad Request`)
  ```json
  {
    "orderId": 1,
    "amount": 1000,
    "method": "UPI",
    "simulateFailure": false
  }
  ```
- `GET /api/payments/{id}` — Get payment by ID (`200 OK`, `404 Not Found`)
- `GET /api/payments/order/{orderId}` — Get payment by order ID (`200 OK`, `404 Not Found`)

---

## 9. Order and Payment Flow

1. **Validate User**: `order-service` calls `user-service` via OpenFeign (`GET /api/users/{userId}`). If not found, returns `404`.
2. **Validate Product & Stock**: `order-service` calls `product-service` (`GET /api/products/{productId}`). If not found, returns `404`; if stock is less than requested quantity, returns `409`.
3. **Calculate Total**: `totalAmount = product.price * quantity`.
4. **Reserve Stock & Save Order**: `order-service` calls `PUT /api/products/{productId}/reduce-stock` and saves the order with status `PENDING`.
5. **Call Payment Service**: `order-service` calls `payment-service` (`POST /api/payments`).
   - **Success (`simulateFailure: false`)**: Payment is saved as `SUCCESS`, and the order is updated to `PAID`.
   - **Failure (`simulateFailure: true` or error)**: Payment is saved as `FAILED` (if reached), the order is updated to `FAILED`, and stock is restored via `PUT /api/products/{productId}/restore-stock`.

---

## 10. How to Test Using Postman

1. Open Postman and click **Import**.
2. Select `docs/online-shopping-postman-collection.json`.
3. The collection uses `{{baseUrl}}` set to `http://localhost:8080`.
4. Run requests in order:
   - **2. Users → Register User (201)**
   - **1. Products → Add Product (201)**
   - **3. Orders → Place Order - Success / PAID (201)**
   - **3. Orders → Place Order - Failed Payment / FAILED + Stock Restored (201)**
   - **4. Payments → Get Payment by Order ID (200)**
   - Run the **Error** requests (`404`, `400`, `409`) to verify error handling.

---

## 11. Troubleshooting

| Problem | Cause / Fix |
|---|---|
| `Access denied for user 'root'@'localhost'` | `MYSQL_PASSWORD` is missing or does not match your MySQL `root` password. |
| `Unknown database 'productdb'` (or `userdb`, `orderdb`, `paymentdb`) | Run `database/schema.sql` in MySQL before starting local services. |
| `503 Service Unavailable` from `api-gateway` | A service has not finished registering with Eureka yet; wait 10–20 seconds and check `http://localhost:8761`. |
| Port already in use (`8080`–`8084`, `8761`) | Stop the existing Java process or Docker container using that port (`docker compose down`). |
| `java` or `mvn` not recognized | Add Java 21 and Maven `bin` folders to your system `PATH` and restart the terminal. |

---

## 12. Screenshots (`docs/screenshots/`)

Create `docs/screenshots/` and add your captured screenshots here:

- `docs/screenshots/eureka-dashboard.png` — Eureka Dashboard (`http://localhost:8761`) showing all 5 registered services
- `docs/screenshots/postman-success.png` — Postman success responses (User, Product, Order `PAID`, Payment `SUCCESS`)
- `docs/screenshots/postman-errors.png` — Postman error responses (`404`, `400`, `409`)
- `docs/screenshots/mysql-tables.png` — MySQL tables (`products`, `users`, `orders`, `payments`)
