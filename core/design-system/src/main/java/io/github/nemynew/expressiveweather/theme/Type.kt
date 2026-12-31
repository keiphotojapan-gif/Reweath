package io.github.nemynew.expressiveweather.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Compatibility names retained for existing screens. Use Android system fonts.
val GoogleSansFlex = FontFamily.SansSerif
val GoogleSansFlexHeroTemp = FontFamily.SansSerif
val GoogleSansFlexWelcome = FontFamily.SansSerif

/** iOS text scales, with Android system sans and locale fallback. */
fun createLocalizedTypography(localeList: androidx.compose.ui.text.intl.LocaleList): Typography {
    fun style(size: Int, line: Int, tracking: Double, weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = weight,
        fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp,
        localeList = localeList
    )
    return Typography(
        displayLarge = style(57, 64, -0.25),
        displayMedium = style(45, 52, 0.0),
        displaySmall = style(34, 41, 0.37, FontWeight.Bold),
        headlineLarge = style(34, 41, 0.37, FontWeight.Bold),
        headlineMedium = style(28, 34, 0.36, FontWeight.Bold),
        headlineSmall = style(22, 28, 0.35, FontWeight.SemiBold),
        titleLarge = style(20, 25, 0.38, FontWeight.SemiBold),
        titleMedium = style(17, 22, -0.41, FontWeight.SemiBold),
        titleSmall = style(15, 20, -0.24, FontWeight.SemiBold),
        bodyLarge = style(17, 22, -0.41),
        bodyMedium = style(16, 21, -0.32),
        bodySmall = style(13, 18, -0.08),
        labelLarge = style(15, 20, -0.24, FontWeight.Medium),
        labelMedium = style(12, 16, 0.0, FontWeight.Medium),
        labelSmall = style(11, 13, 0.07, FontWeight.Medium)
    )
}

val defaultJaLocaleList = androidx.compose.ui.text.intl.LocaleList(
    androidx.compose.ui.text.intl.Locale("ja")
)

val Typography: Typography = createLocalizedTypography(defaultJaLocaleList)

