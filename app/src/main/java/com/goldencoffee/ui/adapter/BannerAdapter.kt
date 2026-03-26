package com.goldencoffee.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.goldencoffee.R
import com.goldencoffee.databinding.ItemBannerBinding

data class BannerItem(
    val title: String = "",
    val desc: String = "",
    val imageUrl: String = "",
    val imageRes: Int = 0, // Dùng làm fallback hoặc ảnh mặc định
    val bgColor: Int = 0
)

class BannerAdapter(private var items: List<BannerItem>) : RecyclerView.Adapter<BannerAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemBannerBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateData(newItems: List<BannerItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (items.isEmpty()) return
        
        val item = items[position % items.size]
        holder.binding.apply {
            if (item.title.isNotEmpty()) {
                layoutText.visibility = View.VISIBLE
                tvBannerTitle.text = item.title
                tvBannerDesc.text = item.desc
            } else {
                layoutText.visibility = View.GONE
            }
            
            // Ưu tiên load từ URL nếu có, nếu không thì dùng resource ID
            val imageSource: Any = if (item.imageUrl.isNotEmpty()) item.imageUrl else item.imageRes
            
            Glide.with(ivBannerImage.context)
                .load(imageSource)
                .centerCrop()
                .placeholder(R.drawable.ic_banner) // Ảnh chờ
                .error(R.drawable.ic_banner)       // Ảnh lỗi
                .into(ivBannerImage)

            if (item.bgColor != 0) {
                bannerContainer.setBackgroundResource(item.bgColor)
            }
        }
    }

    override fun getItemCount(): Int = if (items.isNotEmpty()) Int.MAX_VALUE else 0
    
    // Hàm lấy kích thực của danh sách
    fun getRealCount(): Int = items.size
}