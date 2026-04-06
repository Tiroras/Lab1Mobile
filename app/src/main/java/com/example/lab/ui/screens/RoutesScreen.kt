package com.example.lab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R
import com.example.lab.data.CityData

@Composable
fun RoutesScreen() {
    val cityName = CityData.cityName
    val spacingSm = dimensionResource(R.dimen.spacing_sm)
    val spacingLg = dimensionResource(R.dimen.spacing_lg)
    val spacingXl = dimensionResource(R.dimen.spacing_xl)
    val spacing3xl = dimensionResource(R.dimen.spacing_3xl)
    val routes = listOf(
        R.string.route_1,
        R.string.route_2,
        R.string.route_3,
        R.string.route_4,
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacingLg),
        contentPadding = PaddingValues(
            start = spacingXl,
            end = spacingXl,
            top = spacingXl,
            bottom = spacing3xl,
        ),
    ) {
        item {
            Text(
                text = stringResource(R.string.routes_title, cityName),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(spacingSm))
            Text(
                text = stringResource(R.string.routes_subtitle),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        items(routes) { routeRes ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
            ) {
                Text(
                    text = stringResource(routeRes),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(spacingXl),
                )
            }
        }
    }
}
