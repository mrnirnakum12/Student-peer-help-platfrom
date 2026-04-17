package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val btnNext = findViewById<MaterialButton>(R.id.btnNext)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)

        btnNext.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check if email exists in Firebase or local registration mark
            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val isLocallyRegistered = sharedPrefs.getBoolean("registered_$email", false)

            if (isLocallyRegistered) {
                // Redirect immediately if locally registered
                val intent = Intent(this@ForgotPasswordActivity, VerificationActivity::class.java)
                intent.putExtra("email", email)
                startActivity(intent)
                return@setOnClickListener
            }

            // If not found locally, check Firebase
            Toast.makeText(this, "Checking email...", Toast.LENGTH_SHORT).show()
            
            val userRef = FirebaseDatabase.getInstance().getReference("users")
            userRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val intent = Intent(this@ForgotPasswordActivity, VerificationActivity::class.java)
                        intent.putExtra("email", email)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@ForgotPasswordActivity, "Email not registered", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@ForgotPasswordActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
        }
    }
}
