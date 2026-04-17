package com.example.rku_studetnt

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val auth = FirebaseAuth.getInstance()
            val sharedPrefs = getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE)
            val isFirstTime = sharedPrefs.getBoolean("is_first_time", true)
            val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)

            if (isLoggedIn || auth.currentUser != null) {
                // User is already logged in (via Firebase or mock login), go straight to Home
                startActivity(Intent(this, HomeActivity::class.java))
            } else if (isFirstTime) {
                // Fresh user, never registered, go to Registration
                startActivity(Intent(this, RegisterActivity::class.java))
            } else {
                // Not logged in or logged out, go to Login
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 2000)
    }
}
