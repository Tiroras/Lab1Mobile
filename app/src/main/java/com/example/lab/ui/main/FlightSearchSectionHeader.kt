package com.example.lab.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R

@Composable
internal fun SectionHeader(uiState: FlightSearchUiState) {
    val title = when {
        uiState.showFavorites -> stringResource(R.string.favorites_title)
        uiState.selectedAirport != null -> stringResource(
            R.string.results_title,
            uiState.selectedAirport.iataCode
        )
        else -> stringResource(R.string.search_prompt_title)
    }
    val subtitle = when {
        uiState.showFavorites -> null
        uiState.selectedAirport != null -> uiState.selectedAirport.name
        else -> stringResource(R.string.search_prompt_description)
    }

    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_spacing))) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
