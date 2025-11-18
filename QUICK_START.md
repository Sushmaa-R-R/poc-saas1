# Quick Start Checklist

## Prerequisites (5 minutes)

- [ ] Java 17+ installed
  ```bash
  java -version
  ```
  
- [ ] Maven 3.8+ installed
  ```bash
  mvn -version
  ```
  
- [ ] PostgreSQL 14+ installed and running
  ```bash
  psql --version
  brew services status postgresql
  ```

---

## Database Setup (2 minutes)

- [ ] PostgreSQL service is running
  ```bash
  brew services start postgresql
  ```
  
- [ ] Database created
  ```bash
  createdb -U postgres saas_platform
  ```
  
- [ ] Verify database exists
  ```bash
  psql -U postgres -l | grep saas_platform
  ```

---

## Application Configuration (3 minutes)

- [ ] Check `src/main/resources/application.properties`
  - [ ] Database URL is correct: `jdbc:postgresql://localhost:5432/saas_platform`
  - [ ] Database username: `postgres`
  - [ ] Database password matches your PostgreSQL password
  - [ ] JWT secret is set (generate with: `openssl rand -base64 32`)

---

## Build & Run (10 minutes)

- [ ] Clean build the project
  ```bash
  mvn clean install
  ```
  
- [ ] Start the application
  ```bash
  mvn spring-boot:run
  ```
  
- [ ] Verify application started (in new terminal)
  ```bash
  curl http://localhost:8080/api/actuator/health
  ```
  
- [ ] Access Swagger UI in browser
  ```
  http://localhost:8080/api/swagger-ui.html
  ```

---

## Quick API Test (5 minutes)

### 1. Create Tenant
```bash
curl -X POST http://localhost:8080/api/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "tenantIdentifier": "test-corp",
    "name": "Test Corp",
    "adminEmail": "admin@test.com",
    "adminFirstName": "Admin",
    "adminLastName": "User",
    "adminPassword": "Password123!"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "Password123!"
  }'
```

### 3. Use returned token for next requests
```bash
TOKEN="your_token_from_login_response"

# Create user
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@test.com",
    "firstName": "John",
    "lastName": "Doe",
    "password": "Password123!",
    "role": "STANDARD_USER"
  }'

# Upload file
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test.txt"

# List users
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN"
```

---

## Run Tests (2 minutes)

```bash
# All tests
mvn test

# Specific test
mvn test -Dtest=TenantServiceTest

# With coverage
mvn test jacoco:report
```

---

## Application is Ready! ✅

- API: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- Health Check: `http://localhost:8080/api/actuator/health`
- API Docs: `http://localhost:8080/api/v3/api-docs`

---

## Troubleshooting Quick Links

| Issue | Command |
|-------|---------|
| PostgreSQL not starting | `brew services start postgresql` |
| Port 8080 in use | `lsof -i :8080` then `kill -9 <PID>` |
| Database not found | `createdb -U postgres saas_platform` |
| Connection refused | `psql -U postgres -d saas_platform -c "SELECT 1"` |
| Build fails | `mvn clean install -DskipTests` |

---

## Need More Help?

- Full Setup Guide: `SETUP_AND_TESTING_GUIDE.md`
- API Documentation: `http://localhost:8080/api/swagger-ui.html`
- Deployment Guide: `DEPLOYMENT.md`
- Main README: `README.md`

---

**Time to get up and running: ~25 minutes** ⚡
