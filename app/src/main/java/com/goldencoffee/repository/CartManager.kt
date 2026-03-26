package com.goldencoffee.repository

import android.content.Context
import android.provider.Settings
import com.goldencoffee.model.CartItem
import com.goldencoffee.model.Product
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object CartManager {
    private val cartItems = mutableListOf<CartItem>()
    private val scope = CoroutineScope(Dispatchers.Main)
    private val auth = FirebaseAuth.getInstance()
    private var deviceId: String? = null

    fun getCartItems(): List<CartItem> = cartItems

    // Lấy ID định danh duy nhất cho khách (DeviceId)
    private fun getGuestId(context: Context): String {
        return deviceId ?: Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID).also {
            deviceId = it
        }
    }

    // Lấy ID hiện tại (Ưu tiên UserId nếu đã đăng nhập, ngược lại dùng DeviceId)
    private fun getCurrentIdentifier(context: Context): String {
        return auth.currentUser?.uid ?: getGuestId(context)
    }

    // Tải giỏ hàng
    fun loadCart(context: Context, onComplete: () -> Unit = {}) {
        val identifier = getCurrentIdentifier(context)
        scope.launch {
            val items = withContext(Dispatchers.IO) {
                FirestoreRepository.getCart(identifier)
            }
            cartItems.clear()
            cartItems.addAll(items)
            onComplete()
        }
    }

    private fun syncWithFirebase(context: Context) {
        val identifier = getCurrentIdentifier(context)
        scope.launch {
            withContext(Dispatchers.IO) {
                FirestoreRepository.saveCart(identifier, cartItems)
            }
        }
    }

    // Chuyển giỏ hàng từ khách sang tài khoản khi đăng nhập
    fun mergeGuestCartToUser(context: Context, userId: String) {
        val guestId = getGuestId(context)
        scope.launch {
            val guestItems = withContext(Dispatchers.IO) {
                FirestoreRepository.getCart(guestId)
            }
            
            if (guestItems.isNotEmpty()) {
                // Hợp nhất dữ liệu hiện có
                guestItems.forEach { guestItem ->
                    val existing = cartItems.find { 
                        it.product.id == guestItem.product.id && it.size == guestItem.size 
                    }
                    if (existing != null) {
                        existing.quantity += guestItem.quantity
                    } else {
                        cartItems.add(guestItem)
                    }
                }
                // Lưu lên User ID và xóa ở Guest ID
                withContext(Dispatchers.IO) {
                    FirestoreRepository.saveCart(userId, cartItems)
                    FirestoreRepository.saveCart(guestId, emptyList())
                }
            }
        }
    }

    fun addToCart(context: Context, product: Product, quantity: Int, size: String, sugar: String, ice: String, note: String = "") {
        val existingItem = cartItems.find { 
            it.product.id == product.id && it.size == size && it.sugar == sugar && it.ice == ice && it.note == note
        }
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            cartItems.add(CartItem(product, quantity, size, sugar, ice, note = note))
        }
        syncWithFirebase(context)
    }

    fun removeItem(context: Context, cartItem: CartItem) {
        cartItems.remove(cartItem)
        syncWithFirebase(context)
    }

    fun updateQuantity(context: Context, cartItem: CartItem, quantity: Int) {
        if (quantity <= 0) {
            removeItem(context, cartItem)
        } else {
            cartItem.quantity = quantity
        }
        syncWithFirebase(context)
    }

    fun getTotalPrice(): Double {
        return cartItems.sumOf { it.totalPrice }
    }

    fun clearCart(context: Context) {
        cartItems.clear()
        syncWithFirebase(context)
    }
}