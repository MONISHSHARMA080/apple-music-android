package com.applemusic.android.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.applemusic.android.core.model.LiquidGlassAppearance
import com.applemusic.android.core.model.UiThemeStyle

val AppleMusicPink = Color(0xFFFA233B)
val AppleMusicDarkBackground = Color(0xFF000000)
val AppleMusicDarkSurface = Color(0xFF1C1C1E)
val AppleMusicLightBackground = Color(0xFFFFFFFF)
val AppleMusicLightSurface = Color(0xFFF2F2F7)

val LocalUiThemeStyle = staticCompositionLocalOf { UiThemeStyle.LiquidGlass }
val LocalLiquidGlassAppearance = staticCompositionLocalOf { LiquidGlassAppearance.Clear }
val LocalIsDarkTheme = staticCompositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
    primary = AppleMusicPink,
    onPrimary = Color.White,
    background = AppleMusicDarkBackground,
    onBackground = Color.White,
    surface = AppleMusicDarkSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFFAEAEB2),
)

private val LightColorScheme = lightColorScheme(
    primary = AppleMusicPink,
    onPrimary = Color.White,
    background = AppleMusicLightBackground,
    onBackground = Color(0xFF1C1C1E),
    surface = AppleMusicLightSurface,
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF636366),
)

@Composable
fun AppleMusicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeStyle: UiThemeStyle = UiThemeStyle.LiquidGlass,
    glassAppearance: LiquidGlassAppearance = LiquidGlassAppearance.Clear,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(
        LocalUiThemeStyle provides themeStyle,
        LocalLiquidGlassAppearance provides glassAppearance,
        LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppleMusicTypography,
            content = content,
        )
    }
}

/**
 * Forces dark Liquid Glass chrome and dark-surface contrast tokens for always-dark
 * artwork canvases (such as the full-screen Now Playing sheet), regardless of system theme.
 */
@Composable
fun AppleMusicDarkSurfaceTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalIsDarkTheme provides true) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = AppleMusicTypography,
            content = content,
        )
    }
}
