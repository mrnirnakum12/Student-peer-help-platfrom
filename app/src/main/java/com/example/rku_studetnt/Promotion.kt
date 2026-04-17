package com.example.rku_studetnt

import java.util.UUID

data class Promotion(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = "",
    val mediaUriStr: String? = null,
    val isVideo: Boolean = false,
    val likesCount: Int = 0
)
