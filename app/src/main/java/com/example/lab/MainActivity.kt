package com.example.lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab.ui.main.FlightSearchScreen
import com.example.lab.ui.main.MainViewModel
import com.example.lab.ui.main.MainViewModelFactory
import com.example.lab.ui.theme.LabTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        val application = application as FlightSearchApplication
        MainViewModelFactory(
            flightSearchRepository = application.flightSearchRepository,
            searchPreferencesRepository = application.searchPreferencesRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                FlightSearchScreen(
                    uiState = uiState,
                    onQueryChanged = viewModel::onQueryChanged,
                    onSearchRequested = viewModel::onSearchRequested,
                    onClearSearch = viewModel::onClearSearch,
                    onAirportSelected = viewModel::onAirportSelected,
                    onFavoriteToggle = viewModel::onFavoriteToggle
                )
            }
        }
    }
}
