package com.goldencoffee.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.goldencoffee.R
import com.goldencoffee.databinding.FragmentHomeBinding
import com.goldencoffee.model.Product
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.ui.activities.ProductDetailActivity
import com.goldencoffee.ui.adapter.BannerAdapter
import com.goldencoffee.ui.adapter.BannerItem
import com.goldencoffee.ui.adapter.CategoryAdapter
import com.goldencoffee.ui.adapter.ProductAdapter
import com.goldencoffee.ui.adapter.SearchSuggestionAdapter
import com.goldencoffee.utils.SessionManager
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter
    private lateinit var searchAdapter: SearchSuggestionAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var sessionManager: SessionManager

    private var allProducts = listOf<Product>()
    private var currentCategoryKey = "coffee"

    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = object : Runnable {
        override fun run() {
            _binding?.let {
                try {
                    if (bannerAdapter.getRealCount() > 0) {
                        it.vpBanners.currentItem = it.vpBanners.currentItem + 1
                    }
                    sliderHandler.postDelayed(this, 4000)
                } catch (e: Exception) {
                    Log.e("SliderError", "Error auto-sliding: ${e.message}")
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupHeader()
        setupBanners()
        setupCategories()
        setupProducts()
        setupSearchLogic()
        fetchDataFromFirestore()

        binding.etSearch.clearFocus()
    }

    private fun setupHeader() {
        if (sessionManager.isLoggedIn()) {
            val user = sessionManager.getUser()
            val name = user?.fullName ?: ""
            
            if (name == "Thành viên Golden" || name.isEmpty()) {
                val emailName = user?.email?.substringBefore("@")
                binding.tvUserName.text = emailName ?: getString(R.string.guest)
            } else {
                binding.tvUserName.text = name
            }
        } else {
            binding.tvUserName.text = getString(R.string.guest)
        }
        
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        
        val greeting = when (hour) {
            in 5..10 -> "Chào buổi sáng!"
            in 11..13 -> "Chào buổi trưa!"
            in 14..17 -> "Chào buổi chiều!"
            else -> "Chào buổi tối!"
        }
        binding.tvGreeting.text = greeting
    }

    private fun setupBanners() {
        // Khởi tạo với danh sách trống, dữ liệu sẽ được load từ Firestore
        bannerAdapter = BannerAdapter(emptyList())
        binding.vpBanners.adapter = bannerAdapter
        
        binding.vpBanners.apply {
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = 3
            
            val transformer = CompositePageTransformer()
            transformer.addTransformer(MarginPageTransformer(40))
            transformer.addTransformer { page, position ->
                val r = 1 - Math.abs(position)
                page.scaleY = 0.85f + r * 0.15f
                page.alpha = 0.5f + r * 0.5f
            }
            setPageTransformer(transformer)

            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    sliderHandler.removeCallbacks(sliderRunnable)
                    sliderHandler.postDelayed(sliderRunnable, 4000)
                }
            })
        }
    }

    private fun setupCategories() {
        categoryAdapter = CategoryAdapter(mutableListOf()) { category ->
            currentCategoryKey = category.key
            filterProductsByCategory()
        }

        binding.rvCategories.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvCategories.adapter = categoryAdapter
    }

    private fun setupProducts() {
        productAdapter = ProductAdapter(
            mutableListOf(),
            onItemClick = { product -> navigateToDetail(product) }
        )

        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = productAdapter
    }

    private fun fetchDataFromFirestore() {
        _binding?.progressBar?.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Tải Banner từ Firestore
                val banners = FirestoreRepository.getBanners()
                if (banners.isNotEmpty()) {
                    bannerAdapter.updateData(banners)
                    // Thiết lập vị trí bắt đầu ở giữa để có thể cuộn vô hạn (nếu banners > 0)
                    val middle = 500 - (500 % banners.size)
                    binding.vpBanners.setCurrentItem(middle, false)
                }

                val categories = FirestoreRepository.getCategories()
                if (categories.isNotEmpty()) {
                    categoryAdapter.updateData(categories)
                    currentCategoryKey = categories.first().key
                }

                allProducts = FirestoreRepository.getProducts()
                filterProductsByCategory()
            } catch (e: Exception) {
                Log.e("FirestoreError", "Error fetching data: ${e.message}")
            } finally {
                _binding?.progressBar?.visibility = View.GONE
            }
        }
    }

    private fun setupSearchLogic() {
        searchAdapter = SearchSuggestionAdapter(mutableListOf()) { product ->
            navigateToDetail(product)
            binding.etSearch.text?.clear()
            hideSearchOverlay()
        }

        binding.rvSearchSuggestions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSearchSuggestions.adapter = searchAdapter

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    showSearchOverlay()
                    performSearch(query)
                } else {
                    hideSearchOverlay()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.searchLayout.setEndIconOnClickListener {
            binding.etSearch.text?.clear()
            hideSearchOverlay()
        }
    }

    private fun performSearch(query: String) {
        binding.tvSearchHeader.visibility = View.VISIBLE
        binding.tvSearchHeader.text = getString(R.string.search_result_for, query)

        val filtered = allProducts.filter {
            it.name.contains(query, ignoreCase = true)
        }
        searchAdapter.updateData(filtered)
    }

    private fun showSearchOverlay() {
        binding.layoutSearchSuggestions.visibility = View.VISIBLE
        binding.scrollView.visibility = View.GONE
    }

    private fun hideSearchOverlay() {
        binding.layoutSearchSuggestions.visibility = View.GONE
        binding.scrollView.visibility = View.VISIBLE
    }

    private fun filterProductsByCategory() {
        val filtered = allProducts.filter {
            it.categoryKey.equals(currentCategoryKey, ignoreCase = true)
        }
        productAdapter.updateData(filtered)
    }

    private fun navigateToDetail(product: Product) {
        val intent = Intent(requireContext(), ProductDetailActivity::class.java)
        intent.putExtra("product", product)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        binding.etSearch.clearFocus()
        sliderHandler.postDelayed(sliderRunnable, 4000)
        setupHeader()
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}