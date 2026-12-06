package com.bunkguru.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = BunkPalette.PrimaryLight,
    onPrimary = Color.White,
    primaryContainer = BunkPalette.PrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = BunkPalette.SecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = BunkPalette.SecondaryContainer,
    onSecondaryContainer = Color.White,
    tertiaryContainer = BunkPalette.TertiaryContainer,
    background = BunkPalette.BgAppLight,
    onBackground = BunkPalette.TextMainLight,
    surface = BunkPalette.BgSurfaceLight,
    onSurface = BunkPalette.TextMainLight,
    surfaceVariant = BunkPalette.BgSurfaceVariantLight,
    onSurfaceVariant = BunkPalette.TextMutedLight,
    surfaceContainerLow = BunkPalette.BgSurfaceLowLight,
    surfaceContainer = BunkPalette.BgSurfaceContainerLight,
    surfaceContainerHigh = BunkPalette.BgSurfaceContainerHighLight,
    error = BunkPalette.RedBg,
    onError = Color.White,
    errorContainer = BunkPalette.ErrorContainer,
    onErrorContainer = BunkPalette.OnErrorContainer,
    outline = BunkPalette.OutlineLight,
    outlineVariant = BunkPalette.OutlineVariantLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = BunkPalette.PrimaryDark,
    onPrimary = BunkPalette.BgAppDark,
    primaryContainer = BunkPalette.PrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = BunkPalette.SecondaryDark,
    onSecondary = BunkPalette.BgAppDark,
    secondaryContainer = BunkPalette.SecondaryContainer,
    onSecondaryContainer = Color.White,
    tertiaryContainer = BunkPalette.TertiaryContainer,
    background = BunkPalette.BgAppDark,
    onBackground = BunkPalette.TextMainDark,
    surface = BunkPalette.BgSurfaceDark,
    onSurface = BunkPalette.TextMainDark,
    surfaceVariant = BunkPalette.BgSurfaceVariantDark,
    onSurfaceVariant = BunkPalette.TextMutedDark,
    surfaceContainerLow = BunkPalette.BgSurfaceLowDark,
    surfaceContainer = BunkPalette.BgSurfaceContainerDark,
    surfaceContainerHigh = BunkPalette.BgSurfaceContainerHighDark,
    error = BunkPalette.RedBg,
    onError = Color.White,
    errorContainer = BunkPalette.ErrorContainer,
    onErrorContainer = BunkPalette.OnErrorContainer,
    outline = BunkPalette.OutlineDark,
    outlineVariant = BunkPalette.OutlineVariantDark,
)

val LocalBunkColors = staticCompositionLocalOf { LightBunkColors }

object BunkTheme {
    val colors: BunkColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBunkColors.current
}

/**
 * Root Bunk Guru Material 3 theme preserving exact light/dark brand palettes.
 */
@Composable
fun BunkGuruTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val bunkColors = if (darkTheme) DarkBunkColors else LightBunkColors

    CompositionLocalProvider(LocalBunkColors provides bunkColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BunkTypography,
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                content = content,
            )
        }
    }
}
