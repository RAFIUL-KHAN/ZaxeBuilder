package com.zaxe.builder.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ZaxeAccentAmber,
    secondary = ZaxeAccentCyan,
    tertiary = ZaxeAccentEmerald,
    background = ZaxeObsidian,
    surface = ZaxeSurfaceDark,
    surfaceVariant = ZaxeCardDark,
    onBackground = ZaxeTextPrimary,
    onSurface = ZaxeTextPrimary,
    onSurfaceVariant = ZaxeTextSecondary
)

@Composable
fun ZaxeBuilderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = ZaxeTypography,
        content = content
    )
}
