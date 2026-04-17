package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NotificationActivity : AppCompatActivity() {

    private lateinit var adapter: NotificationAdapter
    private val notifications = mutableListOf<Notification>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val rvNotifications = findViewById<RecyclerView>(R.id.rvNotifications)
        rvNotifications.layoutManager = LinearLayoutManager(this)
        adapter = NotificationAdapter(
            notifications,
            onDeleteClick = { notification ->
                deleteNotification(notification)
            },
            onAcceptClick = { notification ->
                acceptFollowRequest(notification)
            }
        )
        rvNotifications.adapter = adapter

        setupBottomNavigation()
    }

    private fun getUidKey(baseKey: String): String {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "default"
        return "${baseKey}_$uid"
    }

    private fun acceptFollowRequest(notification: Notification) {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        
        // Add to chat connections
        val connectionsJson = sharedPrefs.getString(getUidKey("chat_connections"), null)
        val type = object : TypeToken<MutableList<String>>() {}.type
        val connections: MutableList<String> = if (connectionsJson != null) {
            Gson().fromJson(connectionsJson, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }
        
        val sender = notification.requestSenderName ?: "Unknown User"
        if (!connections.contains(sender)) {
            connections.add(0, sender)
            sharedPrefs.edit().putString(getUidKey("chat_connections"), Gson().toJson(connections)).apply()
            Toast.makeText(this, "You can now chat with $sender", Toast.LENGTH_SHORT).show()
        }
        
        // Remove the notification
        deleteNotification(notification)
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        
        // Load personal notifications
        val personalJson = sharedPrefs.getString(getUidKey("notifications"), null)
        val type = object : TypeToken<List<Notification>>() {}.type
        val personalList: List<Notification> = if (personalJson != null) {
            Gson().fromJson(personalJson, type) ?: emptyList()
        } else {
            emptyList()
        }
        
        // Load global/admin notifications
        val globalJson = sharedPrefs.getString("global_notifications", null)
        val globalList: List<Notification> = if (globalJson != null) {
            Gson().fromJson(globalJson, type) ?: emptyList()
        } else {
            emptyList()
        }
        
        notifications.clear()
        notifications.addAll(personalList)
        notifications.addAll(globalList)
        // Sort if needed, but for now just adding both
        
        adapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun deleteNotification(notification: Notification) {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        
        if (notification.isAdmin) {
             // For global notifications, we might just hide it for this user or actually remove from global
             // Since this is a simple implementation, let's remove from global for now
             val globalJson = sharedPrefs.getString("global_notifications", null)
             val type = object : TypeToken<MutableList<Notification>>() {}.type
             val globalList: MutableList<Notification> = if (globalJson != null) {
                 Gson().fromJson(globalJson, type) ?: mutableListOf()
             } else {
                 mutableListOf()
             }
             globalList.removeAll { it.id == notification.id }
             sharedPrefs.edit().putString("global_notifications", Gson().toJson(globalList)).apply()
        } else {
            val personalJson = sharedPrefs.getString(getUidKey("notifications"), null)
            val type = object : TypeToken<MutableList<Notification>>() {}.type
            val personalList: MutableList<Notification> = if (personalJson != null) {
                Gson().fromJson(personalJson, type) ?: mutableListOf()
            } else {
                mutableListOf()
            }
            personalList.removeAll { it.id == notification.id }
            sharedPrefs.edit().putString(getUidKey("notifications"), Gson().toJson(personalList)).apply()
        }
        
        loadNotifications()
        Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show()
    }

    private fun updateEmptyView() {
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        tvEmpty?.visibility = if (notifications.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivHome).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        findViewById<ImageView>(R.id.ivNotes).setOnClickListener {
            startActivity(Intent(this, MyNotesActivity::class.java))
            finish()
        }
        findViewById<ImageView>(R.id.ivCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
            finish()
        }
        findViewById<ImageView>(R.id.ivExperiences).setOnClickListener {
            startActivity(Intent(this, ExperienceActivity::class.java))
            finish()
        }
        findViewById<ImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}
