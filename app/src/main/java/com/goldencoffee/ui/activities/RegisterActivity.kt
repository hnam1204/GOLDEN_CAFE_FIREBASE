package com.goldencoffee.ui.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.goldencoffee.databinding.ActivityRegisterBinding
import com.goldencoffee.model.User
import com.goldencoffee.repository.FirestoreRepository
import com.goldencoffee.utils.SessionManager
import com.goldencoffee.utils.ValidationUtils
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.tvLoginNow.setOnClickListener { finish() }

        // Real-time validation
        binding.etName.addTextChangedListener(createTextWatcher { 
            binding.tilName.error = ValidationUtils.validateFullName(it) 
        })
        binding.etEmail.addTextChangedListener(createTextWatcher { 
            binding.tilEmail.error = ValidationUtils.validateEmail(it) 
        })
        binding.etPhone.addTextChangedListener(createTextWatcher { 
            binding.tilPhone.error = ValidationUtils.validatePhone(it) 
        })
        binding.etPassword.addTextChangedListener(createTextWatcher { 
            binding.tilPassword.error = ValidationUtils.validatePassword(it) 
        })

        binding.btnRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        val nameError = ValidationUtils.validateFullName(name)
        val emailError = ValidationUtils.validateEmail(email)
        val phoneError = ValidationUtils.validatePhone(phone)
        val passwordError = ValidationUtils.validatePassword(password)

        binding.tilName.error = nameError
        binding.tilEmail.error = emailError
        binding.tilPhone.error = phoneError
        binding.tilPassword.error = passwordError

        if (nameError == null && emailError == null && phoneError == null && passwordError == null) {
            setLoading(true)
            
            // 1. Tạo tài khoản trong Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        
                        // 2. Tạo đối tượng User với thông tin đầy đủ
                        val newUser = User(
                            id = uid,
                            fullName = name,
                            email = email,
                            phone = phone,
                            role = "customer",
                            points = 0,
                            createdAt = System.currentTimeMillis()
                        )
                        
                        // 3. Lưu vào Firestore thông qua Repository
                        lifecycleScope.launch {
                            val success = FirestoreRepository.saveUser(newUser)
                            setLoading(false)
                            
                            if (success) {
                                // Lưu vào Session để dùng nhanh trong App
                                sessionManager.saveUser(newUser)
                                Toast.makeText(this@RegisterActivity, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this@RegisterActivity, "Lỗi lưu thông tin vào database", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        setLoading(false)
                        val errorMsg = task.exception?.message ?: "Đăng ký thất bại"
                        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
        } else {
            Toast.makeText(this, "Vui lòng kiểm tra lại thông tin", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnRegister.isEnabled = !isLoading
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun createTextWatcher(onChanged: (String) -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            onChanged(s.toString())
        }
    }
}