package com.example.rku_studetnt

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class VerificationActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var etCode: EditText
    private var generatedOtp: String = ""
    private var countDownTimer: CountDownTimer? = null
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        userEmail = intent.getStringExtra("email")
        tvTimer = findViewById(R.id.tvTimer)
        etCode = findViewById(R.id.etVerificationCode)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)

        generateAndStartTimer()

        btnSubmit.setOnClickListener {
            val enteredCode = etCode.text.toString().trim()
            if (enteredCode == generatedOtp) {
                countDownTimer?.cancel()
                val intent = Intent(this, ChangePasswordActivity::class.java)
                intent.putExtra("email", userEmail)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateAndStartTimer() {
        // Generate 6 digit OTP
        generatedOtp = (100000 + Random.nextInt(900000)).toString()
        
        // In a real app, you would send this to the user's email here
        Toast.makeText(this, "Your OTP is: $generatedOtp", Toast.LENGTH_LONG).show()

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(20000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTimer.text = "Expires in: ${millisUntilFinished / 1000}s"
            }

            override fun onFinish() {
                Toast.makeText(this@VerificationActivity, "OTP Expired! Generating new one...", Toast.LENGTH_SHORT).show()
                etCode.setText("")
                generateAndStartTimer() // Auto refresh with new OTP
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
