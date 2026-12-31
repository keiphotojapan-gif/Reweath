package io.github.nemynew.expressiveweather.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** Widths are calculated in the same unit (dp at the Compose call site). */
data class GlassToolbarWidths(val main: Float, val settings: Float, val gap: Float)

/** All three slots share one width budget, including during interruption or reversal. */
fun calculateGlassToolbarWidths(total: Float, control: Float, spacing: Float, reveal: Float): GlassToolbarWidths {
    val width = total.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
    val safeControl = control.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
    val safeSpacing = spacing.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
    val progress = reveal.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    val settings = safeControl.coerceAtMost(width / 2f) * progress
    val gap = safeSpacing.coerceAtMost((width - settings).coerceAtLeast(0f)) * progress
    val normal = (width - safeControl - safeSpacing).coerceIn(0f, 320f)
    val desired = width + (normal - width) * progress
    return GlassToolbarWidths(desired.coerceIn(0f, (width - settings - gap).coerceAtLeast(0f)), settings, gap)
}

/** Fixed-size symbol transition. The parent exposes a single current accessibility label. */
@Composable
fun GlassPlaybackIcon(
    isPlaying: Boolean,
    playIcon: ImageVector,
    pauseIcon: ImageVector,
    contentDescription: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val accessibilityLabel = contentDescription
    Crossfade(
        targetState = isPlaying,
        modifier = modifier.semantics { this.contentDescription = accessibilityLabel },
        animationSpec = tween(durationMillis = 160),
        label = "GlassPlaybackSymbol"
    ) { playing ->
        Icon(
            imageVector = if (playing) pauseIcon else playIcon,
            contentDescription = null,
            tint = tint
        )
    }
}
