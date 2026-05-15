package com.suryashakti.solarmonitor.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SolarYellow,
    onPrimary = NearBlack,
    secondary = SolarYellow,
    onSecondary = NearBlack,
    tertiary = SolarYellow,
    background = DeepBlack,
    surface = SurfaceGrey,
    onBackground = SolarYellow,
    onSurface = PureWhite,
    error = ErrorRed
)

@Composable
fun SuryaShaktiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // The brief specifies a mandatory high-contrast yellow-on-black palette for outdoor readability.
    // So we use DarkColorScheme regardless of system setting if we want to be strict,
    // but usually we follow system. However, the brief says "All text must pass WCAG AA on the dark background."
    // and "Use MaterialTheme with a custom darkColorScheme."
    // This implies the app is dark-themed by default.
    
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
