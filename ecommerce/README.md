# E-Commerce Backend System

A scalable RESTful backend for an e-commerce platform built with Spring Boot, Spring Security, JWT, and MySQL.

---

## Tech Stack

- **Java 17**
- **Spring Boot 3.2**
- **Spring Security + JWT** — stateless authentication
- **Spring Data JPA + Hibernate** — ORM and database interaction
- **MySQL** — relational database
- **Docker** — containerized deployment
- **Lombok** — boilerplate reduction
- **Maven** — build tool

---

## Project Structure

```
src/main/java/com/ecommerce/
├── EcommerceApplication.java
├── config/
│   └── SecurityConfig.java          # Spring Security + JWT filter chain
├── controller/
│   ├── AuthController.java          # Register, Login
│   ├── ProductController.java       # Product CRUD
│   ├── CartController.java          # Cart operations
│   └── OrderController.java         # Order placement and history
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── ProductRequest.java
│   │   └── CartRequest.java
│   └── response/
│       └── AuthResponse.java
├── entity/
│   ├── User.java
│   ├── Role.java                    # Enum: ROLE_USER, ROLE_ADMIN
│   ├── Product.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── OrderStatus.java             # Enum: PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   └── GlobalExceptionHandler.java  # Centralized error handling
├── repository/
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   ├── CartItemRepository.java
│   └── OrderRepository.java
├── security/
│   ├── JwtUtil.java                 # Token generation and validation
│   ├── JwtAuthFilter.java           # Per-request JWT filter
│   └── UserDetailsServiceImpl.java  # Loads user from DB
└── service/
    ├── AuthService.java
    ├── ProductService.java
    ├── CartService.java
    ├── OrderService.java
    └── impl/
        ├── AuthServiceImpl.java
        ├── ProductServiceImpl.java
        ├── CartServiceImpl.java
        └── OrderServiceImpl.java    # @Transactional order placement with stock deduction
```

---

## Setup and Installation

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+
- Docker (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/ShivRajNandan/E-Commerce-Backend-System.git
cd E-Commerce-Backend-System
```

### 2. Configure the Database

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

Application starts at: `http://localhost:8080`

---

## Docker Deployment

```bash
# Build image
docker build -t ecommerce-backend .

# Run container
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/ecommerce_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  ecommerce-backend
```

---

## API Endpoints

### Authentication — `/api/auth`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Login and receive JWT token |

**Register Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123"
}
```

**Login Request:**
```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```

**Auth Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "john@example.com",
  "role": "ROLE_USER"
}
```

---

### Products — `/api/products`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/products/all` | Public | Get all products |
| GET | `/api/products/{id}` | Public | Get product by ID |
| GET | `/api/products/search?name=` | Public | Search products by name |
| GET | `/api/products/category?category=` | Public | Filter by category |
| POST | `/api/products` | ADMIN | Create a product |
| PUT | `/api/products/{id}` | ADMIN | Update a product |
| DELETE | `/api/products/{id}` | ADMIN | Delete a product |

**Create/Update Product Request:**
```json
{
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse",
  "price": 799.00,
  "stock": 50,
  "category": "Electronics"
}
```

---

### Cart — `/api/cart`

> Requires: `Authorization: Bearer <token>` (ROLE_USER)

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/cart/add` | USER | Add item to cart |
| GET | `/api/cart` | USER | View cart |
| PUT | `/api/cart/{cartItemId}?quantity=` | USER | Update item quantity |
| DELETE | `/api/cart/{cartItemId}` | USER | Remove item from cart |
| DELETE | `/api/cart/clear` | USER | Clear entire cart |

**Add to Cart Request:**
```json
{
  "productId": 1,
  "quantity": 2
}
```

---

### Orders — `/api/orders`

> Requires: `Authorization: Bearer <token>`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/orders/place` | USER | Place order from cart |
| GET | `/api/orders` | USER | Get order history |
| GET | `/api/orders/{orderId}` | USER | Get order by ID |
| PATCH | `/api/orders/{orderId}/status?status=` | ADMIN | Update order status |

**Order Status Values:** `PLACED`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`

---

## Role-Based Access Control

| Role | Permissions |
|------|-------------|
| `ROLE_USER` | Register, Login, View products, Manage cart, Place and view orders |
| `ROLE_ADMIN` | All USER permissions + Create/Update/Delete products, Update order status |

> New users register as `ROLE_USER` by default. Admin role must be assigned directly in the database.

---

## Key Features

- **JWT Authentication** — stateless, token-based security with configurable expiration
- **Role-Based Access Control** — endpoint-level protection using Spring Security
- **Transaction Management** — `@Transactional` on order placement ensures atomic stock deduction and order creation
- **Global Exception Handling** — consistent JSON error responses across all endpoints
- **Bean Validation** — request DTOs validated with Jakarta Validation annotations
- **Optimized Queries** — custom JPA queries for category filter, name search, and order history

---

## Example Flow

1. Register → `POST /api/auth/register`
2. Login → `POST /api/auth/login` → copy the token
3. Add Authorization header: `Bearer <token>`
4. Browse products → `GET /api/products/all`
5. Add to cart → `POST /api/cart/add`
6. Place order → `POST /api/orders/place`
7. View orders → `GET /api/orders`

---

## Author

**Shiv Raj Nandan**  
GitHub: [github.com/ShivRajNandan](https://github.com/ShivRajNandan)
