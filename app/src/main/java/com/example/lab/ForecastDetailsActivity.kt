package com.example.lab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab.databinding.ActivityForecastDetailsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ForecastDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForecastDetailsBinding
    private lateinit var trackedCity: TrackedCity
    private val repository by lazy { WeatherRepository(applicationContext) }
    private val adapter by lazy { DailyForecastAdapter() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForecastDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        trackedCity = readTrackedCity() ?: run {
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        loadForecast()
    }

    private fun setupToolbar() {
        binding.toolbar.title = trackedCity.displayName
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        binding.forecastRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.forecastRecyclerView.adapter = adapter
    }

    private fun loadForecast() {
        renderLoading()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.fetchForecast(trackedCity)
            }

            when (result) {
                is ForecastRequestResult.Success -> renderSuccess(result.forecast)
                is ForecastRequestResult.Error -> renderError(result.reason)
            }
        }
    }

    private fun renderLoading() {
        binding.statusText.isVisible = true
        binding.statusText.text = getString(R.string.details_status_loading, trackedCity.displayName)
        binding.statusText.setBackgroundResource(R.drawable.bg_status_loading)
        binding.statusText.setTextColor(ContextCompat.getColor(this, R.color.lab_primary_dark))
        binding.summaryCard.isVisible = false
        binding.forecastLabel.isVisible = false
        binding.forecastRecyclerView.isVisible = false
    }

    private fun renderError(error: ForecastError) {
        binding.statusText.isVisible = true
        binding.statusText.text = resolveErrorMessage(error)
        binding.statusText.setBackgroundResource(R.drawable.bg_state_error)
        binding.statusText.setTextColor(ContextCompat.getColor(this, R.color.lab_error))
        binding.summaryCard.isVisible = false
        binding.forecastLabel.isVisible = false
        binding.forecastRecyclerView.isVisible = false
    }

    private fun renderSuccess(forecast: CityForecast) {
        binding.toolbar.title = forecast.city.displayName
        binding.statusText.isVisible = false
        binding.summaryCard.isVisible = true
        binding.forecastLabel.isVisible = true
        binding.forecastRecyclerView.isVisible = true

        binding.cityName.text = forecast.city.displayName
        binding.cityMeta.text = formatForecastMeta(
            latitude = forecast.latitude,
            longitude = forecast.longitude,
            timezone = forecast.timezone,
            timezoneAbbreviation = forecast.timezoneAbbreviation
        )
        binding.currentTemperature.text = formatTemperature(
            forecast.currentTemperature,
            includeSign = true
        )
        binding.currentSummary.bindCurrentSummary(
            weatherCode = forecast.weatherCode,
            updatedAt = forecast.updatedAt
        )
        binding.currentDetails.text = formatCurrentDetails(
            apparentTemperature = forecast.apparentTemperature,
            windSpeed = forecast.currentWindSpeed
        )
        adapter.submitItems(forecast.dailyForecasts)
    }

    private fun readTrackedCity(): TrackedCity? {
        val displayName = intent.getStringExtra(EXTRA_DISPLAY_NAME) ?: return null
        val queryName = intent.getStringExtra(EXTRA_QUERY_NAME) ?: return null
        val countryCode = intent.getStringExtra(EXTRA_COUNTRY_CODE)

        return TrackedCity(
            id = 0L,
            displayName = displayName,
            queryName = queryName,
            countryCode = countryCode
        )
    }

    companion object {
        private const val EXTRA_DISPLAY_NAME = "extra_display_name"
        private const val EXTRA_QUERY_NAME = "extra_query_name"
        private const val EXTRA_COUNTRY_CODE = "extra_country_code"

        fun createIntent(context: Context, city: TrackedCity): Intent =
            Intent(context, ForecastDetailsActivity::class.java)
                .putExtra(EXTRA_DISPLAY_NAME, city.displayName)
                .putExtra(EXTRA_QUERY_NAME, city.queryName)
                .putExtra(EXTRA_COUNTRY_CODE, city.countryCode)
    }
}
