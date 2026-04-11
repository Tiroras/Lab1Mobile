package com.example.lab.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R
import com.example.lab.domain.model.Airport
import com.example.lab.domain.model.Flight

@Composable
fun FlightSearchScreen(
    uiState: FlightSearchUiState,
    onQueryChanged: (String) -> Unit,
    onSearchRequested: () -> Unit,
    onClearSearch: () -> Unit,
    onAirportSelected: (Airport) -> Unit,
    onFavoriteToggle: (Flight) -> Unit,
    modifier: Modifier = Modifier
) {
    val screenPadding = dimensionResource(R.dimen.screen_padding)
    val itemSpacing = dimensionResource(R.dimen.list_item_spacing)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = screenPadding,
            top = screenPadding,
            end = screenPadding,
            bottom = dimensionResource(R.dimen.screen_bottom_padding)
        ),
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        item {
            HeaderCard()
        }

        item {
            SearchCard(
                uiState = uiState,
                onQueryChanged = onQueryChanged,
                onSearchRequested = onSearchRequested,
                onClearSearch = onClearSearch,
                onAirportSelected = onAirportSelected
            )
        }

        uiState.databaseErrorResId?.let { descriptionResId ->
            item {
                ErrorCard(descriptionResId = descriptionResId)
            }
        }

        item {
            SectionHeader(uiState = uiState)
        }

        when {
            uiState.isRestoring -> {
                item {
                    LoadingCard()
                }
            }

            uiState.showFavorites && uiState.favoriteFlights.isEmpty() -> {
                item {
                    EmptyStateCard(
                        title = stringResource(R.string.no_favorites_title),
                        description = stringResource(R.string.no_favorites_description)
                    )
                }
            }

            uiState.showFavorites -> {
                items(uiState.favoriteFlights, key = { flight -> "favorite-${flight.id}" }) { flight ->
                    FlightCard(
                        flight = flight,
                        showDeparture = true,
                        onFavoriteToggle = onFavoriteToggle
                    )
                }
            }

            uiState.selectedAirport == null -> {
                item {
                    EmptyStateCard(
                        title = stringResource(R.string.search_prompt_title),
                        description = stringResource(
                            uiState.searchMessageResId ?: R.string.search_prompt_description
                        )
                    )
                }
            }

            uiState.flights.isEmpty() -> {
                item {
                    EmptyStateCard(
                        title = stringResource(R.string.no_results_title),
                        description = stringResource(
                            R.string.no_results_description,
                            uiState.selectedAirport?.name.orEmpty()
                        )
                    )
                }
            }

            else -> {
                items(uiState.flights, key = { flight -> flight.id }) { flight ->
                    FlightCard(
                        flight = flight,
                        showDeparture = false,
                        onFavoriteToggle = onFavoriteToggle
                    )
                }
            }
        }
    }
}
