# Postman Collection - Banking Client Manager API

## Overview

This Postman collection provides a comprehensive set of API requests for testing and exploring the Banking Client Manager Service API. It includes all CRUD operations and validation test scenarios.

## Collection Details

**Collection Name:** Banking Client Manager API  
**API Base URL:** `http://localhost:8080/api`  
**File:** `Banking-Client-Manager-API.postman_collection.json`

---

## Getting Started

### 1. Import the Collection

#### Method 1: Using Postman GUI
1. Open Postman
2. Click "Collections" in the left sidebar
3. Click "Import"
4. Select `Banking-Client-Manager-API.postman_collection.json`
5. Click "Import"

#### Method 2: Via Command Line
```bash
# For Postman CLI (if installed)
postman collection run "Banking-Client-Manager-API.postman_collection.json"
```

### 2. Prerequisites

- **Running Backend:** Start the application with `mvn spring-boot:run`
- **Running Database:** Start PostgreSQL container with `docker-compose up -d`
- **Port Configuration:** Ensure the backend is running on `http://localhost:8080`

---

## API Endpoints

### Base URL
```
http://localhost:8080/api
```

### Available Requests

#### 1. **Get All Clients**
```
GET /clients
```
**Description:** Retrieves a list of all clients in the system  
**Response:** 200 OK - Array of client objects

**Example Response:**
```json
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "accountType": "SAVINGS",
    "balance": 5000
  }
]
```

---

#### 2. **Get Client by ID**
```
GET /clients/{id}
```
**Description:** Retrieves a specific client by their ID  
**Parameters:**
- `id` (path parameter, required): Client ID (numeric)

**Response:** 
- 200 OK - Client object
- 404 Not Found - Client doesn't exist

**Example Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "accountType": "SAVINGS",
  "balance": 5000
}
```

---

#### 3. **Create Client**
```
POST /clients
Content-Type: application/json
```
**Description:** Creates a new client with the provided information  
**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "accountType": "SAVINGS",
  "balance": 5000
}
```

**Response:** 201 Created - Created client object with auto-generated ID

**Validation Rules:**
- `name` (string): Required, 2-100 characters
- `email` (string): Required, valid email format
- `accountType` (enum): Required, must be "SAVINGS" or "CHECKING"
- `balance` (integer): Required, minimum value 0

**Pre-configured Requests in Collection:**
- `Create Client` - Standard SAVINGS account
- `Create Client - Checking Account` - Standard CHECKING account

---

#### 4. **Update Client**
```
PUT /clients/{id}
Content-Type: application/json
```
**Description:** Updates an existing client's information  
**Parameters:**
- `id` (path parameter, required): Client ID to update

**Request Body:**
```json
{
  "name": "John Doe Updated",
  "email": "john.updated@example.com",
  "accountType": "CHECKING",
  "balance": 7500
}
```

**Response:**
- 200 OK - Updated client object
- 404 Not Found - Client doesn't exist
- 400 Bad Request - Validation error

---

#### 5. **Delete Client**
```
DELETE /clients/{id}
```
**Description:** Deletes a client from the system  
**Parameters:**
- `id` (path parameter, required): Client ID to delete

**Response:**
- 204 No Content - Successful deletion
- 404 Not Found - Client doesn't exist

---

## Request Groups

### 1. Clients (CRUD Operations)

Contains all main CRUD operations for client management:
- Get All Clients
- Get Client by ID
- Create Client
- Create Client - Checking Account
- Update Client
- Delete Client

### 2. Validation Tests

Contains requests that test error handling and validation:
- Create Client - Missing Name (400 error)
- Create Client - Invalid Email (400 error)
- Create Client - Negative Balance (400 error)
- Create Client - Name Too Short (400 error)
- Get Non-existent Client (404 error)

---

## Testing Workflow

### 1. Basic CRUD Flow
1. **Get All Clients** - See current list
2. **Create Client** - Add a new client
3. **Get Client by ID** - Retrieve the newly created client
4. **Update Client** - Modify the client's information
5. **Get All Clients** - Confirm the update
6. **Delete Client** - Remove the client
7. **Get Client by ID** - Verify the client is deleted (should return 404)

### 2. Validation Testing
1. Run each validation test request
2. Verify that 400 Bad Request is returned
3. Review the error message in the response body

### 3. Edge Cases
Test scenarios:
- Creating multiple clients
- Switching account types
- Testing with zero and large balance values
- Testing all valid combinations

---

## Response Codes

| Code | Status | Meaning |
|------|--------|---------|
| 200 | OK | Request successful, client returned |
| 201 | Created | Client successfully created |
| 204 | No Content | Client successfully deleted |
| 400 | Bad Request | Validation error in request body |
| 404 | Not Found | Client ID not found |
| 500 | Internal Server Error | Server error |

---

## Error Response Format

When a request fails, the response follows this format:

```json
{
  "message": "name: Name is required, email: Email should be valid",
  "status": 400
}
```

---

## Account Types

The API supports two account types:
- **SAVINGS** - Standard savings account
- **CHECKING** - Standard checking account

Use these exact strings (case-sensitive) in the `accountType` field.

---

## Sample Test Scenarios

### Scenario 1: Create Multiple Clients
```bash
# 1. Create SAVINGS account
POST /clients
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "accountType": "SAVINGS",
  "balance": 10000
}

# 2. Create CHECKING account
POST /clients
{
  "name": "Bob Smith",
  "email": "bob@example.com",
  "accountType": "CHECKING",
  "balance": 5000
}

# 3. Get all clients
GET /clients
```

### Scenario 2: Update and Delete
```bash
# 1. Create a client
POST /clients
{
  "name": "Charlie Brown",
  "email": "charlie@example.com",
  "accountType": "SAVINGS",
  "balance": 3000
}
# Note the returned ID (e.g., 5)

# 2. Update the client
PUT /clients/5
{
  "name": "Charlie Brown Jr",
  "email": "charlie.jr@example.com",
  "accountType": "CHECKING",
  "balance": 5000
}

# 3. Delete the client
DELETE /clients/5

# 4. Verify deletion (should return 404)
GET /clients/5
```

---

## Tips for Using the Collection

1. **Environment Variables:** Consider setting `{{base_url}}` as a Postman variable for flexibility
2. **Tests Tab:** Use Postman's Tests tab to add assertions and automate validation
3. **Pre-request Scripts:** Use pre-request scripts to generate dynamic data
4. **Collections Runner:** Run the entire collection as a test suite
5. **Documentation:** Use Postman's description fields to document your tests

---

## Troubleshooting

### Backend Not Running
**Error:** `Could not get any response`  
**Solution:** Ensure the backend is running with `mvn spring-boot:run`

### Database Connection Failed
**Error:** `Connection refused`  
**Solution:** Ensure PostgreSQL container is running with `docker-compose up -d`

### 404 Errors
**Error:** `GET /api/clients/99999` returns 404  
**Solution:** This is expected - the client doesn't exist. Use a valid client ID

### Validation Errors
**Error:** `400 Bad Request` with message about validation  
**Solution:** Check the error message and ensure all required fields are valid:
- Email must be in format: `name@domain.com`
- Name must be 2-100 characters
- Balance must be >= 0
- Account type must be SAVINGS or CHECKING

---

## Sharing with Team

### Method 1: Export Collection
1. Right-click on collection in Postman
2. Select "Export"
3. Save as `Banking-Client-Manager-API.postman_collection.json`
4. Share the file via email, Slack, or version control

### Method 2: Export as Postman Link
1. Right-click on collection
2. Select "Share"
3. Generate a shareable link
4. Share the link with team members

### Method 3: Version Control
1. Commit the `Banking-Client-Manager-API.postman_collection.json` file to the repository
2. Team members can import directly from the repository

---

## Additional Resources

- **Postman Documentation:** https://learning.postman.com/
- **API Documentation:** See `README.md` in the project root
- **Test Coverage Report:** See `TEST_COVERAGE_REPORT.md`
- **Backend Source Code:** See `src/main/java/com/banking/`

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2026-07-06 | Initial collection with CRUD and validation tests |

---

## Support

For issues or questions:
1. Check the README.md for setup instructions
2. Review the TEST_COVERAGE_REPORT.md for test details
3. Check backend logs: `tail -f console.log`
4. Verify the database is running: `docker ps`

