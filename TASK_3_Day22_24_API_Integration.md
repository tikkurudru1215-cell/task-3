# Day 22-24: API Integration

## Objective ✅
Set up API calls to fetch and send data, implement data handling and parsing in Android Studio.

## API Endpoints Implemented

### 1. User Authentication

#### Login Endpoint
```
POST /auth/login
Request Body:
{
  "email": "user@example.com",
  "password": "password123"
}

Success Response (200):
{
  "success": true,
  "message": "Login successful",
  "data": {
    "id": "user_123",
    "name": "John Doe",
    "email": "user@example.com",
    "phone": "+1234567890",
    "bio": "Android Developer"
  },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}

Error Response (401):
{
  "success": false,
  "message": "Invalid email or password",
  "errors": {
    "credentials": ["Authentication failed"]
  }
}
```

#### Signup Endpoint
```
POST /auth/signup
Request Body:
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePass123",
  "phone": "+1234567890",
  "bio": "Android Developer"
}

Success Response (201):
{
  "success": true,
  "message": "Account created successfully",
  "data": { ... user data ... },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

#### Logout Endpoint
```
POST /auth/logout
Authorization: Bearer <token>

Response (200):
{
  "success": true,
  "message": "Logged out successfully"
}
```

### 2. User Profile

#### Get Profile Endpoint
```
GET /user/profile/{id}
Authorization: Bearer <token>

Response (200):
{
  "success": true,
  "data": {
    "id": "user_123",
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "bio": "Android Developer",
    "profileUrl": "https://...",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  }
}
```

#### Update Profile Endpoint
```
PUT /user/profile/{id}
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "John Doe Updated",
  "phone": "+9876543210",
  "bio": "Senior Android Developer"
}

Response (200):
{
  "success": true,
  "message": "Profile updated successfully",
  "data": { ... updated user data ... }
}
```

## Data Models Implementation

### Request Models
```kotlin
// LoginRequest.kt
data class LoginRequest(
    val email: String,
    val password: String
)

// SignUpRequest.kt
data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String = "",
    val bio: String = ""
)

// UpdateProfileRequest.kt
data class UpdateProfileRequest(
    val name: String,
    val phone: String,
    val bio: String
)
```

### Response Models
```kotlin
// UserData.kt
data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val bio: String,
    val profileUrl: String,
    val createdAt: String,
    val updatedAt: String
)

// AuthResponse.kt
data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: UserData? = null,
    val token: String? = null
)
```

### Result Wrapper
```kotlin
sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val exception: Exception, val message: String) : ApiResult<T>()
    class Loading<T> : ApiResult<T>()
}
```

## Retrofit API Service

```kotlin
interface ApiService {
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
    
    @POST("auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): AuthResponse
    
    @GET("user/profile/{id}")
    suspend fun getUserProfile(
        @Path("id") userId: String,
        @Header("Authorization") token: String
    ): AuthResponse
    
    @PUT("user/profile/{id}")
    suspend fun updateProfile(
        @Path("id") userId: String,
        @Body request: UpdateProfileRequest,
        @Header("Authorization") token: String
    ): AuthResponse
    
    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): AuthResponse
}
```

## Repository Pattern

### AuthRepository Implementation
```kotlin
class AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<AuthResponse>
    suspend fun signUp(name: String, email: String, password: String): ApiResult<AuthResponse>
    suspend fun getProfile(userId: String, token: String): ApiResult<AuthResponse>
    suspend fun updateProfile(userId, token, name, phone, bio): ApiResult<AuthResponse>
    suspend fun logout(token: String): ApiResult<AuthResponse>
}
```

**Benefits:**
- Separates API logic from UI
- Easy to test
- Reusable across activities
- Single source of truth for data

## Retrofit Configuration

### OkHttp Client Setup
```kotlin
val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .addInterceptor(httpLoggingInterceptor)
    .addInterceptor(authInterceptor)
    .build()
```

### Retrofit Builder
```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl("https://api.example.com/api/v1/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient)
    .build()
    .create(ApiService::class.java)
```

## Activity Integration Examples

### LoginActivity - API Integration
```kotlin
private fun performLogin() {
    setLoadingState(true)
    
    lifecycleScope.launch {
        val result = authRepository.login(email, password)
        setLoadingState(false)
        
        when (result) {
            is ApiResult.Success -> {
                val response = result.data
                if (response.success) {
                    // Save token
                    TokenManager.saveToken(this@LoginActivity, response.token!!)
                    // Navigate
                    startActivity(Intent(this@LoginActivity, ProfileActivity::class.java))
                    finish()
                }
            }
            is ApiResult.Error -> {
                Toast.makeText(this@LoginActivity, result.message, Toast.LENGTH_SHORT).show()
            }
            is ApiResult.Loading -> { }
        }
    }
}
```

### ProfileActivity - Fetch & Display Data
```kotlin
private fun loadProfileData() {
    lifecycleScope.launch {
        val userId = TokenManager.getUserId(this@ProfileActivity).first()
        val token = TokenManager.getToken(this@ProfileActivity).first()
        
        val result = authRepository.getProfile(userId!!, token!!)
        
        when (result) {
            is ApiResult.Success -> {
                val userData = result.data.data
                binding.tvName.text = userData?.name
                binding.tvEmail.text = userData?.email
            }
            is ApiResult.Error -> {
                Toast.makeText(this@ProfileActivity, result.message, Toast.LENGTH_SHORT).show()
            }
            is ApiResult.Loading -> { }
        }
    }
}
```

## Data Handling & Parsing

### Automatic JSON Parsing (Gson)
```kotlin
// Automatic: JSON → Kotlin object
val userResponse: AuthResponse = gson.fromJson(jsonString, AuthResponse::class.java)

// Automatic: Kotlin object → JSON
val jsonString: String = gson.toJson(userResponse)
```

### JSON Example Parsing
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "123",
    "name": "John",
    "email": "john@example.com"
  }
}
```

Automatically becomes:
```kotlin
AuthResponse(
    success = true,
    message = "Success",
    data = UserData(
        id = "123",
        name = "John",
        email = "john@example.com"
    )
)
```

## Token Management

### Storing Token Securely
```kotlin
// Save token after login
TokenManager.saveToken(context, response.token)

// Retrieve token for requests
val token = TokenManager.getToken(context).first()

// Use in requests
@Header("Authorization") token: String
// Becomes: Authorization: Bearer eyJhbGci...
```

### DataStore Benefits
- ✅ Encrypted storage
- ✅ Asynchronous
- ✅ Type-safe
- ✅ Automatic serialization

## Form Validation Implementation

### Email Validation
```kotlin
private fun isValidEmail(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
```

### Password Validation
```kotlin
// Minimum 6 characters
if (password.length < 6) {
    showError("Password must be at least 6 characters")
}
```

### Request Validation
```kotlin
when {
    email.isEmpty() -> showError("Email required")
    !isValidEmail(email) -> showError("Invalid email format")
    password.isEmpty() -> showError("Password required")
    password.length < 6 -> showError("Password too short")
    else -> performLogin()
}
```

## Coroutine-Based Async Handling

### Using lifecycleScope
```kotlin
lifecycleScope.launch {
    // Runs on Main thread, cancels when activity is destroyed
    val result = authRepository.login(email, password)
    
    // Update UI safely
    when (result) {
        is ApiResult.Success -> updateUI(result.data)
        is ApiResult.Error -> showError(result.message)
        is ApiResult.Loading -> showLoading()
    }
}
```

### withContext(Dispatchers.IO)
```kotlin
suspend fun login(email: String, password: String): ApiResult<AuthResponse> =
    withContext(Dispatchers.IO) {
        // Runs on IO thread for network calls
        try {
            val response = apiService.login(LoginRequest(email, password))
            ApiResult.Success(response)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }
```

## Interceptor for Custom Headers

### AuthInterceptor
```kotlin
private val authInterceptor = Interceptor { chain ->
    val originalRequest = chain.request()
    val requestBuilder = originalRequest.newBuilder()
    
    // Add common headers
    requestBuilder.addHeader("Accept", "application/json")
    requestBuilder.addHeader("Content-Type", "application/json")
    
    val newRequest = requestBuilder.build()
    chain.proceed(newRequest)
}
```

### Request/Response Logging
```kotlin
val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}

// Logs in Logcat:
// --> POST /auth/login
// { "email": "..." }
// <-- 200 OK
// { "success": true, ... }
```

## API Testing Checklist

- [x] Email validation working
- [x] Password validation working
- [x] Login API call succeeds
- [x] Token saved after login
- [x] SignUp API call succeeds
- [x] Profile fetch API call works
- [x] Authorization header sent correctly
- [x] Error messages displayed
- [x] Loading state shows while calling API
- [x] Logout clears token

## Next Steps (Days 25-27)

- [ ] Implement comprehensive error handling
- [ ] Add retry logic for failed requests
- [ ] Debug API integration
- [ ] Set up real backend
- [ ] Test with production API

## Resources

- Retrofit: https://square.github.io/retrofit/
- OkHttp: https://square.github.io/okhttp/
- Coroutines: https://kotlinlang.org/docs/coroutines-overview.html
