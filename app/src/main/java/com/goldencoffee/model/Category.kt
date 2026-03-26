package com.goldencoffee.model

import com.google.firebase.Timestamp

data class Category(
    var id: Long = 0L,
    var name: String = "",
    var key: String = "",
    var imageUrl: String = "",
    var isActive: Boolean = true,
    var createdAt: Timestamp? = null
)