package com.bunkguru.app.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import com.bunkguru.app.core.ui.components.BunkNavTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTest {

    @Test
    fun `light and dark palettes preserve exact Flutter hex tokens`() {
        assertEquals(Color(0xFF3525CD), LightBunkColors.primary)
        assertEquals(Color(0xFFC3C0FF), DarkBunkColors.primary)
        assertEquals(Color(0xFFF7F9FB), LightBunkColors.bgApp)
        assertEquals(Color(0xFF191C1E), DarkBunkColors.bgApp)
        assertEquals(Color(0xFF16A34A), LightBunkColors.greenText)
        assertEquals(Color(0xFFDC2626), LightBunkColors.redText)
        assertFalse(LightBunkColors.isDark)
        assertTrue(DarkBunkColors.isDark)
    }

    @Test
    fun `navigation bar defines all five expected tabs in exact order`() {
        assertEquals(
            listOf("HOME", "SUBJECTS", "SCHEDULE", "CALENDAR", "PROFILE"),
            BunkNavTab.entries.map { it.label },
        )
    }

    @Test
    fun `all 15 Material 3 typography slots bind InterFontFamily without fallback`() {
        val allStyles = listOf(
            BunkTypography.displayLarge,
            BunkTypography.displayMedium,
            BunkTypography.displaySmall,
            BunkTypography.headlineLarge,
            BunkTypography.headlineMedium,
            BunkTypography.headlineSmall,
            BunkTypography.titleLarge,
            BunkTypography.titleMedium,
            BunkTypography.titleSmall,
            BunkTypography.bodyLarge,
            BunkTypography.bodyMedium,
            BunkTypography.bodySmall,
            BunkTypography.labelLarge,
            BunkTypography.labelMedium,
            BunkTypography.labelSmall,
        )
        allStyles.forEach { style ->
            assertEquals(InterFontFamily, style.fontFamily)
        }
        assertEquals(OutfitFontFamily, BunkTextStyles.AppBarBrand.fontFamily)
        assertEquals(FontWeight.Medium, BunkTextStyles.AppBarBrand.fontWeight)
        assertEquals(InterFontFamily, BunkTextStyles.PageHeaderTitle.fontFamily)
        assertEquals(InterFontFamily, BunkTextStyles.PageHeaderSubtitle.fontFamily)
    }

    @Test
    fun `bundled font families provide distinct static TTF weights and italic variants`() {
        val interFonts = (InterFontFamily as FontListFontFamily).fonts.filterIsInstance<ResourceFont>()
        assertTrue(interFonts.map { it.resId }.distinct().size >= 8)
        assertTrue(interFonts.any { it.style == FontStyle.Italic && it.weight == FontWeight.Medium })
        assertTrue(interFonts.all { it.variationSettings.settings.isEmpty() })

        val outfitFonts = (OutfitFontFamily as FontListFontFamily).fonts.filterIsInstance<ResourceFont>()
        assertTrue(outfitFonts.map { it.resId }.distinct().size >= 5)
        assertTrue(outfitFonts.all { it.variationSettings.settings.isEmpty() })
        assertFalse(InterFontFamily == FontFamily.Default)
    }

    @Test
    fun `typography scales line heights proportionally without extra font padding`() {
        val proportionalStyles = listOf(
            BunkTypography.displayLarge,
            BunkTypography.displayMedium,
            BunkTypography.headlineSmall,
            BunkTypography.titleMedium,
            BunkTypography.bodyLarge,
            BunkTypography.bodyMedium,
            BunkTypography.bodySmall,
            BunkTypography.labelLarge,
            BunkTypography.labelMedium,
            BunkTypography.labelSmall,
        )
        proportionalStyles.forEach { style ->
            assertTrue(style.lineHeight.isEm)
            assertEquals(false, style.platformStyle?.paragraphStyle?.includeFontPadding)
        }
    }
}
