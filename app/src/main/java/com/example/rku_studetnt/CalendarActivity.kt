package com.example.rku_studetnt

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class CalendarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val etEventTitle = findViewById<EditText>(R.id.etEventTitle)
        val etEventDate = findViewById<EditText>(R.id.etEventDate)
        val etDescription = findViewById<EditText>(R.id.etDescription)

        etEventDate.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val dateStr = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                etEventDate.setText(dateStr)
            }, year, month, day).show()
        }

        findViewById<Button>(R.id.btnSaveEvent).setOnClickListener {
            val title = etEventTitle.text.toString().trim()
            val date = etEventDate.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isEmpty() || date.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save as notification
            saveEventAsNotification(title, date, description)

            Toast.makeText(this, "Event Saved as Notification!", Toast.LENGTH_SHORT).show()
            
            // Navigate to notifications screen
            startActivity(Intent(this, NotificationActivity::class.java))
            finish()
        }

        setupBottomNavigation()
    }

    private fun getUidKey(baseKey: String): String {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "default"
        return "${baseKey}_$uid"
    }

    private fun saveEventAsNotification(title: String, date: String, description: String) {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val notificationsKey = getUidKey("notifications")
        val json = sharedPrefs.getString(notificationsKey, null)
        
        val type = object : TypeToken<MutableList<Notification>>() {}.type
        val notifications: MutableList<Notification> = if (json != null) {
            Gson().fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }

        val formattedTitle = "$title"
        val formattedDesc = "Date: $date\n$description"
        val newNotification = Notification(
            id = System.currentTimeMillis().toString(),
            title = formattedTitle,
            description = formattedDesc
        )

        notifications.add(0, newNotification) // Add at top

        val newJson = Gson().toJson(notifications)
        sharedPrefs.edit().putString(notificationsKey, newJson).apply()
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
            // Already on Calendar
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
