package com.goldencoffee.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityOrderSuccessBinding
import java.util.Locale

class OrderSuccessActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra("orderId") ?: ""
        val total = intent.getDoubleExtra("total", 0.0)

        val description = "${getString(R.string.order_preparing_desc)}\n${getString(R.string.order_id_label, orderId)}"
        binding.tvOrderDetails.text = description
        binding.tvTotal.text = formatPrice(total)

        binding.btnBackHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun formatPrice(price: Double): String {
        val locale = Locale.forLanguageTag("vi-VN")
        return String.format(locale, "%,.0f đ", price)
    }
}