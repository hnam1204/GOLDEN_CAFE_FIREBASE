package com.goldencoffee.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.io.Serializable

data class User(
    var id: String = "",
    var fullName: String = "",
    var email: String = "",
    var phone: String = "",
    var role: String = "customer", // customer, admin
    var avatar: String = "",
    var points: Int = 0,
    var address: String = "",
    
    @get:PropertyName("createdAt")
    @set:PropertyName("createdAt")
    var createdAt: Long? = null
) : Serializable {
    // Constructor mặc định cho Firebase
    constructor() : this("", "", "", "", "customer", "", 0, "", null)
}