package com.goldencoffee.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.goldencoffee.model.Product
import com.goldencoffee.model.Category
import com.goldencoffee.model.User
import com.goldencoffee.model.Order
import com.goldencoffee.model.CartItem
import com.goldencoffee.ui.adapter.BannerItem
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

object FirestoreRepository {
    private val db by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.e("FirestoreError", "Firebase configuration missing or invalid: ${e.message}")
            null
        }
    }

    private val productsCollection get() = db?.collection("products")
    private val categoriesCollection get() = db?.collection("categories")
    private val usersCollection get() = db?.collection("users")
    private val ordersCollection get() = db?.collection("orders")
    private val cartsCollection get() = db?.collection("carts")
    private val bannersCollection get() = db?.collection("banners")

    // Banner operations
    suspend fun getBanners(): List<BannerItem> {
        val collection = bannersCollection ?: return emptyList()
        return try {
            val snapshot = collection.get().await()
            snapshot.toObjects(BannerItem::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy banner: ${e.message}")
            emptyList()
        }
    }

    // Cart operations
    suspend fun saveCart(userId: String, items: List<CartItem>): Boolean {
        val collection = cartsCollection ?: return false
        return try {
            val cartData = mapOf("items" to items)
            collection.document(userId).set(cartData).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lưu giỏ hàng: ${e.message}")
            false
        }
    }

    suspend fun getCart(userId: String): List<CartItem> {
        val collection = cartsCollection ?: return emptyList()
        return try {
            val snapshot = collection.document(userId).get().await()
            if (snapshot.exists()) {
                val items = snapshot.get("items") as? List<Map<String, Any>>
                items?.map { map ->
                    val productMap = map["product"] as? Map<String, Any>
                    val product = Product().apply {
                        id = (productMap?.get("id") as? Number)?.toLong() ?: 0L
                        name = productMap?.get("name") as? String ?: ""
                        description = productMap?.get("description") as? String ?: ""
                        price = (productMap?.get("price") as? Number)?.toDouble() ?: 0.0
                        imageUrl = productMap?.get("imageUrl") as? String ?: ""
                        categoryName = productMap?.get("categoryName") as? String ?: ""
                    }
                    
                    CartItem(
                        product = product,
                        quantity = (map["quantity"] as? Number)?.toInt() ?: 0,
                        size = map["size"] as? String ?: "M",
                        sugar = map["sugar"] as? String ?: "100%",
                        ice = map["ice"] as? String ?: "100%",
                        topping = map["topping"] as? String,
                        note = map["note"] as? String ?: ""
                    )
                } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy giỏ hàng: ${e.message}")
            emptyList()
        }
    }

    // Order operations
    suspend fun saveOrder(order: Order): Boolean {
        val collection = ordersCollection ?: return false
        return try {
            val docRef = if (order.orderId.isEmpty()) {
                collection.document()
            } else {
                collection.document(order.orderId)
            }
            
            if (order.orderId.isEmpty()) {
                order.orderId = docRef.id
            }
            
            docRef.set(order).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lưu đơn hàng: ${e.message}")
            false
        }
    }

    suspend fun getOrdersByUser(userId: String): List<Order> {
        val collection = ordersCollection ?: return emptyList()
        return try {
            val snapshot = collection.whereEqualTo("userId", userId)
                .get().await()
            snapshot.toObjects(Order::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy đơn hàng: ${e.message}")
            emptyList()
        }
    }

    // User operations
    suspend fun saveUser(user: User): Boolean {
        val collection = usersCollection ?: return false
        return try {
            if (user.id.isEmpty()) return false
            collection.document(user.id).set(user, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lưu user: ${e.message}")
            false
        }
    }

    suspend fun getUser(uid: String): User? {
        val collection = usersCollection ?: return null
        return try {
            val snapshot = collection.document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy user: ${e.message}")
            null
        }
    }

    // Product operations
    suspend fun getProducts(): List<Product> {
        val collection = productsCollection ?: return emptyList()
        return try {
            val snapshot = collection.get().await()
            val products = mutableListOf<Product>()

            for (doc in snapshot.documents) {
                try {
                    val product = parseProduct(doc)
                    products.add(product)
                } catch (e: Exception) {
                    Log.e("FirestoreError", "Lỗi parse sản phẩm ${doc.id}: ${e.message}")
                }
            }
            products
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy sản phẩm: ${e.message}")
            emptyList()
        }
    }

    private fun parseProduct(doc: DocumentSnapshot): Product {
        val product = Product()
        product.id = doc.get("id").toLongValue()
        product.name = doc.getString("name") ?: ""
        product.description = doc.getString("description") ?: ""
        product.price = doc.get("price")?.let {
            when (it) {
                is Double -> it
                is Long -> it.toDouble()
                is String -> it.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } ?: 0.0
        product.imageUrl = doc.getString("imageUrl") ?: ""
        product.rating = doc.get("rating")?.let {
            when (it) {
                is Double -> it
                is Long -> it.toDouble()
                else -> 0.0
            }
        } ?: 0.0
        
        product.categoryId = doc.get("categoryId").toLongValue()
        product.categoryName = doc.getString("categoryName") ?: ""
        product.categoryKey = doc.getString("categoryKey") ?: ""
        product.isAvailable = doc.getBoolean("isAvailable") ?: true
        
        val timestamp = doc.getTimestamp("createdAt")
        product.createdAt = timestamp?.seconds?.let { it * 1000 }
        
        return product
    }

    private fun Any?.toLongValue(): Long {
        return when (this) {
            is Long -> this
            is Double -> this.toLong()
            is String -> this.toLongOrNull() ?: 0L
            else -> 0L
        }
    }

    suspend fun getCategories(): List<Category> {
        val collection = categoriesCollection ?: return emptyList()
        return try {
            val snapshot = collection.orderBy("id").get().await()
            val categories = mutableListOf<Category>()
            for (doc in snapshot.documents) {
                val category = doc.toObject(Category::class.java)
                if (category != null) {
                    categories.add(category)
                }
            }
            categories
        } catch (e: Exception) {
            Log.e("FirestoreError", "Lỗi lấy danh mục: ${e.message}")
            emptyList()
        }
    }

    suspend fun getProductsByCategory(categoryName: String): List<Product> {
        return getProducts().filter { it.categoryName == categoryName }
    }

    fun uploadSampleData(products: List<Product>, categories: List<Category>) {
        val catCol = categoriesCollection ?: return
        val proCol = productsCollection ?: return
        
        categories.forEach { category ->
            catCol.document(category.id.toString()).set(category)
        }
        products.forEach { product ->
            proCol.document(product.id.toString()).set(product)
        }
    }
}