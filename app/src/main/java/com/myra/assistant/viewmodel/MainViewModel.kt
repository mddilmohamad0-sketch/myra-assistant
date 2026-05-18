package com.myra.assistant.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("myra_prefs", Context.MODE_PRIVATE)
    val userName = MutableLiveData(prefs.getString("user_name", "Friend") ?: "Friend")
    val apiKey = MutableLiveData(prefs.getString("api_key", "") ?: "")

    fun savePreferences(name: String, key: String) {
        prefs.edit().apply {
            putString("user_name", name)
            putString("api_key", key)
            apply()
        }
    }
}