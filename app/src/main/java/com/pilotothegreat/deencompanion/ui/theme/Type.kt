// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
@file:OptIn(ExperimentalTextApi::class)

package com.pilotothegreat.deencompanion.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import com.pilotothegreat.deencompanion.R

private fun googleSans(weight: Int) = Font(
    R.font.google_sans_flex,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** UI typeface. Arabic glyphs fall back to the system's Arabic UI font. */
val GoogleSansFlex = FontFamily(googleSans(400), googleSans(500), googleSans(600), googleSans(700), googleSans(800))

/** King Fahd Complex Uthmanic Hafs script, used only for Quran text. */
val UthmanicHafs = FontFamily(Font(R.font.uthmanic_hafs))

/** Classical naskh for hadith and other Arabic prose. */
val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

/**
 * The M3 Expressive type scale set in Google Sans Flex. Arabic script needs more vertical room
 * than Latin, so line heights grow when the UI is in Arabic.
 */
fun deenTypography(arabic: Boolean): Typography {
    val base = Typography()
    fun TextStyle.adapt(): TextStyle = copy(
        fontFamily = GoogleSansFlex,
        lineHeight = if (arabic && lineHeight.isSpecified) lineHeight * 1.3f else lineHeight,
    )
    return Typography(
        displayLarge = base.displayLarge.adapt(),
        displayMedium = base.displayMedium.adapt(),
        displaySmall = base.displaySmall.adapt(),
        headlineLarge = base.headlineLarge.adapt(),
        headlineMedium = base.headlineMedium.adapt(),
        headlineSmall = base.headlineSmall.adapt(),
        titleLarge = base.titleLarge.adapt(),
        titleMedium = base.titleMedium.adapt(),
        titleSmall = base.titleSmall.adapt(),
        bodyLarge = base.bodyLarge.adapt(),
        bodyMedium = base.bodyMedium.adapt(),
        bodySmall = base.bodySmall.adapt(),
        labelLarge = base.labelLarge.adapt(),
        labelMedium = base.labelMedium.adapt(),
        labelSmall = base.labelSmall.adapt(),
        displayLargeEmphasized = base.displayLargeEmphasized.adapt(),
        displayMediumEmphasized = base.displayMediumEmphasized.adapt(),
        displaySmallEmphasized = base.displaySmallEmphasized.adapt(),
        headlineLargeEmphasized = base.headlineLargeEmphasized.adapt(),
        headlineMediumEmphasized = base.headlineMediumEmphasized.adapt(),
        headlineSmallEmphasized = base.headlineSmallEmphasized.adapt(),
        titleLargeEmphasized = base.titleLargeEmphasized.adapt(),
        titleMediumEmphasized = base.titleMediumEmphasized.adapt(),
        titleSmallEmphasized = base.titleSmallEmphasized.adapt(),
        bodyLargeEmphasized = base.bodyLargeEmphasized.adapt(),
        bodyMediumEmphasized = base.bodyMediumEmphasized.adapt(),
        bodySmallEmphasized = base.bodySmallEmphasized.adapt(),
        labelLargeEmphasized = base.labelLargeEmphasized.adapt(),
        labelMediumEmphasized = base.labelMediumEmphasized.adapt(),
        labelSmallEmphasized = base.labelSmallEmphasized.adapt(),
    )
}

/**
 * Multiplies every size and line height by [scale].
 *
 * This is on top of the system font scale rather than instead of it: people who have already turned
 * the system slider up and still cannot read comfortably have nowhere else to go, and telling them
 * to change a system setting they have already changed is not an answer.
 */
fun Typography.scaledBy(scale: Float): Typography {
    if (scale == 1f) return this
    fun TextStyle.scaled(): TextStyle = copy(
        fontSize = if (fontSize.isSpecified) fontSize * scale else fontSize,
        lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight,
    )
    return Typography(
        displayLarge = displayLarge.scaled(),
        displayMedium = displayMedium.scaled(),
        displaySmall = displaySmall.scaled(),
        headlineLarge = headlineLarge.scaled(),
        headlineMedium = headlineMedium.scaled(),
        headlineSmall = headlineSmall.scaled(),
        titleLarge = titleLarge.scaled(),
        titleMedium = titleMedium.scaled(),
        titleSmall = titleSmall.scaled(),
        bodyLarge = bodyLarge.scaled(),
        bodyMedium = bodyMedium.scaled(),
        bodySmall = bodySmall.scaled(),
        labelLarge = labelLarge.scaled(),
        labelMedium = labelMedium.scaled(),
        labelSmall = labelSmall.scaled(),
        displayLargeEmphasized = displayLargeEmphasized.scaled(),
        displayMediumEmphasized = displayMediumEmphasized.scaled(),
        displaySmallEmphasized = displaySmallEmphasized.scaled(),
        headlineLargeEmphasized = headlineLargeEmphasized.scaled(),
        headlineMediumEmphasized = headlineMediumEmphasized.scaled(),
        headlineSmallEmphasized = headlineSmallEmphasized.scaled(),
        titleLargeEmphasized = titleLargeEmphasized.scaled(),
        titleMediumEmphasized = titleMediumEmphasized.scaled(),
        titleSmallEmphasized = titleSmallEmphasized.scaled(),
        bodyLargeEmphasized = bodyLargeEmphasized.scaled(),
        bodyMediumEmphasized = bodyMediumEmphasized.scaled(),
        bodySmallEmphasized = bodySmallEmphasized.scaled(),
        labelLargeEmphasized = labelLargeEmphasized.scaled(),
        labelMediumEmphasized = labelMediumEmphasized.scaled(),
        labelSmallEmphasized = labelSmallEmphasized.scaled(),
    )
}
