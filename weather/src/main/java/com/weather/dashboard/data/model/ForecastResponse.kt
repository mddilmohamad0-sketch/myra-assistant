package com.weather.dashboard.data.model

import com.google.gson.annotations.SerializedName

data class ForecastResponse(
    @SerializedName("list")
    val forecasts: List<ForecastItem>
)

data class ForecastItem(
    @SerializedName("dt")
    val dateTime: Long,
    @SerializedName("main")
    val main: Main,
    @SerializedName("weather")
    val weather: List<Weather>,
    @SerializedName("wind")
    val wind: Wind,
    @SerializedName("clouds")
    val clouds: Clouds,
    @SerializedName("pop")
    val rainProbability: Double?,
    @SerializedName("visibility")
    val visibility: Int,
    @SerializedName("dt_txt")
    val dateTimeText: String
)