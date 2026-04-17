package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class AdminDashboardActivity : AppCompatActivity() {
    
    private lateinit var tvTotalRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        tvTotalRegister = findViewById(R.id.tvTotalRegister)

        // Ensure this button correctly opens the Admin Notification Activity
        findViewById<ImageView>(R.id.ivNotification).setOnClickListener {
            val intent = Intent(this, AdminNotificationActivity::class.java)
            startActivity(intent)
        }

        findViewById<CardView>(R.id.cvAcademicPromotion).setOnClickListener {
            startActivity(Intent(this, AcademicYearPromotionActivity::class.java))
        }

        findViewById<CardView>(R.id.cvCalendar).setOnClickListener {
            startActivity(Intent(this, AdminCalendarActivity::class.java))
        }

        findViewById<CardView>(R.id.cvProfile).setOnClickListener {
            startActivity(Intent(this, AdminProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Update the total registers count whenever activity resumes
        val sharedPrefs = getSharedPreferences("AdminAppPrefs", Context.MODE_PRIVATE)
        val total = sharedPrefs.getInt("total_registers", 0)
        tvTotalRegister.text = String.format("%,d", total)
    }
}
