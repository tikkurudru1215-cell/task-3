package com.example.uiuxapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.uiuxapp.data.ApiResult
import com.example.uiuxapp.databinding.ActivityProfileBinding
import com.example.uiuxapp.repository.AuthRepository
import com.example.uiuxapp.utils.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val authRepository = AuthRepository()
    private var userId: String? = null
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Profile"

        binding.btnEdit.setOnClickListener {
            editProfile()
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }

        // Load profile data
        loadProfileData()
    }

    private fun loadProfileData() {
        setLoadingState(true)

        lifecycleScope.launch {
            try {
                // Get stored user data
                userId = TokenManager.getUserId(this@ProfileActivity).first()
                authToken = TokenManager.getToken(this@ProfileActivity).first()
                val email = TokenManager.getUserEmail(this@ProfileActivity).first()

                if (userId != null && authToken != null) {
                    // Fetch profile from API
                    val result = authRepository.getProfile(userId!!, authToken!!)

                    when (result) {
                        is ApiResult.Success -> {
                            val userData = result.data.data
                            if (userData != null) {
                                // Update UI with fetched data
                                binding.tvName.text = userData.name
                                binding.tvEmail.text = userData.email
                                binding.tvPhone.text = userData.phone.ifEmpty { "Not provided" }
                                binding.tvBio.text = userData.bio.ifEmpty { "No bio" }
                            } else {
                                // Use local data if API fails
                                showLocalProfileData(email)
                            }
                        }
                        is ApiResult.Error -> {
                            // Show cached data with error message
                            Toast.makeText(
                                this@ProfileActivity,
                                "Could not load profile: ${result.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                            showLocalProfileData(email)
                        }
                        is ApiResult.Loading -> {
                            // Already handled
                        }
                    }
                } else {
                    // No user logged in, redirect to login
                    Toast.makeText(
                        this@ProfileActivity,
                        "Please login first",
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this@ProfileActivity, LoginActivity::class.java))
                    finish()
                }
            } finally {
                setLoadingState(false)
            }
        }
    }

    private fun showLocalProfileData(email: String?) {
        binding.tvName.text = "User Profile"
        binding.tvEmail.text = email ?: "user@example.com"
        binding.tvPhone.text = "Not provided"
        binding.tvBio.text = "Android Developer | API Integration"
    }

    private fun editProfile() {
        Toast.makeText(this, "Edit Profile Feature Coming Soon", Toast.LENGTH_SHORT).show()
        // In a full implementation, you would open an edit dialog or activity
    }

    private fun performLogout() {
        setLoadingState(true)

        lifecycleScope.launch {
            if (authToken != null) {
                val result = authRepository.logout(authToken!!)

                when (result) {
                    is ApiResult.Success -> {
                        // Clear stored data
                        TokenManager.clearAll(this@ProfileActivity)

                        Toast.makeText(
                            this@ProfileActivity,
                            "Logged Out Successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Redirect to main activity
                        startActivity(Intent(this@ProfileActivity, MainActivity::class.java))
                        finish()
                    }
                    is ApiResult.Error -> {
                        // Still logout even if API call fails
                        TokenManager.clearAll(this@ProfileActivity)
                        
                        Toast.makeText(
                            this@ProfileActivity,
                            "Logged Out (Offline)",
                            Toast.LENGTH_SHORT
                        ).show()

                        startActivity(Intent(this@ProfileActivity, MainActivity::class.java))
                        finish()
                    }
                    is ApiResult.Loading -> {
                        // Already handled
                    }
                }
            } else {
                // No token, just clear and go to main
                TokenManager.clearAll(this@ProfileActivity)
                startActivity(Intent(this@ProfileActivity, MainActivity::class.java))
                finish()
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.btnEdit.isEnabled = !isLoading
        binding.btnLogout.isEnabled = !isLoading
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
