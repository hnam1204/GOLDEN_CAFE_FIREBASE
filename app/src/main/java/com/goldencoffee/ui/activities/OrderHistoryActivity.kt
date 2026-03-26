package com.goldencoffee.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.goldencoffee.databinding.ActivityOrderHistoryBinding
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.ui.adapter.OrderAdapter
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class OrderHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        fetchOrders()
        
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList()) { order ->
            val intent = Intent(this, OrderDetailActivity::class.java)
            intent.putExtra("ORDER", order)
            startActivity(intent)
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = orderAdapter
    }

    private fun fetchOrders() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val orders = FirestoreRepository.getOrdersByUser(userId)
            binding.progressBar.visibility = View.GONE
            
            if (orders.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.rvOrders.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.rvOrders.visibility = View.VISIBLE
                orderAdapter.updateData(orders.sortedByDescending { it.date })
            }
        }
    }
}