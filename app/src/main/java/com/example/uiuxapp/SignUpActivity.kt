package com.example.uiuxapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.uiuxapp.data.ApiResult
import com.example.uiuxapp.databinding.ActivitySignupBinding
import com.example.uiuxapp.repository.AuthRepository
import com.example.uiuxapp.utils.TokenManager
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Sign Up"

        binding.btnSignup.setOnClickListener {
            performSignUp()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun performSignUp() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Validation
        when {
            name.isEmpty() -> {
                binding.etName.error = "Name is required"
                return
            }
            email.isEmpty() -> {
                binding.etEmail.error = "Email is required"
                return
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password is required"
                return
            }
            confirmPassword.isEmpty() -> {
                binding.etConfirmPassword.error = "Confirm password is required"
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
            password != confirmPassword -> {
                binding.etConfirmPassword.error = "Passwords do not match"
                return
            }
        }

        // Show loading state
        setLoadingState(true)

        // Make API call
        lifecycleScope.launch {
            val result = authRepository.signUp(name, email, password)
            setLoadingState(false)

            when (result) {
                is ApiResult.Success -> {
                    val response = result.data
                    if (response.success && response.data != null) {
                        // Save token and user data
                        response.token?.let {
                            TokenManager.saveToken(this@SignUpActivity, it)
                        }
                        TokenManager.saveUserId(this@SignUpActivity, response.data.id)
                        TokenManager.saveUserEmail(this@SignUpActivity, response.data.email)

                        Toast.makeText(
                            this@SignUpActivity,
                            "Sign Up Successful: ${response.data.name}",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Navigate to profile after successful signup
                        startActivity(Intent(this@SignUpActivity, ProfileActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this@SignUpActivity,
                            response.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is ApiResult.Error -> {
                    Toast.makeText(
                        this@SignUpActivity,
                        "Sign Up Failed: ${result.message}",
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
        binding.btnSignup.isEnabled = !isLoading
        binding.btnSignup.text = if (isLoading) "Creating Account..." else "Sign Up"
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
