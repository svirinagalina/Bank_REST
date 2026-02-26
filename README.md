# Bank Cards Management System

A comprehensive Spring Boot REST API for managing bank cards with JWT authentication, AES-256 encryption, and role-based access control.

## Features

- JWT-based authentication and authorization
- Role-based access control (ADMIN/USER)
- AES-256 encryption for card numbers
- Card masking for secure display
- Money transfers between cards
- Transaction history tracking
- PostgreSQL database with Liquibase migrations
- OpenAPI/Swagger documentation
- Comprehensive error handling

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- Lombok
- Docker & Docker Compose
- JUnit 5

## Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Maven 3.6+

## Quick Start

### 1. Clone the repository

```bash
git clone <repository-url>
cd bank_rest
```

### 2. Start the application with Docker Compose

```bash
docker-compose up -d
```

This will start:
- PostgreSQL database on port 5432
- Spring Boot application on port 8080

### 3. Access the application

- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`

## Default Credentials

### Admin User
- Username: `admin`
- Password: `admin`

You can create additional users through the registration endpoint.

## API Endpoints

### Authentication

#### Register
```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123",
  "email": "test@example.com"
}
```

#### Login
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

Response includes JWT token:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "testuser",
  "roles": ["ROLE_USER"]
}
```

### Cards

#### Create Card (Admin only)
```bash
POST /api/cards
Authorization: Bearer <token>
Content-Type: application/json

{
  "cardNumber": "4532015112830366",
  "holderName": "John Doe",
  "expirationDate": "2026-12-31",
  "userId": 1
}
```

#### Get My Cards
```bash
GET /api/cards/my?page=0&size=20
Authorization: Bearer <token>
```

#### Get Card Balance
```bash
GET /api/cards/{id}/balance
Authorization: Bearer <token>
```

#### Block Card
```bash
PUT /api/cards/{id}/block
Authorization: Bearer <token>
```

#### Activate Card (Admin only)
```bash
PUT /api/cards/{id}/activate
Authorization: Bearer <token>
```

### Transactions

#### Transfer Money
```bash
POST /api/transactions/transfer
Authorization: Bearer <token>
Content-Type: application/json

{
  "fromCardId": 1,
  "toCardId": 2,
  "amount": 100.00,
  "description": "Payment for services"
}
```

#### Get Transaction History
```bash
GET /api/transactions/my?page=0&size=20
Authorization: Bearer <token>
```

### Users (Admin only)

#### Get All Users
```bash
GET /api/users?page=0&size=20
Authorization: Bearer <admin_token>
```

#### Create User
```bash
POST /api/users
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "email": "newuser@example.com",
  "roleNames": ["ROLE_USER"]
}
```

#### Update User Roles
```bash
PUT /api/users/{id}/roles
Authorization: Bearer <admin_token>
Content-Type: application/json

["ROLE_ADMIN", "ROLE_USER"]
```

## Testing

Run the test suite:

```bash
mvn test
```

## Database Schema

### Users
- id, username, password, email, enabled, created_at

### Roles
- id, name (ROLE_ADMIN, ROLE_USER)

### User_Roles
- user_id, role_id

### Cards
- id, encrypted_card_number, card_holder_name, expiration_date, status, balance, user_id, created_at, updated_at

### Transactions
- id, from_card_id, to_card_id, amount, status, description, transaction_date

## Security

### Password Encryption
User passwords are hashed using BCrypt before storage.

### Card Number Encryption
Card numbers are encrypted using AES-256 encryption before storage. They are decrypted only when needed and displayed in masked format (**** **** **** 1234).

### JWT Authentication
All API endpoints (except `/api/auth/**`) require a valid JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### Role-Based Access Control
- **USER**: Can manage their own cards, view balances, and perform transfers
- **ADMIN**: Full access to all operations including user management and card creation

## Card Number Validation

The system validates card numbers using the Luhn algorithm. Valid test card numbers:
- Visa: 4532015112830366
- Mastercard: 5425233430109903
- Amex: 374245455400126

## Error Handling

The API returns standardized error responses:

```json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid card number"
}
```

Common HTTP status codes:
- 200: Success
- 201: Created
- 400: Bad Request (validation errors)
- 401: Unauthorized (invalid credentials)
- 403: Forbidden (insufficient permissions)
- 404: Not Found
- 500: Internal Server Error

## Configuration

Key configuration properties in `application.yml`:

```yaml
jwt:
  secret: <your-secret-key>
  expiration: 86400000  # 24 hours

card:
  encryption:
    key: <base64-encoded-key>
```

## Development

### Run locally without Docker

1. Start PostgreSQL:
```bash
docker run -d -p 5432:5432 -e POSTGRES_DB=bankcards -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres postgres:15-alpine
```

2. Run the application:
```bash
mvn spring-boot:run
```

### Build JAR

```bash
mvn clean package
java -jar target/bank-cards-1.0.0.jar
```

## Troubleshooting

### Database connection issues
Ensure PostgreSQL is running and accessible on port 5432.

### JWT token expired
Request a new token via `/api/auth/login`.

### Card encryption errors
Verify that the encryption key in `application.yml` is a valid Base64-encoded 256-bit key.

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please open an issue on GitHub.
