package com.example.lab

import com.google.gson.annotations.SerializedName

data class TrackedCity(
    val id: Long,
    val displayName: String,
    val queryName: String,
    val countryCode: String? = null,
    val isUserAdded: Boolean = false
)

data class CityCardUiState(
    val city: TrackedCity,
    val loadState: CityCardLoadState = CityCardLoadState.Loading
)

sealed interface CityCardLoadState {
    data object Loading : CityCardLoadState
    data class Success(val forecast: CityForecast) : CityCardLoadState
    data class Error(val reason: ForecastError) : CityCardLoadState
}

data class CityForecast(
    val city: TrackedCity,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val timezoneAbbreviation: String,
    val updatedAt: String,
    val currentTemperature: Double,
    val apparentTemperature: Double,
    val weatherCode: Int,
    val currentWindSpeed: Double,
    val dailyForecasts: List<DailyForecast>
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double,
    val maxWindSpeed: Double,
    val precipitationProbabilityMax: Int?
)

sealed interface ForecastRequestResult {
    data class Success(val forecast: CityForecast) : ForecastRequestResult
    data class Error(val reason: ForecastError) : ForecastRequestResult
}

enum class ForecastError {
    CityNotFound,
    Network,
    Server,
    InvalidData
}

data class OpenMeteoGeocodingResponse(
    val results: List<OpenMeteoGeocodingResult>?
)

data class OpenMeteoGeocodingResult(
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    @SerializedName("country_code")
    val countryCode: String?
)

data class OpenMeteoForecastResponse(
    val timezone: String?,
    @SerializedName("timezone_abbreviation")
    val timezoneAbbreviation: String?,
    val current: OpenMeteoCurrentResponse?,
    val daily: OpenMeteoDailyResponse?
)

data class OpenMeteoCurrentResponse(
    val time: String?,
    @SerializedName("temperature_2m")
    val temperature2m: Double?,
    @SerializedName("apparent_temperature")
    val apparentTemperature: Double?,
    @SerializedName("weather_code")
    val weatherCode: Int?,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: Double?
)

data class OpenMeteoDailyResponse(
    val time: List<String>?,
    @SerializedName("weather_code")
    val weatherCode: List<Int>?,
    @SerializedName("temperature_2m_max")
    val maxTemperature: List<Double>?,
    @SerializedName("temperature_2m_min")
    val minTemperature: List<Double>?,
    @SerializedName("wind_speed_10m_max")
    val maxWindSpeed: List<Double>?,
    @SerializedName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int>?
)

data class CachedForecastEntry(
    val savedAtMillis: Long,
    val forecast: CityForecast
)
