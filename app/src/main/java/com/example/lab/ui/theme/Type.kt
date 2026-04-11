package com.example.lab.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.example.lab.R

@Composable
fun appTypography(): Typography {
    val resources = LocalContext.current.resources
    val density = LocalDensity.current

    fun textUnitResource(@DimenRes resId: Int): TextUnit {
        return with(density) {
            resources.getDimension(resId).toSp()
        }
    }

    return remember(density, resources) {
        Typography(
            headlineSmall = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = textUnitResource(R.dimen.typography_headline_small_font_size),
                lineHeight = textUnitResource(R.dimen.typography_headline_small_line_height)
            ),
            titleLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = textUnitResource(R.dimen.typography_title_large_font_size),
                lineHeight = textUnitResource(R.dimen.typography_title_large_line_height)
            ),
            titleMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = textUnitResource(R.dimen.typography_title_medium_font_size),
                lineHeight = textUnitResource(R.dimen.typography_title_medium_line_height)
            ),
            bodyLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = textUnitResource(R.dimen.typography_body_large_font_size),
                lineHeight = textUnitResource(R.dimen.typography_body_large_line_height)
            ),
            bodyMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = textUnitResource(R.dimen.typography_body_medium_font_size),
                lineHeight = textUnitResource(R.dimen.typography_body_medium_line_height)
            ),
            bodySmall = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = textUnitResource(R.dimen.typography_body_small_font_size),
                lineHeight = textUnitResource(R.dimen.typography_body_small_line_height)
            ),
            labelLarge = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = textUnitResource(R.dimen.typography_label_large_font_size),
                lineHeight = textUnitResource(R.dimen.typography_label_large_line_height),
                letterSpacing = textUnitResource(R.dimen.typography_label_large_letter_spacing)
            )
        )
    }
}
