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
import com.example.lab.data.CityData
import com.example.lab.ui.components.RecommendationCard

@Composable
fun HomeScreen(
    onCategoryClick: (CityCategory) -> Unit,
    onRecommendationClick: (categoryId: String, recommendationId: String) -> Unit,
) {
    val featured = CityData.featuredRecommendations()
    val cityName = CityData.cityName
    val spacingXs = dimensionResource(R.dimen.spacing_xs)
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
                text = stringResource(R.string.home_heading, cityName),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(spacingSm))
            Text(
                text = stringResource(R.string.home_subheading),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        item {
            Text(text = stringResource(R.string.home_section_categories), style = MaterialTheme.typography.titleMedium)
        }
        items(CityData.categories, key = { it.id }) { category ->
            RecommendationCard(
                icon = category.icon,
                title = category.title,
                description = category.subtitle,
                onClick = { onCategoryClick(category) },
            )
        }

        item {
            Spacer(modifier = Modifier.height(spacingXs))
            Text(text = stringResource(R.string.home_section_popular), style = MaterialTheme.typography.titleMedium)
        }
        items(featured, key = { "${it.categoryId}-${it.recommendation.id}" }) { entry ->
            RecommendationCard(
                icon = entry.recommendation.icon,
                title = entry.recommendation.title,
                description = stringResource(
                    R.string.format_category_description,
                    entry.categoryTitle,
                    entry.recommendation.description,
                ),
                onClick = {
                    onRecommendationClick(entry.categoryId, entry.recommendation.id)
                },
            )
        }
    }
}
