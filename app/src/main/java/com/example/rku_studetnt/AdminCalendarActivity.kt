package com.example.rku_studetnt

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar
import java.util.UUID

class AdminCalendarActivity : AppCompatActivity() {

    private lateinit var etEventDate: EditText
    private lateinit var etEventTime: EditText
    private lateinit var etEventTitle: EditText
    private lateinit var etDescription: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_calendar)

        etEventTitle = findViewById(R.id.etEventTitle)
        etEventDate  = findViewById(R.id.etEventDate)
        etEventTime  = findViewById(R.id.etEventTime)
        etDescription = findViewById(R.id.etDescription)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        // Date field → open DatePickerDialog
        etEventDate.setOnClickListener { showDatePicker() }
        etEventDate.isFocusable = false

        // Time field → open TimePickerDialog
        etEventTime.setOnClickListener { showTimePicker() }
        etEventTime.isFocusable = false

        // "Event User" → saves event to GLOBAL notifications for all users
        findViewById<MaterialButton>(R.id.btnEventUser).setOnClickListener {
            if (validateFields()) {
                saveEventAsNotification(
                    prefsName = "AppPrefs",
                    prefsKey  = "global_notifications",
                    targetLabel = "User"
                )
            }
        }

        // "Reminder For Me" → saves event to ADMIN notifications
        findViewById<MaterialButton>(R.id.btnReminderMe).setOnClickListener {
            if (validateFields()) {
                saveEventAsNotification(
                    prefsName = "AdminAppPrefs",
                    prefsKey  = "admin_notifications",
                    targetLabel = "Admin"
                )
            }
        }
    }

    // ─── Date Picker ────────────────────────────────────────────────────────────
    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val formatted = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                etEventDate.setText(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // ─── Time Picker ─────────────────────────────────────────────────────────────
    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val amPm = if (hourOfDay < 12) "AM" else "PM"
                val hour12 = when {
                    hourOfDay == 0  -> 12
                    hourOfDay > 12  -> hourOfDay - 12
                    else            -> hourOfDay
                }
                val formatted = String.format("%02d:%02d %s", hour12, minute, amPm)
                etEventTime.setText(formatted)
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false   // 12-hour clock
        ).show()
    }

    // ─── Validation ─────────────────────────────────────────────────────────────
    private fun validateFields(): Boolean {
        val title = etEventTitle.text.toString().trim()
        val date  = etEventDate.text.toString().trim()
        val time  = etEventTime.text.toString().trim()
        return when {
            title.isEmpty() -> { Toast.makeText(this, "Please enter event title", Toast.LENGTH_SHORT).show(); false }
            date.isEmpty()  -> { Toast.makeText(this, "Please select event date",  Toast.LENGTH_SHORT).show(); false }
            time.isEmpty()  -> { Toast.makeText(this, "Please select event time",  Toast.LENGTH_SHORT).show(); false }
            else            -> true
        }
    }

    // ─── Save ────────────────────────────────────────────────────────────────────
    private fun saveEventAsNotification(prefsName: String, prefsKey: String, targetLabel: String) {
        val title       = etEventTitle.text.toString().trim()
        val date        = etEventDate.text.toString().trim()
        val time        = etEventTime.text.toString().trim()
        val description = etDescription.text.toString().trim()

        val notifTitle = title
        val notifDesc  = buildString {
            append("Date: $date  |  Time: $time")
            if (description.isNotEmpty()) append("\n$description")
        }

        val sharedPrefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(prefsKey, null)
        val type = object : TypeToken<MutableList<Notification>>() {}.type
        val list: MutableList<Notification> = if (json != null) Gson().fromJson(json, type) ?: mutableListOf() else mutableListOf()

        // Pass isAdmin = true if target is User (sent by admin) or if saving to admin_notifications
        val isAdminNotif = (targetLabel == "User" || prefsName == "AdminAppPrefs")
        list.add(0, Notification(UUID.randomUUID().toString(), notifTitle, notifDesc, isAdmin = isAdminNotif))

        sharedPrefs.edit().putString(prefsKey, Gson().toJson(list)).apply()

        Toast.makeText(this, "Event sent to $targetLabel notifications", Toast.LENGTH_SHORT).show()

        // Clear form
        etEventTitle.setText("")
        etEventDate.setText("")
        etEventTime.setText("")
        etDescription.setText("")
    }
}
