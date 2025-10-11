# DremChat API Testing Guide - Postman

## Prerequisites
- Postman installed
- DremChat application running (default port: 8080)
- Redis server running on localhost:6379
- MongoDB running on localhost:27017

## Base URL
```
http://localhost:8080
```

## HTTP API Testing

### 1. User Registration
**Endpoint:** `POST /api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "email": "test@example.com",
    "phoneNumber": "1234567890"
}
```

**Expected Response:**
```
Status: 200 OK
Body: "User registered successfully. OTP sent to email."
```

### 2. Send OTP
**Endpoint:** `POST /api/auth/send-otp`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "userIdentifier": "test@example.com",
    "identifierType": "EMAIL"
}
```

**Expected Response:**
```
Status: 200 OK
Body: "OTP sent successfully"
```

### 3. Verify OTP & Login
**Endpoint:** `POST /api/auth/verify-otp`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "userIdentifier": "test@example.com",
    "identifierType": "EMAIL",
    "otp": "123456"
}
```

**Expected Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "user123",
    "email": "test@example.com"
}
```

## WebSocket Testing in Postman

### Setup WebSocket Connection

1. **Create New WebSocket Request**
   - Click "New" → "WebSocket Request"
   - URL: `ws://localhost:8080/ws`

2. **Connect with Authentication**
   - Add query parameter: `?token=YOUR_JWT_TOKEN`
   - Full URL: `ws://localhost:8080/ws?token=YOUR_JWT_TOKEN`

### WebSocket Message Testing

#### 1. Send Private Message
**Destination:** `/app/chat.sendMessage`

**Message Body:**
```json
{
    "sender": "user123",
    "recipient": "user456",
    "content": "Hello, this is a test message!",
    "timestamp": "2024-01-15T10:30:00Z",
    "messageType": "CHAT"
}
```

#### 2. Subscribe to Message Queue
**Subscribe to:** `/user/queue/messages`
- This receives incoming messages for the authenticated user

#### 3. Subscribe to Status Updates
**Subscribe to:** `/user/queue/status`
- This receives delivery status and error messages

## Complete Testing Flow

### Step 1: Register User
```bash
POST http://localhost:8080/api/auth/register
{
    "email": "user1@test.com",
    "phoneNumber": "1234567890"
}
```

### Step 2: Get OTP (Check Redis or logs)
For testing, you can manually set OTP in Redis:
```bash
redis-cli SET "otp:user1@test.com" "123456"
```

### Step 3: Verify OTP & Get Token
```bash
POST http://localhost:8080/api/auth/verify-otp
{
    "userIdentifier": "user1@test.com",
    "identifierType": "EMAIL",
    "otp": "123456"
}
```

### Step 4: Connect to WebSocket
- URL: `ws://localhost:8080/ws?token=YOUR_JWT_TOKEN`
- Replace `YOUR_JWT_TOKEN` with the token from Step 3

### Step 5: Test Messaging
1. Subscribe to `/user/queue/messages`
2. Subscribe to `/user/queue/status`
3. Send message to `/app/chat.sendMessage`

## Postman Collection JSON

```json
{
    "info": {
        "name": "DremChat API",
        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
    },
    "item": [
        {
            "name": "Auth",
            "item": [
                {
                    "name": "Register",
                    "request": {
                        "method": "POST",
                        "header": [
                            {
                                "key": "Content-Type",
                                "value": "application/json"
                            }
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"email\": \"{{email}}\",\n    \"phoneNumber\": \"{{phoneNumber}}\"\n}"
                        },
                        "url": {
                            "raw": "{{baseUrl}}/api/auth/register",
                            "host": ["{{baseUrl}}"],
                            "path": ["api", "auth", "register"]
                        }
                    }
                },
                {
                    "name": "Send OTP",
                    "request": {
                        "method": "POST",
                        "header": [
                            {
                                "key": "Content-Type",
                                "value": "application/json"
                            }
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"userIdentifier\": \"{{email}}\",\n    \"identifierType\": \"EMAIL\"\n}"
                        },
                        "url": {
                            "raw": "{{baseUrl}}/api/auth/send-otp",
                            "host": ["{{baseUrl}}"],
                            "path": ["api", "auth", "send-otp"]
                        }
                    }
                },
                {
                    "name": "Verify OTP",
                    "request": {
                        "method": "POST",
                        "header": [
                            {
                                "key": "Content-Type",
                                "value": "application/json"
                            }
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"userIdentifier\": \"{{email}}\",\n    \"identifierType\": \"EMAIL\",\n    \"otp\": \"{{otp}}\"\n}"
                        },
                        "url": {
                            "raw": "{{baseUrl}}/api/auth/verify-otp",
                            "host": ["{{baseUrl}}"],
                            "path": ["api", "auth", "verify-otp"]
                        }
                    }
                }
            ]
        }
    ],
    "variable": [
        {
            "key": "baseUrl",
            "value": "http://localhost:8080"
        },
        {
            "key": "email",
            "value": "test@example.com"
        },
        {
            "key": "phoneNumber",
            "value": "1234567890"
        },
        {
            "key": "otp",
            "value": "123456"
        }
    ]
}
```

## Environment Variables
Create a Postman environment with:
- `baseUrl`: `http://localhost:8080`
- `email`: `test@example.com`
- `phoneNumber`: `1234567890`
- `otp`: `123456`
- `token`: (set after login)

## Testing Tips

1. **Rate Limiting**: The API has rate limiting, so don't send too many requests quickly
2. **OTP Testing**: For development, manually set OTP in Redis or check application logs
3. **WebSocket Authentication**: Always include the JWT token in WebSocket connection
4. **Message Types**: Use "CHAT" for regular messages
5. **User Status**: Users must be online to receive messages

## Common Issues

1. **WebSocket Connection Failed**: Check if JWT token is valid and included
2. **OTP Not Found**: Ensure OTP is set in Redis or check email service configuration
3. **Rate Limited**: Wait before retrying requests
4. **User Offline**: Recipient must be connected to WebSocket to receive messages

## SockJS Testing (Alternative)
If direct WebSocket fails, try SockJS:
```
http://localhost:8080/ws/info
```

For SockJS polling:
```
http://localhost:8080/ws/{server-id}/{session-id}/xhr_streaming
```