package com.goldencoffee.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.goldencoffee.databinding.FragmentOrdersBinding
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.ui.activities.LoginActivity
import com.goldencoffee.ui.activities.OrderDetailActivity
import com.goldencoffee.ui.adapter.OrderAdapter
import com.goldencoffee.utils.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {
    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        setupRecyclerView()
        updateUI()

        binding.btnGotoLogin.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList()) { order ->
            val intent = Intent(requireContext(), OrderDetailActivity::class.java)
            intent.putExtra("ORDER", order)
            startActivity(intent)
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = orderAdapter
    }

    private fun updateUI() {
        if (!sessionManager.isLoggedIn()) {
            binding.layoutGuest.visibility = View.VISIBLE
            binding.rvOrders.visibility = View.GONE
            binding.emptyView.visibility = View.GONE
            return
        }

        binding.layoutGuest.visibility = View.GONE
        
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        if (userId.isEmpty()) return

        binding.progressBar.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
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

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}