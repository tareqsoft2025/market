package com.tareqsoft.market.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.tareqsoft.market.R
import com.tareqsoft.market.AppContainer

val LocalContainer = staticCompositionLocalOf<AppContainer> { error("No AppContainer") }

private val ForestGreen = Color(0xFF18443D)
val DarkInk = Color(0xFF0E2926)
val Emerald = Color(0xFF1F7A5A)
val Ruby = Color(0xFFB4374A)
val Saffron = Color(0xFFE3A13A)
private val MarketBackground = Color(0xFFF3F6F3)

// Names used across the screens.
val Green = Emerald
val DarkGreen = Color(0xFF145440)
val Danger = Ruby
val Warning = Color(0xFFB26A12)   // saffron darkened so text stays readable on white
val Info = Color(0xFF2F5C9E)

private val colors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EEE4),
    onPrimaryContainer = DarkInk,
    secondary = Emerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDEEE5),
    onSecondaryContainer = DarkGreen,
    tertiary = Saffron,
    onTertiary = DarkInk,
    tertiaryContainer = Color(0xFFFBEBCF),
    error = Ruby,
    background = MarketBackground,
    surface = Color.White,
    surfaceVariant = Color(0xFFE6EDE8),
    onBackground = DarkInk,
    onSurface = DarkInk,
    onSurfaceVariant = Color(0xFF435650),
    outline = Color(0xFF71847C),
    outlineVariant = Color(0xFFD7E2DB),
)

/** IBM Plex Sans Arabic: designed for screens, clear Arabic and Latin digits side by side. */
val PlexArabic = FontFamily(
    Font(R.font.plex_arabic_regular, FontWeight.Normal),
    Font(R.font.plex_arabic_medium, FontWeight.Medium),
    Font(R.font.plex_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.plex_arabic_bold, FontWeight.Bold),
)

/** Receipt paper and ink, used by the checkout panel. */
val ReceiptPaper = Color(0xFFFFFDF8)
val ReceiptInk = DarkInk

/** Same type scale as Material, with the Plex face on every style. */
private val typography = Typography().run {
    fun TextStyle.plex() = copy(fontFamily = PlexArabic)
    Typography(
        displayLarge = displayLarge.plex(), displayMedium = displayMedium.plex(), displaySmall = displaySmall.plex(),
        headlineLarge = headlineLarge.plex(), headlineMedium = headlineMedium.plex(), headlineSmall = headlineSmall.plex(),
        titleLarge = titleLarge.plex().copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.plex().copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.plex(),
        bodyLarge = bodyLarge.plex(), bodyMedium = bodyMedium.plex(), bodySmall = bodySmall.plex(),
        labelLarge = labelLarge.plex().copy(fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.plex(), labelSmall = labelSmall.plex(),
    )
}

private val shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

/** App theme. Layout is always right-to-left (Arabic) regardless of device language. */
@Composable
fun MarketTheme(container: AppContainer, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalContainer provides container,
    ) {
        MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
    }
}
