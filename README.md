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
- Docker & Docker Compose (for PostgreSQL database)

## Environment Variables

The application uses environment variables for configuration. These can be set via:
1. A `.env` file in the project root (for local development)
2. System environment variables
3. Docker environment variables

### Configuration Variables

| Variable | Description | Default Value |
|----------|-------------|---|
| `SERVER_PORT` | Server port | `8080` |
| `DB_URL` | Database JDBC URL | `jdbc:postgresql://localhost:5432/cs_banking_db` |
| `DB_DRIVER` | Database driver class | `org.postgresql.Driver` |
| `DB_USER` | Database username | `banking_user` |
| `DB_PASSWORD` | Database password | `banking_password` |
| `DB_NAME` | Database name | `cs_banking_db` |
| `JPA_DIALECT` | Hibernate dialect | `org.hibernate.dialect.PostgreSQLDialect` |
| `JPA_DDL_AUTO` | Hibernate DDL strategy | `update` |
| `JPA_SHOW_SQL` | Show SQL queries | `false` |

### Setup Instructions

#### 1. Configure Environment Variables

Copy the `.env.example` file to `.env`:
```bash
cp .env.example .env
```

Edit the `.env` file with your desired configuration:
```env
SERVER_PORT=8080
DB_URL=jdbc:postgresql://localhost:5432/cs_banking_db
DB_DRIVER=org.postgresql.Driver
DB_USER=banking_user
DB_PASSWORD=banking_password
DB_NAME=cs_banking_db
JPA_DIALECT=org.hibernate.dialect.PostgreSQLDialect
JPA_DDL_AUTO=update
JPA_SHOW_SQL=false
```

**Note:** The `.env` file is ignored by Git to protect sensitive credentials. Each developer should have their own `.env` file.

#### 2. Start PostgreSQL Database

Start the PostgreSQL container using Docker Compose:
```bash
docker-compose up -d
```

Verify the container is running:
```bash
docker ps
```

To stop the database:
```bash
docker-compose down
```

#### 3. Build and Run the Application

1. Navigate to the project directory:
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

The application will automatically load environment variables from the `.env` file and start on `http://localhost:8080`

#### Alternative: Running with Custom Environment Variables

If you prefer not to use a `.env` file, you can set environment variables directly:

**macOS/Linux:**
```bash
export SERVER_PORT=8080
export DB_URL=jdbc:postgresql://localhost:5432/cs_banking_db
export DB_USER=banking_user
export DB_PASSWORD=banking_password
mvn spring-boot:run
```

**Windows (Command Prompt):**
```cmd
set SERVER_PORT=8080
set DB_URL=jdbc:postgresql://localhost:5432/cs_banking_db
set DB_USER=banking_user
set DB_PASSWORD=banking_password
mvn spring-boot:run
```

**Windows (PowerShell):**
```powershell
$env:SERVER_PORT="8080"
$env:DB_URL="jdbc:postgresql://localhost:5432/cs_banking_db"
$env:DB_USER="banking_user"
$env:DB_PASSWORD="banking_password"
mvn spring-boot:run
```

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

The application uses **PostgreSQL** as the database. The database is containerized and managed using Docker Compose for easy setup and portability.

### Database Details

- **Database System**: PostgreSQL 16
- **Container Name**: `cs-banking-postgres`
- **Default Credentials**:
  - Username: `banking_user`
  - Password: `banking_password`
  - Database: `cs_banking_db`
  - Port: `5432`

### Database Persistence

Data is persisted in a Docker named volume (`postgres_data`), which means:
- Data survives container restarts
- Data is stored on your machine even when the container is stopped
- To completely remove the database, run `docker-compose down -v` (use with caution)

### Starting and Stopping the Database

**Start the database:**
```bash
docker-compose up -d
```

**Check database status:**
```bash
docker ps
```

**Stop the database:**
```bash
docker-compose stop
```

**Remove the database (including data):**
```bash
docker-compose down -v
```

### Database Initialization

Hibernate automatically creates the database schema on first startup. The `JPA_DDL_AUTO=update` setting ensures that:
- Tables are created if they don't exist
- New columns are added if you update your entity models
- Existing data is preserved (no data loss on schema updates)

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

## Troubleshooting

### Database Connection Issues

**Problem**: `Connection refused` or `Unable to connect to database`

**Solution**:
1. Verify PostgreSQL container is running: `docker ps`
2. If not running, start it: `docker-compose up -d`
3. Check database credentials in `.env` file match docker-compose.yml
4. Ensure port 5432 is not already in use: `lsof -i :5432`

### Port Already in Use

**Problem**: `Port 8080 is already in use` or `Port 5432 is already in use`

**Solution**:
1. For backend (8080): Change `SERVER_PORT` in `.env` and run on a different port
2. For database (5432): Change port mapping in `docker-compose.yml` (e.g., `"5433:5432"`) and update `DB_URL`
3. Alternatively, kill the process using the port

### Application Won't Start

**Problem**: Application fails to start or throws initialization errors

**Solution**:
1. Ensure `.env` file exists and is in the project root
2. Check that all required environment variables have valid values
3. Run `mvn clean install` to rebuild dependencies
4. Check the console output for specific error messages

### Frontend Getting 403 Error

**Problem**: Frontend can't access backend API

**Solution**:
1. Verify backend is running on the correct port (check `SERVER_PORT` in `.env`)
2. Ensure frontend and backend are not on blocked ports due to CORS
3. Check that they're on different ports (e.g., frontend: 4200, backend: 8080)
4. The API is available at `http://localhost:8080/api/clients` (adjust port if changed)

### Environment Variables Not Being Loaded

**Problem**: Hardcoded values still being used instead of environment variables

**Solution**:
1. Stop the running application
2. Ensure `.env` file is in the project root directory
3. Run `mvn clean install` to clear any cached configuration
4. Start the application again with `mvn spring-boot:run`

## Development Workflow

1. **First time setup**:
   - Copy `.env.example` to `.env`
   - Run `docker-compose up -d` to start database
   - Run `mvn clean install`
   - Run `mvn spring-boot:run`

2. **Daily development**:
   - Start database: `docker-compose up -d`
   - Run application: `mvn spring-boot:run`
   - Make code changes
   - Test with cURL or your frontend

3. **Cleanup**:
   - Stop database: `docker-compose down`
   - Or remove everything: `docker-compose down -v` (⚠️ removes data)
