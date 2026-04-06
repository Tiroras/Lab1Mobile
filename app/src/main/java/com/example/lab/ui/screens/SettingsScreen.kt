package com.example.lab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.lab.R

@Composable
fun SettingsScreen() {
    var notifyEvents by rememberSaveable { mutableStateOf(true) }
    var useCompactCards by rememberSaveable { mutableStateOf(false) }
    val spacingXs = dimensionResource(R.dimen.spacing_xs)
    val spacingSm = dimensionResource(R.dimen.spacing_sm)
    val spacingXl = dimensionResource(R.dimen.spacing_xl)
    val spacing3xl = dimensionResource(R.dimen.spacing_3xl)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacingXs),
        contentPadding = PaddingValues(
            start = spacingXl,
            end = spacingXl,
            top = spacingXl,
            bottom = spacing3xl,
        ),
    ) {
        item {
            Text(
                text = stringResource(R.string.title_settings),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(spacingSm))
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.settings_notify_events_title)) },
                supportingContent = { Text(text = stringResource(R.string.settings_notify_events_subtitle)) },
                trailingContent = {
                    Switch(
                        checked = notifyEvents,
                        onCheckedChange = { notifyEvents = it },
                    )
                },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.settings_compact_mode_title)) },
                supportingContent = { Text(text = stringResource(R.string.settings_compact_mode_subtitle)) },
                trailingContent = {
                    Switch(
                        checked = useCompactCards,
                        onCheckedChange = { useCompactCards = it },
                    )
                },
            )
        }
    }
}
