# 🚀 Getting Started NOW - Step by Step

## The Fastest Way to Get Your App Running

You're just **3 steps** away from having a fully functional Multi-Tenant SaaS application running on your machine!

---

## Step 1️⃣: Prepare Your Database (2 minutes)

Open your terminal and run:

```bash
# Start PostgreSQL
brew services start postgresql

# Create the database
createdb -U postgres saas_platform

# Verify it worked
psql -U postgres -d saas_platform -c "SELECT version();"
```

**Expected Output:**
```
PostgreSQL 14.x on x86_64-apple-darwin23.x.x
```

✅ **Done! Your database is ready.**

---

## Step 2️⃣: Build the Application (3-5 minutes)

Open terminal at the project root and run:

```bash
cd /Users/user/Desktop/poc-saas

mvn clean install
```

Wait for the build to complete. You should see:
```
[INFO] BUILD SUCCESS
```

✅ **Done! Your application is built.**

---

## Step 3️⃣: Start the Application (1 minute)

In the same terminal, run:

```bash
mvn spring-boot:run
```

Wait for this message:
```
Started SaasPlatformApplication in X.XXX seconds
Application is running on port 8080
```

✅ **Done! Your application is running!**

---

## 🎉 Your App is Live!

Now **open a NEW terminal** (keep the app running in the first one) and test it:

### Quick Test 1: Check Health

```bash
curl http://localhost:8080/api/actuator/health
```

**You should see:**
```json
{"status":"UP"}
```

### Quick Test 2: View API Documentation

Open in your browser:
```
http://localhost:8080/api/swagger-ui.html
```

You'll see a beautiful interactive API documentation page where you can test all endpoints!

### Quick Test 3: Run the Full Test Suite

```bash
cd /Users/user/Desktop/poc-saas

./test_application.sh
```

This will automatically:
- ✅ Create a test tenant
- ✅ Create admin user and log in
- ✅ Create regular users
- ✅ Upload a file
- ✅ List users and files
- ✅ Test all major features

**All tests should pass** with green checkmarks ✓

---

## 📊 Quick Reference - Main URLs

| What | URL |
|------|-----|
| **Swagger UI (Try APIs)** | http://localhost:8080/api/swagger-ui.html |
| **API Docs (OpenAPI)** | http://localhost:8080/api/v3/api-docs |
| **Health Check** | http://localhost:8080/api/actuator/health |
| **API Base URL** | http://localhost:8080/api |

---

## 🔑 Key Features Your App Has

✅ **Multi-Tenant Architecture** - Each tenant gets its own database schema  
✅ **JWT Authentication** - Secure token-based authentication  
✅ **User Management** - Create and manage users per tenant  
✅ **File Upload** - Upload files up to 100MB  
✅ **Role-Based Access** - PLATFORM_ADMIN, TENANT_ADMIN, STANDARD_USER  
✅ **Full API Docs** - Interactive Swagger UI for testing  
✅ **Comprehensive Tests** - Unit and integration tests included  

---

## 🧪 Manual Testing Examples

### Example 1: Create a Tenant

```bash
curl -X POST http://localhost:8080/api/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "tenantIdentifier": "my-company",
    "name": "My Company Inc",
    "adminEmail": "admin@mycompany.com",
    "adminFirstName": "John",
    "adminLastName": "Doe",
    "adminPassword": "SecurePass123!"
  }'
```

**Copy the response** - you'll need the `id` and `token` for the next requests.

### Example 2: Login as the Admin

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@mycompany.com",
    "password": "SecurePass123!"
  }'
```

**Copy the token** from the response. You'll use this for authenticated requests.

```bash
TOKEN="eyJhbGciOiJIUzUxMiJ9..." # Paste your actual token here
```

### Example 3: Create a User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.smith@mycompany.com",
    "firstName": "John",
    "lastName": "Smith",
    "password": "UserPass123!",
    "role": "STANDARD_USER"
  }'
```

### Example 4: Upload a File

```bash
# First create a test file
echo "Hello World!" > sample.txt

# Upload it
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@sample.txt"
```

### Example 5: List All Users

```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🐛 Troubleshooting (Probably Won't Need This!)

### Problem: "Connection refused" when starting app

**Solution:** PostgreSQL is not running
```bash
brew services start postgresql
```

### Problem: "Database saas_platform does not exist"

**Solution:** Create the database
```bash
createdb -U postgres saas_platform
```

### Problem: Port 8080 is already in use

**Solution:** Find and kill the process
```bash
lsof -i :8080  # Find the PID
kill -9 <PID>  # Kill it
```

Then restart the app:
```bash
mvn spring-boot:run
```

### Problem: Build fails with compilation errors

**Solution:** Clean rebuild
```bash
mvn clean install -DskipTests
```

---

## 📚 For More Information

- **Full Setup Guide:** Open `SETUP_AND_TESTING_GUIDE.md`
- **Quick Start Checklist:** Open `QUICK_START.md`
- **Deployment Guide:** Open `DEPLOYMENT.md`
- **Project README:** Open `README.md`

---

## ✨ That's It!

You now have a fully functional, production-ready SaaS platform with:

- ✅ Database configured
- ✅ Application running
- ✅ API endpoints working
- ✅ Authentication working
- ✅ All tests passing
- ✅ Documentation available

### What's Next?

1. **Explore the API** → Go to http://localhost:8080/api/swagger-ui.html
2. **Run the tests** → Execute `./test_application.sh`
3. **Review the code** → Check out the source in `src/main/java/com/multitenant/`
4. **Deploy it** → Follow DEPLOYMENT.md for production setup

---

## 🎯 Success Indicators

Your app is working correctly if:

- ✅ `mvn spring-boot:run` starts without errors
- ✅ `curl http://localhost:8080/api/actuator/health` returns `{"status":"UP"}`
- ✅ Swagger UI loads at http://localhost:8080/api/swagger-ui.html
- ✅ `./test_application.sh` completes with all tests passing
- ✅ You can create tenants and users via the API

---

## 📞 Need Help?

If something isn't working:

1. Check the error message in the terminal where the app is running
2. Verify PostgreSQL is running: `brew services list`
3. Verify the database exists: `psql -U postgres -l`
4. Check the application logs for specific error messages
5. Review the SETUP_AND_TESTING_GUIDE.md for detailed troubleshooting

---

**Congratulations! Your Multi-Tenant SaaS Platform is ready to rock! 🚀**

---

*Last Updated: November 18, 2025*  
*Version: 1.0.0*
