package com.example.rku_studetnt

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class ChatActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)
    }
}
