package net.isputnik.laika.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Brand palette ─────────────────────────────────────────────────────────────
// Space / night-sky inspired: deep navy, star-white, cosmonaut orange accent.

val SpaceNavy      = Color(0xFF0D1B2A)
val SpaceNavyDark  = Color(0xFF060E15)
val StarWhite      = Color(0xFFF0F4F8)
val CosmonautOrange = Color(0xFFE8740C)
val OrbitBlue      = Color(0xFF3A7BD5)
val OrbitBlueDim   = Color(0xFF1E4A8A)
val MoonGray       = Color(0xFF8E9AAB)
val EclipseGray    = Color(0xFF1F2D3D)

private val DarkColorScheme = darkColorScheme(
    primary          = OrbitBlue,
    onPrimary        = StarWhite,
    primaryContainer = OrbitBlueDim,
    onPrimaryContainer = StarWhite,
    secondary        = CosmonautOrange,
    onSecondary      = StarWhite,
    background       = SpaceNavyDark,
    onBackground     = StarWhite,
    surface          = SpaceNavy,
    onSurface        = StarWhite,
    surfaceVariant   = EclipseGray,
    onSurfaceVariant = MoonGray,
    outline          = MoonGray,
)

private val LightColorScheme = lightColorScheme(
    primary          = OrbitBlue,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFD6E8FF),
    onPrimaryContainer = OrbitBlueDim,
    secondary        = CosmonautOrange,
    onSecondary      = Color.White,
    background       = StarWhite,
    onBackground     = SpaceNavy,
    surface          = Color.White,
    onSurface        = SpaceNavy,
    surfaceVariant   = Color(0xFFEEF2F7),
    onSurfaceVariant = Color(0xFF4A5568),
    outline          = Color(0xFFCBD5E0),
)

@Composable
fun LaikaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color uses the system wallpaper palette on Android 12+.
    // Keeping it opt-in here so the brand palette is the default.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = LaikaTypography,
        content     = content,
    )
}
