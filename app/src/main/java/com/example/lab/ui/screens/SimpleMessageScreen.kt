package com.example.lab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.example.lab.R

@Composable
fun SimpleMessageScreen(
    title: String,
    text: String,
) {
    val spacingMd = dimensionResource(R.dimen.spacing_md)
    val spacingXl = dimensionResource(R.dimen.spacing_xl)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(spacingXl),
        verticalArrangement = Arrangement.spacedBy(spacingMd),
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
