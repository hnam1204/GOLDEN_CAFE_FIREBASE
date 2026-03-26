package com.goldencoffee.model

import java.io.Serializable

data class Order(
    var orderId: String = "",
    var userId: String = "",
    var items: List<CartItem> = emptyList(),
    var totalPrice: Double = 0.0,
    var date: String = "",
    var status: String = "Đang chuẩn bị",
    var customerName: String = "",
    var customerPhone: String = "",
    var deliveryAddress: String = "",
    var paymentMethod: String = "Tiền mặt"
) : Serializable {
    constructor() : this("", "", emptyList(), 0.0, "", "Đang chuẩn bị", "", "", "", "Tiền mặt")
}