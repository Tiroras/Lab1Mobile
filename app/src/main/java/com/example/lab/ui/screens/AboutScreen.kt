package com.example.lab.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.lab.R

@Composable
fun AboutScreen() {
    SimpleMessageScreen(
        title = stringResource(R.string.title_about),
        text = stringResource(R.string.about_text),
    )
}
