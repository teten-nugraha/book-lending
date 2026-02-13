# DemandLane Service - Backend API

A Spring Boot backend service for the DemandLane library management system.

## 🚀 Tech Stack

- **Framework**: Spring Boot 3.5.7
- **Database**: PostgreSQL
- **Authentication**: Spring Security + JWT Token
- **Rule Engine**: Easy Rules (YAML based configuration)
- **Monitoring**: Micrometer (Prometheus)
- **API Documentation**: Swagger/OpenAPI
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose
- **Supporting Technologies**:
  - Spring Data JPA for ORM
  - Spring Validation for data validation
  - Mapstruct for object mapping
  - Lombok to reduce boilerplate code

## 📁 Project Structure

```
demandlane-service/
├── src/main/java/com/teten/demandlane/service/
│   ├── configuration/           # Spring configuration classes
│   ├── controller/              # REST API controllers
│   ├── dto/                     # Data Transfer Objects
│   ├── exceptions/              # Exception handling
│   ├── model/                   # Data models/entities (User, Book, Loan)
│   ├── repository/              # Spring Data JPA repositories
│   ├── security/                # Security components & JWT
│   ├── service/                 # Business logic services (BorrowService, BookService, etc.)
│   └── CoreServiceApplication.java # Main application class
├── src/main/resources/
│   ├── application.yml          # Application configuration & Rules
│   └── messages/                # Internationalization messages
├── docker-compose.yml           # Docker Compose configuration
├── Dockerfile                   # Docker image configuration
└── pom.xml                      # Maven project configuration
```

## 🎯 API Features

### 🔐 Authentication Endpoints
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login with JWT token generation

### 📚 Library Operations (User)
- `POST /api/loans/borrow` - Borrow a book (Subject to business rules)
- `POST /api/loans/return` - Return a book

### 🛠️ Administration (Admin Only)
- `POST /api/admin/books` - Create new book
- `PUT /api/admin/books/{id}` - Update book details
- `DELETE /api/admin/books/{id}` - Delete book
- `GET /api/admin/books` - List all books
- `GET /api/admin/books/{id}` - Get book details

## 🛠️ Development & Deployment

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### Option 1: Local Development (Manual)

1. **Start PostgreSQL database**:
   Ensure your database is running on `localhost:5432` with database name `demandlane`.

2. **Build and run the application**:
```bash
mvn clean install
mvn spring-boot:run
```

3. **Access the application**:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Option 2: Run with Docker Compose (Recommended)

This method runs both the Application and PostgreSQL database in containers.

1. **Build and Start Containers**:
```bash
docker compose up -d --build
```
This command will:
- Build the Spring Boot application image using the `Dockerfile` (Java 17).
- Pull the PostgreSQL 15 Alpine image.
- Create a network for communication.
- Start the database and wait for it to be healthy.
- Start the application connected to the containerized database.

2. **Check Logs**:
```bash
docker compose logs -f
```

3. **Stop Containers**:
```bash
docker compose down
```
*Note: Database data is persisted in a docker volume `postgres_data`.*

### Configuration & Business Rules

You can configure the borrowing rules directly in `src/main/resources/application.yml` without changing code:

```yaml
library:
  rules:
    maxLoans: 3
    loanDurationDays: 14
    borrow-rule: |
      name: "Borrow Rule"
      description: "Validate borrowing eligibility"
      priority: 1
      condition: "availableCopies > 0 && activeLoans < maxLoans && overdueLoans == 0"
      actions:
        - "ctx.approved = true"
```

## 📊 Monitoring

Metrics are exposed via Micrometer for Prometheus/Grafana:
- `library.borrow.success`: Counter for successful borrows
- `library.borrow.failed`: Counter for failed borrows
- `library.return.success`: Counter for successful returns
- `library.return.failed`: Counter for failed returns

## 🔒 Security

- JWT-based authentication
- Password hashing with BCrypt
- Role-based access control (USER, ADMIN)

## 📊 Database Schema

- **User**: System users with roles
- **Book**: Library inventory with available copies tracking
- **Loan**: Records of book borrowings, due dates, and returns

## 📝 License

This project is licensed under Apache 2.0.
