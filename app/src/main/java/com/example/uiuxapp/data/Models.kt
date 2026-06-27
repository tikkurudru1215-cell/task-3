package com.example.uiuxapp.data

import com.google.gson.annotations.SerializedName

// User registration/login request
data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

// User registration request
data class SignUpRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("phone")
    val phone: String = "",
    @SerializedName("bio")
    val bio: String = ""
)

// API Response wrapper for login
data class AuthResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: UserData? = null,
    @SerializedName("token")
    val token: String? = null
)

// User data model
data class UserData(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("phone")
    val phone: String = "",
    @SerializedName("bio")
    val bio: String = "",
    @SerializedName("profileUrl")
    val profileUrl: String = "",
    @SerializedName("createdAt")
    val createdAt: String = "",
    @SerializedName("updatedAt")
    val updatedAt: String = ""
)

// Profile update request
data class UpdateProfileRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("bio")
    val bio: String
)

// Generic API error response
data class ErrorResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String,
    @SerializedName("errors")
    val errors: Map<String, List<String>>? = null
)

// API Result wrapper for handling success and error
sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val exception: Exception, val message: String = "") : ApiResult<T>()
    class Loading<T> : ApiResult<T>()
}
