package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.goldencoffee.R
import com.goldencoffee.databinding.ItemProductBinding
import com.goldencoffee.model.Product
import java.util.Locale

class ProductAdapter(
    private var products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.binding.apply {
            tvName.text = product.name
            // Sử dụng categoryName mới thay cho category cũ
            tvCategory.text = product.categoryName
            tvPrice.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", product.price)
            
            // Logic load ảnh GitHub Raw
            if (!product.imageUrl.isNullOrEmpty()) {
                Glide.with(ivProduct.context)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_coffee)
                    .error(R.drawable.ic_den)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(ivProduct)
            } else {
                ivProduct.setImageResource(R.drawable.ic_coffee)
            }
            
            // Hiển thị trạng thái "Hết hàng" nếu isAvailable = false
            root.alpha = if (product.isAvailable) 1.0f else 0.5f
            btnAdd.isEnabled = product.isAvailable

            root.setOnClickListener { 
                it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.click_scale))
                onItemClick(product) 
            }
            
            btnAdd.setOnClickListener { 
                it.startAnimation(AnimationUtils.loadAnimation(it.context, R.anim.click_scale))
                onItemClick(product)
            }
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}