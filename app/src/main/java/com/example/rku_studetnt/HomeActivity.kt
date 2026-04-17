package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class HomeActivity : AppCompatActivity() {
    private lateinit var promotionsAdapter: PromotionsAdapter
    private val promotions = mutableListOf<Promotion>()
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        findViewById<ImageView>(R.id.ivNotificationHeader).setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }

        findViewById<ImageView>(R.id.ivProfileTop).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<FloatingActionButton>(R.id.fabHelpRequests).setOnClickListener {
            startActivity(Intent(this, HelpRequestsActivity::class.java))
        }

        setupBottomNavigation()
        setGreetingMessage()
        setupPromotions()
        fetchUserNameFromFirebase()
        // loadHomePromotions is called in onResume
    }

    override fun onResume() {
        super.onResume()
        // Refresh greeting in case name was updated in background
        setGreetingMessage()
        loadHomePromotions()
        loadHomeExperiences()
    }

    private fun loadHomeExperiences() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("experiences", null)
        val tvEmpty = findViewById<TextView>(R.id.tvNoExperiences)
        val llHomeExperiences = findViewById<android.widget.LinearLayout>(R.id.llHomeExperiences)
        
        llHomeExperiences?.removeAllViews()
        
        if (json != null) {
            val type = object : TypeToken<List<ExperiencePost>>() {}.type
            val fullList: List<ExperiencePost> = com.google.gson.Gson().fromJson(json, type) ?: emptyList()
            
            val previewList = fullList.take(2)
            if (previewList.isEmpty()) {
                tvEmpty?.visibility = View.VISIBLE
                llHomeExperiences?.visibility = View.GONE
            } else {
                tvEmpty?.visibility = View.GONE
                llHomeExperiences?.visibility = View.VISIBLE
                
                previewList.forEach { post ->
                   val view = layoutInflater.inflate(R.layout.item_experience_post, llHomeExperiences, false)
                   
                   view.findViewById<TextView>(R.id.tvUserName).text = post.userName ?: "Student"
                   view.findViewById<TextView>(R.id.tvPostTitle).text = post.title ?: ""
                   view.findViewById<TextView>(R.id.tvPostDetails).text = post.details ?: ""
                   view.findViewById<TextView>(R.id.tvTime).text = "Recent post"
                   
                   if (!post.mediaUri.isNullOrEmpty()) {
                       val ivPostImage = view.findViewById<ImageView>(R.id.ivPostImage)
                       ivPostImage.visibility = View.VISIBLE
                       if (post.isVideo) {
                           ivPostImage.setImageResource(android.R.drawable.presence_video_online)
                           ivPostImage.setColorFilter(android.graphics.Color.parseColor("#4285F4"))
                       } else {
                           ivPostImage.clearColorFilter()
                           try {
                               ivPostImage.setImageURI(android.net.Uri.parse(post.mediaUri))
                           } catch (e: Exception) {
                               e.printStackTrace()
                           }
                       }
                   } else {
                       view.findViewById<ImageView>(R.id.ivPostImage).visibility = View.GONE
                   }
                   
                   view.findViewById<android.widget.LinearLayout>(R.id.llComments).visibility = View.GONE
                   view.findViewById<TextView>(R.id.tvCommentsHeader).visibility = View.GONE
                   view.findViewById<View>(R.id.btnFollowSquare).visibility = View.VISIBLE
                   
                   val etWriteComment = view.findViewById<android.widget.EditText>(R.id.etWriteComment)
                   (etWriteComment.parent as? View)?.visibility = View.GONE
                   
                   view.setOnClickListener {
                       startActivity(Intent(this, ExperienceActivity::class.java))
                   }
                   llHomeExperiences?.addView(view)
                }
            }
        } else {
            tvEmpty?.visibility = View.VISIBLE
            llHomeExperiences?.visibility = View.GONE
        }
    }

    private fun setupPromotions() {
        val rvPromotions = findViewById<RecyclerView>(R.id.rvHomePromotions)
        rvPromotions?.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        promotionsAdapter = PromotionsAdapter(promotions)
        rvPromotions?.adapter = promotionsAdapter

        findViewById<TextView>(R.id.tvExplorePromotions)?.setOnClickListener {
            startActivity(Intent(this, PromotionsActivity::class.java))
        }
    }

    private fun loadHomePromotions() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("promotions", null)
        
        promotions.clear()
        if (json != null) {
            val type = object : TypeToken<List<Promotion>>() {}.type
            val savedList: List<Promotion> = Gson().fromJson(json, type)
            promotions.addAll(savedList.take(5))
        }
        
        promotionsAdapter.notifyDataSetChanged()
        
        val tvEmpty = findViewById<TextView>(R.id.tvNoPromotions)
        val rvPromotions = findViewById<RecyclerView>(R.id.rvHomePromotions)
        
        if (promotions.isEmpty()) {
            tvEmpty?.visibility = View.VISIBLE
            rvPromotions?.visibility = View.GONE
        } else {
            tvEmpty?.visibility = View.GONE
            rvPromotions?.visibility = View.VISIBLE
        }
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivHome).setOnClickListener { }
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
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setGreetingMessage() {
        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val c = Calendar.getInstance()
        val timeOfDay = c.get(Calendar.HOUR_OF_DAY)

        val greeting = when (timeOfDay) {
            in 0..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }

        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val userName = sharedPrefs.getString("user_name", null) ?: "User"
        tvGreeting.text = "$greeting, $userName!"
        Log.d("USER_DATA", "Home greeting — Name from prefs: $userName")
    }

    private fun fetchUserNameFromFirebase() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val userRef = FirebaseDatabase.getInstance().getReference("users").child(userId)
        
        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fullName = snapshot.child("fullName").getValue(String::class.java)
                if (fullName != null) {
                    val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().putString("user_name", fullName).apply()
                    setGreetingMessage() // Refresh greeting with actual name
                    Log.d("USER_DATA", "Home Firebase fetch — Name: $fullName")
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.d("USER_DATA", "Home Firebase fetch cancelled: ${error.message}")
            }
        })
    }
}
