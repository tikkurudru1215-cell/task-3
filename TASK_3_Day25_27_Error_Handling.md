# Day 25-27: Error Handling and Debugging

## Objective ✅
Implement error handling for API requests and debug any issues with data integration.

## Error Types and Handling

### 1. Network Errors

#### No Internet Connection
```kotlin
Exception: Unable to resolve host...
Detection: throwable.message?.contains("Unable to resolve host")
Handling: Show user-friendly message "No internet connection"
Solution: Ask user to check connection settings
```

#### Request Timeout
```kotlin
Exception: SocketTimeoutException
Detection: throwable.message?.contains("timeout")
Handling: "Request timed out. Please try again."
Solution: Increase timeout or retry automatically
```

#### Connection Lost
```kotlin
Exception: ConnectException
Detection: During ongoing request
Handling: "Connection lost. Please try again."
Solution: Implement retry logic
```

### 2. HTTP Status Code Errors

#### 400 - Bad Request
```
Cause: Invalid input parameters
Example: Missing required field
Handling: Show validation error to user
```

#### 401 - Unauthorized
```
Cause: Invalid credentials or expired token
Example: Wrong password, expired session
Handling: "Invalid credentials. Please try again."
Action: Clear stored token, redirect to login
```

#### 403 - Forbidden
```
Cause: User lacks permission
Example: Trying to access another user's data
Handling: "Access denied. You don't have permission."
```

#### 404 - Not Found
```
Cause: Resource doesn't exist
Example: User not found
Handling: "Resource not found."
```

#### 500 - Server Error
```
Cause: Backend error
Example: Database connection failed
Handling: "Server error. Please try again later."
Action: Implement retry after delay
```

### 3. Parsing Errors

#### JSON Deserialization Error
```kotlin
Exception: JsonSyntaxException
Cause: Invalid JSON format from server
Handling: Log error, show generic message
Solution: Check API response format
```

#### Missing Fields
```kotlin
Exception: IllegalArgumentException
Cause: Required field missing in response
Handling: Validate response before use
Solution: Update data model or API
```

## Error Handling Implementation

### ErrorHandler Utility
```kotlin
object ErrorHandler {
    fun handleError(throwable: Throwable): String {
        return when {
            throwable.message?.contains("Unable to resolve host") == true -> 
                "No internet connection. Please check your connection."
            throwable.message?.contains("timeout") == true ->
                "Request timeout. Please try again."
            throwable.message?.contains("401") == true ->
                "Unauthorized. Please login again."
            throwable.message?.contains("403") == true ->
                "Access forbidden. You don't have permission."
            throwable.message?.contains("404") == true ->
                "Resource not found."
            throwable.message?.contains("500") == true ->
                "Server error. Please try again later."
            else -> throwable.message ?: "An unknown error occurred"
        }
    }
}
```

### Try-Catch in Repository
```kotlin
suspend fun login(email: String, password: String): ApiResult<AuthResponse> =
    withContext(Dispatchers.IO) {
        try {
            val request = LoginRequest(email, password)
            val response = apiService.login(request)
            
            if (response.success) {
                ApiResult.Success(response)
            } else {
                ApiResult.Error(
                    Exception(response.message),
                    response.message
                )
            }
        } catch (e: Exception) {
            val errorMsg = ErrorHandler.handleError(e)
            ApiResult.Error(e, errorMsg)
        }
    }
```

### Result Sealed Class
```kotlin
sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val exception: Exception, val message: String) : ApiResult<T>()
    class Loading<T> : ApiResult<T>()
}
```

**Benefits:**
- Type-safe error handling
- Clear distinction between states
- Compiler forces handling all cases
- Easy to extend for more states

## Debugging Techniques

### 1. Logcat Logging

#### Enable Full Body Logging
```kotlin
val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY  // Full request/response
}
```

#### View Logs in Android Studio
```
View → Tool Windows → Logcat
Filter: com.example.uiuxapp
```

#### Example Logcat Output
```
--> POST /auth/login
Content-Type: application/json
Content-Length: 45

{"email":"test@example.com","password":"123"}

--> END POST (45-byte body)

<-- 200 OK (150ms)
Content-Type: application/json
Content-Length: 200

{
  "success": true,
  "data": { "id": "123", "name": "John" },
  "token": "eyJ..."
}

<-- END HTTP
```

### 2. Breakpoint Debugging

#### Set Breakpoints
```kotlin
lifecycleScope.launch {
    val result = authRepository.login(email, password)  // Add breakpoint here
    
    when (result) {
        is ApiResult.Success -> { }  // And here
        is ApiResult.Error -> { }    // And here
        is ApiResult.Loading -> { }  // And here
    }
}
```

#### Debug Controls
- Step Over (F10): Execute current line
- Step Into (F11): Enter function
- Step Out (Shift+F11): Exit function
- Continue (F9): Resume execution
- Watch Expressions: Monitor variables

### 3. Network Inspector

#### Android Studio Network Inspector
```
View → Tool Windows → Network Profiler
```

**Shows:**
- All network requests in real-time
- Request/response headers
- Request/response body
- Timing information
- Data transfer size

### 4. Manual Testing with Postman

#### Test Login Endpoint
```
1. Method: POST
2. URL: https://api.example.com/api/v1/auth/login
3. Headers:
   - Content-Type: application/json
4. Body:
   {
     "email": "test@example.com",
     "password": "password123"
   }
5. Send → View Response
```

#### Check Response
```json
{
  "success": true,
  "message": "Login successful",
  "data": { ... },
  "token": "..."
}
```

### 5. Console Logging

#### Manual Logging for Debugging
```kotlin
import android.util.Log

private val TAG = "LoginActivity"

try {
    val result = authRepository.login(email, password)
    Log.d(TAG, "Login result: $result")
} catch (e: Exception) {
    Log.e(TAG, "Login error", e)
}
```

#### Log Levels
- **Log.v()**: Verbose (detailed)
- **Log.d()**: Debug (debug info)
- **Log.i()**: Info (informational)
- **Log.w()**: Warning (warning)
- **Log.e()**: Error (errors)

### 6. Data Validation

#### Validate Response Before Use
```kotlin
if (response.data != null && response.token != null) {
    // Safe to use
    TokenManager.saveToken(context, response.token!!)
} else {
    // Handle missing data
    Log.e(TAG, "Response missing required fields")
}
```

## Common API Issues and Solutions

### Issue 1: "API returns 401 Unauthorized"

**Debugging Steps:**
1. Check token in Logcat
2. Verify token is being sent
3. Check token format ("Bearer token")
4. Verify token hasn't expired
5. Test with Postman

**Solution:**
```kotlin
// Verify token is being sent
@Header("Authorization") token: String
// Should be: "Bearer eyJ..."

// In code:
val authHeader = "Bearer $token"
```

### Issue 2: "API returns 400 Bad Request"

**Debugging Steps:**
1. Check request body in Logcat
2. Verify all required fields present
3. Check field types match API spec
4. Validate input before sending

**Solution:**
```kotlin
// Validate before API call
if (email.isEmpty()) return
if (!isValidEmail(email)) return
if (password.length < 6) return

// Then make API call
```

### Issue 3: "Response parsing fails"

**Debugging Steps:**
1. Check response in Logcat
2. Compare JSON to data class
3. Check for typos in field names
4. Verify JSON structure

**Solution:**
```kotlin
// Use @SerializedName for mismatches
data class UserData(
    @SerializedName("user_id")  // JSON has user_id
    val id: String,
    
    @SerializedName("full_name")  // JSON has full_name
    val name: String
)
```

### Issue 4: "Request timeout"

**Debugging Steps:**
1. Check network speed
2. Verify server is running
3. Check request size
4. Monitor logs for delay

**Solution:**
```kotlin
// Increase timeout
val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)  // Increased from 30
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()
```

### Issue 5: "No data returned after success"

**Debugging Steps:**
1. Check response structure
2. Verify data field is populated
3. Add null checks
4. Log response before parsing

**Solution:**
```kotlin
when (result) {
    is ApiResult.Success -> {
        val response = result.data
        if (response.data != null) {
            // Use data
            val user = response.data
            Log.d(TAG, "User: ${user.name}")
        } else {
            Log.w(TAG, "Response success but no data")
        }
    }
}
```

## Debugging Workflow

### Step 1: Check Logcat
```
Filter for your app's tag
Look for API request/response
Check for errors
```

### Step 2: Verify API Endpoint
```
Test with Postman
Compare with Logcat output
Check URL, method, headers, body
```

### Step 3: Check Data Model
```
Compare JSON structure to Kotlin class
Check field names and types
Verify @SerializedName annotations
```

### Step 4: Add Logging
```
Log before API call
Log request parameters
Log response received
Log after parsing
```

### Step 5: Set Breakpoints
```
Set breakpoint at API call
Set breakpoint in catch block
Step through code
Inspect variables
```

### Step 6: Test Thoroughly
```
Test with valid input
Test with invalid input
Test with no internet
Test with timeout
Test with bad server response
```

## User Feedback and Error Messages

### Good Error Messages
✅ "Email address is invalid"
✅ "Password must be at least 6 characters"
✅ "No internet connection. Please check your settings"
✅ "Login failed. Please check your credentials"

### Bad Error Messages
❌ "Error"
❌ "NullPointerException"
❌ "com.squareup.retrofit2.HttpException"
❌ "Something went wrong"

### Implementation
```kotlin
Toast.makeText(
    this,
    "Login Failed: ${result.message}",  // User-friendly message
    Toast.LENGTH_SHORT
).show()
```

## Debugging Checklist

- [ ] Logcat shows full API request/response
- [ ] Network Inspector shows requests
- [ ] Response JSON matches data class
- [ ] Token is being sent in requests
- [ ] Error messages are user-friendly
- [ ] Timeouts are reasonable
- [ ] All edge cases handled
- [ ] No crashes on API errors
- [ ] Loading states show/hide correctly
- [ ] Data displays after successful API call

## Performance Optimization

### 1. Request Caching
```kotlin
// Cache requests for 60 seconds
val httpCacheDir = File(context.cacheDir, "http-cache")
val cacheSize = 10 * 1024 * 1024  // 10MB
val cache = Cache(httpCacheDir, cacheSize.toLong())

val okHttpClient = OkHttpClient.Builder()
    .cache(cache)
    .build()
```

### 2. Connection Pooling
```kotlin
// Reuse connections
val connectionPool = ConnectionPool(
    maxIdleConnections = 5,
    keepAliveDuration = 5,
    timeUnit = TimeUnit.MINUTES
)
```

### 3. Request Throttling
```kotlin
// Prevent multiple simultaneous requests
private var isLoginInProgress = false

private fun performLogin() {
    if (isLoginInProgress) return
    isLoginInProgress = true
    
    lifecycleScope.launch {
        try {
            authRepository.login(email, password)
        } finally {
            isLoginInProgress = false
        }
    }
}
```

## Summary

### Implemented Error Handling
✅ Network error detection
✅ HTTP status code handling
✅ JSON parsing error handling
✅ User-friendly error messages
✅ Error logging for debugging
✅ Validation before API calls

### Debugging Tools
✅ Logcat logging setup
✅ Network Inspector usage
✅ Breakpoint debugging
✅ Postman testing
✅ Manual logging

### Best Practices Applied
✅ Try-catch wrapping API calls
✅ Result sealed class for safety
✅ Type-safe error handling
✅ Graceful degradation
✅ Comprehensive logging
