package com.example.uiuxapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.uiuxapp.data.ApiResult
import com.example.uiuxapp.databinding.ActivityLoginBinding
import com.example.uiuxapp.repository.AuthRepository
import com.example.uiuxapp.utils.TokenManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Login"

        binding.btnLogin.setOnClickListener {
            performLogin()
        }

        binding.tvSignup.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }

    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validation
        when {
            email.isEmpty() -> {
                binding.etEmail.error = "Email is required"
                return
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password is required"
                return
            }
            !isValidEmail(email) -> {
                binding.etEmail.error = "Please enter valid email"
                return
            }
            password.length < 6 -> {
                binding.etPassword.error = "Password must be at least 6 characters"
                return
            }
        }

        // Show loading state
        setLoadingState(true)

        // Make API call
        lifecycleScope.launch {
            val result = authRepository.login(email, password)
            setLoadingState(false)

            when (result) {
                is ApiResult.Success -> {
                    val response = result.data
                    if (response.success && response.data != null) {
                        // Save token and user data
                        response.token?.let {
                            TokenManager.saveToken(this@LoginActivity, it)
                        }
                        TokenManager.saveUserId(this@LoginActivity, response.data.id)
                        TokenManager.saveUserEmail(this@LoginActivity, response.data.email)

                        Toast.makeText(
                            this@LoginActivity,
                            "Login Successful: ${response.data.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                        
                        // Navigate to profile after successful login
                        startActivity(Intent(this@LoginActivity, ProfileActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            response.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is ApiResult.Error -> {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login Failed: ${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                is ApiResult.Loading -> {
                    // Already handled
                }
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        binding.btnLogin.text = if (isLoading) "Logging in..." else "Login"
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
