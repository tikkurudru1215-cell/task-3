package com.example.uiuxapp.repository

import com.example.uiuxapp.data.*
import com.example.uiuxapp.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    private val apiService = RetrofitClient.apiService
    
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
                ApiResult.Error(e, e.message ?: "Unknown error occurred")
            }
        }
    
    suspend fun signUp(
        name: String,
        email: String,
        password: String
    ): ApiResult<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val request = SignUpRequest(name, email, password)
                val response = apiService.signUp(request)
                
                if (response.success) {
                    ApiResult.Success(response)
                } else {
                    ApiResult.Error(
                        Exception(response.message),
                        response.message
                    )
                }
            } catch (e: Exception) {
                ApiResult.Error(e, e.message ?: "Unknown error occurred")
            }
        }
    
    suspend fun getProfile(userId: String, token: String): ApiResult<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getUserProfile(userId, "Bearer $token")
                
                if (response.success) {
                    ApiResult.Success(response)
                } else {
                    ApiResult.Error(
                        Exception(response.message),
                        response.message
                    )
                }
            } catch (e: Exception) {
                ApiResult.Error(e, e.message ?: "Unknown error occurred")
            }
        }
    
    suspend fun updateProfile(
        userId: String,
        token: String,
        name: String,
        phone: String,
        bio: String
    ): ApiResult<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val request = UpdateProfileRequest(name, phone, bio)
                val response = apiService.updateProfile(userId, request, "Bearer $token")
                
                if (response.success) {
                    ApiResult.Success(response)
                } else {
                    ApiResult.Error(
                        Exception(response.message),
                        response.message
                    )
                }
            } catch (e: Exception) {
                ApiResult.Error(e, e.message ?: "Unknown error occurred")
            }
        }
    
    suspend fun logout(token: String): ApiResult<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.logout("Bearer $token")
                
                if (response.success) {
                    ApiResult.Success(response)
                } else {
                    ApiResult.Error(
                        Exception(response.message),
                        response.message
                    )
                }
            } catch (e: Exception) {
                ApiResult.Error(e, e.message ?: "Unknown error occurred")
            }
        }
}
