package com.example.uiuxapp.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val USER_PREFERENCES = "user_preferences"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = USER_PREFERENCES)

object TokenManager {
    private val TOKEN_KEY = stringPreferencesKey("auth_token")
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
    
    fun getToken(context: Context): Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }
    
    suspend fun saveToken(context: Context, token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }
    
    suspend fun saveUserId(context: Context, userId: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
        }
    }
    
    suspend fun saveUserEmail(context: Context, email: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_EMAIL_KEY] = email
        }
    }
    
    fun getUserId(context: Context): Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[USER_ID_KEY]
        }
    
    fun getUserEmail(context: Context): Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[USER_EMAIL_KEY]
        }
    
    suspend fun clearAll(context: Context) {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

// Firebase configuration
object FirebaseConfig {
    const val USERS_COLLECTION = "users"
    const val AUTH_COLLECTION = "auth"
    const val PROFILES_COLLECTION = "profiles"
}

// Error handling utilities
class ApiException(message: String, val code: Int = -1) : Exception(message)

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
