package com.goldencoffee.ui.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.goldencoffee.R
import com.goldencoffee.databinding.FragmentProfileBinding
import com.goldencoffee.databinding.LayoutChangePasswordBottomSheetBinding
import com.goldencoffee.databinding.LayoutReportIssueBottomSheetBinding
import com.goldencoffee.databinding.LayoutUserInfoBottomSheetBinding
import com.goldencoffee.ui.activities.LoginActivity
import com.goldencoffee.ui.activities.OrderHistoryActivity
import com.goldencoffee.utils.SessionManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import java.util.*
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import kotlin.concurrent.thread

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val auth = FirebaseAuth.getInstance()

    // Cấu hình gửi mail báo cáo lỗi
    private val senderEmail = "tkgeminiplus@gmail.com"
    private val senderPassword = "lfcd qtvk eeno gqol"
    private val adminEmail = "hnam12042006@gmail.com"

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            imageUri?.let {
                binding.ivAvatar.setImageURI(it)
                val user = sessionManager.getUser()
                user?.let { u ->
                    u.avatar = it.toString()
                    sessionManager.saveUser(u)
                }
                Toast.makeText(requireContext(), "Cập nhật ảnh đại diện thành công", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        updateUI()
    }

    private fun updateUI() {
        val user = sessionManager.getUser()
        val isLoggedIn = sessionManager.isLoggedIn()

        if (isLoggedIn && user != null) {
            binding.layoutLoggedIn.visibility = View.VISIBLE
            binding.layoutGuest.visibility = View.GONE
            binding.tvName.text = user.fullName
            binding.tvEmail.text = user.email
            binding.menuLogout.root.visibility = View.VISIBLE
            
            if (!user.avatar.isNullOrEmpty()) {
                Glide.with(this).load(user.avatar).placeholder(R.drawable.ic_profile).into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(R.drawable.ic_profile)
            }
        } else {
            binding.layoutLoggedIn.visibility = View.GONE
            binding.layoutGuest.visibility = View.VISIBLE
            binding.menuLogout.root.visibility = View.GONE
        }

        binding.btnLoginGuest.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }

        binding.fabEditAvatar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        setupMenu(binding.menuInfo.root, R.drawable.ic_profile, "Thông tin tài khoản") {
            if (isLoggedIn && user != null) {
                showUserInfoBottomSheet(user)
            } else {
                showLoginPrompt()
            }
        }

        setupMenu(binding.menuOrders.root, R.drawable.ic_orders, getString(R.string.nav_orders)) {
            if (isLoggedIn) {
                startActivity(Intent(requireContext(), OrderHistoryActivity::class.java))
            } else {
                showLoginPrompt()
            }
        }

        setupMenu(binding.menuReport.root, R.drawable.ic_search, "Báo cáo lỗi") {
            showReportIssueBottomSheet()
        }

        setupMenu(binding.menuLogout.root, R.drawable.ic_delete, getString(R.string.logout)) {
            sessionManager.logout()
            updateUI()
            Toast.makeText(requireContext(), getString(R.string.logged_out), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showUserInfoBottomSheet(user: com.goldencoffee.model.User) {
        val bottomSheetDialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val dialogBinding = LayoutUserInfoBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(dialogBinding.root)

        dialogBinding.apply {
            tvDetailName.text = user.fullName
            tvDetailEmail.text = user.email
            tvDetailPhone.text = user.phone.ifEmpty { "Chưa cập nhật" }
            tvDetailAddress.text = user.address.ifEmpty { "Chưa cập nhật" }
            
            btnChangePassword.setOnClickListener {
                bottomSheetDialog.dismiss()
                showChangePasswordBottomSheet()
            }
            
            btnClose.setOnClickListener { bottomSheetDialog.dismiss() }
        }

        bottomSheetDialog.show()
    }

    private fun showChangePasswordBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val dialogBinding = LayoutChangePasswordBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(dialogBinding.root)

        dialogBinding.btnSubmitChange.setOnClickListener {
            val oldPass = dialogBinding.etOldPassword.text.toString().trim()
            val newPass = dialogBinding.etNewPassword.text.toString().trim()
            val confirmPass = dialogBinding.etConfirmPassword.text.toString().trim()

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                dialogBinding.tilConfirmPassword.error = "Mật khẩu xác nhận không khớp"
                return@setOnClickListener
            } else {
                dialogBinding.tilConfirmPassword.error = null
            }

            if (newPass.length < 6) {
                dialogBinding.tilNewPassword.error = "Mật khẩu phải có ít nhất 6 ký tự"
                return@setOnClickListener
            }

            val user = auth.currentUser
            if (user != null && user.email != null) {
                dialogBinding.btnSubmitChange.visibility = View.GONE
                dialogBinding.changePasswordProgress.visibility = View.VISIBLE

                val credential = EmailAuthProvider.getCredential(user.email!!, oldPass)
                user.reauthenticate(credential).addOnCompleteListener { reAuthTask ->
                    if (reAuthTask.isSuccessful) {
                        user.updatePassword(newPass).addOnCompleteListener { updateTask ->
                            dialogBinding.changePasswordProgress.visibility = View.GONE
                            if (updateTask.isSuccessful) {
                                Toast.makeText(requireContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                                bottomSheetDialog.dismiss()
                            } else {
                                dialogBinding.btnSubmitChange.visibility = View.VISIBLE
                                Toast.makeText(requireContext(), "Lỗi cập nhật: ${updateTask.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        dialogBinding.changePasswordProgress.visibility = View.GONE
                        dialogBinding.btnSubmitChange.visibility = View.VISIBLE
                        dialogBinding.tilOldPassword.error = "Mật khẩu cũ không chính xác"
                    }
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun showReportIssueBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val dialogBinding = LayoutReportIssueBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(dialogBinding.root)

        val user = sessionManager.getUser()

        dialogBinding.btnSendReport.setOnClickListener {
            val title = dialogBinding.etIssueTitle.text.toString().trim()
            val description = dialogBinding.etIssueDescription.text.toString().trim()

            if (title.isEmpty() || description.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialogBinding.btnSendReport.isEnabled = false
            dialogBinding.btnSendReport.text = "Đang gửi..."
            dialogBinding.reportProgress.visibility = View.VISIBLE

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
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(adminEmail))
                    message.subject = "Bao cao loi tu App: $title"
                    
                    val emailBody = """
                        Hệ thống báo cáo lỗi Golden Coffee
                        ----------------------------------
                        Người gửi: ${user?.fullName ?: "Khách"}
                        Email: ${user?.email ?: "N/A"}
                        Số điện thoại: ${user?.phone ?: "N/A"}
                        
                        Tiêu đề lỗi: $title
                        Nội dung chi tiết:
                        $description
                        ----------------------------------
                        Gửi từ ứng dụng Android Golden Coffee
                    """.trimIndent()
                    
                    message.setText(emailBody)

                    Transport.send(message)

                    activity?.runOnUiThread {
                        Toast.makeText(requireContext(), "Báo cáo của bạn đã được gửi thành công!", Toast.LENGTH_LONG).show()
                        bottomSheetDialog.dismiss()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    activity?.runOnUiThread {
                        dialogBinding.btnSendReport.isEnabled = true
                        dialogBinding.btnSendReport.text = "Gửi báo cáo"
                        dialogBinding.reportProgress.visibility = View.GONE
                        Toast.makeText(requireContext(), "Lỗi khi gửi báo cáo. Vui lòng thử lại sau!", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun setupMenu(view: View, iconRes: Int, title: String, onClick: (() -> Unit)? = null) {
        view.findViewById<ImageView>(R.id.ivMenuIcon).setImageResource(iconRes)
        view.findViewById<TextView>(R.id.tvMenuTitle).text = title
        view.setOnClickListener {
            onClick?.invoke() ?: Toast.makeText(
                requireContext(),
                getString(R.string.feature_in_development, title),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLoginPrompt() {
        Toast.makeText(requireContext(), getString(R.string.login_required), Toast.LENGTH_SHORT).show()
        startActivity(Intent(requireContext(), LoginActivity::class.java))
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