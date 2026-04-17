package com.example.rku_studetnt

data class ExperiencePost(
    val id: String? = null,
    val userName: String? = null,
    val title: String? = null,
    val details: String? = null,
    val course: String? = null,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val rating: Int = 0,
    val timestamp: Long = 0L,
    var likes: Int = 0,
    var comments: MutableList<Comment> = mutableListOf()
)
