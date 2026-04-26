package com.example.lab

import android.content.Context
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val russianLocale: Locale = Locale.forLanguageTag("ru-RU")

fun Context.resolveErrorMessage(error: ForecastError): String = getString(errorMessageResId(error))

fun Context.formatTemperature(value: Double, includeSign: Boolean = false): String {
    val roundedValue = value.roundToInt()
    val preparedValue = if (includeSign && roundedValue > 0) {
        "+$roundedValue"
    } else {
        roundedValue.toString()
    }
    return getString(R.string.value_temperature, preparedValue)
}

fun Context.formatWind(value: Double): String =
    getString(R.string.value_wind, value.roundToInt())

fun Context.formatPrecipitation(probability: Int?): String =
    probability?.let { getString(R.string.value_precipitation, it) }
        ?: getString(R.string.value_precipitation_empty)

fun formatCoordinate(value: Double): String =
    String.format(Locale.US, "%.2f", value)

fun Context.formatForecastMeta(
    latitude: Double,
    longitude: Double,
    timezone: String,
    timezoneAbbreviation: String
): String {
    val timezoneLabel = timezoneAbbreviation.takeIf { it.isNotBlank() } ?: timezone
    val coordinateX = formatCoordinate(latitude)
    val coordinateY = formatCoordinate(longitude)

    return if (timezoneLabel.isBlank()) {
        getString(R.string.card_meta_without_timezone, coordinateX, coordinateY)
    } else {
        getString(R.string.card_meta_format, coordinateX, coordinateY, timezoneLabel)
    }
}

fun Context.formatTimestamp(timestamp: String): String {
    if (timestamp.isBlank()) {
        return ""
    }

    return runCatching {
        LocalDateTime.parse(timestamp).format(
            DateTimeFormatter.ofPattern(getString(R.string.pattern_card_time), russianLocale)
        )
    }.getOrDefault(timestamp)
}

fun Context.formatDayLabel(date: String): String {
    if (date.isBlank()) {
        return date
    }

    val formatted = runCatching {
        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern(getString(R.string.pattern_day_short), russianLocale)
        )
    }.getOrDefault(date)

    return formatted.replaceFirstChar { symbol ->
        if (symbol.isLowerCase()) {
            symbol.titlecase(russianLocale)
        } else {
            symbol.toString()
        }
    }
}

fun Context.formatCurrentSummary(weatherCode: Int, updatedAt: String): String {
    val weatherDescription = getString(weatherDescriptionResId(weatherCode))
    val formattedTimestamp = formatTimestamp(updatedAt)

    return if (formattedTimestamp.isBlank()) {
        weatherDescription
    } else {
        getString(R.string.card_condition_updated_format, weatherDescription, formattedTimestamp)
    }
}

fun TextView.bindCurrentSummary(weatherCode: Int, updatedAt: String) {
    text = context.formatCurrentSummary(weatherCode, updatedAt)
    setCompoundDrawablesRelativeWithIntrinsicBounds(weatherIconResId(weatherCode), 0, 0, 0)
}

fun Context.formatCurrentDetails(apparentTemperature: Double, windSpeed: Double): String =
    getString(
        R.string.card_details_format,
        formatTemperature(apparentTemperature, includeSign = true),
        formatWind(windSpeed)
    )

@StringRes
fun weatherDescriptionResId(code: Int): Int = when (code) {
    0 -> R.string.weather_clear_sky
    1 -> R.string.weather_mainly_clear
    2 -> R.string.weather_partly_cloudy
    3 -> R.string.weather_overcast
    45 -> R.string.weather_fog
    48 -> R.string.weather_rime_fog
    51 -> R.string.weather_light_drizzle
    53 -> R.string.weather_moderate_drizzle
    55 -> R.string.weather_dense_drizzle
    56 -> R.string.weather_light_freezing_drizzle
    57 -> R.string.weather_dense_freezing_drizzle
    61 -> R.string.weather_slight_rain
    63 -> R.string.weather_moderate_rain
    65 -> R.string.weather_heavy_rain
    66 -> R.string.weather_light_freezing_rain
    67 -> R.string.weather_heavy_freezing_rain
    71 -> R.string.weather_slight_snow
    73 -> R.string.weather_moderate_snow
    75 -> R.string.weather_heavy_snow
    77 -> R.string.weather_snow_grains
    80 -> R.string.weather_slight_rain_showers
    81 -> R.string.weather_moderate_rain_showers
    82 -> R.string.weather_violent_rain_showers
    85 -> R.string.weather_slight_snow_showers
    86 -> R.string.weather_heavy_snow_showers
    95 -> R.string.weather_thunderstorm
    96 -> R.string.weather_thunderstorm_hail
    99 -> R.string.weather_heavy_thunderstorm_hail
    else -> R.string.weather_unknown
}

@DrawableRes
fun weatherIconResId(code: Int): Int = when (code) {
    0, 1 -> R.drawable.ic_weather_clear
    2 -> R.drawable.ic_weather_partly_cloudy
    3 -> R.drawable.ic_weather_cloudy
    45, 48 -> R.drawable.ic_weather_fog
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> R.drawable.ic_weather_rain
    71, 73, 75, 77, 85, 86 -> R.drawable.ic_weather_snow
    95, 96, 99 -> R.drawable.ic_weather_thunder
    else -> R.drawable.ic_weather_cloudy
}

@StringRes
private fun errorMessageResId(error: ForecastError): Int = when (error) {
    ForecastError.CityNotFound -> R.string.error_city_not_found
    ForecastError.Network -> R.string.error_network
    ForecastError.Server -> R.string.error_server
    ForecastError.InvalidData -> R.string.error_invalid_data
}
