# 🛒 My E-Commerce — Microservices Platform (v1.0)

A production-oriented **E-Commerce Microservices** architecture built with **Java 21**, **Spring Boot 4.2**, **Spring Cloud 2026**, **Apache Kafka (KRaft)**, **Nginx**, **MinIO**, **PostgreSQL**, and a **React + Vite** storefront.

---

## 🏗️ Architecture Overview

```mermaid
flowchart LR
    Client["React + Vite Frontend (:5173)"] --> Nginx["Nginx Reverse Proxy (:80)"]
    Nginx --> GW["API Gateway (:8080)\nJWT Auth · RBAC · Global CORS"]
    GW <--> Eureka["Eureka Server (:8761)"]

    GW --> Product["product-service (:8081)"]
    GW --> Order["order-service (:8082)"]
    GW --> User["user-service (:8084)"]

    Order -- "OpenFeign (lb://)" --> Product
    Order -- "order-created / order-cancelled" --> Kafka["Apache Kafka (:9092)"]
    User -- "user-password-reset-requested" --> Kafka
    Kafka --> Notif["notification-service (:8083)\nSMTP Email"]

    Product --> PDB[("product_db :5432")]
    Product --> MinIO[("MinIO S3 :9000")]
    Order --> ODB[("order_db :5433")]
    User --> UDB[("user_db :5434")]
```

---

## 🧩 Services & Ports

| Service / Component | Port | Tech / Responsibility |
|---|---|---|
| **Nginx** | `80` | Reverse proxy entry point (`50MB` media upload limit) |
| **API Gateway** | `8080` | Reactive WebFlux gateway, centralized JWT validation, `ROLE_ADMIN` guard, `X-User-*` header propagation, Global CORS |
| **Eureka Server** | `8761` | Service discovery & registry |
| **product-service** | `8081` | Product & Category CRUD, JPA Specification filtering, pagination, stock management, MinIO media upload (`product_db :5432`) |
| **order-service** | `8082` | Order creation & cancellation, OpenFeign sync stock deduction, IDOR-safe `X-User-Id` header, Kafka event producer (`order_db :5433`) |
| **notification-service** | `8083` | Kafka consumer (`order-created`, `order-cancelled`, `user-password-reset-requested`), Gmail SMTP email notifications |
| **user-service** | `8084` | Registration, Login, BCrypt hashing, JWT Access + DB-backed Refresh Token (revocation), Forgot/Reset Password (`user_db :5434`) |
| **Apache Kafka + UI** | `9092` / `8090` | Event-driven messaging (KRaft mode, no Zookeeper) + Kafka UI dashboard |
| **MinIO** | `9000` / `9001` | S3-compatible object storage for product images/videos |
| **Frontend** | `5173` | React 19 + Vite storefront, Admin Panel, Cart, JWT Inspector & Live API Inspector |

---

## ✨ Key Engineering Highlights (v1.0)

* **Database-per-Service:** Dedicated PostgreSQL instances (`product_db`, `order_db`, `user_db`) — zero shared tables.
* **Centralized Edge Security:** Stateless JWT verification and RBAC (`ROLE_USER`, `ROLE_ADMIN`) at the API Gateway (`GlobalFilter`), forwarding trusted `X-User-Id`, `X-User-Email`, and `X-User-Role` headers downstream to prevent IDOR.
* **Event-Driven Notifications:** Asynchronous order confirmation, cancellation, and password-reset flows decoupled via Apache Kafka (`3` partitions per topic).
* **Java 21 Virtual Threads & Graceful Shutdown:** Enabled across microservices (`spring.threads.virtual.enabled: true`, `server.shutdown: graceful`, `20s` drain timeout).
* **Clean Mapping & Query Performance:** MapStruct + Lombok, JPA Specifications, `@EntityGraph` + `@BatchSize(size = 20)` to avoid N+1 queries.

---

## 🚀 Quick Start

### 1. Start Shared Infrastructure (Kafka, Kafka UI, Nginx)
```bash
docker compose up -d
```

### 2. Start Per-Service Databases & MinIO
```bash
docker compose -f product-service/docker-compose.yml up -d
docker compose -f order-service/docker-compose.yml up -d
docker compose -f user-service/docker-compose.yml up -d
```

### 3. Run Backend Services (Recommended Startup Order)
1. `eureka-server` (`8761`)
2. `api-gateway` (`8080`)
3. `product-service` (`8081`), `order-service` (`8082`), `user-service` (`8084`), `notification-service` (`8083`)

> **Email notifications (`notification-service`):** Set `MAIL_USERNAME` and `MAIL_PASSWORD` (Gmail App Password) as environment variables before starting `notification-service`.

### 4. Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Open **`http://localhost:5173`** (routes through Nginx `:80` or directly to API Gateway `:8080`).

---

## 🗺️ Roadmap (v2.0)

* [ ] `payment-service` + Saga Pattern (Distributed Transactions)
* [ ] Transactional Outbox Pattern + Debezium CDC
* [ ] Redis (Caching, Rate Limiting, Idempotency)
* [ ] Observability Stack (Prometheus, Grafana, Loki, Tempo)
* [ ] Full Dockerization of all microservices
