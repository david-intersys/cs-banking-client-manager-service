# Banking Backend API

Spring Boot application for managing banking clients with complete CRUD operations.

## Features

- **Client Management**: Create, read, update, and delete clients
- **Data Validation**: 
  - Valid email addresses
  - Balance must be non-negative
  - Valid account types (Savings, Checking)
- **RESTful API**: Standard HTTP methods for all operations
- **Error Handling**: Comprehensive validation error messages
- **CORS Support**: Pre-configured for Angular frontend on localhost:4200

## Project Structure

```
cs-banking-client-manager-service/
├── src/
│   ├── main/
│   │   ├── java/com/banking/
│   │   │   ├── BankingBackendApplication.java
│   │   │   ├── model/
│   │   │   │   ├── Client.java
│   │   │   │   └── AccountType.java
│   │   │   ├── repository/
│   │   │   │   └── ClientRepository.java
│   │   │   ├── service/
│   │   │   │   └── ClientService.java
│   │   │   ├── controller/
│   │   │   │   └── ClientController.java
│   │   │   └── exception/
│   │   │       ├── ApiError.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

## Requirements

- Java 17 or higher
- Maven 3.6+

## Setup

1. Navigate to the backend directory:
   ```bash
   cd cs-banking-client-manager-service
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

## API Endpoints

### Get All Clients
```
GET /api/clients
```

### Get Client by ID
```
GET /api/clients/{id}
```

### Create Client
```
POST /api/clients
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "accountType": "SAVINGS",
  "balance": 5000
}
```

### Update Client
```
PUT /api/clients/{id}
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "accountType": "CHECKING",
  "balance": 7500
}
```

### Delete Client
```
DELETE /api/clients/{id}
```

## Validation Rules

- **Name**: Required, 2-100 characters
- **Email**: Required, valid email format
- **Account Type**: Required, must be SAVINGS or CHECKING
- **Balance**: Required, minimum value 0 (integer in cents)

## Database

The application uses H2 in-memory database which is automatically created on startup. No additional database setup is required.

## Error Responses

Invalid requests return 400 Bad Request with error details:

```json
{
  "message": "name: Name is required, email: Email should be valid",
  "status": 400
}
```

## Testing with cURL

```bash
# Get all clients
curl http://localhost:8080/api/clients

# Create a client
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "accountType": "CHECKING",
    "balance": 10000
  }'

# Get a specific client
curl http://localhost:8080/api/clients/1

# Update a client
curl -X PUT http://localhost:8080/api/clients/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice J",
    "email": "alice.j@example.com",
    "accountType": "SAVINGS",
    "balance": 12000
  }'

# Delete a client
curl -X DELETE http://localhost:8080/api/clients/1
```
