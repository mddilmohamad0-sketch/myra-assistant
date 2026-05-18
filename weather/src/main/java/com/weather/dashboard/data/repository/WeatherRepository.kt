package com.weather.dashboard.data.repository

import com.weather.dashboard.data.api.RetrofitClient
import com.weather.dashboard.data.model.WeatherResponse
import com.weather.dashboard.data.model.ForecastResponse

class WeatherRepository {
    private val apiService = RetrofitClient.weatherApi

    suspend fun getCurrentWeather(cityName: String, apiKey: String): WeatherResponse {
        return apiService.getCurrentWeather(cityName, "metric", apiKey)
    }

    suspend fun getCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): WeatherResponse {
        return apiService.getCurrentWeatherByCoordinates(latitude, longitude, "metric", apiKey)
    }

    suspend fun getForecast(cityName: String, apiKey: String): ForecastResponse {
        return apiService.getForecast(cityName, "metric", apiKey)
    }

    suspend fun getForecastByCoordinates(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): ForecastResponse {
        return apiService.getForecastByCoordinates(latitude, longitude, "metric", apiKey)
    }
}