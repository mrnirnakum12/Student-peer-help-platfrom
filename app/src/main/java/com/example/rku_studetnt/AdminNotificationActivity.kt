package com.example.rku_studetnt

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class AdminNotificationActivity : AppCompatActivity() {

    private lateinit var adapter: NotificationAdapter
    private val notifications = mutableListOf<Notification>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_notification)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack?.setOnClickListener {
            finish()
        }

        val rvNotifications = findViewById<RecyclerView>(R.id.rvNotifications)
        if (rvNotifications != null) {
            rvNotifications.layoutManager = LinearLayoutManager(this)
            adapter = NotificationAdapter(
                notifications,
                onDeleteClick = { notification ->
                    deleteNotification(notification)
                }
            )
            rvNotifications.adapter = adapter
        }

        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddNotification)
        fabAdd?.setOnClickListener {
            showAddNotificationDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun showAddNotificationDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_notification, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etNotificationTitle)
        val etDesc = dialogView.findViewById<EditText>(R.id.etNotificationDesc)

        AlertDialog.Builder(this)
            .setTitle("Add Notification")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = etTitle?.text?.toString() ?: ""
                val desc = etDesc?.text?.toString() ?: ""
                if (title.isNotEmpty() && desc.isNotEmpty()) {
                    addNotification(title, desc)
                } else {
                    Toast.makeText(this, "Title and Description cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addNotification(title: String, desc: String) {
        val id = UUID.randomUUID().toString()
        val newNotification = Notification(id, title, desc, isAdmin = true)
        
        notifications.add(0, newNotification)
        saveNotifications()
        
        adapter.notifyDataSetChanged()
        updateEmptyView()
        
        // Also add this to global notifications for users to see
        addNotificationForUsers(newNotification)
        
        Toast.makeText(this, "Notification added", Toast.LENGTH_SHORT).show()
    }

    private fun addNotificationForUsers(notification: Notification) {
        try {
            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val json = sharedPrefs.getString("global_notifications", null)
            val type = object : TypeToken<MutableList<Notification>>() {}.type
            val userNotifications: MutableList<Notification> = if (json != null) {
                Gson().fromJson(json, type) ?: mutableListOf()
            } else {
                mutableListOf()
            }
            
            userNotifications.add(0, notification)
            sharedPrefs.edit().putString("global_notifications", Gson().toJson(userNotifications)).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun deleteNotification(notification: Notification) {
        notifications.remove(notification)
        saveNotifications()
        
        // Also remove from global notifications
        removeNotificationFromUsers(notification.id)
        
        adapter.notifyDataSetChanged()
        updateEmptyView()
        Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show()
    }

    private fun removeNotificationFromUsers(notificationId: String?) {
        if (notificationId == null) return
        try {
            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val json = sharedPrefs.getString("global_notifications", null)
            val type = object : TypeToken<MutableList<Notification>>() {}.type
            val userNotifications: MutableList<Notification> = if (json != null) {
                Gson().fromJson(json, type) ?: mutableListOf()
            } else {
                mutableListOf()
            }
            
            userNotifications.removeAll { it.id == notificationId }
            sharedPrefs.edit().putString("global_notifications", Gson().toJson(userNotifications)).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveNotifications() {
        try {
            val sharedPrefs = getSharedPreferences("AdminAppPrefs", Context.MODE_PRIVATE)
            val json = Gson().toJson(notifications)
            sharedPrefs.edit().putString("admin_notifications", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadNotifications() {
        try {
            val sharedPrefs = getSharedPreferences("AdminAppPrefs", Context.MODE_PRIVATE)
            val json = sharedPrefs.getString("admin_notifications", null)
            
            notifications.clear()
            if (json != null) {
                val type = object : TypeToken<List<Notification>>() {}.type
                val savedList: List<Notification>? = Gson().fromJson(json, type)
                if (savedList != null) {
                    notifications.addAll(savedList)
                }
            }
            
            if (::adapter.isInitialized) {
                adapter.notifyDataSetChanged()
            }
            updateEmptyView()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading notifications", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateEmptyView() {
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        tvEmpty?.visibility = if (notifications.isEmpty()) View.VISIBLE else View.GONE
    }
}
