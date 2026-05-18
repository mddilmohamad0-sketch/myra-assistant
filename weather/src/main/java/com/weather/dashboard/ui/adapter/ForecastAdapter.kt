package com.weather.dashboard.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.weather.dashboard.data.model.ForecastItem
import com.weather.dashboard.databinding.ItemForecastBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ForecastAdapter(private val forecasts: List<ForecastItem>) :
    RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    inner class ForecastViewHolder(private val binding: ItemForecastBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(forecast: ForecastItem) {
            val date = Date(forecast.dateTime * 1000)
            val dateFormat = SimpleDateFormat("EEE hh:mm a", Locale.getDefault())
            binding.forecastTime.text = dateFormat.format(date)
            binding.forecastTemp.text = "${forecast.main.temperature.toInt()}°C"
            binding.forecastDesc.text = forecast.weather.firstOrNull()?.description ?: "-"

            val iconUrl = "https://openweathermap.org/img/wn/${forecast.weather.firstOrNull()?.icon}@2x.png"
            Glide.with(binding.root)
                .load(iconUrl)
                .into(binding.forecastIcon)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val binding = ItemForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        holder.bind(forecasts[position])
    }

    override fun getItemCount() = forecasts.size
}