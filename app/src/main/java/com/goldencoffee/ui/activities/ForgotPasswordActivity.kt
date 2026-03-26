package com.goldencoffee.ui.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.goldencoffee.R
import com.goldencoffee.databinding.ActivityForgotPasswordBinding
import java.util.*
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import kotlin.concurrent.thread

class ForgotPasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityForgotPasswordBinding
    private var generatedOtp: String? = null

    // Thông tin gửi mail
    private val senderEmail = "tkgeminiplus@gmail.com"
    private val senderPassword = "lfcd qtvk eeno gqol"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        // 1. Gửi mã OTP
        binding.btnSendCode.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                sendOtpViaEmail(email)
            } else {
                Toast.makeText(this, getString(R.string.email_empty), Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Xác thực mã OTP
        binding.btnVerify.setOnClickListener {
            val inputOtp = binding.etOtp.text.toString().trim()
            if (inputOtp == generatedOtp) {
                // Xác thực thành công
                showResetPasswordLayout()
            } else {
                Toast.makeText(this, getString(R.string.error_otp_invalid), Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Đặt lại mật khẩu mới
        binding.btnResetPassword.setOnClickListener {
            val newPass = binding.etNewPassword.text.toString().trim()
            val confirmPass = binding.etConfirmPassword.text.toString().trim()

            if (newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, getString(R.string.please_fill_all), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass == confirmPass) {
                Toast.makeText(this, getString(R.string.reset_password_success), Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, getString(R.string.password_mismatch), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showResetPasswordLayout() {
        binding.layoutVerification.visibility = View.GONE
        binding.layoutEmailInput.visibility = View.GONE
        binding.layoutResetPassword.visibility = View.VISIBLE
    }

    private fun sendOtpViaEmail(receiverEmail: String) {
        binding.btnSendCode.isEnabled = false
        binding.btnSendCode.text = getString(R.string.otp_verifying)

        generatedOtp = (100000..999999).random().toString()

        thread {
            try {
                val props = Properties()
                props["mail.smtp.host"] = "smtp.gmail.com"
                props["mail.smtp.socketFactory.port"] = "465"
                props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
                props["mail.smtp.auth"] = "true"
                props["mail.smtp.port"] = "465"

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(senderEmail, senderPassword)
                    }
                })

                val message = MimeMessage(session)
                message.setFrom(InternetAddress(senderEmail))
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(receiverEmail))
                message.subject = "Ma xac thuc Golden Coffee"
                message.setText("Chào bạn,\n\nMã xác thực (OTP) của bạn là: $generatedOtp\n\nTrân trọng,\nGolden Coffee Team")

                Transport.send(message)

                runOnUiThread {
                    binding.layoutVerification.visibility = View.VISIBLE
                    binding.layoutEmailInput.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.otp_sent), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    binding.btnSendCode.isEnabled = true
                    binding.btnSendCode.text = getString(R.string.otp_resend)
                    Toast.makeText(this, getString(R.string.email_error), Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}