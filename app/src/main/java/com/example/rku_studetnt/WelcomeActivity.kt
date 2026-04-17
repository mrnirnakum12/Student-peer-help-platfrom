package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        // Display the registered user name
        val tvWelcomeName = findViewById<TextView>(R.id.tvWelcomeName)
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val userName = sharedPrefs.getString("user_name", "User") ?: "User"
        
        tvWelcomeName.text = "Welcome $userName ...!"

        findViewById<Button>(R.id.btnGetStart).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }
}
