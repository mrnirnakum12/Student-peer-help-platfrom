package com.example.rku_studetnt

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class HelpRequestsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_requests)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val llRequests = findViewById<LinearLayout>(R.id.llRequests)
        
        // Mocking one request matching Figma
        val reqView = layoutInflater.inflate(R.layout.item_help_request, llRequests, false)
        reqView.setOnClickListener {
            startActivity(Intent(this, RequestDetailsActivity::class.java))
        }
        
        llRequests.addView(reqView)

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivHome).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivNotes).setOnClickListener {
            startActivity(Intent(this, MyNotesActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivExperiences).setOnClickListener {
            startActivity(Intent(this, ExperienceActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
