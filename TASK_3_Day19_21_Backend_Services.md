# Day 19-21: Backend Services Introduction

## Learning Objectives ✅

- [x] Understand REST API principles
- [x] Learn about HTTP methods and status codes
- [x] Study JSON data serialization
- [x] Explore Firebase capabilities
- [x] Understand authentication mechanisms

## What is a REST API?

REST (Representational State Transfer) is an architectural style for designing networked applications.

### HTTP Methods Used

| Method | Purpose | Usage |
|--------|---------|-------|
| **GET** | Retrieve data | Fetch user profile, get list |
| **POST** | Create new data | Login, signup, create post |
| **PUT** | Update existing data | Update profile, edit post |
| **DELETE** | Remove data | Delete account, delete post |
| **PATCH** | Partial update | Update one field |

### HTTP Status Codes Explained

| Code | Meaning | Example |
|------|---------|---------|
| **200** | OK - Success | Login successful |
| **201** | Created - Resource created | User account created |
| **400** | Bad Request - Invalid input | Missing email field |
| **401** | Unauthorized - Auth required | Token expired |
| **403** | Forbidden - No permission | Access denied |
| **404** | Not Found - Resource missing | User not found |
| **500** | Server Error | Database error |
| **503** | Service Unavailable | Server maintenance |

### JSON Data Format

```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "id": "123456",
    "name": "John Doe",
    "email": "john@example.com",
    "createdAt": "2024-01-01T12:00:00Z"
  }
}
```

## Backend Integration Tools

### 1. Retrofit
- **Purpose**: HTTP client library for Android
- **Why**: Makes API calls easy with annotations
- **Example**: `@POST("auth/login")`

### 2. OkHttp
- **Purpose**: HTTP communication with interceptors
- **Why**: Request/response logging, timeout handling
- **Features**: Connection pooling, GZIP compression

### 3. Gson
- **Purpose**: JSON serialization/deserialization
- **Why**: Automatic conversion between JSON and Kotlin objects
- **Usage**: `GsonConverterFactory.create()`

### 4. Firebase
- **Purpose**: Backend-as-a-Service platform
- **Services**:
  - **Authentication**: User login/signup
  - **Realtime Database**: NoSQL database
  - **Firestore**: Cloud-based document database
  - **Cloud Functions**: Serverless functions
  - **Storage**: File storage

## Authentication Types

### 1. Token-Based (JWT)
```
Login → Server returns token → Store token locally → Include in requests
```
- Most common for mobile apps
- Token sent in Authorization header
- Token expires after set time

### 2. Session-Based
```
Login → Server creates session → Server tracks session → Cookies used
```
- Common for web applications
- Less suitable for mobile

### 3. OAuth 2.0
```
Login with Google/Facebook → Third-party handles auth → App gets token
```
- Used for social login
- Third-party authentication

## Data Flow in Our App

```
User Input (Email, Password)
        ↓
Validation (Format check)
        ↓
API Call (Retrofit makes HTTP POST)
        ↓
Server (Backend processes request)
        ↓
Response (JSON with success/error)
        ↓
Parse Response (Gson deserializes JSON)
        ↓
Store Token (DataStore saves securely)
        ↓
Navigate (Go to next screen)
```

## Implemented Solutions

### ✅ Retrofit Setup
```kotlin
// Configuration
val retrofit = Retrofit.Builder()
    .baseUrl("https://api.example.com/api/v1/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient)
    .build()
```

### ✅ API Service Interface
```kotlin
interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
```

### ✅ OkHttp Logging Interceptor
```kotlin
// Logs all API calls for debugging
val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}
```

### ✅ Firebase Integration
- google-services.json configured
- Firebase plugins added to build.gradle
- Ready for authentication and database

## Best Practices Learned

1. **Always validate input** before API call
2. **Use HTTPS** for all API communications
3. **Store tokens securely** (use DataStore, not SharedPreferences)
4. **Add request timeout** to prevent hanging
5. **Log requests/responses** for debugging
6. **Handle errors gracefully** with user messages
7. **Use try-catch** around API calls
8. **Implement loading states** for UX

## Challenges and Solutions

### Challenge 1: Understanding Async Operations
- **Solution**: Use Kotlin Coroutines with lifecycleScope
- **Benefit**: Non-blocking UI, automatic cancellation

### Challenge 2: Managing Tokens Securely
- **Solution**: Use Android DataStore for encrypted storage
- **Benefit**: More secure than SharedPreferences

### Challenge 3: Error Handling
- **Solution**: Implement Result wrapper (Success/Error/Loading)
- **Benefit**: Type-safe error handling

## Testing Your API Understanding

### Question 1: What HTTP method is used for login?
**Answer**: POST (creates session/token)

### Question 2: Where is the token stored?
**Answer**: DataStore (encrypted preferences)

### Question 3: What does 401 status code mean?
**Answer**: Unauthorized (invalid credentials or expired token)

## Next Steps (Days 22-24)

- Implement full API integration
- Add all CRUD endpoints
- Implement error handling
- Add request/response logging
- Test with real API backend

## Resources Used

- Retrofit: https://square.github.io/retrofit/
- Firebase: https://firebase.google.com/
- OkHttp: https://square.github.io/okhttp/
- Coroutines: https://kotlinlang.org/docs/coroutines-overview.html
