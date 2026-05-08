package com.example.pestcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    secondary = GreenSecondary,
    tertiary = WheatPrimary,
    background = SurfaceSoft,
    surface = SurfaceCard,
    surfaceVariant = SurfaceMuted,
    outline = BorderSoft,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val DarkColors = darkColorScheme(
    primary = GreenSecondary,
    secondary = WheatPrimary
)

@Composable
fun PestCalendarTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
