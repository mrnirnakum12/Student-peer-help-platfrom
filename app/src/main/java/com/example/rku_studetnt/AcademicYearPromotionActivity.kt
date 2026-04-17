package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AcademicYearPromotionActivity : AppCompatActivity() {

    private var selectedMediaUri: String? = null
    private var isVideoSelected: Boolean = false

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                // Ignore if unable to take persistable permission
            }
            selectedMediaUri = uri.toString()
            isVideoSelected = false
            Toast.makeText(this, "Photo selected successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickVideo = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                // Ignore if unable to take persistable permission
            }
            selectedMediaUri = uri.toString()
            isVideoSelected = true
            Toast.makeText(this, "Video selected successfully", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_academic_year_promotion)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        val llRoot = findViewById<android.view.View>(R.id.llRoot)
        KeyboardScrollHelper.attach(scrollView, llRoot)

        findViewById<LinearLayout>(R.id.llAddPhoto).setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        findViewById<LinearLayout>(R.id.llAddVideo).setOnClickListener {
            pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
        }

        findViewById<Button>(R.id.btnUnpublish).setOnClickListener {
            Toast.makeText(this, "Unpublished", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnPublish).setOnClickListener {
            val title = findViewById<EditText>(R.id.etTitle).text.toString().trim()
            val desc = findViewById<EditText>(R.id.etDescription).text.toString().trim()
            
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPromo = Promotion(
                title = title,
                description = desc,
                mediaUriStr = selectedMediaUri,
                isVideo = isVideoSelected
            )

            val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val json = sharedPrefs.getString("promotions", null)
            val type = object : TypeToken<MutableList<Promotion>>() {}.type
            val list: MutableList<Promotion> = if (json != null) Gson().fromJson(json, type) else mutableListOf()
            
            list.add(0, newPromo)
            sharedPrefs.edit().putString("promotions", Gson().toJson(list)).apply()

            Toast.makeText(this, "Promotion Published", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
