package com.example.rku_studetnt

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.content.ClipData
import android.content.ClipboardManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ExperienceActivity : AppCompatActivity() {
    private var activeReplyComment: Comment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_experience)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<FloatingActionButton>(R.id.fabAddExperience).setOnClickListener {
            startActivity(Intent(this, ShareExperienceActivity::class.java))
        }

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadExperiences()
    }

    private fun loadExperiences() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("experiences", null)
        
        val type = object : TypeToken<MutableList<ExperiencePost>>() {}.type
        val experiences: MutableList<ExperiencePost> = if (json != null) {
            Gson().fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }

        val llPosts = findViewById<LinearLayout>(R.id.llPosts)
        llPosts.removeAllViews()
        
        val currentSessionUserName = sharedPrefs.getString("user_name", "Student") ?: "Student"

        for (post in experiences.toList()) {
            val view = layoutInflater.inflate(R.layout.item_experience_post, llPosts, false)
            
            val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
            val tvPostTitle = view.findViewById<TextView>(R.id.tvPostTitle)
            val tvPostDetails = view.findViewById<TextView>(R.id.tvPostDetails)
            val ivPostImage = view.findViewById<ImageView>(R.id.ivPostImage)
            val tvTime = view.findViewById<TextView>(R.id.tvTime)
            
            // Find these first so they can be accessed in the followCallback
            val ivDeletePost = view.findViewById<ImageView>(R.id.ivDeletePost)
            val btnFollowSquare = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnFollowSquare)

            tvUserName.text = post.userName ?: "Student"
            tvPostTitle.text = post.title ?: ""
            tvPostDetails.text = post.details ?: ""
            tvTime.text = "Just now"
            
            if (!post.mediaUri.isNullOrEmpty()) {
                ivPostImage.visibility = View.VISIBLE
                if (post.isVideo) {
                    ivPostImage.setImageResource(android.R.drawable.presence_video_online) // Dummy video preview
                    ivPostImage.setColorFilter(android.graphics.Color.parseColor("#4285F4"))
                } else {
                    ivPostImage.clearColorFilter()
                    try {
                        ivPostImage.setImageURI(Uri.parse(post.mediaUri))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else {
                ivPostImage.visibility = View.GONE
            }

            val stars = listOf(
                view.findViewById<ImageView>(R.id.ivPostStar1),
                view.findViewById<ImageView>(R.id.ivPostStar2),
                view.findViewById<ImageView>(R.id.ivPostStar3),
                view.findViewById<ImageView>(R.id.ivPostStar4),
                view.findViewById<ImageView>(R.id.ivPostStar5)
            )

            stars.forEachIndexed { index, imageView ->
                if (index < post.rating) {
                    imageView.setImageResource(android.R.drawable.btn_star_big_on)
                    imageView.setColorFilter(android.graphics.Color.parseColor("#FFEB3B"))
                } else {
                    imageView.setImageResource(android.R.drawable.btn_star_big_off)
                    imageView.setColorFilter(android.graphics.Color.parseColor("#DDDDDD"))
                }
            }

            // --- Commenting System ---
            val tvCommentsHeader = view.findViewById<TextView>(R.id.tvCommentsHeader)
            val llComments = view.findViewById<LinearLayout>(R.id.llComments)
            val etWriteComment = view.findViewById<android.widget.EditText>(R.id.etWriteComment)
            val btnPostComment = view.findViewById<android.widget.Button>(R.id.btnPostComment)

            // --- Social Stats ---
            val tvLikes = view.findViewById<TextView>(R.id.tvLikes)
            val tvCommentCount = view.findViewById<TextView>(R.id.tvCommentCount)
            val ivLike = view.findViewById<ImageView>(R.id.ivLike)
            val ivShare = view.findViewById<ImageView>(R.id.ivShare)
            
            tvLikes.text = post.likes.toString()
            tvCommentCount.text = post.comments.size.toString()
            
            ivLike.setOnClickListener {
                post.likes++
                tvLikes.text = post.likes.toString()
                sharedPrefs.edit().putString("experiences", Gson().toJson(experiences)).apply()
                android.widget.Toast.makeText(this, "Liked!", android.widget.Toast.LENGTH_SHORT).show()
                // Simple animation
                ivLike.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction {
                    ivLike.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                }.start()
            }
            
            ivShare.setOnClickListener {
                showSharePopup(post)
            }

            // --- Follow & Delete Logic ---
            if (currentSessionUserName == post.userName) {
                btnFollowSquare.visibility = View.GONE
                ivDeletePost.visibility = View.VISIBLE
            } else {
                btnFollowSquare.visibility = View.VISIBLE
                ivDeletePost.visibility = View.GONE
            }
            
            val followCallback = {
                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "default"
                val notificationsKey = "notifications_$uid"
                val notificationsJson = sharedPrefs.getString(notificationsKey, null)
                val typeN = object : TypeToken<MutableList<Notification>>() {}.type
                val notificationsList: MutableList<Notification> = if (notificationsJson != null) Gson().fromJson(notificationsJson, typeN) else mutableListOf()
                
                val newNotification = Notification(
                    id = System.currentTimeMillis().toString(),
                    title = "Follow Request",
                    description = "$currentSessionUserName wants to follow you!",
                    isFollowRequest = true,
                    requestSenderName = currentSessionUserName
                )
                
                notificationsList.add(0, newNotification)
                sharedPrefs.edit().putString(notificationsKey, Gson().toJson(notificationsList)).apply()
                
                btnFollowSquare.text = "Requested"
                btnFollowSquare.isEnabled = false
                btnFollowSquare.alpha = 0.6f
                android.widget.Toast.makeText(this, "Follow request sent!", android.widget.Toast.LENGTH_SHORT).show()
            }

            btnFollowSquare.setOnClickListener { followCallback() }

            ivDeletePost.setOnClickListener {
                experiences.remove(post)
                sharedPrefs.edit().putString("experiences", Gson().toJson(experiences)).apply()
                llPosts.removeView(view)
                val tvNoExperiences = findViewById<TextView>(R.id.tvNoExperiences)
                if (experiences.isEmpty()) tvNoExperiences?.visibility = View.VISIBLE
                android.widget.Toast.makeText(this, "Post deleted", android.widget.Toast.LENGTH_SHORT).show()
            }

            tvCommentsHeader.text = "Comments (${post.comments.size})"
            
            fun renderComment(comment: Comment, container: LinearLayout, isReply: Boolean) {
                val commentView = layoutInflater.inflate(R.layout.item_comment, container, false)
                commentView.findViewById<TextView>(R.id.tvCommenterName).text = comment.userName
                commentView.findViewById<TextView>(R.id.tvCommentTime).text = "Just now"
                commentView.findViewById<TextView>(R.id.tvCommentText).text = comment.text
                
                val tvReply = commentView.findViewById<TextView>(R.id.tvReply)
                val llReplies = commentView.findViewById<LinearLayout>(R.id.llReplies)
                
                if (isReply || currentSessionUserName != post.userName) {
                    tvReply.visibility = android.view.View.GONE
                } else {
                    tvReply.setOnClickListener {
                        activeReplyComment = comment
                        etWriteComment.hint = "Replying to ${comment.userName}..."
                        etWriteComment.requestFocus()
                    }
                }
                
                comment.replies.forEach { reply ->
                    renderComment(reply, llReplies, true)
                }
                
                container.addView(commentView)
            }

            post.comments.forEach { comment ->
                renderComment(comment, llComments, false)
            }

            btnPostComment.setOnClickListener {
                val commentText = etWriteComment.text.toString().trim()
                if (commentText.isNotEmpty()) {
                    val userName = sharedPrefs.getString("user_name", "Student") ?: "Student"
                    val newComment = Comment(userName = userName, text = commentText)
                    
                    if (activeReplyComment != null) {
                        activeReplyComment!!.replies.add(newComment)
                    } else {
                        post.comments.add(newComment)
                    }
                    
                    val newJson = Gson().toJson(experiences)
                    sharedPrefs.edit().putString("experiences", newJson).apply()
                    
                    llComments.removeAllViews()
                    post.comments.forEach { renderComment(it, llComments, false) }
                    
                    tvCommentsHeader.text = "Comments (${post.comments.size})"
                    tvCommentCount.text = post.comments.size.toString()
                    etWriteComment.text.clear()
                    etWriteComment.hint = "write a comment...."
                    activeReplyComment = null 
                    
                    android.widget.Toast.makeText(this, "Comment posted!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            llPosts.addView(view)
        }
        
        val tvNoExperiences = findViewById<TextView>(R.id.tvNoExperiences)
        if (experiences.isEmpty()) {
            tvNoExperiences?.visibility = View.VISIBLE
        } else {
            tvNoExperiences?.visibility = View.GONE
        }
    }

    private fun showSharePopup(post: ExperiencePost) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_share_post, null)
        
        // Use a consistent ID or random one for the mock link
        val randomId = post.id?.takeLast(6) ?: (1..6).map { (('a'..'z') + ('0'..'9')).random() }.joinToString("")
        val mockLink = "https://rku-student.app/exp/$randomId"
        
        val shareText = """
            Student Experience Shared! 🎓
            By: ${post.userName}
            Title: ${post.title}
            
            Check it out on RKU App:
            $mockLink
        """.trimIndent()
        
        android.widget.Toast.makeText(this, "Link Generated: $mockLink", android.widget.Toast.LENGTH_SHORT).show()
        
        view.findViewById<LinearLayout>(R.id.llShareInstagram).setOnClickListener {
            shareToApp("com.instagram.android", shareText)
            dialog.dismiss()
        }
        
        view.findViewById<LinearLayout>(R.id.llShareFacebook).setOnClickListener {
            shareToApp("com.facebook.katana", shareText)
            dialog.dismiss()
        }
        
        view.findViewById<LinearLayout>(R.id.llShareWhatsApp).setOnClickListener {
            shareToApp("com.whatsapp", shareText)
            dialog.dismiss()
        }
        
        view.findViewById<LinearLayout>(R.id.llShareLinkedIn).setOnClickListener {
            shareToApp("com.linkedin.android", shareText)
            dialog.dismiss()
        }
        
        view.findViewById<LinearLayout>(R.id.llCopyLink).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Experience Link", mockLink)
            clipboard.setPrimaryClip(clip)
            android.widget.Toast.makeText(this, "Link copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        
        dialog.setContentView(view)
        dialog.show()
    }

    private fun shareToApp(packageName: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        intent.`package` = packageName
        
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Fallback to generic share if app not found
            val chooser = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }, "Share via")
            startActivity(chooser)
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
            // Already on Experiences
        }
        findViewById<ImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
