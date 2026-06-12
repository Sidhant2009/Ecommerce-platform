# E-Commerce Platform - Enterprise Microservices

A production-ready e-commerce platform built with Java 21, Spring Boot 3.3, and Spring Cloud microservices architecture. **19 microservices** covering the complete e-commerce domain.

## Architecture

```
[Client] -> [API Gateway :8080]
                |-> Auth Service :8081
                |-> User Service :8082
                |-> Product Service :8083
                |-> Cart Service :8084
                |-> Order Service :8085
                |-> Payment Service :8086
                |-> Notification Service :8087
                |-> Inventory Service :8088
                |-> Wishlist Service :8089
                |-> Review Service :8090
                |-> Search Service :8091
                |-> Shipping Service :8092
                |-> Coupon Service :8093
                |-> Seller Service :8094
                |-> AI Service :8095

[Config Server :8888]  [Eureka Registry :8761]
[MySQL :3306]  [Redis :6379]  [Kafka :9092]  [Zipkin :9411]
[Prometheus :9090]  [Grafana :3001]
```

## Tech Stack

- **Java 21** with Spring Boot 3.3.5
- **Spring Cloud** 2023.0.4 (Config, Eureka, Gateway, OpenFeign)
- **Spring Security 6** with JWT (access + refresh tokens), OAuth2
- **Spring Data JPA** + Hibernate + MySQL 8
- **Apache Kafka** for event-driven messaging
- **Redis** for caching, session, JWT blacklist
- **MapStruct** for DTO mapping, Lombok
- **OpenAPI/Swagger** on every service
- **Docker** + Docker Compose
- **Prometheus** + **Grafana** + **Zipkin** for monitoring
- **JUnit 5** + Mockito + TestContainers

## Services (19 Total)

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Routes, JWT validation, CORS, rate limiting |
| Config Server | 8888 | Centralized configuration |
| Service Registry | 8761 | Netflix Eureka service discovery |
| Auth Service | 8081 | JWT auth, OAuth2, RBAC, OTP, session management |
| User Service | 8082 | User profiles, addresses, admin operations |
| Product Service | 8083 | Products, categories, variants, images, search |
| Cart Service | 8084 | Shopping cart, Redis-backed, cart merge |
| Order Service | 8085 | Order lifecycle, status workflow, Kafka events |
| Payment Service | 8086 | Stripe/Razorpay, COD, refunds, webhooks |
| Notification Service | 8087 | Email, SMS, push, Kafka-driven notifications |
| **Inventory Service** | 8088 | Stock management, low-stock alerts, audit logs |
| **Wishlist Service** | 8089 | Add/remove favorites, user wishlists |
| **Review Service** | 8090 | Reviews, ratings, moderation, summaries |
| **Search Service** | 8091 | Product search with filters, sort, pagination |
| **Shipping Service** | 8092 | Shipments, tracking, delivery status |
| **Coupon Service** | 8093 | Coupons, discounts, validation, usage tracking |
| **Seller Service** | 8094 | Seller registration, approval, management |
| **AI Service** | 8095 | AI assistant, recommendations, description generation |

## Quick Start

### Prerequisites
- Java 21+, Maven 3.9+, Docker, Docker Compose

### Build & Run
```bash
# Build all services
mvn clean package -DskipTests

# Start infrastructure
docker-compose -f docker/docker-compose.yml up -d mysql redis kafka zookeeper

# Start services individually (order matters)
cd onfig-serverc && mvn spring-boot:run &
cd service-registry && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &
# ... then business services
```

### Docker Compose (Full Stack)
```bash
docker-compose -f docker/docker-compose.yml up -d
```

## API Documentation

Each service exposes Swagger UI at:
```
http://localhost:{port}/swagger-ui.html
```

### Key API Endpoints

#### Authentication
- `POST /api/v1/auth/register` - Register
- `POST /api/v1/auth/login` - Login (JWT)
- `POST /api/v1/auth/refresh` - Refresh token

#### Products & Categories
- `GET /api/v1/products` - List products (paginated)
- `GET /api/v1/products/search` - Search with filters
- `CRUD /api/v1/categories` - Category management

#### Cart & Orders
- `GET/POST /api/v1/cart` - Shopping cart
- `POST /api/v1/orders` - Create order
- `GET /api/v1/orders/{id}/tracking` - Track order

#### Inventory
- `POST /api/v1/inventory` - Create/update inventory
- `GET /api/v1/inventory/low-stock` - Low stock alerts
- `POST /api/v1/inventory/adjust` - Stock adjustments

#### Wishlist & Reviews
- `GET/POST /api/v1/wishlist` - Manage wishlist
- `POST /api/v1/reviews` - Submit review
- `GET /api/v1/reviews/product/{id}/summary` - Rating summary

#### Coupons & Shipping
- `POST /api/v1/coupons/apply` - Apply coupon
- `POST /api/v1/shipping` - Create shipment
- `GET /api/v1/shipping/{tracking}/tracking` - Track shipment

#### Sellers & AI
- `POST /api/v1/sellers/register` - Register as seller
- `POST /api/v1/ai/chat` - AI shopping assistant
- `GET /api/v1/ai/recommendations/{userId}` - Product recommendations

## Security

- JWT-based authentication (15min access, 7-day refresh)
- Gateway-level JWT validation
- Role-based access (CUSTOMER, SELLER, ADMIN, SUPER_ADMIN, WAREHOUSE_MANAGER, DELIVERY_PARTNER)
- Account locking after failed login attempts
- Redis-backed JWT blacklist
- BCrypt password hashing

## Monitoring

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3001 (admin/admin)
- **Zipkin**: http://localhost:9411

## License

MIT# Ecommerce-platform
