package io.github.nemynew.expressiveweather.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Ported design tokens from Sampaio Tech iOS Design System (MIT). */
object AppleWeatherTokens {
    val RainTop = Color(0xFF657688)
    val RainBottom = Color(0xFF4D5E70)
    val NightTop = Color(0xFF020518)
    val NightBottom = Color(0xFF283555)
    val GraphiteTop = Color(0xFF1A1A1A)
    val GraphiteBottom = Color(0xFF0D0D0D)
    val SunYellow = Color(0xFFFFD409)
    val RainBlue = Color(0xFF63D2FF)
    val SystemBlue = Color(0xFF007AFF)
    val Space = 8.dp
    val CardRadius = 24.dp
    val ControlRadius = 16.dp
    val MinimumTouch = 44.dp
    // Reweath Android adaptations, not Apple-defined numeric constants.
    val ScreenInset = 16.dp
    val ToolbarHeight = 56.dp
    val ToolbarControl = 48.dp
    val ToolbarInset = 4.dp
    val ToolbarGap = 8.dp
    val HeaderExpandedHeight = 288.dp
    val HeaderCollapsedHeight = 78.dp
    const val AnimationInMillis = 180
    const val AnimationOutMillis = 120
}
