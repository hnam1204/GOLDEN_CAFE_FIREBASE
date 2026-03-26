package com.goldencoffee.ui.activities

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityCheckoutBinding
import com.goldencoffee.model.Order
import com.goldencoffee.model.User
import com.goldencoffee.repository.CartManager
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.repository.OrderManager
import com.goldencoffee.utils.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class CheckoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCheckoutBinding
    private lateinit var sessionManager: SessionManager
    private var currentUser: User? = null
    
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        currentUser = sessionManager.getUser()

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val total = CartManager.getTotalPrice() + 10000.0
        binding.tvTotal.text = formatPrice(total)
        
        currentUser?.let { user ->
            if (user.address.isNotEmpty()) {
                binding.cardExistingAddress.visibility = View.VISIBLE
                binding.tvSavedName.text = user.fullName
                binding.tvSavedPhone.text = user.phone
                binding.tvSavedAddress.text = user.address
                selectExistingAddress()
            } else {
                binding.cardExistingAddress.visibility = View.GONE
                selectNewAddress()
            }
        } ?: run {
            binding.cardExistingAddress.visibility = View.GONE
            selectNewAddress()
        }
        
        binding.rbCash.isChecked = true
    }

    private fun selectExistingAddress() {
        binding.rbExistingAddress.isChecked = true
        binding.rbNewAddress.isChecked = false
        binding.layoutExistingAddressInfo.visibility = View.VISIBLE
        binding.layoutNewAddressInputs.visibility = View.GONE
    }

    private fun selectNewAddress() {
        binding.rbNewAddress.isChecked = true
        binding.rbExistingAddress.isChecked = false
        binding.layoutExistingAddressInfo.visibility = View.GONE
        binding.layoutNewAddressInputs.visibility = View.VISIBLE
    }

    private fun formatPrice(price: Double): String {
        val locale = Locale.forLanguageTag("vi-VN")
        return String.format(locale, "%,.0f đ", price)
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.cardExistingAddress.setOnClickListener { selectExistingAddress() }
        binding.rbExistingAddress.setOnClickListener { selectExistingAddress() }
        
        binding.rbNewAddress.setOnClickListener { selectNewAddress() }
        binding.rbNewAddress.parent.let {
            (it as? View)?.setOnClickListener { selectNewAddress() }
        }

        binding.rgPayment.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbBank) {
                binding.layoutQR.visibility = View.VISIBLE
                loadQRCode()
            } else {
                binding.layoutQR.visibility = View.GONE
            }
        }

        binding.btnPlaceOrder.setOnClickListener {
            val name: String
            val phone: String
            val address: String

            if (binding.rbExistingAddress.isChecked) {
                name = currentUser?.fullName ?: ""
                phone = currentUser?.phone ?: ""
                address = currentUser?.address ?: ""
            } else {
                name = binding.etName.text.toString().trim()
                phone = binding.etPhone.text.toString().trim()
                address = binding.etAddress.text.toString().trim()
            }

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin giao hàng", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length !in 10..11) {
                Toast.makeText(this, "Số điện thoại không hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val paymentMethod = if (binding.rbCash.isChecked) "Tiền mặt" else "Chuyển khoản"

            // Nếu là địa chỉ mới, tự động cập nhật vào profile
            if (binding.rbNewAddress.isChecked) {
                updateUserContact(name, phone, address)
            }

            placeOrder(name, phone, address, paymentMethod)
        }
    }

    private fun updateUserContact(name: String, phone: String, address: String) {
        currentUser?.let {
            it.fullName = name
            it.phone = phone
            it.address = address
            sessionManager.saveUser(it)
            
            lifecycleScope.launch {
                FirestoreRepository.saveUser(it)
            }
        }
    }

    private fun placeOrder(name: String, phone: String, address: String, paymentMethod: String) {
        binding.btnPlaceOrder.isEnabled = false
        binding.btnPlaceOrder.text = "Đang xử lý..."

        val orderId = "GC${System.currentTimeMillis().toString().takeLast(6)}"
        val sdf = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault())
        val date = sdf.format(Date())
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        
        val order = Order(
            orderId = orderId,
            userId = userId,
            items = ArrayList(CartManager.getCartItems()),
            totalPrice = CartManager.getTotalPrice() + 10000.0,
            date = date,
            status = "Đang chuẩn bị",
            customerName = name,
            customerPhone = phone,
            deliveryAddress = address,
            paymentMethod = paymentMethod
        )

        lifecycleScope.launch {
            val success = FirestoreRepository.saveOrder(order)
            if (success) {
                OrderManager.addOrder(order)
                CartManager.clearCart(this@CheckoutActivity)

                val intent = Intent(this@CheckoutActivity, OrderSuccessActivity::class.java)
                intent.putExtra("orderId", orderId)
                intent.putExtra("total", order.totalPrice)
                startActivity(intent)
                finish()
            } else {
                binding.btnPlaceOrder.isEnabled = true
                binding.btnPlaceOrder.text = "Đặt hàng ngay"
                Toast.makeText(this@CheckoutActivity, "Lỗi khi lưu đơn hàng. Vui lòng thử lại!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadQRCode() {
        binding.progressBar.visibility = View.VISIBLE
        val amount = (CartManager.getTotalPrice() + 10000).toInt()
        val orderId = "GC${System.currentTimeMillis().toString().takeLast(6)}"
        
        val qrUrl = "https://img.vietqr.io/image/mbbank-195989-compact2.png?amount=$amount&addInfo=Thanh toan don hang $orderId&accountName=NGUYEN HAI NAM"

        executor.execute {
            try {
                val url = URL(qrUrl)
                val connection = url.openConnection()
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                val inputStream = connection.getInputStream()
                val bitmap = BitmapFactory.decodeStream(inputStream)
                
                handler.post {
                    binding.progressBar.visibility = View.GONE
                    if (bitmap != null) {
                        binding.ivQR.setImageBitmap(bitmap)
                    } else {
                        Toast.makeText(this, "Không thể tạo mã QR", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                handler.post {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Lỗi kết nối mạng: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}