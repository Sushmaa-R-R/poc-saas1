# Complete Setup and Testing Guide

## Quick Start Summary

This guide will walk you through setting up and running the Multi-Tenant SaaS Platform on your local machine step by step.

---

## Part 1: Prerequisites Verification

### Step 1.1: Verify Java Installation

```bash
java -version
javac -version
```

**Expected Output:**
- Java version 17 or higher
- Example: `openjdk 17.0.x` or `OpenJDK Runtime Environment 17.0.x`

**If not installed:**
- macOS: `brew install openjdk@17`
- Linux: `sudo apt-get install openjdk-17-jdk`
- Or download from [java.com](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)

### Step 1.2: Verify Maven Installation

```bash
mvn -version
```

**Expected Output:**
- Apache Maven 3.8.0 or higher
- Example: `Apache Maven 3.9.x`

**If not installed:**
- macOS: `brew install maven`
- Linux: `sudo apt-get install maven`
- Or download from [maven.apache.org](https://maven.apache.org/download.cgi)

### Step 1.3: Verify PostgreSQL Installation

```bash
psql --version
```

**Expected Output:**
- PostgreSQL version 14 or higher
- Example: `psql (PostgreSQL) 14.x`

**If not installed:**
- macOS: `brew install postgresql`
- Linux: `sudo apt-get install postgresql postgresql-contrib`
- Or download from [postgresql.org](https://www.postgresql.org/download/)

### Step 1.4: Start PostgreSQL Service

```bash
# macOS with Homebrew
brew services start postgresql

# Linux (Ubuntu/Debian)
sudo systemctl start postgresql

# Or manually start
pg_ctl -D /usr/local/var/postgres start
```

**Verify PostgreSQL is running:**
```bash
psql --version
```

---

## Part 2: Database Setup

### Step 2.1: Create the Main Database

```bash
# Connect to PostgreSQL as superuser
psql -U postgres

# Once in the psql prompt, create the database
CREATE DATABASE saas_platform;

# Verify creation
\l

# Exit psql
\q
```

**Alternative (single command):**
```bash
createdb -U postgres saas_platform
```

### Step 2.2: Verify Database Created

```bash
psql -U postgres -d saas_platform -c "\l"
```

You should see `saas_platform` in the list.

---

## Part 3: Configure the Application

### Step 3.1: Update Application Properties

Edit: `src/main/resources/application.properties`

**Current values:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/saas_platform
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**Modify to match your PostgreSQL setup:**

```bash
# Example if your PostgreSQL password is different:
spring.datasource.password=your_actual_password
```

### Step 3.2: Generate a Secure JWT Secret

Replace the JWT secret with a secure value:

```bash
# Generate a random 256-bit secret (macOS/Linux)
openssl rand -base64 32

# Output example:
# aBcDeFgHiJkLmNoPqRsT+uVwXyZ0123456=
```

Update `application.properties`:
```properties
jwt.secret=your_generated_secure_key_here
jwt.expiration=86400000
```

### Step 3.3: Verify Configuration File

```bash
cat src/main/resources/application.properties
```

Ensure all database credentials are correct.

---

## Part 4: Build the Application

### Step 4.1: Clean Build

```bash
cd /Users/user/Desktop/poc-saas

mvn clean install
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
[INFO] Finished at: ...
```

### Step 4.2: Verify Build Artifacts

```bash
ls -la target/
```

You should see:
- `saas-platform-1.0.0.jar`
- `saas-platform-1.0.0.war` (if configured)

### Troubleshooting Build Issues

**If compilation fails:**

1. **Check Java version:**
   ```bash
   java -version  # Must be 17+
   ```

2. **Clear Maven cache:**
   ```bash
   rm -rf ~/.m2/repository
   mvn clean install
   ```

3. **Verify all dependencies:**
   ```bash
   mvn dependency:tree
   ```

---

## Part 5: Start the Application

### Step 5.1: Run the Application

```bash
cd /Users/user/Desktop/poc-saas

mvn spring-boot:run
```

**Expected Output:**
```
[INFO] Attaching debugger to process...
[INFO] Started SaasPlatformApplication in X.XXX seconds
[INFO] Application is running on port 8080
```

### Step 5.2: Verify Application Started

**Open a new terminal and test:**

```bash
curl -s http://localhost:8080/api/actuator/health | json_pp
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

### Step 5.3: Access Swagger UI

Open in your browser:
```
http://localhost:8080/api/swagger-ui.html
```

You should see the interactive API documentation.

---

## Part 6: Complete Testing Guide

### Step 6.1: Initialize a Tenant

First, you need a PLATFORM_ADMIN to create tenants. For testing, we'll use a curl command.

**Note:** The application uses JWT tokens. For this initial setup, we're testing without auth to verify endpoints work. In production, you'd need proper authentication setup.

#### Create a Tenant

```bash
curl -X POST http://localhost:8080/api/tenants \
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

**Expected Response:**
```json
{
  "id": 1,
  "tenantIdentifier": "acme-corp",
  "name": "ACME Corporation",
  "status": "ACTIVE",
  "createdAt": "2025-11-18T10:30:00",
  "updatedAt": "2025-11-18T10:30:00"
}
```

### Step 6.2: User Login

Using the credentials from tenant creation:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@acme.com",
    "password": "SecurePassword123!"
  }'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbkBhY21lLmNvbSIsImV4cCI6MTcwMDMyMzIwMCwiaWF0IjoxNzAwMjM2ODAwLCJyb2xlIjoiVEVOQU5UX0FETUluIiwidGVuYW50SWQiOjEsInRlbmFudElkZW50aWZpZXIiOiJhY21lLWNvcnAifQ...",
  "userId": 1,
  "email": "admin@acme.com",
  "role": "TENANT_ADMIN",
  "tenantId": 1,
  "tenantIdentifier": "acme-corp"
}
```

**Save the token** for the next steps:
```bash
TOKEN="eyJhbGciOiJIUzUxMiJ9..." # Paste your token here
```

### Step 6.3: Create a User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@acme.com",
    "firstName": "Jane",
    "lastName": "Doe",
    "password": "UserPassword123!",
    "role": "STANDARD_USER"
  }'
```

**Expected Response:**
```json
{
  "id": 2,
  "email": "user@acme.com",
  "firstName": "Jane",
  "lastName": "Doe",
  "role": "STANDARD_USER",
  "status": "ACTIVE",
  "createdAt": "2025-11-18T10:35:00"
}
```

### Step 6.4: List All Users in Tenant

```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN"
```

**Expected Response:** Array of users in the tenant

### Step 6.5: Upload a File

```bash
# Create a test file
echo "This is a test file" > test.txt

# Upload it
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test.txt"
```

**Expected Response:**
```json
{
  "id": 1,
  "fileName": "test.txt",
  "fileSize": 19,
  "contentType": "text/plain",
  "uploadedAt": "2025-11-18T10:40:00"
}
```

### Step 6.6: List User's Files

```bash
curl -X GET http://localhost:8080/api/files/user/2 \
  -H "Authorization: Bearer $TOKEN"
```

**Expected Response:** Array of files uploaded by the user

### Step 6.7: Get Tenant Details

```bash
curl -X GET http://localhost:8080/api/tenants/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Part 7: Run Unit and Integration Tests

### Step 7.1: Run All Tests

```bash
cd /Users/user/Desktop/poc-saas

mvn test
```

**Expected Output:**
```
[INFO] Tests run: XX, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Step 7.2: Run Specific Test Suite

```bash
# Test tenant service
mvn test -Dtest=TenantServiceTest

# Test user service
mvn test -Dtest=UserServiceTest

# Test file service
mvn test -Dtest=FileServiceTest
```

### Step 7.3: Run Integration Tests

```bash
# Test tenant controller
mvn test -Dtest=TenantControllerIntegrationTest

# Test user controller
mvn test -Dtest=UserControllerIntegrationTest

# Test file controller
mvn test -Dtest=FileControllerIntegrationTest
```

### Step 7.4: View Test Results

```bash
# Generate test report
mvn test site

# View detailed report
open target/site/surefire-report.html
```

---

## Part 8: Verify Application with Real Workflow

### Complete End-to-End Test Scenario

This test walks through a complete user journey:

#### 1. **Create Tenant (Simulated as PLATFORM_ADMIN)**

```bash
echo "=== Step 1: Creating Tenant ===" 
curl -X POST http://localhost:8080/api/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "tenantIdentifier": "tech-startup",
    "name": "Tech Startup Inc",
    "adminEmail": "admin@techstartup.com",
    "adminFirstName": "Bob",
    "adminLastName": "Johnson",
    "adminPassword": "AdminPass123!"
  }' | json_pp
```

#### 2. **Tenant Admin Logs In**

```bash
echo "=== Step 2: Admin Login ==="
ADMIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@techstartup.com",
    "password": "AdminPass123!"
  }')

echo $ADMIN_RESPONSE | json_pp

# Extract token
ADMIN_TOKEN=$(echo $ADMIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo "Admin Token: $ADMIN_TOKEN"
```

#### 3. **Admin Creates Users**

```bash
echo "=== Step 3: Creating Users ==="

# Developer user
curl -s -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "dev@techstartup.com",
    "firstName": "Alice",
    "lastName": "Engineer",
    "password": "DevPass123!",
    "role": "STANDARD_USER"
  }' | json_pp

# Manager user
curl -s -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "manager@techstartup.com",
    "firstName": "Charlie",
    "lastName": "Manager",
    "password": "ManagerPass123!",
    "role": "STANDARD_USER"
  }' | json_pp
```

#### 4. **User Logs In and Uploads Files**

```bash
echo "=== Step 4: User Login and File Upload ==="

# User login
USER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "dev@techstartup.com",
    "password": "DevPass123!"
  }')

USER_TOKEN=$(echo $USER_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
USER_ID=$(echo $USER_RESPONSE | grep -o '"userId":[0-9]*' | cut -d':' -f2)

echo "User Token: $USER_TOKEN"
echo "User ID: $USER_ID"

# Create and upload file
echo "Project Documentation v1.0" > project_doc.txt

curl -s -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer $USER_TOKEN" \
  -F "file=@project_doc.txt" | json_pp
```

#### 5. **View User's Files**

```bash
echo "=== Step 5: Viewing User Files ==="

curl -s -X GET "http://localhost:8080/api/files/user/$USER_ID" \
  -H "Authorization: Bearer $USER_TOKEN" | json_pp
```

#### 6. **View Tenant Information**

```bash
echo "=== Step 6: Viewing Tenant Info ==="

curl -s -X GET http://localhost:8080/api/tenants/1 \
  -H "Authorization: Bearer $ADMIN_TOKEN" | json_pp
```

#### 7. **List All Users in Tenant**

```bash
echo "=== Step 7: Listing All Tenant Users ==="

curl -s -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN" | json_pp
```

---

## Part 9: Monitor Application Health

### Step 9.1: Check Application Health

```bash
curl http://localhost:8080/api/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

### Step 9.2: View Application Info

```bash
curl http://localhost:8080/api/actuator/info
```

### Step 9.3: Check Database Connection

```bash
# In a new terminal, connect to the database
psql -U postgres -d saas_platform -c "SELECT version();"
```

### Step 9.4: View Application Logs

The logs are printed to the terminal where you ran `mvn spring-boot:run`:

```
com.multitenant.SaasPlatformApplication       : Starting SaasPlatformApplication
com.multitenant.SaasPlatformApplication       : The following profiles are active: default
com.multitenant.security.JwtTokenProvider    : Validating JWT token
com.multitenant.service.TenantService        : Creating tenant: tech-startup
```

---

## Part 10: Troubleshooting Common Issues

### Issue 1: PostgreSQL Connection Refused

**Error:** `org.postgresql.util.PSQLException: Connection to localhost:5432 refused`

**Solution:**
```bash
# Check if PostgreSQL is running
pg_isready -h localhost -p 5432

# Start PostgreSQL
brew services start postgresql

# Verify connection
psql -U postgres -d saas_platform -c "\l"
```

### Issue 2: Database Does Not Exist

**Error:** `FATAL: database "saas_platform" does not exist`

**Solution:**
```bash
# Create the database
createdb -U postgres saas_platform

# Verify
psql -U postgres -l | grep saas_platform
```

### Issue 3: Authentication Failed

**Error:** `FATAL: Ident authentication failed for user "postgres"`

**Solution:**
```bash
# Edit PostgreSQL config (macOS)
nano /usr/local/var/postgres/postgresql.conf

# Change: local   all             all                                     ident
# To:     local   all             all                                     trust

# Restart PostgreSQL
brew services restart postgresql
```

### Issue 4: Port 8080 Already in Use

**Error:** `Web server failed to start. Port 8080 is already in use`

**Solution:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or use a different port in application.properties:
# server.port=8081
```

### Issue 5: JWT Token Expired

**Error:** `Invalid JWT token` or `Token has expired`

**Solution:**
```bash
# Token expires after 24 hours (86400000 ms)
# Log in again to get a new token

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@techstartup.com",
    "password": "AdminPass123!"
  }'
```

### Issue 6: Compilation Errors

**Error:** `The method and() has been deprecated`

**Solution:**
This is a deprecation warning in Spring Security 6. The application will still compile and run, but we recommend updating SecurityConfig.java to use the new API syntax in future versions.

---

## Part 11: Performance Optimization

### Monitor Memory Usage

```bash
# While application is running, in a new terminal:
jps -l

# Check memory usage
jstat -gc <process_id> 1000
```

### Adjust JVM Heap Size (if needed)

```bash
# Default: 1GB
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx2g -Xms512m"
```

---

## Part 12: Next Steps & Production Deployment

### Local Development Checklist

- [x] Java 17+ installed and configured
- [x] Maven 3.8+ installed
- [x] PostgreSQL 14+ running
- [x] Database created: `saas_platform`
- [x] Application configured
- [x] Application builds successfully
- [x] Application starts without errors
- [x] API endpoints respond correctly
- [x] Tests pass successfully

### Production Deployment Options

#### Option A: Docker Deployment
```bash
mvn clean package
docker build -t saas-platform:1.0.0 .
docker run -p 8080:8080 saas-platform:1.0.0
```

#### Option B: Docker Compose Deployment
```bash
docker-compose up -d
```

#### Option C: Cloud Deployment (AWS, Google Cloud, Azure)
See DEPLOYMENT.md for detailed instructions

---

## Frequently Asked Questions (FAQ)

**Q: Can I use MySQL instead of PostgreSQL?**
A: Yes, modify the `pom.xml` dependency and update `application.properties` with MySQL dialect.

**Q: How do I change the application port?**
A: Edit `src/main/resources/application.properties` and change `server.port=8080` to your desired port.

**Q: How do I enable HTTPS?**
A: Generate a keystore and configure in `application.properties`:
```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
server.ssl.key-store-type=PKCS12
```

**Q: What's the default admin credentials?**
A: There is no default admin. You create the first tenant with admin credentials during tenant creation.

**Q: How long are JWT tokens valid?**
A: By default, 24 hours (86400000 ms). Modify `jwt.expiration` in `application.properties`.

---

## Support Resources

- **API Documentation:** http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api/v3/api-docs
- **Health Check:** http://localhost:8080/api/actuator/health
- **README:** `README.md` in project root
- **Deployment Guide:** `DEPLOYMENT.md` in project root

---

## Summary

You now have a complete, running Multi-Tenant SaaS application with:
- ✅ PostgreSQL database configured
- ✅ JWT authentication working
- ✅ Tenant and user management
- ✅ File upload functionality
- ✅ Role-based access control
- ✅ Full API documentation via Swagger

**Happy coding!** 🚀

---

**Last Updated:** November 18, 2025  
**Version:** 1.0.0
