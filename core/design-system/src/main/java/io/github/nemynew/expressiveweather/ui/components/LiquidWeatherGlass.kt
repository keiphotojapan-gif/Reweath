package io.github.nemynew.expressiveweather.ui.components

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.highlight.Highlight
import dev.chrisbanes.haze.HazeState

/** The source is captured outside its consumers, avoiding recursive backdrop capture. */
class WeatherGlassSources(
    private val backgroundState: HazeState,
    private val background: Backdrop,
    private val toolbarState: HazeState,
    private val toolbar: Backdrop
) {
    fun find(state: HazeState?): Backdrop? = when {
        state === backgroundState -> background
        state === toolbarState -> toolbar
        else -> null
    }
}

val LocalWeatherGlassSources = compositionLocalOf<WeatherGlassSources?> { null }

/** Content uses standard diffusion; floating navigation opts in to refraction. */
enum class WeatherGlassRole { Content, Navigation }

fun supportsLiquidWeatherGlass(sdk: Int): Boolean = sdk >= 33

fun usesLiquidRefraction(sdk: Int, role: WeatherGlassRole): Boolean =
    role == WeatherGlassRole.Navigation && supportsLiquidWeatherGlass(sdk)

fun Modifier.liquidWeatherGlass(
    backdrop: Backdrop,
    shape: CornerBasedShape,
    tintColor: Color,
    blurRadius: Dp,
    dark: Boolean
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
        colorControls(saturation = 1.02f)
        blur(blurRadius.toPx().coerceIn(4.dp.toPx(), 12.dp.toPx()))
        // A shallow lens with no exaggerated depth bevel.
        lens(6.dp.toPx(), 10.dp.toPx(), depthEffect = false)
    },
    highlight = { Highlight.Ambient.copy(alpha = 0.55f) },
    shadow = null,
    onDrawSurface = { drawRect(tintColor.copy(alpha = if (dark) 0.04f else 0.025f)) }
)
