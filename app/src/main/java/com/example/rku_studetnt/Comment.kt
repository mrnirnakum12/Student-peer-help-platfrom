package com.example.rku_studetnt

data class Comment(
    val userName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    var replies: MutableList<Comment> = mutableListOf()
)
