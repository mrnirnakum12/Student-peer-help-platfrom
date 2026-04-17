package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<android.widget.EditText>(R.id.etEmail)
        val etPassword = findViewById<android.widget.EditText>(R.id.etPassword)
        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBarLogin)

        KeyboardScrollHelper.attach(scrollView, llRoot)

        btnLogin.setOnClickListener {
            val identifier = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (identifier.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email/id and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check internet before attempting login
            if (!isInternetAvailable()) {
                Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setLoginLoading(true)
            Log.d("LOGIN", "Login button clicked with identifier: $identifier")

            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val normalizedId = identifier.lowercase().replace(" ", "")

            // 1. Try Firebase Auth first
            FirebaseAuth.getInstance().signInWithEmailAndPassword(identifier, password)
                .addOnSuccessListener { authResult ->
                    Log.d("LOGIN", "Firebase Auth SUCCESS — uid: ${authResult.user?.uid}")

                    // Save session immediately — name will be fetched in Home/Profile
                    sharedPrefs.edit()
                        .putBoolean("is_logged_in", true)
                        .putString("user_email", identifier)
                        .commit()

                    // Go to Home NOW — name fetched in background by HomeActivity
                    navigateToHome()
                }
                .addOnFailureListener { authException ->
                    Log.d("LOGIN", "Firebase Auth FAILED: ${authException.message}")

                    // 2. Try Mock Login Fallback
                    val emailKey = "mock_pass_${identifier.lowercase()}"
                    val nameKey = "mock_pass_$normalizedId"

                    val mockPass = sharedPrefs.getString(emailKey, null)
                        ?: sharedPrefs.getString(nameKey, null)

                    if (mockPass != null && mockPass == password) {
                        Log.d("LOGIN", "Mock login SUCCESS")

                        // Recover user name from registration data
                        val idKey = identifier.lowercase().replace(" ", "")
                        val nameKey = sharedPrefs.getString("name_key_for_$idKey", null)
                        
                        // Try multiple ways to find the name
                        var recoveredName: String? = null
                        
                        // Method 1: Use the name key mapping from registration
                        if (nameKey != null) {
                            recoveredName = nameKey  // nameKey IS the name (lowercase, no spaces)
                            Log.d("LOGIN", "Recovered name from key mapping: $recoveredName")
                        }
                        
                        // Method 2: If identifier is not an email, it might be the name itself
                        if (recoveredName == null && !identifier.contains("@")) {
                            recoveredName = identifier
                            Log.d("LOGIN", "Using identifier as name: $recoveredName")
                        }

                        // Save session with recovered name
                        val editor = sharedPrefs.edit()
                            .putBoolean("is_logged_in", true)
                            .putString("user_email", identifier)
                        
                        if (!recoveredName.isNullOrEmpty()) {
                            editor.putString("user_name", recoveredName)
                        }
                        editor.commit()
                        
                        Log.d("USER_NAME", "Mock login name saved: $recoveredName")

                        // Go to Home NOW
                        navigateToHome()
                    } else {
                        Log.d("LOGIN", "Mock login FAILED — invalid credentials")
                        setLoginLoading(false)
                        Toast.makeText(this, "Login Failed: ${authException.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        findViewById<TextView>(R.id.tvRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        findViewById<TextView>(R.id.tvForgotPassword).setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        findViewById<TextView>(R.id.tvAdminLogin).setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }

    /**
     * Check if device has active internet connection.
     */
    private fun isInternetAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetworkInfo
        return network != null && network.isConnected
    }

    private fun setLoginLoading(loading: Boolean) {
        if (loading) {
            btnLogin.isEnabled = false
            btnLogin.alpha = 0.6f
            progressBar.visibility = View.VISIBLE
        } else {
            btnLogin.isEnabled = true
            btnLogin.alpha = 1.0f
            progressBar.visibility = View.GONE
        }
    }

    private fun navigateToHome() {
        if (isNavigating) return
        isNavigating = true

        Log.d("LOGIN", "Navigating to HomeActivity NOW")

        progressBar.visibility = View.GONE
        btnLogin.isEnabled = true
        btnLogin.alpha = 1.0f

        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
        val intent = Intent(this@LoginActivity, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
