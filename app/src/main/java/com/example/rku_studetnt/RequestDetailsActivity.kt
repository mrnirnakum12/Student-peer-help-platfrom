package com.example.rku_studetnt

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RequestDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_details)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnDecline).setOnClickListener {
            Toast.makeText(this, "Request Declined", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<Button>(R.id.btnAcceptCollab).setOnClickListener {
            Toast.makeText(this, "Collaboration Accepted", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
