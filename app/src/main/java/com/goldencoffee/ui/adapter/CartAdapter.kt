package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.goldencoffee.R
import com.goldencoffee.databinding.ItemCartBinding
import com.goldencoffee.model.CartItem
import java.util.Locale

class CartAdapter(
    private var items: List<CartItem>,
    private val onQuantityChange: ((CartItem, Int) -> Unit)? = null,
    private val onDeleteClick: ((CartItem) -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvName.text = item.product.name
            
            tvOptions.text = holder.itemView.context.getString(
                R.string.cart_item_options,
                item.size,
                item.sugar,
                item.ice
            )

            if (!item.note.isNullOrBlank()) {
                tvNote.visibility = View.VISIBLE
                tvNote.text = "Ghi chú: ${item.note}"
            } else {
                tvNote.visibility = View.GONE
            }
            
            tvPrice.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", item.totalPrice)
            tvQuantity.text = item.quantity.toString()
            
            // Ẩn các nút điều khiển nếu không có callback (dùng trong OrderDetail)
            val isReadOnly = onQuantityChange == null || onDeleteClick == null
            if (isReadOnly) {
                btnPlus.visibility = View.GONE
                btnMinus.visibility = View.GONE
                btnDelete.visibility = View.GONE
                // Hiển thị text số lượng rõ ràng hơn nếu không có nút bấm
                tvQuantity.text = "x${item.quantity}"
            } else {
                btnPlus.visibility = View.VISIBLE
                btnMinus.visibility = View.VISIBLE
                btnDelete.visibility = View.VISIBLE
            }

            val imageUrl = item.product.imageUrl
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(ivProduct.context)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.ic_coffee)
                    .error(R.drawable.ic_den)
                    .into(ivProduct)
            } else {
                ivProduct.setImageResource(R.drawable.ic_coffee)
            }

            btnPlus.setOnClickListener { 
                it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.click_scale))
                onQuantityChange?.invoke(item, item.quantity + 1) 
            }
            btnMinus.setOnClickListener { 
                if (item.quantity > 1) {
                    it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.click_scale))
                    onQuantityChange?.invoke(item, item.quantity - 1)
                }
            }
            btnDelete.setOnClickListener {
                it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.click_scale))
                onDeleteClick?.invoke(item)
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}