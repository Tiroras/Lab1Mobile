package com.example.lab.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab.R
import com.example.lab.domain.model.Airport
import com.example.lab.domain.model.Flight
import com.example.lab.domain.repository.FlightSearchRepository
import com.example.lab.domain.repository.SearchPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val flightSearchRepository: FlightSearchRepository,
    private val searchPreferencesRepository: SearchPreferencesRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedAirport = MutableStateFlow<Airport?>(null)
    private val searchMessageResId = MutableStateFlow<Int?>(null)
    private val databaseErrorResId = MutableStateFlow<Int?>(null)
    private val isRestoring = MutableStateFlow(true)

    private val suggestions = query
        .map(String::trim)
        .debounce(250)
        .distinctUntilChanged()
        .flatMapLatest { searchQuery ->
            if (searchQuery.isBlank()) {
                flowOf(emptyList<Airport>())
            } else {
                flightSearchRepository.searchAirports(searchQuery)
                    .catch {
                        databaseErrorResId.value = R.string.database_error_description
                        emit(emptyList<Airport>())
                    }
            }
        }

    private val flights = selectedAirport.flatMapLatest { airport ->
        if (airport == null) {
            flowOf(emptyList<Flight>())
        } else {
            flightSearchRepository.observeFlightsFromAirport(airport.iataCode)
                .catch {
                    databaseErrorResId.value = R.string.database_error_description
                    emit(emptyList<Flight>())
                }
        }
    }

    private val favoriteFlights = flightSearchRepository.observeFavoriteFlights()
        .catch {
            databaseErrorResId.value = R.string.database_error_description
            emit(emptyList<Flight>())
        }

    val uiState = combine(
        query,
        selectedAirport,
        suggestions,
        flights,
        favoriteFlights
    ) { queryValue, selectedAirportValue, suggestionsValue, flightsValue, favoriteFlightsValue ->
        FlightSearchUiState(
            query = queryValue,
            selectedAirport = selectedAirportValue,
            suggestions = suggestionsValue,
            flights = flightsValue,
            favoriteFlights = favoriteFlightsValue,
            showFavorites = queryValue.isBlank()
        )
    }
        .combine(searchMessageResId) { state, searchMessage ->
            state.copy(searchMessageResId = searchMessage)
        }
        .combine(databaseErrorResId) { state, databaseError ->
            state.copy(databaseErrorResId = databaseError)
        }
        .combine(isRestoring) { state, restoring ->
            state.copy(isRestoring = restoring)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FlightSearchUiState(isRestoring = true)
        )

    init {
        restoreLastQuery()
    }

    fun onQueryChanged(newQuery: String) {
        query.value = newQuery
        searchMessageResId.value = null

        if (selectedAirport.value?.iataCode != newQuery.trim()) {
            selectedAirport.value = null
        }

        if (newQuery.isBlank()) {
            clearPersistedSearch()
        }
    }

    fun onSearchRequested() {
        val searchQuery = query.value.trim()
        if (searchQuery.isBlank()) {
            onClearSearch()
            return
        }

        viewModelScope.launch {
            try {
                val airport = flightSearchRepository.resolveAirport(searchQuery)
                if (airport == null) {
                    selectedAirport.value = null
                    searchMessageResId.value = R.string.search_not_found
                } else {
                    selectAirport(airport)
                }
            } catch (_: Exception) {
                databaseErrorResId.value = R.string.database_error_description
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        viewModelScope.launch {
            selectAirport(airport)
        }
    }

    fun onClearSearch() {
        query.value = ""
        selectedAirport.value = null
        searchMessageResId.value = null
        clearPersistedSearch()
    }

    fun onFavoriteToggle(flight: Flight) {
        viewModelScope.launch {
            runCatching {
                if (flight.isFavorite) {
                    flightSearchRepository.removeFavoriteFlight(
                        departureCode = flight.departureAirport.iataCode,
                        destinationCode = flight.arrivalAirport.iataCode
                    )
                } else {
                    flightSearchRepository.addFavoriteFlight(
                        departureCode = flight.departureAirport.iataCode,
                        destinationCode = flight.arrivalAirport.iataCode
                    )
                }
            }.onFailure {
                databaseErrorResId.value = R.string.database_error_description
            }
        }
    }

    private fun restoreLastQuery() {
        viewModelScope.launch {
            try {
                val savedCode = searchPreferencesRepository.observeLastSelectedAirportCode().firstOrNull()
                if (savedCode.isNullOrBlank()) {
                    return@launch
                }

                val airport = flightSearchRepository.getAirportByCode(savedCode)
                if (airport == null) {
                    searchPreferencesRepository.clearLastSelectedAirportCode()
                } else {
                    query.value = airport.iataCode
                    selectedAirport.value = airport
                }
            } catch (_: Exception) {
                databaseErrorResId.value = R.string.database_error_description
            } finally {
                isRestoring.value = false
            }
        }
    }

    private suspend fun selectAirport(airport: Airport) {
        query.value = airport.iataCode
        selectedAirport.value = airport
        searchMessageResId.value = null
        databaseErrorResId.value = null
        try {
            searchPreferencesRepository.saveLastSelectedAirportCode(airport.iataCode)
        } catch (_: Exception) {
            databaseErrorResId.value = R.string.database_error_description
        }
    }

    private fun clearPersistedSearch() {
        viewModelScope.launch {
            try {
                searchPreferencesRepository.clearLastSelectedAirportCode()
            } catch (_: Exception) {
                databaseErrorResId.value = R.string.database_error_description
            }
        }
    }
}

data class FlightSearchUiState(
    val query: String = "",
    val selectedAirport: Airport? = null,
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<Flight> = emptyList(),
    val showFavorites: Boolean = true,
    val searchMessageResId: Int? = null,
    val databaseErrorResId: Int? = null,
    val isRestoring: Boolean = false
)

class MainViewModelFactory(
    private val flightSearchRepository: FlightSearchRepository,
    private val searchPreferencesRepository: SearchPreferencesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                flightSearchRepository = flightSearchRepository,
                searchPreferencesRepository = searchPreferencesRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
