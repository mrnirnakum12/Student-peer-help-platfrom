package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<CardView>(R.id.cvNotification).setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }

        findViewById<CardView>(R.id.cvMyNote).setOnClickListener {
            startActivity(Intent(this, MyNotesActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show()
            
            // Clear Firebase Auth session
            FirebaseAuth.getInstance().signOut()
            
            // Clear local session flags but keep registration data intact
            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            sharedPrefs.edit()
                .putBoolean("is_logged_in", false)
                .remove("user_name")
                .remove("user_email")
                .apply()
            
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        displayUserDetails()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        // Refresh user details every time profile is visible
        displayUserDetails()
    }

    private fun displayUserDetails() {
        val tvName = findViewById<TextView>(R.id.tvProfileName)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

        // 1. Immediately show whatever we have in SharedPreferences (instant, no loading)
        val savedName = sharedPrefs.getString("user_name", null)
        val savedEmail = sharedPrefs.getString("user_email", null)

        tvName.text = savedName ?: "Student"
        tvEmail.text = savedEmail ?: ""

        Log.d("USER_DATA", "SharedPrefs — Name: $savedName, Email: $savedEmail")

        // 2. ALWAYS fetch fresh data from Firebase to keep it updated
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val firebaseEmail = currentUser.email ?: "No Email"
            tvEmail.text = firebaseEmail
            sharedPrefs.edit().putString("user_email", firebaseEmail).apply()

            // Always fetch fresh name from Firebase Database (not just when null)
            val userId = currentUser.uid
            FirebaseDatabase.getInstance().getReference("users")
                .child(userId).get()
                .addOnSuccessListener { snapshot ->
                    val fullName = snapshot.child("fullName").value as? String
                    if (fullName != null) {
                        tvName.text = fullName
                        sharedPrefs.edit().putString("user_name", fullName).apply()
                        Log.d("USER_DATA", "Fresh Firebase fetch — Name: $fullName")
                        Log.d("USER_NAME", "Name in Profile: $fullName")
                    } else if (savedName == null) {
                        tvName.text = "Student"
                    }
                }
                .addOnFailureListener {
                    Log.d("USER_DATA", "Firebase name fetch failed: ${it.message}")
                    // Keep whatever was already displayed from SharedPreferences
                    if (savedName == null) {
                        tvName.text = "Student"
                    }
                }
        } else {
            // Mock login user — no Firebase Auth user exists
            // Try to fetch name from Firebase DB using email
            val userEmail = savedEmail ?: sharedPrefs.getString("user_email", null)
            
            if (savedName == null && userEmail != null) {
                Log.d("USER_DATA", "Mock user — fetching name from Firebase using email: $userEmail")
                FirebaseDatabase.getInstance().getReference("users").get()
                    .addOnSuccessListener { snapshot ->
                        for (userSnapshot in snapshot.children) {
                            val dbEmail = userSnapshot.child("email").value as? String
                            val dbName = userSnapshot.child("fullName").value as? String

                            if (dbEmail?.lowercase() == userEmail.lowercase()) {
                                if (!dbName.isNullOrEmpty()) {
                                    tvName.text = dbName
                                    sharedPrefs.edit().putString("user_name", dbName).apply()
                                    Log.d("USER_NAME", "Mock user name from Firebase: $dbName")
                                }
                                break
                            }
                        }
                    }
                    .addOnFailureListener {
                        Log.d("USER_DATA", "Mock user Firebase fetch failed: ${it.message}")
                    }
            }
            
            if (savedEmail == null) {
                tvEmail.text = "Student Account"
            }
            Log.d("USER_DATA", "Mock login user — Name: ${tvName.text}")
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
            // Already on Profile
        }
    }
}
