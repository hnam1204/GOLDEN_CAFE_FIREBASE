package com.goldencoffee.ui.activities

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityProductDetailBinding
import com.goldencoffee.model.Product
import com.goldencoffee.repository.CartManager
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding
    private var quantity = 1
    private var selectedSize = "M"
    private var selectedSugar = "100%"
    private var selectedIce = "100%"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val product = intent.getSerializableExtra("product") as? Product ?: return

        setupUI(product)
        setupListeners(product)
    }

    private fun setupUI(product: Product) {
        binding.apply {
            tvName.text = product.name
            tvPrice.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", product.price)
            tvDescription.text = product.description
            tvQuantity.text = quantity.toString()

            // Load image with Glide
            if (!product.imageUrl.isNullOrEmpty()) {
                Glide.with(this@ProductDetailActivity)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_coffee)
                    .into(ivProduct)
            } else {
                ivProduct.setImageResource(R.drawable.ic_coffee)
            }

            // Kiểm tra theo categoryKey hoặc categoryName
            // Nếu là bánh (dessert) thì ẩn các lựa chọn size, đường, đá và ghi chú
            if (product.categoryKey == "dessert" || product.categoryName == "Bánh Ngọt") {
                tvSizeTitle.visibility = View.GONE
                toggleSize.visibility = View.GONE
                tvSugarTitle.visibility = View.GONE
                toggleSugar.visibility = View.GONE
                tvIceTitle.visibility = View.GONE
                toggleIce.visibility = View.GONE
                tvNoteTitle.visibility = View.GONE
                tilNote.visibility = View.GONE
                
                // Reset giá trị mặc định cho bánh
                selectedSize = ""
                selectedSugar = ""
                selectedIce = ""
            }
            
            // Trạng thái nút bấm nếu hết hàng
            if (!product.isAvailable) {
                btnAddToCart.isEnabled = false
                btnAddToCart.text = "Tạm hết hàng"
                btnAddToCart.alpha = 0.5f
            }
        }
    }

    private fun setupListeners(product: Product) {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnPlus.setOnClickListener {
            quantity++
            binding.tvQuantity.text = quantity.toString()
            it.startAnimation(AnimationUtils.loadAnimation(this, R.anim.click_scale))
        }

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.tvQuantity.text = quantity.toString()
                it.startAnimation(AnimationUtils.loadAnimation(this, R.anim.click_scale))
            }
        }

        binding.toggleSize.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedSize = when (checkedId) {
                    R.id.btnSizeL -> "L"
                    else -> "M"
                }
            }
        }

        binding.toggleSugar.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedSugar = when (checkedId) {
                    R.id.btnSugar0 -> "0%"
                    R.id.btnSugar50 -> "50%"
                    else -> "100%"
                }
            }
        }

        binding.toggleIce.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedIce = when (checkedId) {
                    R.id.btnIce0 -> "0%"
                    R.id.btnIce50 -> "50%"
                    else -> "100%"
                }
            }
        }

        binding.btnAddToCart.setOnClickListener {
            val note = if (binding.tilNote.visibility == View.VISIBLE) {
                binding.etNote.text.toString().trim()
            } else {
                ""
            }
            CartManager.addToCart(this, product, quantity, selectedSize, selectedSugar, selectedIce, note)
            it.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce))
            Toast.makeText(this, getString(R.string.added_to_cart), Toast.LENGTH_SHORT).show()
            it.postDelayed({ finish() }, 500)
        }
    }
}