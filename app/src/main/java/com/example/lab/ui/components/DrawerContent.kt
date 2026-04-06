package com.example.lab.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R
import com.example.lab.data.CityData
import com.example.lab.ui.CityDestinations

@Composable
fun DrawerContent(
    currentRoute: String?,
    currentCategoryId: String?,
    isCategoryFlowRoute: Boolean,
    onCategoryClick: (String) -> Unit,
    onDestinationClick: (String) -> Unit,
) {
    val aboutLabel = stringResource(R.string.drawer_about)
    val settingsLabel = stringResource(R.string.drawer_settings)
    val spacingXxs = dimensionResource(R.dimen.spacing_xxs)
    val spacingXs = dimensionResource(R.dimen.spacing_xs)
    val spacingLg = dimensionResource(R.dimen.spacing_lg)
    val spacing2xl = dimensionResource(R.dimen.spacing_2xl)
    val spacingMd = dimensionResource(R.dimen.spacing_md)

    Column(modifier = Modifier.padding(vertical = spacingMd)) {
        Text(
            text = stringResource(R.string.drawer_header),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = spacing2xl, vertical = spacingLg),
        )
        HorizontalDivider()
        Text(
            text = stringResource(R.string.drawer_section_categories),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = spacing2xl, vertical = spacingLg),
        )
        CityData.categories.forEach { category ->
            val selected = isCategoryFlowRoute && currentCategoryId == category.id
            val categoryTitle = category.title
            NavigationDrawerItem(
                label = { Text(text = categoryTitle) },
                selected = selected,
                icon = { Icon(imageVector = category.icon, contentDescription = categoryTitle) },
                onClick = { onCategoryClick(category.id) },
                modifier = Modifier.padding(horizontal = spacingLg, vertical = spacingXxs),
            )
        }
        HorizontalDivider(modifier = Modifier.padding(top = spacingLg))
        NavigationDrawerItem(
            label = { Text(text = aboutLabel) },
            selected = currentRoute == CityDestinations.aboutRoute,
            icon = { Icon(imageVector = Icons.Filled.Info, contentDescription = aboutLabel) },
            onClick = { onDestinationClick(CityDestinations.aboutRoute) },
            modifier = Modifier.padding(horizontal = spacingLg, vertical = spacingXs),
        )
        NavigationDrawerItem(
            label = { Text(text = settingsLabel) },
            selected = currentRoute == CityDestinations.settingsRoute,
            icon = { Icon(imageVector = Icons.Filled.Settings, contentDescription = settingsLabel) },
            onClick = { onDestinationClick(CityDestinations.settingsRoute) },
            modifier = Modifier.padding(horizontal = spacingLg, vertical = spacingXxs),
        )
    }
}
