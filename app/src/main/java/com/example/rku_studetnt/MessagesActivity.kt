package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MessagesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadChatConnections()
    }

    private fun loadChatConnections() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "default"
        val connectionsJson = sharedPrefs.getString("chat_connections_$uid", null)
        val type = object : TypeToken<MutableList<String>>() {}.type
        val connections: MutableList<String> = if (connectionsJson != null) Gson().fromJson(connectionsJson, type) else mutableListOf()

        val llMessagesList = findViewById<LinearLayout>(R.id.llMessagesList)
        llMessagesList.removeAllViews()

        if (connections.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No active conversations. Follow users from Experiences to start chatting!"
                textSize = 14f
                setPadding(16, 32, 16, 32)
                textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            }
            llMessagesList.addView(emptyText)
        } else {
            connections.forEach { senderName ->
                val msgView = layoutInflater.inflate(R.layout.item_message_preview, llMessagesList, false)
                msgView.findViewById<TextView>(R.id.tvContactName).text = senderName
                msgView.findViewById<TextView>(R.id.tvLastMessage).text = "Let's chat!"
                msgView.findViewById<TextView>(R.id.tvTime).text = "Active"
                
                msgView.setOnClickListener {
                    val intent = Intent(this, ChatActivity::class.java)
                    intent.putExtra("CHAT_PARTNER_NAME", senderName)
                    startActivity(intent)
                }
                llMessagesList.addView(msgView)
            }
        }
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
