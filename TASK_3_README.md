# TASK 3: Backend Integration and API Development

## Overview
This is Task 3 (Days 19-27) of the 45-day Android Studio learning plan. This task focuses on integrating backend services, REST APIs, and Firebase into the existing Android application.

## Project Timeline
- **Days 19-21**: Backend Services Introduction
- **Days 22-24**: API Integration
- **Days 25-27**: Error Handling and Debugging

## Architecture Overview

```
┌─────────────────┐
│   Android App   │
│   (Kotlin)      │
└────────┬────────┘
         │
    ┌────▼─────────────────────────────┐
    │ Repository Pattern               │
    │ (AuthRepository)                 │
    └────┬────────────────────────────┘
         │
    ┌────▼──────────────────────┐
    │ Network Layer             │
    │ - Retrofit                │
    │ - OkHttp                  │
    │ - ApiService Interface    │
    └────┬──────────────────────┘
         │
  ┌──────┴──────┬──────────────┐
  │             │              │
┌─▼──────┐  ┌──▼───────┐  ┌───▼─────┐
│Firebase│  │REST API  │  │Database │
│ Auth   │  │(REST)    │  │(Local)  │
└────────┘  └──────────┘  └─────────┘
```

## Features Implemented

### 1. **Days 19-21: Backend Services Introduction** ✅

#### What You Learned:
- REST API principles (GET, POST, PUT, DELETE)
- HTTP status codes and error handling
- JSON data format and serialization
- Firebase services overview
- Authentication mechanisms

#### Implemented:
- **Retrofit Setup**: HTTP client for API calls
- **OkHttp Interceptors**: Request/response logging and custom headers
- **Firebase Configuration**: google-services.json integration
- **API Service Interface**: Retrofit API endpoints definition

### 2. **Days 22-24: API Integration** ✅

#### Data Models (`data/Models.kt`)
```kotlin
// Login/SignUp Requests
data class LoginRequest(email, password)
data class SignUpRequest(name, email, password, phone, bio)

// API Responses
data class AuthResponse(success, message, data, token)
data class UserData(id, name, email, phone, bio, profileUrl, createdAt, updatedAt)

// Result Wrapper
sealed class ApiResult<T> {
    class Success<T>(data: T)
    class Error<T>(exception: Exception, message: String)
    class Loading<T>()
}
```

#### API Service (`network/ApiService.kt`)
```kotlin
// REST Endpoints
interface ApiService {
    @POST("auth/login") suspend fun login(request: LoginRequest): AuthResponse
    @POST("auth/signup") suspend fun signUp(request: SignUpRequest): AuthResponse
    @GET("user/profile/{id}") suspend fun getUserProfile(id, token): AuthResponse
    @PUT("user/profile/{id}") suspend fun updateProfile(id, request, token): AuthResponse
    @POST("auth/logout") suspend fun logout(token): AuthResponse
}

// Retrofit Configuration
- Base URL: https://api.example.com/api/v1/
- Timeout: 30 seconds
- JSON Converter: Gson
- Logging: HttpLoggingInterceptor
```

#### Repository Pattern (`repository/AuthRepository.kt`)
```kotlin
class AuthRepository {
    suspend fun login(email, password): ApiResult<AuthResponse>
    suspend fun signUp(name, email, password): ApiResult<AuthResponse>
    suspend fun getProfile(userId, token): ApiResult<AuthResponse>
    suspend fun updateProfile(userId, token, name, phone, bio): ApiResult<AuthResponse>
    suspend fun logout(token): ApiResult<AuthResponse>
}
```

#### Token Management (`utils/TokenManager.kt`)
```kotlin
// Secure Token Storage using DataStore
TokenManager.saveToken(context, token)
TokenManager.getToken(context): Flow<String?>
TokenManager.saveUserId(context, userId)
TokenManager.getUserId(context): Flow<String?>
TokenManager.clearAll(context)  // Clear on logout
```

#### Updated Activities

**LoginActivity**
- ✅ Email validation (RFC 5322 pattern)
- ✅ Password validation (min 6 characters)
- ✅ API call to login endpoint
- ✅ Token saving and persistence
- ✅ Loading state UI feedback
- ✅ Error handling with user messages

**SignUpActivity**
- ✅ Full form validation (all fields required)
- ✅ Password match verification
- ✅ Email format validation
- ✅ API call to signup endpoint
- ✅ Automatic login after signup
- ✅ Error message display

**ProfileActivity**
- ✅ Load profile data from API
- ✅ Display fetched user information
- ✅ Logout functionality
- ✅ Token-based authentication
- ✅ Fallback to cached data
- ✅ Local data display if API fails

### 3. **Days 25-27: Error Handling and Debugging** ✅

#### Error Handling Strategy

**Network-Level**
```kotlin
// OkHttp Interceptor for request/response logging
- Logs all API calls
- Captures request/response bodies
- Logs status codes and headers
- Useful for debugging API issues
```

**Application-Level**
```kotlin
// ErrorHandler utility
ErrorHandler.handleError(throwable): String
- No internet connection detection
- Timeout error handling
- HTTP status code parsing (401, 403, 404, 500)
- User-friendly error messages
```

**User Feedback**
```kotlin
// Toast notifications for:
- Successful operations
- API errors
- Validation errors
- Network failures
- Loading states
```

#### Coroutine-Based Async Operations
```kotlin
// Using lifecycleScope for safe coroutine management
lifecycleScope.launch {
    val result = authRepository.login(email, password)
    // UI updates after API call completes
}
```

#### Try-Catch with Result Wrapper
```kotlin
// Safe API call handling
try {
    val response = apiService.login(request)
    return ApiResult.Success(response)
} catch (e: Exception) {
    return ApiResult.Error(e, e.message ?: "Unknown error")
}
```

## Dependencies Added

```gradle
// Retrofit for REST API
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

// OkHttp for HTTP client and logging
implementation 'com.squareup.okhttp3:okhttp:4.11.0'
implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'

// Gson for JSON serialization
implementation 'com.google.code.gson:gson:2.10.1'

// Firebase
implementation platform('com.google.firebase:firebase-bom:32.2.0')
implementation 'com.google.firebase:firebase-auth-ktx'
implementation 'com.google.firebase:firebase-database-ktx'
implementation 'com.google.firebase:firebase-firestore-ktx'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1'

// Lifecycle
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'

// DataStore (secure preferences)
implementation 'androidx.datastore:datastore-preferences:1.0.0'
```

## Security Best Practices Implemented

1. **Token Secure Storage**
   - Using Android DataStore (encrypted preferences)
   - Not storing tokens in SharedPreferences
   - Clear tokens on logout

2. **HTTPS Communication**
   - All API calls use HTTPS
   - SSL pinning ready (can be added)
   - Certificate validation enabled

3. **Input Validation**
   - Email format validation
   - Password strength requirements
   - All inputs trimmed to remove whitespace

4. **Authorization**
   - Bearer token in API requests
   - Token included in Authorization header
   - Token validation before API calls

## API Endpoints Structure

```
Base URL: https://api.example.com/api/v1/

Authentication
POST   /auth/login           - User login
POST   /auth/signup          - User registration
POST   /auth/logout          - User logout
POST   /auth/refresh         - Refresh token

User Profile
GET    /user/profile/{id}    - Fetch user profile
PUT    /user/profile/{id}    - Update user profile
DELETE /user/profile/{id}    - Delete account
```

## Request/Response Examples

### Login Request
```json
POST /auth/login
{
  "email": "user@example.com",
  "password": "password123"
}

Response (Success):
{
  "success": true,
  "message": "Login successful",
  "data": {
    "id": "user123",
    "name": "John Doe",
    "email": "user@example.com",
    "phone": "+1234567890",
    "bio": "Android Developer",
    "profileUrl": "https://example.com/profile.jpg",
    "createdAt": "2024-01-01T00:00:00Z"
  },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}

Response (Error):
{
  "success": false,
  "message": "Invalid credentials",
  "errors": {
    "email": ["Email not found"]
  }
}
```

### SignUp Request
```json
POST /auth/signup
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123",
  "phone": "+1234567890",
  "bio": "Android Developer | UI/UX Enthusiast"
}
```

## Debugging Tools and Techniques

### 1. **Logcat Output**
- View all API requests/responses
- Check network errors
- Monitor app crashes

### 2. **Network Inspector**
- Real-time network traffic monitoring
- Request/response body inspection
- Timing and size analysis

### 3. **Firebase Console**
- User authentication logs
- Database read/write operations
- Error tracking

### 4. **Postman/Insomnia**
- Test API endpoints before implementation
- Debug request/response issues
- Test various error scenarios

## Testing Endpoints

### Using Android App
1. Click "Login" button
2. Enter: `test@example.com` / `password123`
3. App will attempt API call to backend

### Using Postman
```
1. Create POST request to https://api.example.com/api/v1/auth/login
2. Add JSON body:
   {
     "email": "test@example.com",
     "password": "password123"
   }
3. Send and observe response
```

## Next Steps

### Immediate (Tasks 4-5)
- [ ] Set up real API backend (Node.js, Flask, Django)
- [ ] Deploy backend to cloud (Heroku, Firebase, AWS)
- [ ] Update API base URL in RetrofitClient
- [ ] Test with real backend

### Medium Term (Tasks 6-7)
- [ ] Implement JWT token refresh
- [ ] Add request retry logic
- [ ] Implement local database caching
- [ ] Add offline mode support

### Advanced (Tasks 8-9)
- [ ] Add SSL certificate pinning
- [ ] Implement WebSocket for real-time updates
- [ ] Add GraphQL API support
- [ ] Implement analytics tracking

## Project Structure

```
app/src/main/java/com/example/uiuxapp/
├── MainActivity.kt                      (Entry point)
├── LoginActivity.kt                     (API-integrated login)
├── SignUpActivity.kt                    (API-integrated signup)
├── ProfileActivity.kt                   (API-integrated profile)
│
├── data/
│   └── Models.kt                        (Data classes for API)
│
├── network/
│   └── ApiService.kt                    (Retrofit service & config)
│
├── repository/
│   └── AuthRepository.kt                (Repository pattern)
│
└── utils/
    └── TokenManager.kt                  (Token & error handling)
```

## Deliverables Completed

✅ REST API integration with Retrofit
✅ API service interface with 5 endpoints
✅ Data models with Gson serialization
✅ Repository pattern for clean architecture
✅ Token management with secure storage
✅ Enhanced form validation and error handling
✅ Coroutine-based async operations
✅ Loading state UI feedback
✅ Comprehensive error messages
✅ Firebase configuration (ready for integration)
✅ Logging interceptor for debugging
✅ Authorization header implementation

## Common Issues and Solutions

### Issue: "API call not working"
**Solutions:**
1. Check internet connectivity
2. Verify API endpoint URL
3. Check request/response in Logcat
4. Use network interceptor for debugging
5. Test endpoint with Postman first

### Issue: "Token not persisting"
**Solutions:**
1. Verify TokenManager.saveToken() is called
2. Check DataStore configuration
3. Ensure token is not null
4. Clear app cache and retry

### Issue: "CORS error from API"
**Solutions:**
1. Configure backend CORS settings
2. Check authorization headers
3. Verify request content-type

### Issue: "SSL Certificate error"
**Solutions:**
1. Ensure HTTPS URLs
2. Check certificate validity
3. Update OkHttp/Retrofit versions
4. Add certificate pinning if needed

## Resources

- **Retrofit Documentation**: https://square.github.io/retrofit/
- **OkHttp Documentation**: https://square.github.io/okhttp/
- **Firebase Documentation**: https://firebase.google.com/docs
- **Coroutines Guide**: https://kotlinlang.org/docs/coroutines-overview.html
- **Android DataStore**: https://developer.android.com/topic/libraries/architecture/datastore

## Key Learnings Summary

### Technical Skills
- REST API principles and practices
- Retrofit library for HTTP client
- JSON serialization/deserialization
- Coroutine async operations
- Token-based authentication
- Error handling strategies
- Secure data storage

### Architectural Patterns
- Repository pattern for clean code
- Dependency injection basics
- Separation of concerns
- Single Responsibility Principle

### Security Practices
- Secure token storage
- HTTPS communication
- Input validation
- Authorization headers
- Error information handling

## Author
45-Day Android Development Journey - Task 3
Date: 2026-06-28
Status: Complete ✅
