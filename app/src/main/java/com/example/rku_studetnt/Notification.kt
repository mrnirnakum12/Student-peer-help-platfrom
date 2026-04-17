package com.example.rku_studetnt

data class Notification(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val isFollowRequest: Boolean = false,
    val requestSenderName: String? = null,
    val isAdmin: Boolean = false
)
