package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.goldencoffee.databinding.ItemOrderBinding
import com.goldencoffee.model.Order
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(private val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.tvOrderId.text = "Mã đơn: #${order.orderId}"
            binding.tvStatus.text = order.status
            binding.tvDate.text = order.date
            binding.tvTotal.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", order.totalPrice)
            
            val itemNames = order.items.joinToString(", ") { "${it.quantity}x ${it.product.name}" }
            binding.tvItems.text = itemNames

            binding.root.setOnClickListener { onItemClick(order) }
        }
    }
}