package com.goldencoffee.model

import java.io.Serializable

data class CartItem(
    val product: Product = Product(),
    var quantity: Int = 0,
    val size: String = "M",
    val sugar: String = "100%",
    val ice: String = "100%",
    val topping: String? = null,
    val note: String? = ""
) : Serializable {
    val totalPrice: Double
        get() = product.price * quantity
}