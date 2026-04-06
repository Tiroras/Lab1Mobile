package com.example.lab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R
import com.example.lab.data.CityCategory
import com.example.lab.ui.components.RecommendationCard

@Composable
fun CategoriesOverviewScreen(
    categories: List<CityCategory>,
    onCategoryClick: (CityCategory) -> Unit,
) {
    val spacingSm = dimensionResource(R.dimen.spacing_sm)
    val spacingLg = dimensionResource(R.dimen.spacing_lg)
    val spacingXl = dimensionResource(R.dimen.spacing_xl)
    val spacing3xl = dimensionResource(R.dimen.spacing_3xl)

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
                text = stringResource(R.string.categories_overview_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(spacingSm))
            Text(
                text = stringResource(R.string.categories_overview_subtitle),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        items(categories, key = { it.id }) { category ->
            RecommendationCard(
                icon = category.icon,
                title = category.title,
                description = category.subtitle,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}
