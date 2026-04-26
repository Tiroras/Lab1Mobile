package com.example.lab

import android.content.Context
import com.google.gson.Gson
import java.io.IOException
import java.util.Locale
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val OPEN_METEO_GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/"
private const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"
private const val CURRENT_PARAMETERS = "temperature_2m,apparent_temperature,weather_code,wind_speed_10m"
private const val DAILY_PARAMETERS = "weather_code,temperature_2m_max,temperature_2m_min,wind_speed_10m_max,precipitation_probability_max"
private const val FORECAST_DAYS = 7
private const val GEOCODING_LANGUAGE = "ru"
private const val GEOCODING_RESULT_COUNT = 1
private const val FORECAST_CACHE_PREFS = "forecast_cache"
private const val FORECAST_CACHE_TTL_MILLIS = 60 * 60 * 1000L

class WeatherRepository(context: Context) {

    private val appContext = context.applicationContext
    private val gson = Gson()
    private val cachePreferences = appContext.getSharedPreferences(
        FORECAST_CACHE_PREFS,
        Context.MODE_PRIVATE
    )

    private val geocodingService: OpenMeteoGeocodingService by lazy {
        Retrofit.Builder()
            .baseUrl(OPEN_METEO_GEOCODING_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoGeocodingService::class.java)
    }

    private val openMeteoService: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl(OPEN_METEO_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    suspend fun fetchForecast(
        trackedCity: TrackedCity,
        forceRefresh: Boolean = false
    ): ForecastRequestResult {
        if (!forceRefresh) {
            loadCachedForecast(trackedCity)?.let { cachedForecast ->
                return ForecastRequestResult.Success(cachedForecast)
            }
        }

        return try {
            val cityResponse = searchCity(trackedCity)
                ?: return ForecastRequestResult.Error(ForecastError.CityNotFound)

            val latitude = cityResponse.latitude
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)
            val longitude = cityResponse.longitude
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)

            val forecastResponse = openMeteoService.getForecast(
                latitude = latitude,
                longitude = longitude
            )
            val current = forecastResponse.current
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)
            val daily = forecastResponse.daily
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)

            val currentTemperature = current.temperature2m
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)
            val apparentTemperature = current.apparentTemperature
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)
            val weatherCode = current.weatherCode
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)
            val windSpeed = current.windSpeed10m
                ?: return ForecastRequestResult.Error(ForecastError.InvalidData)

            val dailyForecasts = buildDailyForecasts(daily)
            if (dailyForecasts.isEmpty()) {
                return ForecastRequestResult.Error(ForecastError.InvalidData)
            }

            val forecast = CityForecast(
                city = trackedCity.copy(
                    countryCode = cityResponse.countryCode ?: trackedCity.countryCode
                ),
                latitude = latitude,
                longitude = longitude,
                timezone = forecastResponse.timezone.orEmpty(),
                timezoneAbbreviation = forecastResponse.timezoneAbbreviation.orEmpty(),
                updatedAt = current.time.orEmpty(),
                currentTemperature = currentTemperature,
                apparentTemperature = apparentTemperature,
                weatherCode = weatherCode,
                currentWindSpeed = windSpeed,
                dailyForecasts = dailyForecasts
            )

            saveCachedForecast(trackedCity, forecast)
            ForecastRequestResult.Success(forecast)
        } catch (_: HttpException) {
            ForecastRequestResult.Error(ForecastError.Server)
        } catch (_: IOException) {
            ForecastRequestResult.Error(ForecastError.Network)
        }
    }

    private fun buildDailyForecasts(daily: OpenMeteoDailyResponse): List<DailyForecast> {
        val dates = daily.time ?: return emptyList()
        val weatherCodes = daily.weatherCode ?: return emptyList()
        val maxTemperatures = daily.maxTemperature ?: return emptyList()
        val minTemperatures = daily.minTemperature ?: return emptyList()
        val maxWindSpeeds = daily.maxWindSpeed ?: return emptyList()

        val items = mutableListOf<DailyForecast>()
        for (index in dates.indices) {
            val date = dates.getOrNull(index) ?: continue
            val weatherCode = weatherCodes.getOrNull(index) ?: continue
            val maxTemperature = maxTemperatures.getOrNull(index) ?: continue
            val minTemperature = minTemperatures.getOrNull(index) ?: continue
            val maxWindSpeed = maxWindSpeeds.getOrNull(index) ?: continue

            items += DailyForecast(
                date = date,
                weatherCode = weatherCode,
                maxTemperature = maxTemperature,
                minTemperature = minTemperature,
                maxWindSpeed = maxWindSpeed,
                precipitationProbabilityMax = daily.precipitationProbabilityMax?.getOrNull(index)
            )
        }

        return items.take(FORECAST_DAYS)
    }

    private suspend fun searchCity(trackedCity: TrackedCity): OpenMeteoGeocodingResult? {
        val queryCandidates = listOf(
            trackedCity.queryName,
            trackedCity.displayName
        ).filter { it.isNotBlank() }
            .distinct()

        for (query in queryCandidates) {
            val response = geocodingService.searchLocation(
                name = query,
                countryCode = trackedCity.countryCode,
                language = GEOCODING_LANGUAGE
            )
            val result = response.results?.firstOrNull()
            if (result != null) {
                return result
            }
        }

        return null
    }

    private fun loadCachedForecast(trackedCity: TrackedCity): CityForecast? {
        val cacheKey = buildCacheKey(trackedCity)
        val cachedJson = cachePreferences.getString(cacheKey, null) ?: return null
        val cachedEntry = runCatching {
            gson.fromJson(cachedJson, CachedForecastEntry::class.java)
        }.getOrNull() ?: return null

        val isFresh = System.currentTimeMillis() - cachedEntry.savedAtMillis <= FORECAST_CACHE_TTL_MILLIS
        if (!isFresh) {
            cachePreferences.edit().remove(cacheKey).apply()
            return null
        }

        return cachedEntry.forecast.copy(
            city = trackedCity.copy(
                countryCode = cachedEntry.forecast.city.countryCode ?: trackedCity.countryCode
            )
        )
    }

    private fun saveCachedForecast(trackedCity: TrackedCity, forecast: CityForecast) {
        val cacheKey = buildCacheKey(trackedCity)
        val cachedEntry = CachedForecastEntry(
            savedAtMillis = System.currentTimeMillis(),
            forecast = forecast
        )
        cachePreferences.edit()
            .putString(cacheKey, gson.toJson(cachedEntry))
            .apply()
    }

    private fun buildCacheKey(trackedCity: TrackedCity): String {
        val normalizedQuery = trackedCity.queryName.trim().lowercase(Locale.ROOT)
        val normalizedCountryCode = trackedCity.countryCode.orEmpty().trim().uppercase(Locale.ROOT)
        return "forecast_${normalizedQuery}_${normalizedCountryCode}"
    }
}

private interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchLocation(
        @Query("name") name: String,
        @Query("countryCode") countryCode: String? = null,
        @Query("language") language: String = GEOCODING_LANGUAGE,
        @Query("count") count: Int = GEOCODING_RESULT_COUNT
    ): OpenMeteoGeocodingResponse
}

private interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_PARAMETERS,
        @Query("daily") daily: String = DAILY_PARAMETERS,
        @Query("forecast_days") forecastDays: Int = FORECAST_DAYS,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoForecastResponse
}
