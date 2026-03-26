package com.goldencoffee.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.goldencoffee.databinding.ActivityOrderDetailBinding
import com.goldencoffee.model.Order
import com.goldencoffee.ui.adapter.CartAdapter
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val order = intent.getSerializableExtra("ORDER") as? Order
        if (order == null) {
            finish()
            return
        }

        setupUI(order)
    }

    private fun setupUI(order: Order) {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.tvOrderId.text = "Mã đơn: #${order.orderId}"
        binding.tvOrderDate.text = "Ngày đặt: ${order.date}"
        binding.tvStatus.text = order.status
        
        binding.tvCustomerName.text = order.customerName
        binding.tvCustomerPhone.text = order.customerPhone
        binding.tvDeliveryAddress.text = order.deliveryAddress
        
        binding.tvPaymentMethod.text = order.paymentMethod
        binding.tvTotalPrice.text = String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", order.totalPrice)

        // Truyền null cho các callback để kích hoạt chế độ chỉ xem (ẩn nút +/-/xóa)
        val adapter = CartAdapter(order.items, null, null)
        
        binding.rvOrderItems.layoutManager = LinearLayoutManager(this)
        binding.rvOrderItems.adapter = adapter
    }
}