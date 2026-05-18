package com.weather.dashboard.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.weather.dashboard.data.model.ForecastResponse
import com.weather.dashboard.data.model.WeatherResponse
import com.weather.dashboard.data.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository()
    private val prefs = application.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE)

    val currentWeather = MutableLiveData<WeatherResponse?>()
    val forecast = MutableLiveData<ForecastResponse?>()
    val isLoading = MutableLiveData(false)
    val errorMessage = MutableLiveData<String?>()
    val lastCity = MutableLiveData(prefs.getString("last_city", "London") ?: "London")

    fun getCurrentWeather(cityName: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val apiKey = prefs.getString("api_key", "") ?: ""
                if (apiKey.isEmpty()) {
                    errorMessage.value = "API Key not set. Please add it in settings."
                    isLoading.value = false
                    return@launch
                }
                val weather = repository.getCurrentWeather(cityName, apiKey)
                currentWeather.value = weather
                prefs.edit().putString("last_city", cityName).apply()
                lastCity.value = cityName
                errorMessage.value = null
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun getForecast(cityName: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val apiKey = prefs.getString("api_key", "") ?: ""
                if (apiKey.isEmpty()) {
                    errorMessage.value = "API Key not set. Please add it in settings."
                    isLoading.value = false
                    return@launch
                }
                val forecastData = repository.getForecast(cityName, apiKey)
                forecast.value = forecastData
                errorMessage.value = null
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun saveApiKey(apiKey: String) {
        prefs.edit().putString("api_key", apiKey).apply()
    }

    fun getApiKey(): String {
        return prefs.getString("api_key", "") ?: ""
    }
}