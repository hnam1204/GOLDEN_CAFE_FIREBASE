package com.goldencoffee.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.goldencoffee.R
import com.goldencoffee.databinding.FragmentCartBinding
import com.goldencoffee.model.CartItem
import com.goldencoffee.repository.CartManager
import com.goldencoffee.ui.activities.CheckoutActivity
import com.goldencoffee.ui.activities.LoginActivity
import com.goldencoffee.ui.adapter.CartAdapter
import com.goldencoffee.utils.SessionManager
import java.util.Locale

class CartFragment : Fragment() {
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var cartAdapter: CartAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        setupRecyclerView()
        
        // Hiển thị ProgressBar trong khi tải
        binding.progressBar.visibility = View.VISIBLE
        CartManager.loadCart(requireContext()) {
            if (_binding != null) {
                binding.progressBar.visibility = View.GONE
                updateUI()
            }
        }

        binding.btnCheckout.setOnClickListener {
            if (CartManager.getCartItems().isNotEmpty()) {
                if (sessionManager.isLoggedIn()) {
                    it.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.click_scale))
                    startActivity(Intent(requireContext(), CheckoutActivity::class.java))
                } else {
                    Toast.makeText(requireContext(), getString(R.string.login_to_buy), Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                }
            }
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            CartManager.getCartItems(),
            onQuantityChange = { item, newQty ->
                CartManager.updateQuantity(requireContext(), item, newQty)
                updateUI()
            },
            onDeleteClick = { item ->
                showDeleteConfirmationDialog(item)
            }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCart.adapter = cartAdapter
    }

    private fun showDeleteConfirmationDialog(item: CartItem) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.confirm_delete))
            .setMessage(getString(R.string.delete_item_msg))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                CartManager.removeItem(requireContext(), item)
                updateUI()
                Toast.makeText(requireContext(), getString(R.string.item_removed), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.close), null)
            .show()
    }

    private fun updateUI() {
        if (_binding == null) return
        val items = CartManager.getCartItems()
        if (items.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.rvCart.visibility = View.GONE
            binding.bottomCard.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.rvCart.visibility = View.VISIBLE
            binding.bottomCard.visibility = View.VISIBLE
            
            cartAdapter.updateData(items)
            
            val subtotal = CartManager.getTotalPrice()
            val delivery = 10000.0
            val total = subtotal + delivery
            
            binding.tvSubtotal.text = formatPrice(subtotal)
            binding.tvDelivery.text = formatPrice(delivery)
            binding.tvTotal.text = formatPrice(total)
        }
    }

    private fun formatPrice(price: Double): String {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", price)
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