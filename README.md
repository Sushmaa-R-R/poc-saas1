# Multi-Tenant SaaS Platform

A complete Java-based multi-tenant SaaS application built with Spring Boot, Spring Security, Spring Data JPA, PostgreSQL, and JWT authentication.

## Overview

This is an enterprise-grade SaaS platform that demonstrates best practices for multi-tenant applications with:

- **Schema-per-tenant** data isolation in PostgreSQL
- **JWT-based authentication** with tenant context
- **Role-based access control (RBAC)** with three roles: `PLATFORM_ADMIN`, `TENANT_ADMIN`, `STANDARD_USER`
- **File upload** functionality with BLOB storage (max 100MB)
- **Swagger/OpenAPI** documentation
- **Comprehensive error handling**
- **Unit and integration tests**

## Technology Stack

- **Java 17+**
- **Spring Boot 3.3.0**
- **Spring Security 6+**
- **Spring Data JPA**
- **Hibernate 6+**
- **PostgreSQL 14+**
- **JWT (JJWT)**
- **Swagger/OpenAPI 3.0**
- **JUnit 5 & Mockito** (Testing)
- **Maven**

## Project Structure

```
poc-saas/
├── src/
│   ├── main/java/com/multitenant/
│   │   ├── SaasPlatformApplication.java
│   │   ├── config/
│   │   │   └── OpenApiConfig.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── TenantController.java
│   │   │   ├── UserController.java
│   │   │   └── FileController.java
│   │   ├── dto/
│   │   │   ├── TenantDTO.java
│   │   │   ├── UserDTO.java
│   │   │   ├── FileDTO.java
│   │   │   └── AuthDTO.java
│   │   ├── entity/
│   │   │   ├── Tenant.java
│   │   │   ├── User.java
│   │   │   └── FileMetadata.java
│   │   ├── exception/
│   │   │   ├── CustomExceptions.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── repository/
│   │   │   ├── TenantRepository.java
│   │   │   ├── UserRepository.java
│   │   │   └── FileRepository.java
│   │   ├── security/
│   │   │   ├── CustomUserDetails.java
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtTokenProvider.java
│   │   │   └── SecurityConfig.java
│   │   └── service/
│   │       ├── CustomUserDetailsService.java
│   │       ├── FileService.java
│   │       ├── TenantService.java
│   │       ├── UserService.java
│   │       └── SchemaService.java
│   ├── resources/
│   │   └── application.properties
│   └── test/java/com/multitenant/
│       ├── controller/
│       │   ├── TenantControllerIntegrationTest.java
│       │   ├── UserControllerIntegrationTest.java
│       │   └── FileControllerIntegrationTest.java
│       └── service/
│           ├── TenantServiceTest.java
│           ├── UserServiceTest.java
│           └── FileServiceTest.java
└── pom.xml
```

## Features

### 1. **Tenant Management**
- Create new tenants (platform admin only)
- View tenant details
- List all tenants (platform admin only)
- Automatic schema creation per tenant
- Delete tenants with schema cleanup

### 2. **User Management**
- Create users within a tenant (tenant admin)
- View user details
- List users per tenant
- Three role types: PLATFORM_ADMIN, TENANT_ADMIN, STANDARD_USER
- Automatic tenant admin creation during tenant onboarding

### 3. **File Upload**
- Upload files up to 100MB
- Store files as BLOBs in the database
- File metadata tracking (name, size, content type, upload time)
- List user files
- Access control: users can only see their own files (PLATFORM_ADMIN can see all)

### 4. **Authentication & Authorization**
- JWT-based stateless authentication
- Tenant context embedded in JWT token
- Role-based access control
- Secure password encryption with BCrypt
- Login and registration endpoints

### 5. **Multi-Tenancy**
- Schema-per-tenant isolation
- Each tenant has a dedicated PostgreSQL schema
- Tenant context propagated through JWT
- No cross-tenant data access

### 6. **API Documentation**
- Full OpenAPI 3.0 specification
- Swagger UI for interactive testing
- Security schemes properly defined

## Prerequisites

- **Java 17 or higher**
- **Maven 3.8+**
- **PostgreSQL 14+**

## Setup & Installation

### 1. Database Setup

```bash
# Connect to PostgreSQL
psql -U postgres

# Create the main database
CREATE DATABASE saas_platform;

# Exit psql
\q
```

### 2. Update Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/saas_platform
spring.datasource.username=postgres
spring.datasource.password=your_password

jwt.secret=your-secret-key-change-this-in-production-with-minimum-256-bits
jwt.expiration=86400000
```

**Important:** Change the `jwt.secret` to a secure value (minimum 256 bits) in production.

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Login with email and password | No |
| POST | `/auth/register` | Register new user in a tenant | No |

### Tenants

| Method | Endpoint | Description | Auth | Role |
|--------|----------|-------------|------|------|
| POST | `/tenants` | Create new tenant | Yes | PLATFORM_ADMIN |
| GET | `/tenants` | List all tenants | Yes | PLATFORM_ADMIN |
| GET | `/tenants/{id}` | Get tenant by ID | Yes | - |
| GET | `/tenants/identifier/{identifier}` | Get tenant by identifier | Yes | - |
| DELETE | `/tenants/{id}` | Delete tenant | Yes | PLATFORM_ADMIN |

### Users

| Method | Endpoint | Description | Auth | Role |
|--------|----------|-------------|------|------|
| POST | `/users` | Create user in tenant | Yes | TENANT_ADMIN, STANDARD_USER |
| GET | `/users` | List all users | Yes | TENANT_ADMIN, PLATFORM_ADMIN |
| GET | `/users/{id}` | Get user by ID | Yes | - |
| GET | `/users/email/{email}` | Get user by email | Yes | - |
| GET | `/users/role/{role}` | List users by role | Yes | PLATFORM_ADMIN |
| DELETE | `/users/{id}` | Delete user | Yes | PLATFORM_ADMIN |

### Files

| Method | Endpoint | Description | Auth | Role |
|--------|----------|-------------|------|------|
| POST | `/files/upload` | Upload file | Yes | Any |
| GET | `/files/{id}` | Get file by ID | Yes | Owner, PLATFORM_ADMIN |
| GET | `/files/user/{userId}` | List user files | Yes | User, PLATFORM_ADMIN |
| GET | `/files` | List all files | Yes | PLATFORM_ADMIN |
| DELETE | `/files/{id}` | Delete file | Yes | Any |

## API Examples

### 1. Create a Tenant

```bash
curl -X POST http://localhost:8080/api/tenants \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantIdentifier": "acme-corp",
    "name": "ACME Corporation",
    "adminEmail": "admin@acme.com",
    "adminFirstName": "John",
    "adminLastName": "Smith",
    "adminPassword": "SecurePassword123!"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@acme.com",
    "password": "SecurePassword123!"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 1,
  "email": "admin@acme.com",
  "role": "TENANT_ADMIN",
  "tenantId": 1,
  "tenantIdentifier": "acme-corp"
}
```

### 3. Upload File

```bash
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -F "file=@document.pdf"
```

### 4. List User Files

```bash
curl -X GET http://localhost:8080/api/files/user/1 \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test

```bash
mvn test -Dtest=TenantServiceTest
```

### Run Integration Tests

```bash
mvn test -Dtest=*IntegrationTest
```

## Security Considerations

1. **JWT Secret:** Change the default JWT secret to a secure random value in production
2. **CORS:** Configure CORS appropriately for your frontend domain
3. **HTTPS:** Always use HTTPS in production
4. **Database:** Use encrypted connections and secure credentials
5. **Password Policy:** Implement stronger password requirements
6. **Rate Limiting:** Add rate limiting to prevent brute-force attacks
7. **Audit Logging:** Enable audit logs for all operations

## Multi-Tenancy Architecture

### Schema-per-Tenant Approach

Each tenant gets a dedicated PostgreSQL schema:
- `tenant_acme_corp` - ACME Corporation's schema
- `tenant_tech_startup` - TechStartup's schema
- etc.

This provides:
- **Data Isolation:** Each tenant's data is completely isolated
- **Security:** No possibility of cross-tenant data leaks
- **Scalability:** Easy to manage per-tenant backups
- **Compliance:** Meets regulatory requirements for data separation

### JWT Tenant Context

The tenant ID is embedded in the JWT token:
```json
{
  "sub": "1",
  "email": "user@tenant.com",
  "role": "TENANT_ADMIN",
  "tenantId": 1,
  "tenantIdentifier": "acme-corp"
}
```

This allows the application to:
- Enforce tenant context at all levels
- Prevent cross-tenant access
- Maintain audit trails

## Future Enhancements

- [ ] Implement dynamic schema routing per tenant
- [ ] Add Elasticsearch for full-text search
- [ ] Implement audit logging
- [ ] Add webhook support for events
- [ ] Implement soft deletes for users and files
- [ ] Add pagination to list endpoints
- [ ] Implement rate limiting
- [ ] Add database encryption at rest
- [ ] Implement 2FA support
- [ ] Add billing/subscription management
- [ ] Implement request signing for APIs
- [ ] Add database migration versioning

## Troubleshooting

### Issue: "No schema has been initialized"
**Solution:** Ensure PostgreSQL is running and the database is created. Check `application.properties` for correct connection details.

### Issue: "Invalid JWT token"
**Solution:** Ensure the JWT secret in `application.properties` matches the one used to generate the token.

### Issue: "Forbidden access"
**Solution:** Verify the user's role matches the required authorization level for the endpoint.

## Support & Documentation

- **API Documentation:** http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api/v3/api-docs

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contributing

Contributions are welcome! Please follow these guidelines:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## Contact

For questions or support, please contact the development team.

---

**Version:** 1.0.0  
**Last Updated:** November 18, 2025
