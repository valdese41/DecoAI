package com.example.decoai.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("decoai_prefs", Context.MODE_PRIVATE)

    var isLoggedIn by mutableStateOf(sharedPrefs.getBoolean("is_logged_in", false))
        private set

    var currentUserName by mutableStateOf(sharedPrefs.getString("user_name", "") ?: "")
        private set

    fun login(userName: String, password: String): Boolean {
        if (userName.isNotBlank() && password.isNotBlank()) {
            saveSession(userName)
            return true
        }
        return false
    }

    fun register(userName: String, password: String, confirmPass: String): String? {
        if (userName.isBlank() || password.isBlank()) {
            return "El usuario y contraseña no pueden estar vacíos"
        }
        if (password != confirmPass) {
            return "Las contraseñas no coinciden"
        }
        
        // Mock save
        saveSession(userName)
        return null // Success
    }

    private fun saveSession(userName: String) {
        sharedPrefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_name", userName)
            apply()
        }
        isLoggedIn = true
        currentUserName = userName
    }

    fun logout() {
        sharedPrefs.edit().apply {
            putBoolean("is_logged_in", false)
            putString("user_name", "")
            apply()
        }
        isLoggedIn = false
        currentUserName = ""
    }
}
