package com.example.rku_studetnt

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class AdminProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_profile)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<CardView>(R.id.cvNotification).setOnClickListener {
            startActivity(Intent(this, AdminNotificationActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Toast.makeText(this, "Admin Logged Out", Toast.LENGTH_SHORT).show()
            // In a real app this would clear admin session
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
