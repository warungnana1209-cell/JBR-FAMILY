package com.langlabs.jbrfamily.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JbrDarkColorScheme = darkColorScheme(
    primary = JbrPrimaryBlue,
    onPrimary = JbrTextPrimary,
    background = JbrBackground,
    onBackground = JbrTextPrimary,
    surface = JbrCard,
    onSurface = JbrTextPrimary,
    surfaceVariant = JbrSurfaceElevated,
    onSurfaceVariant = JbrTextSecondary,
    outline = JbrBorder,
    error = JbrErrorRed,
    onError = JbrTextPrimary
)

@Composable
fun JbrFamilyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JbrDarkColorScheme,
        content = content
    )
}
