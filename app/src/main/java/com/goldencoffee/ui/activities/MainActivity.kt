package com.goldencoffee.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityMainBinding
import com.goldencoffee.repository.CartManager
import com.goldencoffee.ui.fragments.CartFragment
import com.goldencoffee.ui.fragments.HomeFragment
import com.goldencoffee.ui.fragments.OrdersFragment
import com.goldencoffee.ui.fragments.ProfileFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tải giỏ hàng từ Firebase ngay khi mở app
        CartManager.loadCart(this)

        // Khởi tạo Fragment mặc định là Home
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_cart -> loadFragment(CartFragment())
                R.id.nav_orders -> loadFragment(OrdersFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
            }
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}