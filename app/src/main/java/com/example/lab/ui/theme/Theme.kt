package com.example.lab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.lab.R

@Composable
fun LabTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = colorResource(R.color.aviation_primary),
        onPrimary = colorResource(R.color.aviation_on_primary),
        primaryContainer = colorResource(R.color.aviation_primary_container),
        onPrimaryContainer = colorResource(R.color.aviation_on_primary_container),
        secondary = colorResource(R.color.aviation_secondary),
        onSecondary = colorResource(R.color.aviation_on_secondary),
        tertiary = colorResource(R.color.aviation_tertiary),
        onTertiary = colorResource(R.color.aviation_on_tertiary),
        background = colorResource(R.color.aviation_background),
        onBackground = colorResource(R.color.aviation_on_background),
        surface = colorResource(R.color.aviation_surface),
        onSurface = colorResource(R.color.aviation_on_surface),
        surfaceVariant = colorResource(R.color.aviation_surface_variant),
        onSurfaceVariant = colorResource(R.color.aviation_on_surface_variant),
        outline = colorResource(R.color.aviation_outline),
        outlineVariant = colorResource(R.color.aviation_outline_variant),
        error = colorResource(R.color.aviation_error),
        onError = colorResource(R.color.aviation_on_error),
        errorContainer = colorResource(R.color.aviation_error_container),
        onErrorContainer = colorResource(R.color.aviation_on_error_container)
    )
    val typography = appTypography()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
