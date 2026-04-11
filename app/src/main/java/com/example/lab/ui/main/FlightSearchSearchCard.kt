package com.example.lab.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lab.R
import com.example.lab.domain.model.Airport

@Composable
internal fun SearchCard(
    uiState: FlightSearchUiState,
    onQueryChanged: (String) -> Unit,
    onSearchRequested: () -> Unit,
    onClearSearch: () -> Unit,
    onAirportSelected: (Airport) -> Unit
) {
    val cardPadding = dimensionResource(R.dimen.card_inner_padding)
    val sectionSpacing = dimensionResource(R.dimen.section_spacing)
    val buttonSpacing = dimensionResource(R.dimen.button_spacing)
    val buttonsBreakpoint = dimensionResource(R.dimen.search_actions_breakpoint)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            dimensionResource(R.dimen.card_corner_radius)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing)
        ) {
            Text(
                text = stringResource(R.string.search_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text(
                        text = stringResource(R.string.search_field_label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (uiState.query.isNotBlank()) {
                        IconButton(onClick = onClearSearch) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = stringResource(R.string.clear_search_content_description)
                            )
                        }
                    }
                },
                isError = uiState.searchMessageResId != null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchRequested() })
            )

            if (uiState.query.isNotBlank() && uiState.selectedAirport == null && uiState.suggestions.isNotEmpty()) {
                SuggestionList(
                    suggestions = uiState.suggestions,
                    onAirportSelected = { airport ->
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        onAirportSelected(airport)
                    }
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < buttonsBreakpoint) {
                    Column(verticalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                        SearchButton(
                            text = stringResource(R.string.search_button),
                            onClick = onSearchRequested,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ClearButton(
                            text = stringResource(R.string.clear_button),
                            onClick = onClearSearch,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                    ) {
                        SearchButton(
                            text = stringResource(R.string.search_button),
                            onClick = onSearchRequested,
                            modifier = Modifier.weight(1f)
                        )
                        ClearButton(
                            text = stringResource(R.string.clear_button),
                            onClick = onClearSearch,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null
        )
        Spacer(modifier = Modifier.size(dimensionResource(R.dimen.icon_text_spacing)))
        Text(
            text = text,
            maxLines = 1
        )
    }
}

@Composable
private fun ClearButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Outlined.Clear,
            contentDescription = null
        )
        Spacer(modifier = Modifier.size(dimensionResource(R.dimen.icon_text_spacing)))
        Text(
            text = text,
            maxLines = 1
        )
    }
}

@Composable
private fun SuggestionList(
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            dimensionResource(R.dimen.suggestion_corner_radius)
        ),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column {
            suggestions.forEachIndexed { index, airport ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAirportSelected(airport) }
                        .padding(dimensionResource(R.dimen.suggestion_padding)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.airport_code_name_label,
                                airport.iataCode,
                                airport.name
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.airport_passengers_label, airport.passengers),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index != suggestions.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
