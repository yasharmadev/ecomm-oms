# E-commerce Order Management System (OMS)

A robust backend service for managing e-commerce orders, built with **Spring Boot 3**, **Java 21**, and **PostgreSQL**. This system focuses on financial integrity, strict state transitions, and high-concurrency handling.

---

## 🚀 Key Features

- **Strict State Machine**: Ensures orders move through logical status flows (`PENDING` → `PROCESSING` → `SHIPPED` → `DELIVERED`).
- **Financial Integrity**: Captures product prices at the moment of purchase to protect against future price changes.
- **Concurrency Control**: Uses Optimistic Locking (`@Version`) to prevent race conditions during high-traffic periods.
- **Audit Trails**: Every status change is recorded in a dedicated audit log with details on who/what triggered the change.
- **Automated Processing**: A background worker automatically advances pending orders using Spring Scheduling.
- **API Documentation**: Interactive Swagger UI for easy API exploration and testing.
- **Code Quality**: Enforced 60%+ code coverage using JaCoCo (configurable).

---

## 🛠 Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.4.3
- **Database**: PostgreSQL
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose
- **Documentation**: SpringDoc OpenAPI (Swagger)
- **Testing**: JUnit 5, Mockito, MockMvc
- **Code Coverage**: JaCoCo

---

## 🏃 Getting Started

### Prerequisites

- Docker and Docker Compose (recommended)
- Java 21 & Maven (if running locally)

### Option 1: Run with Docker Compose (Easiest)

This will spin up the application and a PostgreSQL database automatically.

```bash
docker-compose up --build -d
```
The application will be available at `http://localhost:8080`.

### Option 2: Run Locally

1. Create a PostgreSQL database named `ecommerce_oms`.
2. Update `src/main/resources/application.yml` with your credentials.
3. Run the application:

```bash
./mvnw spring-boot:run
```

---

## 📖 API Documentation

Once the application is running, you can access the interactive Swagger UI at:
👉 [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Key Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/orders` | Place a new order |
| `GET` | `/orders/{id}` | Get order details |
| `GET` | `/orders/{id}/audit` | Get order status history |
| `PATCH` | `/orders/{id}/status` | Update order status (Admin) |
| `DELETE` | `/orders/{id}` | Cancel a pending order |

---

## 🧪 Testing

The project uses JUnit 5 and Mockito for comprehensive testing.

### Run Tests
```bash
mvn test
```

### Generate Coverage Report
```bash
mvn jacoco:report
```
The report will be generated at `target/site/jacoco/index.html`.

---

## 📁 Project Structure

```text
src/main/java/com/example/ecomm/oms/
├── controller/   # REST Controllers
├── dto/          # Data Transfer Objects
├── models/       # Entity Models
├── repository/   # Data Repositories
├── service/      # Business Logic
├── job/          # Background Jobs
└── exception/    # Global Exception Handlers
```

---

## 📄 License

This project is open-source and available under the MIT License.
