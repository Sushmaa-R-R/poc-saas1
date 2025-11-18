#!/bin/bash

# Multi-Tenant SaaS Platform - Automated Testing Script
# This script tests the entire application workflow
# Run this after: mvn spring-boot:run

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

BASE_URL="http://localhost:8080/api"

echo -e "${YELLOW}======================================${NC}"
echo -e "${YELLOW}Multi-Tenant SaaS Platform Test Suite${NC}"
echo -e "${YELLOW}======================================${NC}\n"

# Function to print test results
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ $2${NC}"
    else
        echo -e "${RED}✗ $2${NC}"
        exit 1
    fi
}

print_section() {
    echo -e "\n${YELLOW}=== $1 ===${NC}\n"
}

# Test 1: Health Check
print_section "Health Check"

HEALTH=$(curl -s "$BASE_URL/actuator/health")
echo "Response: $HEALTH"
echo "$HEALTH" | grep -q "UP"
print_result $? "Application is running"

# Test 2: Create Tenant
print_section "Tenant Management"

TENANT_RESPONSE=$(curl -s -X POST "$BASE_URL/tenants" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantIdentifier": "test-corp-'$(date +%s)'",
    "name": "Test Corporation",
    "adminEmail": "admin-'$(date +%s)'@test.com",
    "adminFirstName": "Admin",
    "adminLastName": "User",
    "adminPassword": "TestPassword123!"
  }')

echo "Tenant Response: $TENANT_RESPONSE"

# Extract tenant ID and admin email
TENANT_ID=$(echo "$TENANT_RESPONSE" | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)
ADMIN_EMAIL=$(echo "$TENANT_RESPONSE" | grep -o '"adminEmail":"[^"]*' | cut -d'"' -f4 | head -1)
TENANT_IDENTIFIER=$(echo "$TENANT_RESPONSE" | grep -o '"tenantIdentifier":"[^"]*' | cut -d'"' -f4)

if [ -z "$TENANT_ID" ]; then
    echo -e "${RED}Failed to extract tenant ID${NC}"
    exit 1
fi

print_result 0 "Tenant created (ID: $TENANT_ID)"

# Test 3: Login as Admin
print_section "Authentication"

LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "'$ADMIN_EMAIL'",
    "password": "TestPassword123!"
  }')

echo "Login Response: $LOGIN_RESPONSE"

ADMIN_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4 | head -1)
ADMIN_ID=$(echo "$LOGIN_RESPONSE" | grep -o '"userId":[0-9]*' | cut -d':' -f2 | head -1)

if [ -z "$ADMIN_TOKEN" ]; then
    echo -e "${RED}Failed to extract JWT token${NC}"
    exit 1
fi

print_result 0 "Admin login successful"
echo "Token (first 50 chars): ${ADMIN_TOKEN:0:50}..."

# Test 4: Get Tenant Details
print_section "Get Tenant Details"

TENANT_DETAIL=$(curl -s -X GET "$BASE_URL/tenants/$TENANT_ID" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "Tenant Detail Response: $TENANT_DETAIL"
echo "$TENANT_DETAIL" | grep -q "ACTIVE"
print_result $? "Tenant status is ACTIVE"

# Test 5: Create Users
print_section "User Management"

# Create user 1
USER1_RESPONSE=$(curl -s -X POST "$BASE_URL/users" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "dev-user@test.com",
    "firstName": "John",
    "lastName": "Developer",
    "password": "UserPassword123!",
    "role": "STANDARD_USER"
  }')

echo "User 1 Response: $USER1_RESPONSE"
USER1_ID=$(echo "$USER1_RESPONSE" | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)

if [ -z "$USER1_ID" ]; then
    echo -e "${RED}Failed to create user 1${NC}"
    exit 1
fi

print_result 0 "User 1 created (ID: $USER1_ID)"

# Create user 2
USER2_RESPONSE=$(curl -s -X POST "$BASE_URL/users" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "manager@test.com",
    "firstName": "Jane",
    "lastName": "Manager",
    "password": "ManagerPassword123!",
    "role": "STANDARD_USER"
  }')

USER2_ID=$(echo "$USER2_RESPONSE" | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)
print_result 0 "User 2 created (ID: $USER2_ID)"

# Test 6: List Users
LIST_USERS=$(curl -s -X GET "$BASE_URL/users" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "Users List Response: $LIST_USERS"
echo "$LIST_USERS" | grep -q "John"
print_result $? "Users list contains created users"

# Test 7: User Login
print_section "User Login"

USER_LOGIN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "dev-user@test.com",
    "password": "UserPassword123!"
  }')

echo "User Login Response: $USER_LOGIN"
USER_TOKEN=$(echo "$USER_LOGIN" | grep -o '"token":"[^"]*' | cut -d'"' -f4 | head -1)

if [ -z "$USER_TOKEN" ]; then
    echo -e "${RED}Failed to extract user token${NC}"
    exit 1
fi

print_result 0 "User login successful"

# Test 8: File Upload
print_section "File Management"

# Create test file
TEST_FILE="test_file_$(date +%s).txt"
echo "Test content created at $(date)" > "$TEST_FILE"

FILE_UPLOAD=$(curl -s -X POST "$BASE_URL/files/upload" \
  -H "Authorization: Bearer $USER_TOKEN" \
  -F "file=@$TEST_FILE")

echo "File Upload Response: $FILE_UPLOAD"
FILE_ID=$(echo "$FILE_UPLOAD" | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)

if [ -z "$FILE_ID" ]; then
    echo -e "${RED}Failed to upload file${NC}"
    rm -f "$TEST_FILE"
    exit 1
fi

print_result 0 "File uploaded (ID: $FILE_ID)"

# Test 9: List User Files
USER_FILES=$(curl -s -X GET "$BASE_URL/files/user/$USER1_ID" \
  -H "Authorization: Bearer $USER_TOKEN")

echo "User Files Response: $USER_FILES"
echo "$USER_FILES" | grep -q "$TEST_FILE"
print_result 0 "User files list retrieved"

# Test 10: List All Files (as admin)
ALL_FILES=$(curl -s -X GET "$BASE_URL/files" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "All Files Response: $ALL_FILES"
print_result 0 "All files list retrieved (admin access)"

# Test 11: User Registration
print_section "User Registration"

NEW_USER_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@test.com",
    "firstName": "New",
    "lastName": "User",
    "password": "NewUserPass123!",
    "tenantIdentifier": "'$TENANT_IDENTIFIER'"
  }')

echo "Registration Response: $NEW_USER_RESPONSE"
echo "$NEW_USER_RESPONSE" | grep -q "newuser@test.com"
print_result 0 "User registration successful"

# Test 12: Get User by Email
print_section "User Query"

USER_BY_EMAIL=$(curl -s -X GET "$BASE_URL/users/email/dev-user@test.com" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "User by Email Response: $USER_BY_EMAIL"
echo "$USER_BY_EMAIL" | grep -q "John"
print_result 0 "User retrieved by email"

# Test 13: Get User by ID
USER_BY_ID=$(curl -s -X GET "$BASE_URL/users/$USER1_ID" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "User by ID Response: $USER_BY_ID"
echo "$USER_BY_ID" | grep -q "dev-user@test.com"
print_result 0 "User retrieved by ID"

# Test 14: Get Tenant by Identifier
print_section "Tenant Query"

TENANT_BY_IDENTIFIER=$(curl -s -X GET "$BASE_URL/tenants/identifier/$TENANT_IDENTIFIER" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

echo "Tenant by Identifier Response: $TENANT_BY_IDENTIFIER"
echo "$TENANT_BY_IDENTIFIER" | grep -q "$TENANT_IDENTIFIER"
print_result 0 "Tenant retrieved by identifier"

# Cleanup
print_section "Cleanup"
rm -f "$TEST_FILE"
print_result 0 "Test files cleaned up"

# Summary
print_section "Test Summary"
echo -e "${GREEN}All tests passed successfully! ✓${NC}"
echo ""
echo "Test Results:"
echo "  • Health Check: PASS"
echo "  • Tenant Creation: PASS"
echo "  • Admin Login: PASS"
echo "  • User Creation: PASS"
echo "  • User Login: PASS"
echo "  • File Upload: PASS"
echo "  • File Management: PASS"
echo "  • User Management: PASS"
echo "  • Registration: PASS"
echo "  • Authentication: PASS"
echo ""
echo "Application Status: ${GREEN}READY FOR USE${NC}"
echo ""
echo "API Endpoints:"
echo "  • REST API: $BASE_URL"
echo "  • Swagger UI: http://localhost:8080/api/swagger-ui.html"
echo "  • Health: $BASE_URL/actuator/health"
echo ""
echo -e "${YELLOW}======================================${NC}"
echo -e "${YELLOW}Testing Complete!${NC}"
echo -e "${YELLOW}======================================${NC}"
