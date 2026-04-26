package com.example.lab

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: CityForecastAdapter

    private val repository by lazy { WeatherRepository(applicationContext) }
    private val cityStorage by lazy { CityStorage(applicationContext) }
    private val trackedCities = mutableListOf<TrackedCity>()
    private val cityStates = mutableListOf<CityCardUiState>()

    private var nextCityId = 1L
    private var addCityJob: Job? = null
    private var refreshJob: Job? = null
    private var isAddingCity = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadTrackedCities()
        refreshAll()
    }

    override fun onDestroy() {
        addCityJob?.cancel()
        refreshJob?.cancel()
        super.onDestroy()
    }

    private fun setupRecyclerView() {
        adapter = CityForecastAdapter(
            onCityClick = ::openForecastDetails,
            onDeleteClick = ::removeUserCity
        )
        binding.cityRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cityRecyclerView.adapter = adapter
    }

    private fun setupActions() {
        binding.addButton.setOnClickListener {
            addCityFromInput()
        }

        binding.refreshButton.setOnClickListener {
            refreshAll(forceRefresh = true)
        }

        binding.cityInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addCityFromInput()
                true
            } else {
                false
            }
        }
    }

    private fun loadTrackedCities() {
        trackedCities.clear()
        cityStates.clear()

        val displayNames = resources.getStringArray(R.array.default_city_display_names)
        val queryNames = resources.getStringArray(R.array.default_city_query_names)
        val countryCodes = resources.getStringArray(R.array.default_city_country_codes)
        val itemCount = minOf(displayNames.size, queryNames.size, countryCodes.size)

        val defaultCities = mutableListOf<TrackedCity>()
        repeat(itemCount) { index ->
            defaultCities += TrackedCity(
                id = 0L,
                displayName = displayNames[index],
                queryName = queryNames[index],
                countryCode = countryCodes[index].takeUnless { it.isBlank() },
                isUserAdded = false
            )
        }

        val userCities = cityStorage.loadUserCities()
            .map {
                it.copy(
                    id = 0L,
                    isUserAdded = true
                )
            }
            .filterNot { persistedCity ->
                defaultCities.any { defaultCity ->
                    defaultCity.displayName.equals(persistedCity.displayName, ignoreCase = true) ||
                        defaultCity.queryName.equals(persistedCity.queryName, ignoreCase = true)
                }
            }

        nextCityId = 1L
        (defaultCities + userCities).forEach { city ->
            val trackedCity = city.copy(id = nextCityId++)
            trackedCities += trackedCity
            cityStates += CityCardUiState(trackedCity)
        }

        adapter.submitItems(cityStates.toList())
        updateStatus()
    }

    private fun addCityFromInput() {
        if (isAddingCity) {
            return
        }

        val cityName = binding.cityInput.text?.toString()?.trim().orEmpty()
        if (cityName.isBlank()) {
            showToast(R.string.message_empty_city)
            return
        }

        val alreadyExists = trackedCities.any {
            it.displayName.equals(cityName, ignoreCase = true) ||
                it.queryName.equals(cityName, ignoreCase = true)
        }
        if (alreadyExists) {
            showToast(R.string.message_duplicate_city)
            return
        }

        val pendingCity = TrackedCity(
            id = 0L,
            displayName = cityName,
            queryName = cityName,
            isUserAdded = true
        )

        addCityJob?.cancel()
        isAddingCity = true
        updateInputState()
        updateStatus()

        addCityJob = lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.fetchForecast(pendingCity)
            }

            isAddingCity = false
            updateInputState()

            when (result) {
                is ForecastRequestResult.Success -> {
                    val trackedCity = pendingCity.copy(
                        id = nextCityId++,
                        countryCode = result.forecast.city.countryCode,
                        isUserAdded = true
                    )
                    val forecast = result.forecast.copy(city = trackedCity)

                    trackedCities += trackedCity
                    cityStates += CityCardUiState(
                        city = trackedCity,
                        loadState = CityCardLoadState.Success(forecast)
                    )
                    binding.cityInput.text?.clear()
                    adapter.submitItems(cityStates.toList())
                    persistUserCities()
                }

                is ForecastRequestResult.Error -> {
                    if (result.reason == ForecastError.CityNotFound) {
                        showToast(R.string.message_city_not_found)
                    } else {
                        showToast(resolveErrorMessage(result.reason))
                    }
                }
            }

            updateStatus()
        }
    }

    private fun refreshAll(forceRefresh: Boolean = false) {
        refreshJob?.cancel()
        if (trackedCities.isEmpty()) {
            updateStatus()
            return
        }

        markAllCardsLoading()
        val citiesToRefresh = trackedCities.toList()

        refreshJob = lifecycleScope.launch {
            supervisorScope {
                citiesToRefresh.forEach { trackedCity ->
                    launch {
                        val result = withContext(Dispatchers.IO) {
                            repository.fetchForecast(
                                trackedCity = trackedCity,
                                forceRefresh = forceRefresh
                            )
                        }
                        applyForecastResult(trackedCity.id, result)
                    }
                }
            }
            updateStatus()
        }
    }

    private fun markAllCardsLoading() {
        for (index in cityStates.indices) {
            cityStates[index] = cityStates[index].copy(loadState = CityCardLoadState.Loading)
        }
        adapter.submitItems(cityStates.toList())
        updateStatus()
    }

    private fun applyForecastResult(cityId: Long, result: ForecastRequestResult) {
        val targetIndex = cityStates.indexOfFirst { it.city.id == cityId }
        if (targetIndex == -1) {
            return
        }

        val loadState = when (result) {
            is ForecastRequestResult.Success -> CityCardLoadState.Success(result.forecast)
            is ForecastRequestResult.Error -> CityCardLoadState.Error(result.reason)
        }

        cityStates[targetIndex] = cityStates[targetIndex].copy(loadState = loadState)
        adapter.submitItems(cityStates.toList())
        updateStatus()
    }

    private fun updateStatus() {
        val loadingCount = cityStates.count { it.loadState is CityCardLoadState.Loading }
        val errorCount = cityStates.count { it.loadState is CityCardLoadState.Error }
        val isLoading = loadingCount > 0 || isAddingCity

        binding.loadingIndicator.isVisible = isLoading
        if (isLoading) {
            binding.statusText.setBackgroundResource(R.drawable.bg_status_loading)
            binding.statusText.setTextColor(
                ContextCompat.getColor(this, R.color.lab_primary_dark)
            )
        } else {
            binding.statusText.background = null
            binding.statusText.setTextColor(
                ContextCompat.getColor(this, R.color.lab_primary_dark)
            )
        }
        binding.statusText.text = when {
            isLoading -> getString(R.string.status_loading)
            errorCount > 0 -> getString(R.string.status_with_errors, cityStates.size, errorCount)
            else -> getString(R.string.status_ready, cityStates.size)
        }
    }

    private fun updateInputState() {
        val controlsEnabled = !isAddingCity
        binding.cityInput.isEnabled = controlsEnabled
        binding.addButton.isEnabled = controlsEnabled
    }

    private fun openForecastDetails(city: TrackedCity) {
        startActivity(ForecastDetailsActivity.createIntent(this, city))
    }

    private fun removeUserCity(city: TrackedCity) {
        if (!city.isUserAdded) {
            return
        }

        val cityIndex = trackedCities.indexOfFirst { it.id == city.id }
        if (cityIndex == -1) {
            return
        }

        trackedCities.removeAt(cityIndex)
        cityStates.removeAt(cityIndex)
        adapter.submitItems(cityStates.toList())
        persistUserCities()
        updateStatus()
    }

    private fun persistUserCities() {
        cityStorage.saveUserCities(
            trackedCities.filter { it.isUserAdded }
        )
    }

    private fun showToast(@StringRes messageId: Int) {
        Toast.makeText(this, getString(messageId), Toast.LENGTH_SHORT).show()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
