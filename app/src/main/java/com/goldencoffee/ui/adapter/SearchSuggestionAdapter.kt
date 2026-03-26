package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.goldencoffee.R
import com.goldencoffee.databinding.ItemSearchSuggestionBinding
import com.goldencoffee.model.Product
import java.util.Locale

class SearchSuggestionAdapter(
    private var products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<SearchSuggestionAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSearchSuggestionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchSuggestionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.binding.apply {
            tvName.text = product.name
            tvCategory.text = product.categoryName
            tvPrice.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", product.price)
            
            // Load image with Glide from Firebase URL (GitHub Raw)
            if (!product.imageUrl.isNullOrEmpty()) {
                Glide.with(ivProduct.context)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_coffee)
                    .error(R.drawable.ic_den)
                    .into(ivProduct)
            } else {
                ivProduct.setImageResource(R.drawable.ic_coffee)
            }

            root.setOnClickListener { onItemClick(product) }
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}