package com.goldencoffee.utils

import android.util.Patterns

object ValidationUtils {

    fun validateEmail(email: String): String? {
        if (email.isEmpty()) return "Vui lòng nhập email"
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Email không đúng định dạng"
        }
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isEmpty()) return "Vui lòng nhập mật khẩu"
        if (password.length < 8) {
            return "Mật khẩu phải có ít nhất 8 ký tự"
        }
        return null
    }

    fun validatePhone(phone: String): String? {
        if (phone.isEmpty()) return "Vui lòng nhập số điện thoại"
        if (!phone.all { it.isDigit() }) return "Số điện thoại chỉ được chứa số"
        if (phone.length !in 10..11) {
            return "Số điện thoại phải từ 10 đến 11 số"
        }
        return null
    }

    fun validateFullName(name: String): String? {
        if (name.isEmpty()) return "Vui lòng nhập họ tên"
        return null
    }
}