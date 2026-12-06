package com.bunkguru.app.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Raw color tokens matching `lib/core/constants/colors.dart` 1:1.
 */
object BunkPalette {
    // Brand colors
    val PrimaryLight = Color(0xFF3525CD)
    val PrimaryDark = Color(0xFFC3C0FF)

    val SecondaryLight = Color(0xFFB4136D)
    val SecondaryDark = Color(0xFFFDB0CD)

    val PrimaryContainer = Color(0xFF4F46E5)
    val PrimaryFixed = Color(0xFFE2DFFF)
    val PrimaryFixedDim = Color(0xFFC3C0FF)

    val SecondaryContainer = Color(0xFFFD56A7)
    val SecondaryFixed = Color(0xFFFFD9E4)
    val SecondaryFixedDim = Color(0xFFFFB0CD)

    val TertiaryContainer = Color(0xFF006A7C)
    val BrandIndigoLight = Color(0xFF4F46E5)
    val BrandIndigoDark = Color(0xFF818CF8)
    val BrandPurple = Color(0xFF9333EA)

    // Semantic Status colors (Universal)
    val GreenBg = Color(0xFF22C55E)
    val GreenText = Color(0xFF16A34A)

    val YellowBg = Color(0xFFEAB308)
    val YellowText = Color(0xFFF59E0B)

    val RedBg = Color(0xFFBA1A1A)
    val RedText = Color(0xFFDC2626)
    val RedGradientStart = Color(0xFFEF4444)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnErrorContainer = Color(0xFF93000A)

    // Light Mode Palette
    val BgAppLight = Color(0xFFF7F9FB)
    val BgSurfaceLight = Color(0xFFFFFFFF)
    val BgSurfaceLowLight = Color(0xFFF2F4F6)
    val BgSurfaceContainerLight = Color(0xFFECEEF0)
    val BgSurfaceContainerHighLight = Color(0xFFE6E8EA)
    val BgSurfaceVariantLight = Color(0xFFE0E3E5)
    val TextMainLight = Color(0xFF191C1E)
    val TextMutedLight = Color(0xFF464555)
    val BorderSubtleLight = Color(0x1A4F46E5) // 10% Indigo
    val OutlineLight = Color(0xFF777587)
    val OutlineVariantLight = Color(0xFFC7C4D8)

    // Dark Mode Palette
    val BgAppDark = Color(0xFF191C1E)
    val BgSurfaceDark = Color(0xFF242729)
    val BgSurfaceLowDark = Color(0xFF1D2022)
    val BgSurfaceContainerDark = Color(0xFF282C2F)
    val BgSurfaceContainerHighDark = Color(0xFF323639)
    val BgSurfaceVariantDark = Color(0xFF2D3133)
    val TextMainDark = Color(0xFFEFF1F3)
    val TextMutedDark = Color(0xFFC7C4D8)
    val BorderSubtleDark = Color(0x1AC3C0FF) // 10% Dim primary
    val OutlineDark = Color(0xFF9390A4)
    val OutlineVariantDark = Color(0xFF3A3F44)

    // Skeleton shimmer colors
    val SkeletonBaseLight = Color(0xFFE2E8F0)
    val SkeletonHighlightLight = Color(0xFFCBD5E1)
    val SkeletonBaseDark = Color(0xFF2D3135)
    val SkeletonHighlightDark = Color(0xFF3A3F44)

    // Header icon button tokens
    val HeaderBtnBgLight = Color(0xFFF3F0FD)
    val HeaderBtnBorderLight = Color(0xFFE4DEF8)
    val HeaderBtnIconLight = Color(0xFF5B4DDF)
    val HeaderBtnBgDark = Color(0xFF242238)
    val HeaderBtnBorderDark = Color(0x14FFFFFF)
    val HeaderBtnIconDark = Color(0xFFC3C0FF)
}

/**
 * Extended theme-aware semantic & surface color tokens accessible via `BunkTheme.colors`.
 */
@Immutable
data class BunkColors(
    val isDark: Boolean,
    val primary: Color,
    val primaryContainer: Color,
    val primaryFixed: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val tertiaryContainer: Color,
    val bgApp: Color,
    val bgSurface: Color,
    val bgSurfaceLow: Color,
    val bgSurfaceContainer: Color,
    val bgSurfaceContainerHigh: Color,
    val bgSurfaceVariant: Color,
    val textMain: Color,
    val textMuted: Color,
    val borderSubtle: Color,
    val outline: Color,
    val outlineVariant: Color,
    val greenBg: Color,
    val greenText: Color,
    val yellowBg: Color,
    val yellowText: Color,
    val redBg: Color,
    val redText: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val brandAppBarTitle: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color,
    val headerBtnBg: Color,
    val headerBtnBorder: Color,
    val headerBtnIcon: Color,
)

val LightBunkColors = BunkColors(
    isDark = false,
    primary = BunkPalette.PrimaryLight,
    primaryContainer = BunkPalette.PrimaryContainer,
    primaryFixed = BunkPalette.PrimaryFixed,
    secondary = BunkPalette.SecondaryLight,
    secondaryContainer = BunkPalette.SecondaryContainer,
    tertiaryContainer = BunkPalette.TertiaryContainer,
    bgApp = BunkPalette.BgAppLight,
    bgSurface = BunkPalette.BgSurfaceLight,
    bgSurfaceLow = BunkPalette.BgSurfaceLowLight,
    bgSurfaceContainer = BunkPalette.BgSurfaceContainerLight,
    bgSurfaceContainerHigh = BunkPalette.BgSurfaceContainerHighLight,
    bgSurfaceVariant = BunkPalette.BgSurfaceVariantLight,
    textMain = BunkPalette.TextMainLight,
    textMuted = BunkPalette.TextMutedLight,
    borderSubtle = BunkPalette.BorderSubtleLight,
    outline = BunkPalette.OutlineLight,
    outlineVariant = BunkPalette.OutlineVariantLight,
    greenBg = BunkPalette.GreenBg,
    greenText = BunkPalette.GreenText,
    yellowBg = BunkPalette.YellowBg,
    yellowText = BunkPalette.YellowText,
    redBg = BunkPalette.RedBg,
    redText = BunkPalette.RedText,
    errorContainer = BunkPalette.ErrorContainer,
    onErrorContainer = BunkPalette.OnErrorContainer,
    brandAppBarTitle = BunkPalette.BrandIndigoLight,
    skeletonBase = BunkPalette.SkeletonBaseLight,
    skeletonHighlight = BunkPalette.SkeletonHighlightLight,
    headerBtnBg = BunkPalette.HeaderBtnBgLight,
    headerBtnBorder = BunkPalette.HeaderBtnBorderLight,
    headerBtnIcon = BunkPalette.HeaderBtnIconLight,
)

val DarkBunkColors = BunkColors(
    isDark = true,
    primary = BunkPalette.PrimaryDark,
    primaryContainer = BunkPalette.PrimaryContainer,
    primaryFixed = BunkPalette.PrimaryFixed,
    secondary = BunkPalette.SecondaryDark,
    secondaryContainer = BunkPalette.SecondaryContainer,
    tertiaryContainer = BunkPalette.TertiaryContainer,
    bgApp = BunkPalette.BgAppDark,
    bgSurface = BunkPalette.BgSurfaceDark,
    bgSurfaceLow = BunkPalette.BgSurfaceLowDark,
    bgSurfaceContainer = BunkPalette.BgSurfaceContainerDark,
    bgSurfaceContainerHigh = BunkPalette.BgSurfaceContainerHighDark,
    bgSurfaceVariant = BunkPalette.BgSurfaceVariantDark,
    textMain = BunkPalette.TextMainDark,
    textMuted = BunkPalette.TextMutedDark,
    borderSubtle = BunkPalette.BorderSubtleDark,
    outline = BunkPalette.OutlineDark,
    outlineVariant = BunkPalette.OutlineVariantDark,
    greenBg = BunkPalette.GreenBg,
    greenText = BunkPalette.GreenText,
    yellowBg = BunkPalette.YellowBg,
    yellowText = BunkPalette.YellowText,
    redBg = BunkPalette.RedBg,
    redText = BunkPalette.RedText,
    errorContainer = BunkPalette.ErrorContainer,
    onErrorContainer = BunkPalette.OnErrorContainer,
    brandAppBarTitle = BunkPalette.BrandIndigoDark,
    skeletonBase = BunkPalette.SkeletonBaseDark,
    skeletonHighlight = BunkPalette.SkeletonHighlightDark,
    headerBtnBg = BunkPalette.HeaderBtnBgDark,
    headerBtnBorder = BunkPalette.HeaderBtnBorderDark,
    headerBtnIcon = BunkPalette.HeaderBtnIconDark,
)
