package com.example.lab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R
import com.example.lab.data.CityCategory
import com.example.lab.data.Recommendation

@Composable
fun RecommendationDetailScreen(
    category: CityCategory,
    recommendation: Recommendation,
) {
    val categoryTitle = category.title
    val recommendationTitle = recommendation.title
    val spacingMd = dimensionResource(R.dimen.spacing_md)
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
            Row(horizontalArrangement = Arrangement.spacedBy(spacingLg)) {
                Icon(
                    imageVector = recommendation.icon,
                    contentDescription = recommendationTitle,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                    Text(
                        text = recommendationTitle,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = stringResource(R.string.detail_category, categoryTitle),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
            ) {
                Column(modifier = Modifier.padding(spacingXl)) {
                    Text(
                        text = stringResource(R.string.detail_why_visit),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(spacingMd))
                    Text(
                        text = recommendation.details,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Text(
                    text = stringResource(R.string.detail_tip),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(spacingXl),
                )
            }
        }
    }
}
