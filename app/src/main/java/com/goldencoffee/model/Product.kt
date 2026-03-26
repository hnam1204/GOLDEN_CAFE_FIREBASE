package com.goldencoffee.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.io.Serializable

data class Product(
    var id: Long = 0,
    var name: String = "",
    var description: String = "",
    var price: Double = 0.0,
    
    @get:PropertyName("imageUrl")
    @set:PropertyName("imageUrl")
    var imageUrl: String = "",
    
    var rating: Double = 0.0,
    var categoryId: Long = 0,
    var categoryName: String = "",
    var categoryKey: String = "",
    var isAvailable: Boolean = true,
    
    @get:Exclude
    @set:Exclude
    var createdAt: Long? = null 
) : Serializable {
    constructor() : this(0, "", "", 0.0, "", 0.0, 0, "", "", true, null)
}