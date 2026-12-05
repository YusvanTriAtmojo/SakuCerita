package com.yusvan.sakucerita.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = TextPrimary,

    primaryContainer = PrimaryDark,
    onPrimaryContainer = Color.White,

    secondary = Secondary,
    onSecondary = TextPrimary,

    background = Color(0xFF211A16),
    onBackground = Color(0xFFF9EDE4),

    surface = Color(0xFF2B211C),
    onSurface = Color(0xFFF9EDE4),

    surfaceVariant = Color(0xFF44352D),
    onSurfaceVariant = Color(0xFFD8C5B9),

    outline = Color(0xFF6F5A4D),

    error = Error,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,

    primaryContainer = Card,
    onPrimaryContainer = TextPrimary,

    secondary = Secondary,
    onSecondary = TextPrimary,

    background = Background,
    onBackground = TextPrimary,

    surface = Surface,
    onSurface = TextPrimary,

    surfaceVariant = Card,
    onSurfaceVariant = TextSecondary,

    outline = Border,

    error = Error,
    onError = Color.White
)

@Composable
fun sakuceritaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}