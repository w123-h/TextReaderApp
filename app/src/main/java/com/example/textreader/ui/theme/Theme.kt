package com.example.textreader.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Светлая тема текстового ридера. */
@Composable
fun ReaderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = ReaderColors.Primary,
            onPrimary = ReaderColors.Background,
            secondary = ReaderColors.Accent,
            background = ReaderColors.Background,
            onBackground = ReaderColors.Text,
            surface = ReaderColors.Surface,
            onSurface = ReaderColors.Text,
            error = ReaderColors.Error
        ),
        content = content
    )
}
