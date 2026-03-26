package com.goldencoffee.repository

import com.goldencoffee.model.Order

object OrderManager {
    private val orders = mutableListOf<Order>()

    fun addOrder(order: Order) {
        orders.add(0, order)
    }

    fun getOrders(): List<Order> = orders
}