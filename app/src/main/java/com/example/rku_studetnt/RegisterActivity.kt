package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)

        findViewById<TextView>(R.id.tvLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val fullName = findViewById<EditText>(R.id.etFullName).text.toString().trim()
            val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
            val password = findViewById<EditText>(R.id.etPassword).text.toString().trim()
            val confirmPassword = findViewById<EditText>(R.id.etConfirmPassword).text.toString().trim()

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Firebase Registration
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = FirebaseAuth.getInstance().currentUser?.uid
                        val userMap = mapOf(
                            "fullName" to fullName,
                            "email" to email
                        )
                        
                        if (userId != null) {
                            FirebaseDatabase.getInstance().getReference("users")
                                .child(userId).setValue(userMap)
                        }

                        // Normalizing keys
                        val emailKey = email.lowercase().trim()
                        val nameKey = fullName.lowercase().replace(" ", "")

                        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                        sharedPrefs.edit()
                            .putString("user_name", fullName)
                            .putBoolean("is_first_time", false)
                            .putBoolean("is_logged_in", true)
                            .putBoolean("registered_$emailKey", true)
                            .putString("mock_pass_$emailKey", password)
                            .putString("mock_pass_$nameKey", password)
                            .putString("name_key_for_$emailKey", nameKey) // Map email to name key for password resets
                            .apply()

                        // Increment total registrations for Admin Dashboard
                        val adminPrefs = getSharedPreferences("AdminAppPrefs", Context.MODE_PRIVATE)
                        val currentTotal = adminPrefs.getInt("total_registers", 0)
                        adminPrefs.edit().putInt("total_registers", currentTotal + 1).apply()

                        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this, WelcomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Registration Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
