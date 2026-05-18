package com.weather.dashboard.ui

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.weather.dashboard.R
import com.weather.dashboard.databinding.ActivityMainBinding
import com.weather.dashboard.ui.adapter.ForecastAdapter
import com.weather.dashboard.ui.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[WeatherViewModel::class.java]

        setupUI()
        observeData()
        checkApiKey()
    }

    private fun setupUI() {
        binding.searchBtn.setOnClickListener { showSearchDialog() }
        binding.settingsBtn.setOnClickListener { showApiKeyDialog() }
        binding.refreshBtn.setOnClickListener {
            viewModel.lastCity.value?.let {
                viewModel.getCurrentWeather(it)
                viewModel.getForecast(it)
            }
        }
    }

    private fun observeData() {
        viewModel.currentWeather.observe(this) { weather ->
            if (weather != null) {
                updateWeatherUI(weather)
            }
        }

        viewModel.forecast.observe(this) { forecast ->
            if (forecast != null) {
                val adapter = ForecastAdapter(forecast.forecasts.take(8))
                binding.forecastRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
                binding.forecastRecycler.adapter = adapter
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.errorMessage.observe(this) { error ->
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.lastCity.observe(this) { city ->
            binding.cityName.text = city
            viewModel.getCurrentWeather(city)
            viewModel.getForecast(city)
        }
    }

    private fun updateWeatherUI(weather: com.weather.dashboard.data.model.WeatherResponse) {
        binding.apply {
            cityName.text = "${weather.cityName}, ${weather.sys.country}"
            currentTemp.text = "${weather.main.temperature.toInt()}°C"
            weatherDesc.text = weather.weather.firstOrNull()?.description ?: "-"
            feelsLike.text = "Feels like ${weather.main.feelsLike.toInt()}°C"

            tempRange.text = "${weather.main.minTemp.toInt()}°C - ${weather.main.maxTemp.toInt()}°C"
            humidity.text = "${weather.main.humidity}%"
            windSpeed.text = "${weather.wind.speed} m/s"
            visibility.text = "${weather.visibility / 1000} km"
            pressure.text = "${weather.main.pressure} hPa"
            cloudiness.text = "${weather.clouds.cloudiness}%"

            val sunrise = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(weather.sys.sunrise * 1000))
            val sunset = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(weather.sys.sunset * 1000))
            sunriseSunset.text = "🌅 $sunrise - 🌇 $sunset"

            val iconUrl = "https://openweathermap.org/img/wn/${weather.weather.firstOrNull()?.icon}@4x.png"
            Glide.with(this@MainActivity)
                .load(iconUrl)
                .into(weatherIcon)
        }
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "Enter city name"
            setText(viewModel.lastCity.value)
        }

        AlertDialog.Builder(this)
            .setTitle("Search Weather")
            .setView(input)
            .setPositiveButton("Search") { _, _ ->
                val city = input.text.toString().trim()
                if (city.isNotEmpty()) {
                    viewModel.getCurrentWeather(city)
                    viewModel.getForecast(city)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showApiKeyDialog() {
        val input = EditText(this).apply {
            hint = "Enter OpenWeatherMap API Key"
            setText(viewModel.getApiKey())
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("API Key Settings")
            .setMessage("Get free API key from: openweathermap.org")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val apiKey = input.text.toString().trim()
                if (apiKey.isNotEmpty()) {
                    viewModel.saveApiKey(apiKey)
                    Toast.makeText(this, "API Key saved!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkApiKey() {
        if (viewModel.getApiKey().isEmpty()) {
            Toast.makeText(this, "Please add API Key in Settings", Toast.LENGTH_LONG).show()
            showApiKeyDialog()
        } else {
            viewModel.lastCity.value?.let { city ->
                viewModel.getCurrentWeather(city)
                viewModel.getForecast(city)
            }
        }
    }
}