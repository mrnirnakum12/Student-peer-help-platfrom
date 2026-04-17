package com.example.rku_studetnt

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

class ChangePasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)

        val successMessage = findViewById<LinearLayout>(R.id.llSuccessMessage)
        successMessage.visibility = View.GONE

        val etNewPassword = findViewById<android.widget.EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<android.widget.EditText>(R.id.etConfirmPassword)

        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            val newPass = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()
            
            if (newPass.isEmpty() || confirmPass.isEmpty()) {
                android.widget.Toast.makeText(this, "Please fill all fields", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPass != confirmPass) {
                android.widget.Toast.makeText(this, "Passwords do not match", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val email = intent.getStringExtra("email") ?: ""
            if (email.isNotEmpty()) {
                val sharedPrefs = getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE)
                val emailKey = email.lowercase().replace(" ", "")

                // Update password for BOTH email key AND name key
                // so login works with either identifier after password change
                val editor = sharedPrefs.edit()
                editor.putString("mock_pass_$emailKey", newPass)

                // Also update password for the name key (if it exists)
                val nameKey = sharedPrefs.getString("name_key_for_$emailKey", null)
                if (nameKey != null) {
                    editor.putString("mock_pass_$nameKey", newPass)
                    Log.d("CHANGE_PASS", "Updated password for both email key '$emailKey' and name key '$nameKey'")
                } else {
                    Log.d("CHANGE_PASS", "Updated password for email key '$emailKey' (no name key found)")
                }

                editor.apply()
            }

            successMessage.visibility = View.VISIBLE
            android.widget.Toast.makeText(this, "Password Changed Successfully", android.widget.Toast.LENGTH_SHORT).show()
            
            // Go to login page
            val intent = android.content.Intent(this, LoginActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
