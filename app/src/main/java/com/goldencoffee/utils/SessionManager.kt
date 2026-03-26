package com.goldencoffee.utils

import android.content.Context
import android.content.SharedPreferences
import com.goldencoffee.model.User
import com.google.gson.Gson

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("GoldenCoffeePrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val IS_LOGGED_IN = "isLoggedIn"
        private const val USER_DATA = "userData"
    }

    fun saveUser(user: User) {
        val editor = prefs.edit()
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putString(USER_DATA, gson.toJson(user))
        editor.apply()
    }

    fun getUser(): User? {
        val userData = prefs.getString(USER_DATA, null)
        return if (userData != null) {
            gson.fromJson(userData, User::class.java)
        } else null
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false)
    }

    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}