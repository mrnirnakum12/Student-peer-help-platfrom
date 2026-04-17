package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ShareExperienceActivity : AppCompatActivity() {

    private var selectedMediaUri: Uri? = null
    private var isVideoSelected: Boolean = false
    private var currentRating: Int = 0

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            handleMediaSelected(uri, false)
        } else {
            Toast.makeText(this, "No photo selected", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickVideo = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            handleMediaSelected(uri, true)
        } else {
            Toast.makeText(this, "No video selected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleMediaSelected(uri: Uri, isVideo: Boolean) {
        selectedMediaUri = uri
        isVideoSelected = isVideo
        
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val cvPreview = findViewById<CardView>(R.id.cvPreview)
        val ivPreview = findViewById<ImageView>(R.id.ivPreview)
        
        cvPreview.visibility = View.VISIBLE
        if (isVideo) {
            ivPreview.setImageResource(android.R.drawable.presence_video_online) // Dummy video icon
            ivPreview.setColorFilter(android.graphics.Color.parseColor("#4285F4"))
        } else {
            ivPreview.clearColorFilter()
            ivPreview.setImageURI(uri)
        }
        Toast.makeText(this, "Media attached", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_share_experience)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.llAddPhoto).setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        findViewById<LinearLayout>(R.id.llAddVideo).setOnClickListener {
            pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
        }
        
        setupStars()

        findViewById<Button>(R.id.btnPost).setOnClickListener {
            val title = findViewById<EditText>(R.id.etPostTitle).text.toString().trim()
            val details = findViewById<EditText>(R.id.etDetails).text.toString().trim()
            val course = findViewById<EditText>(R.id.etCourse).text.toString().trim()

            if (title.isEmpty() || details.isEmpty()) {
                Toast.makeText(this, "Title and Details are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveExperiencePost(title, details, course)

            Toast.makeText(this, "Experience Shared Successfully", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupStars() {
        val stars = listOf(
            findViewById<ImageView>(R.id.ivStar1),
            findViewById<ImageView>(R.id.ivStar2),
            findViewById<ImageView>(R.id.ivStar3),
            findViewById<ImageView>(R.id.ivStar4),
            findViewById<ImageView>(R.id.ivStar5)
        )

        stars.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                currentRating = index + 1
                updateStarUI(stars)
            }
        }
    }

    private fun updateStarUI(stars: List<ImageView>) {
        stars.forEachIndexed { index, imageView ->
            if (index < currentRating) {
                imageView.setImageResource(android.R.drawable.btn_star_big_on)
                imageView.setColorFilter(android.graphics.Color.parseColor("#FFEB3B"))
            } else {
                imageView.setImageResource(android.R.drawable.btn_star_big_off)
                imageView.setColorFilter(android.graphics.Color.parseColor("#CCCCCC"))
            }
        }
    }

    private fun saveExperiencePost(title: String, details: String, course: String) {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("experiences", null)
        
        val type = object : TypeToken<List<ExperiencePost>>() {}.type
        val experiences: MutableList<ExperiencePost> = if (json != null) {
            Gson().fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }

        val userName = sharedPrefs.getString("user_name", "Student") ?: "Student"

        val experiencePost = ExperiencePost(
            id = System.currentTimeMillis().toString(),
            userName = userName,
            title = title,
            details = details,
            course = course,
            mediaUri = selectedMediaUri?.toString(),
            isVideo = isVideoSelected,
            rating = currentRating,
            timestamp = System.currentTimeMillis()
        )

        experiences.add(0, experiencePost)

        val newJson = Gson().toJson(experiences)
        sharedPrefs.edit().putString("experiences", newJson).apply()
    }
}
