package com.bunkguru.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bunkguru.app.R

private val NoFontPaddingStyle = PlatformTextStyle(includeFontPadding = false)

/**
 * Typography families and Material 3 type scale matching `lib/core/theme/app_theme.dart`.
 *
 * Uses static Google Fonts (`Inter` and `Outfit`) TTF instances in `res/font/` for
 * crisp, non-variable glyph weights and deterministic rendering across all Android devices.
 */
val InterFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.inter_light,
        weight = FontWeight.Light,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_regular,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_italic,
        weight = FontWeight.Normal,
        style = FontStyle.Italic,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_medium,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_medium_italic,
        weight = FontWeight.Medium,
        style = FontStyle.Italic,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_semibold,
        weight = FontWeight.SemiBold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_semibold_italic,
        weight = FontWeight.SemiBold,
        style = FontStyle.Italic,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.inter_bold,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
)

val OutfitFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.outfit_light,
        weight = FontWeight.Light,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.outfit_regular,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.outfit_medium,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.outfit_semibold,
        weight = FontWeight.SemiBold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
    Font(
        resId = R.font.outfit_bold,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
    ),
)

val BunkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 32.sp,
        lineHeight = 1.2.em,
        letterSpacing = (-0.64).sp,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    displayMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 24.sp,
        lineHeight = 1.3.em,
        letterSpacing = (-0.24).sp,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    displaySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 20.sp,
        lineHeight = 1.3.em,
        letterSpacing = (-0.2).sp,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    headlineLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 28.sp,
        lineHeight = 1.22.em,
        letterSpacing = (-0.4).sp,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 22.sp,
        lineHeight = 1.27.em,
        letterSpacing = (-0.2).sp,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    headlineSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 20.sp,
        lineHeight = 1.3.em,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 20.sp,
        lineHeight = 1.3.em,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 16.sp,
        lineHeight = 1.35.em,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 14.sp,
        lineHeight = 1.35.em,
        fontWeight = FontWeight.Medium,
        platformStyle = NoFontPaddingStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 18.sp,
        lineHeight = 1.6.em,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 16.sp,
        lineHeight = 1.5.em,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 14.sp,
        lineHeight = 1.4.em,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 12.sp,
        lineHeight = 1.1.em,
        letterSpacing = 0.6.sp,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 11.sp,
        lineHeight = 1.1.em,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 10.sp,
        lineHeight = 1.1.em,
        letterSpacing = 0.4.sp,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    ),
)

object BunkTextStyles {
    val AppBarBrand = TextStyle(
        fontFamily = OutfitFontFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.5).sp,
        platformStyle = NoFontPaddingStyle,
    )

    val PageHeaderTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.3).sp,
        platformStyle = NoFontPaddingStyle,
    )

    val PageHeaderSubtitle = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 13.sp,
        lineHeight = 16.9.sp,
        fontWeight = FontWeight.Normal,
        platformStyle = NoFontPaddingStyle,
    )
}
