package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.goldencoffee.R
import com.goldencoffee.databinding.ItemCategoryBinding
import com.goldencoffee.model.Category

class CategoryAdapter(
    private var categories: MutableList<Category>,
    private val onItemClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    private var selectedPosition = 0

    inner class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categories[position]
        val context = holder.itemView.context
        
        holder.binding.tvName.text = category.name
        
        // Load icon từ trường 'imageUrl' (link GitHub/Firebase của bạn)
        if (!category.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.binding.ivIcon.context)
                .load(category.imageUrl)
                .placeholder(R.drawable.ic_coffee)
                .into(holder.binding.ivIcon)
        } else {
            // Ảnh mặc định nếu link trống
            holder.binding.ivIcon.setImageResource(R.drawable.ic_coffee)
        }

        if (selectedPosition == position) {
            holder.binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, R.color.accent))
            holder.binding.cardCategory.strokeColor = ContextCompat.getColor(context, R.color.primary)
            holder.binding.tvName.setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
            holder.binding.ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary_dark))
        } else {
            holder.binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
            holder.binding.cardCategory.strokeColor = ContextCompat.getColor(context, R.color.divider)
            holder.binding.tvName.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            holder.binding.ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.text_secondary))
        }

        holder.itemView.setOnClickListener {
            val oldPos = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(oldPos)
            notifyItemChanged(selectedPosition)
            onItemClick(category)
        }
    }

    override fun getItemCount() = categories.size

    fun updateData(newCategories: List<Category>) {
        categories.clear()
        // Chỉ thêm những danh mục đang hoạt động (isActive == true)
        categories.addAll(newCategories.filter { it.isActive })
        notifyDataSetChanged()
    }
}