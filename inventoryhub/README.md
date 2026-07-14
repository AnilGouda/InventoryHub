# InventoryHub

A REST API for multi-warehouse inventory tracking with role-based access control, built with
**Spring Boot**, **MySQL**, and **JWT authentication**.

## Tech Stack
- Java 17
- Spring Boot 3.3 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT (jjwt) for stateless authentication
- Lombok
- Maven

## Features
- JWT-based authentication (register/login)
- Role-based access control — `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_STAFF`
- Multi-warehouse inventory tracking (products can exist independently in each warehouse)
- Stock-in / stock-out adjustments with guardrails (can't go below zero)
- Low-stock detection based on a per-item reorder level
- Global exception handling with consistent JSON error responses
- Seeded default admin account on first run

## Role Permissions

| Action                              | ADMIN | MANAGER | STAFF |
|--------------------------------------|:-----:|:-------:|:-----:|
| View warehouses / products / inventory | ✅ | ✅ | ✅ |
| Create / update warehouses           | ✅    | ❌      | ❌    |
| Delete warehouses                    | ✅    | ❌      | ❌    |
| Create / update products             | ✅    | ✅      | ❌    |
| Delete products                      | ✅    | ❌      | ❌    |
| Create inventory records             | ✅    | ✅      | ❌    |
| Adjust stock (stock in/out)          | ✅    | ✅      | ✅    |
| Delete inventory records             | ✅    | ❌      | ❌    |

## 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8 running locally (or update `application.properties` to point elsewhere)

## 2. Configure the database

Create a MySQL user/database, or let the app create the schema automatically
(`createDatabaseIfNotExist=true` is already set). Then set credentials via environment
variables (recommended) or directly in `application.properties`:

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

## 3. Configure JWT secret (production)

The default secret in `application.properties` is fine for local development only.
For anything beyond local testing, set your own Base64-encoded 256-bit secret:

```bash
export JWT_SECRET=$(openssl rand -base64 32)
```

## 4. Run locally

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

On first run, a default admin account is seeded:
```
username: admin
password: Admin@123
```
**Change this immediately** if deploying anywhere beyond your own machine.

## 5. Run tests

```bash
mvn test
```

Tests run against an in-memory H2 database (`application-test.properties`), so no MySQL
instance is needed to run the test suite.

## API Reference

### Auth
| Method | Endpoint             | Access | Description                          |
|--------|-----------------------|--------|---------------------------------------|
| POST   | `/api/auth/register`  | Public | Register a new user (always as STAFF) |
| POST   | `/api/auth/login`     | Public | Log in, returns a JWT                 |

**Register request body:**
```json
{
  "username": "jane",
  "email": "jane@example.com",
  "password": "secret123",
  "fullName": "Jane Doe",
  "warehouseId": 1
}
```

**Login request body:**
```json
{ "username": "jane", "password": "secret123" }
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "jane",
  "roles": ["ROLE_STAFF"]
}
```

Use the token on every subsequent request:
```
Authorization: Bearer <token>
```

> To create MANAGER/ADMIN accounts, seed them directly (see `DataSeeder`) or extend
> the API with an admin-only "create user with role" endpoint — self-registration is
> intentionally locked to STAFF to prevent privilege escalation.

### Warehouses
| Method | Endpoint                | Access         |
|--------|--------------------------|----------------|
| GET    | `/api/warehouses`        | Any authenticated user |
| GET    | `/api/warehouses/{id}`   | Any authenticated user |
| POST   | `/api/warehouses`        | ADMIN |
| PUT    | `/api/warehouses/{id}`   | ADMIN |
| DELETE | `/api/warehouses/{id}`   | ADMIN |

### Products
| Method | Endpoint              | Access                  |
|--------|------------------------|-------------------------|
| GET    | `/api/products`        | Any authenticated user  |
| GET    | `/api/products/{id}`   | Any authenticated user  |
| POST   | `/api/products`        | ADMIN, MANAGER          |
| PUT    | `/api/products/{id}`   | ADMIN, MANAGER          |
| DELETE | `/api/products/{id}`   | ADMIN                   |

### Inventory
| Method | Endpoint                                   | Access                  |
|--------|----------------------------------------------|-------------------------|
| GET    | `/api/inventory`                             | Any authenticated user  |
| GET    | `/api/inventory/{id}`                        | Any authenticated user  |
| GET    | `/api/inventory/warehouse/{warehouseId}`     | Any authenticated user  |
| GET    | `/api/inventory/low-stock`                   | Any authenticated user  |
| GET    | `/api/inventory/low-stock/warehouse/{id}`    | Any authenticated user  |
| POST   | `/api/inventory`                             | ADMIN, MANAGER          |
| PATCH  | `/api/inventory/{id}/adjust`                 | ADMIN, MANAGER, STAFF   |
| DELETE | `/api/inventory/{id}`                        | ADMIN                   |

**Create inventory record:**
```json
{ "productId": 1, "warehouseId": 1, "quantity": 100, "reorderLevel": 15 }
```

**Adjust stock (positive = stock in, negative = stock out):**
```json
{ "change": -20 }
```

## Example flow (curl)

```bash
# 1. Log in as the seeded admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'

# 2. Use the returned token for everything else
TOKEN="paste_token_here"

# 3. Create a warehouse
curl -X POST http://localhost:8080/api/warehouses \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"code":"WH-BLR","name":"Bengaluru Warehouse","location":"Bengaluru, India"}'

# 4. Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"sku":"SKU-001","name":"USB-C Cable","category":"Accessories","unitPrice":4.99}'

# 5. Stock it into the warehouse
curl -X POST http://localhost:8080/api/inventory \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"productId":1,"warehouseId":1,"quantity":200,"reorderLevel":20}'

# 6. Record a stock-out
curl -X PATCH http://localhost:8080/api/inventory/1/adjust \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"change":-30}'
```

## Deploying to Render

1. Push this project to a GitHub repository.
2. In Render, create a **New Web Service** from that repo — Render will detect the `Dockerfile`
   automatically (or choose "Docker" as the environment explicitly).
3. Add a **Render MySQL** instance (or use an external MySQL provider like PlanetScale/Aiven),
   and set these environment variables on the web service:
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET` (generate with `openssl rand -base64 32`)
   - Update `spring.datasource.url` in `application.properties` to use the DB host Render gives you,
     or override it with a `SPRING_DATASOURCE_URL` environment variable.
4. Deploy. `application.properties` already reads Render's injected `PORT` variable
   (`server.port=${PORT:8080}`), so the service binds correctly without extra config.

## Project Structure

```
src/main/java/com/inventoryhub/
  config/        → SecurityConfig, DataSeeder
  security/      → JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
  controller/    → AuthController, WarehouseController, ProductController, InventoryController
  service/       → AuthService, WarehouseService, ProductService, InventoryService
  entity/        → User, Role, Warehouse, Product, InventoryItem
  repository/    → Spring Data JPA repositories
  dto/           → Request/response DTOs
  exception/     → Custom exceptions + GlobalExceptionHandler
```
