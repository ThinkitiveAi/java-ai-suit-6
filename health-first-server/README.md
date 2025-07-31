# Health First Server

A Spring Boot application for the Health First healthcare platform backend.

## Features

- **Provider Registration**: Secure registration with comprehensive validation
- **Provider Login**: JWT-based authentication with secure token generation (24-hour expiry)
- **Patient Registration**: HIPAA-compliant patient registration with medical data handling
- **Patient Login**: JWT-based authentication with secure token generation (30-minute expiry)
- **Password Security**: BCrypt hashing with 12 salt rounds
- **JWT Authentication**: Secure token-based authentication with configurable expiry
- **Data Validation**: Comprehensive input validation with detailed error messages
- **COPPA Compliance**: Age verification (minimum 13 years old)
- **Database**: H2 in-memory database for development
- **Testing**: Comprehensive unit and integration tests
- **Security**: Spring Security with CORS configuration and JWT filters
- **API Documentation**: RESTful API with proper HTTP status codes

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security**
- **JWT (JSON Web Tokens)**
- **H2 Database**
- **Lombok**
- **JUnit 5**
- **Mockito**

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Setup Instructions

1. **Clone the repository**

   ```bash
   git clone <repository-url>
   cd health-first-server
   ```

2. **Build the project**

   ```bash
   mvn clean install
   ```

3. **Run the application**

   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Application: http://localhost:8080/api
   - H2 Console: http://localhost:8080/api/h2-console
     - JDBC URL: `jdbc:h2:mem:healthfirstdb`
     - Username: `sa`
     - Password: `password`

## API Documentation

### Provider Registration

**Endpoint:** `POST /api/providers/register`

**Request Body:**

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "+1234567890",
  "password": "SecurePass123!",
  "specialization": "Cardiology",
  "licenseNumber": "LIC123456",
  "yearsOfExperience": 10,
  "clinicAddress": {
    "street": "123 Medical Center Dr",
    "city": "New York",
    "state": "NY",
    "zip": "10001"
  }
}
```

**Success Response (201 Created):**

```json
{
  "success": true,
  "message": "Provider registered successfully. Verification pending.",
  "provider": {
    "id": "uuid-here",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "+1234567890",
    "specialization": "Cardiology",
    "licenseNumber": "LIC123456",
    "yearsOfExperience": 10,
    "clinicAddress": {
      "street": "123 Medical Center Dr",
      "city": "New York",
      "state": "NY",
      "zip": "10001"
    },
    "verificationStatus": "PENDING",
    "active": true,
    "createdAt": "2024-01-01T10:00:00"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

**Error Response (409 Conflict):**

```json
{
  "success": false,
  "message": "Email address is already registered",
  "provider": null,
  "timestamp": "2024-01-01T10:00:00"
}
```

**Validation Error Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "firstName": "First name is required",
    "email": "Email must be a valid email address"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Provider Login

**Endpoint:** `POST /api/providers/login`

**Request Body:**

```json
{
  "email": "john.doe@example.com",
  "password": "SecurePass123!"
}
```

**Success Response (200 OK):**

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "jwt-access-token-here",
    "expiresIn": 3600000,
    "tokenType": "Bearer",
    "provider": {
      "id": "uuid-here",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "phoneNumber": "+1234567890",
      "specialization": "Cardiology",
      "licenseNumber": "LIC123456",
      "yearsOfExperience": 10,
      "clinicAddress": {
        "street": "123 Medical Center Dr",
        "city": "New York",
        "state": "NY",
        "zip": "10001"
      },
      "verificationStatus": "PENDING",
      "active": true,
      "createdAt": "2024-01-01T10:00:00"
    }
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

**Error Response (401 Unauthorized):**

```json
{
  "success": false,
  "message": "Invalid email or password",
  "data": null,
  "timestamp": "2024-01-01T10:00:00"
}
```

**Validation Error Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "email": "Email must be a valid email address",
    "password": "Password is required"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Patient Registration

**Endpoint:** `POST /api/patients/register`

**Request Body:**

```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane.smith@example.com",
  "phoneNumber": "+1234567890",
  "password": "SecurePass123!",
  "confirmPassword": "SecurePass123!",
  "dateOfBirth": "1990-05-15",
  "gender": "FEMALE",
  "address": {
    "street": "456 Main Street",
    "city": "Boston",
    "state": "MA",
    "zip": "02101"
  },
  "emergencyContact": {
    "name": "John Smith",
    "phone": "+1234567891",
    "relationship": "spouse"
  },
  "insuranceInfo": {
    "provider": "Blue Cross",
    "policyNumber": "BC123456789"
  },
  "medicalHistory": ["Hypertension", "Diabetes"]
}
```

**Success Response (201 Created):**

```json
{
  "success": true,
  "message": "Patient registered successfully. Verification email sent.",
  "data": {
    "patientId": "uuid-here",
    "email": "jane.smith@example.com",
    "phoneNumber": "+1234567890",
    "emailVerified": false,
    "phoneVerified": false
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

**Error Response (409 Conflict):**

```json
{
  "success": false,
  "message": "Email address is already registered",
  "data": null,
  "timestamp": "2024-01-01T10:00:00"
}
```

**Validation Error Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "firstName": "First name is required",
    "email": "Email must be a valid email address",
    "password": "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character",
    "isPasswordMatching": "Password and confirmation password must match",
    "dateOfBirth": "Date of birth must be in the past",
    "isAgeCompliant": "Patient must be at least 13 years old",
    "gender": "Gender is required",
    "address.zip": "ZIP code must be in valid format (e.g., 12345 or 12345-6789)",
    "emergencyContact.phone": "Emergency contact phone must be in international format"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Patient Login

**Endpoint:** `POST /api/patients/login`

**Request Body:**

```json
{
  "email": "jane.smith@example.com",
  "password": "SecurePass123!"
}
```

**Success Response (200 OK):**

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "jwt-token-here",
    "expiresIn": 1800000,
    "tokenType": "Bearer",
    "patient": {
      "id": "uuid-here",
      "firstName": "Jane",
      "lastName": "Smith",
      "email": "jane.smith@example.com",
      "phoneNumber": "+1234567890",
      "dateOfBirth": "1990-05-15",
      "gender": "FEMALE",
      "address": {
        "street": "456 Main Street",
        "city": "Boston",
        "state": "MA",
        "zip": "02101"
      },
      "emergencyContact": {
        "name": "John Smith",
        "phone": "+1234567891",
        "relationship": "spouse"
      },
      "medicalHistory": ["Hypertension", "Diabetes"],
      "insuranceInfo": {
        "provider": "Blue Cross",
        "policyNumber": "BC123456789"
      },
      "emailVerified": false,
      "phoneVerified": false,
      "active": true,
      "createdAt": "2024-01-01T10:00:00"
    }
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

**Error Response (401 Unauthorized):**

```json
{
  "success": false,
  "message": "Invalid email or password",
  "data": null,
  "timestamp": "2024-01-01T10:00:00"
}
```

**Validation Error Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "email": "Email must be a valid email address",
    "password": "Password is required"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Health Check

**Endpoint:** `GET /api/providers/health`

**Response:**

```
Provider service is running
```

**Endpoint:** `GET /api/patients/health`

**Response:**

```
Patient service is running
```

## Validation Rules

### Provider Registration

#### Required Fields

- `firstName`: 2-50 characters
- `lastName`: 2-50 characters
- `email`: Valid email format, unique
- `phoneNumber`: International format (e.g., +1234567890), unique
- `password`: 8+ chars, uppercase, lowercase, number, special char
- `specialization`: 3-100 characters
- `licenseNumber`: Alphanumeric, unique
- `clinicAddress`: All fields required

#### Optional Fields

- `yearsOfExperience`: 0-50 years

### Patient Registration

#### Required Fields

- `firstName`: 2-50 characters
- `lastName`: 2-50 characters
- `email`: Valid email format, unique
- `phoneNumber`: International format (e.g., +1234567890), unique
- `password`: 8+ chars, uppercase, lowercase, number, special char
- `confirmPassword`: Must match password
- `dateOfBirth`: Must be in the past, minimum 13 years old (COPPA compliance)
- `gender`: Must be MALE, FEMALE, OTHER, or PREFER_NOT_TO_SAY
- `address`: All fields required (street, city, state, zip)

#### Optional Fields

- `emergencyContact`: Name, phone, relationship
- `insuranceInfo`: Provider, policy number
- `medicalHistory`: Array of medical conditions

#### Age Compliance

- Minimum age: 13 years old (COPPA compliance)
- Date of birth must be in the past
- Custom validation ensures age requirements

### Password Requirements

- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one number
- At least one special character (@$!%\*?&)

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Classes

```bash
mvn test -Dtest=ProviderServiceTest
mvn test -Dtest=ProviderControllerTest
```

### Test Coverage

The application includes comprehensive tests for:

- Service layer business logic
- Controller layer API endpoints
- JWT token generation and validation
- Authentication logic and password verification
- Validation scenarios
- Error handling
- Password hashing verification
- Duplicate data scenarios

## Security Features

- **Password Hashing**: BCrypt with 12 salt rounds
- **JWT Authentication**: Secure token-based authentication with 1-hour expiry
- **Input Validation**: Comprehensive validation with sanitization
- **CORS Configuration**: Configured for cross-origin requests
- **Error Handling**: Secure error messages without sensitive data exposure
- **Session Management**: Stateless authentication with JWT tokens

## Database Schema

### Provider Table

```sql
CREATE TABLE providers (
    id UUID PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    years_of_experience INTEGER,
    clinic_street VARCHAR(200) NOT NULL,
    clinic_city VARCHAR(100) NOT NULL,
    clinic_state VARCHAR(50) NOT NULL,
    clinic_zip VARCHAR(10) NOT NULL,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Patient Table

```sql
CREATE TABLE patients (
    id UUID PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    address_street VARCHAR(200) NOT NULL,
    address_city VARCHAR(100) NOT NULL,
    address_state VARCHAR(50) NOT NULL,
    address_zip VARCHAR(10) NOT NULL,
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    emergency_contact_relationship VARCHAR(50),
    insurance_provider VARCHAR(100),
    insurance_policy_number VARCHAR(50),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE patient_medical_history (
    patient_id UUID NOT NULL,
    medical_condition VARCHAR(255) NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);
```

## Configuration

The application uses `application.yml` for configuration:

- **Database**: H2 in-memory
- **Server Port**: 8080
- **Context Path**: /api
- **JWT Secret**: Configured for development
- **Password Encoder**: BCrypt with 12 rounds

## Development

### Project Structure

```
src/
├── main/
│   ├── java/com/healthfirst/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── HealthFirstServerApplication.java
│   └── resources/
│       └── application.yml
└── test/
    └── java/com/healthfirst/
        ├── controller/
        ├── security/
        └── service/
```

### Adding New Features

1. Create entity classes in `entity/` package
2. Create DTOs in `dto/` package
3. Create repository interfaces in `repository/` package
4. Create service classes in `service/` package
5. Create controllers in `controller/` package
6. Add comprehensive tests
7. Update documentation

## Troubleshooting

### Common Issues

1. **Port Already in Use**

   - Change port in `application.yml`
   - Kill existing process: `lsof -ti:8080 | xargs kill -9`

2. **Database Connection Issues**

   - Check H2 console at http://localhost:8080/api/h2-console
   - Verify JDBC URL: `jdbc:h2:mem:healthfirstdb`

3. **Validation Errors**
   - Check request body format
   - Verify all required fields are present
   - Ensure password meets complexity requirements

## Next Steps

This is the foundation for the Health First platform. Future features will include:

1. **Patient Registration and Management**
2. **Authentication and Authorization**
3. **Appointment Scheduling**
4. **Provider Availability Management**
5. **Patient-Provider Communication**
6. **Medical Records Management**
7. **Payment Integration**
8. **Notification System**

## Contributing

1. Follow the existing code structure
2. Add comprehensive tests for new features
3. Update documentation
4. Follow validation and security best practices
5. Use meaningful commit messages
