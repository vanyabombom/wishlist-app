package com.example.newproj.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = FestiveCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5E5),
    onPrimaryContainer = Color(0xFF5D1214),
    secondary = PineEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF3EA),
    onSecondaryContainer = Color(0xFF0E3D2B),
    tertiary = FestiveGold,
    background = WarmIvory,
    onBackground = DeepEspresso,
    surface = CardWhite,
    onSurface = DeepEspresso,
    surfaceVariant = SoftCream,
    onSurfaceVariant = WarmSlate,
    outlineVariant = SubtleBorder
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF27979),
    onPrimary = Color(0xFF3E0D0D),
    primaryContainer = Color(0xFF5E1D1D),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = Color(0xFF63C99E),
    onSecondary = Color(0xFF083825),
    secondaryContainer = Color(0xFF174D38),
    onSecondaryContainer = Color(0xFFC5F5DF),
    tertiary = FestiveGold,
    background = NightCanvas,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightMuted,
    outlineVariant = NightBorder
)

@Composable
fun WishListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WishListTypography,
        content = content
    )
}
