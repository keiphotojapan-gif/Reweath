package io.github.nemynew.expressiveweather.atmosphere

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nemynew.expressiveweather.data.WeatherCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal data class AtmosphereImageBand(val band: AtmosphereBand, val image: ImageBitmap)

/** Cached, small texture bands; no full-screen framebuffer allocation per frame. */
class AtmosphereCloudScene internal constructor(
    internal val condition: WeatherCondition,
    internal val night: Boolean,
    internal val layers: List<AtmosphereImageBand>
)

@Composable
fun rememberAtmosphereCloudScene(condition: WeatherCondition, night: Boolean): AtmosphereCloudScene? {
    val state = produceState<AtmosphereCloudScene?>(null, condition, night) {
        value = null
        val bands = atmosphereBands(condition)
        if (bands.isNotEmpty()) {
            value = withContext(Dispatchers.Default) {
                val layers = bands.map { band ->
                    ensureActive()
                    val texture = AtmosphereRasterizer.render(band, night)
                    ensureActive()
                    val bitmap = Bitmap.createBitmap(
                        texture.pixels, texture.width, texture.height, Bitmap.Config.ARGB_8888
                    )
                    AtmosphereImageBand(band, bitmap.asImageBitmap())
                }
                AtmosphereCloudScene(condition, night, layers)
            }
        }
    }
    // produceState retains its previous value until its new producer starts.
    return state.value?.takeIf { it.condition == condition && it.night == night }
}

fun DrawScope.drawAtmosphereClouds(
    scene: AtmosphereCloudScene,
    seconds: Float,
    windSpeedKmH: Double,
    windFrom: Float,
    tiltX: Float,
    tiltY: Float
) {
    if (size.width <= 1f || size.height <= 1f || !size.width.isFinite() || !size.height.isFinite()) return
    val verticalTilt = if (tiltY.isFinite()) tiltY.coerceIn(-1f, 1f) else 0f
    for (layer in scene.layers) {
        val band = layer.band
        val tileWidth = (size.width * 2.15f).roundToInt().coerceAtLeast(1)
        val tileHeight = (size.height * band.height).roundToInt().coerceAtLeast(1)
        val phase = AtmosphereMotion.phase(seconds, windSpeedKmH, windFrom, band.depth, tiltX)
        val left = -(phase * tileWidth).roundToInt()
        val y = (size.height * band.top + verticalTilt * size.height * .018f * band.depth).roundToInt()
        // Two adjacent repeated strips cover the viewport with no moving seam.
        for (copy in 0..1) {
            drawImage(
                image = layer.image,
                dstOffset = IntOffset(left + copy * tileWidth, y),
                dstSize = IntSize(tileWidth, tileHeight),
                filterQuality = FilterQuality.Medium
            )
        }
    }
}
