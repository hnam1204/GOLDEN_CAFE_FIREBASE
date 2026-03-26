package com.goldencoffee.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityLoginBinding
import com.goldencoffee.model.User
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.utils.SessionManager
import com.goldencoffee.utils.ValidationUtils
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.ivLogo.startAnimation(fadeIn)
        binding.tvWelcome.startAnimation(fadeIn)
    }

    private fun setupListeners() {
        binding.etEmail.addTextChangedListener(createTextWatcher {
            binding.tilEmail.error = ValidationUtils.validateEmail(it)
        })
        binding.etPassword.addTextChangedListener(createTextWatcher {
            binding.tilPassword.error = ValidationUtils.validatePassword(it)
        })

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        val emailError = ValidationUtils.validateEmail(email)
        val passwordError = ValidationUtils.validatePassword(password)

        binding.tilEmail.error = emailError
        binding.tilPassword.error = passwordError

        if (emailError == null && passwordError == null) {
            setLoading(true)

            // 1. Đăng nhập bằng Firebase Auth
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""

                        // 2. Lấy thông tin chi tiết từ Firestore
                        lifecycleScope.launch {
                            val user = FirestoreRepository.getUser(uid)
                            setLoading(false)

                            if (user != null) {
                                // Lưu vào Session và vào màn hình chính
                                sessionManager.saveUser(user)
                                Toast.makeText(this@LoginActivity, getString(R.string.login_success), Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finish()
                            } else {
                                // Trường hợp Auth thành công nhưng Firestore chưa có data (tạo fallback)
                                val fallbackUser = User(
                                    id = uid,
                                    fullName = email.substringBefore("@"),
                                    email = email
                                )
                                sessionManager.saveUser(fallbackUser)
                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finish()
                            }
                        }
                    } else {
                        setLoading(false)
                        Toast.makeText(this, "Sai email hoặc mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        // Tận dụng progressBar nếu bạn đã thêm vào layout, nếu chưa hãy bỏ dòng này
        // binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun createTextWatcher(onChanged: (String) -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            onChanged(s.toString())
        }
    }
}