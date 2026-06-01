package com.example.todoapp.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary       = Indigo80,
    onPrimary     = Indigo10,
    primaryContainer = Indigo30,
    onPrimaryContainer = Indigo90,
    secondary     = Teal80,
    onSecondary   = Teal40,
    tertiary      = Amber80,
    onTertiary    = Amber40,
    background    = DarkBg,
    onBackground  = androidx.compose.ui.graphics.Color.White,
    surface       = DarkSurface,
    onSurface     = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = DarkSurface2,
)

private val LightColorScheme = lightColorScheme(
    primary       = Indigo40,
    onPrimary     = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Indigo90,
    onPrimaryContainer = Indigo10,
    secondary     = Teal40,
    onSecondary   = androidx.compose.ui.graphics.Color.White,
    tertiary      = Amber40,
    onTertiary    = androidx.compose.ui.graphics.Color.White,
    background    = LightBg,
    onBackground  = Indigo10,
    surface       = LightSurface,
    onSurface     = Indigo10,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEDE7FF),
)

@Composable
fun TodoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
