package io.github.nemynew.expressiveweather.atmosphere

import io.github.nemynew.expressiveweather.data.WeatherCondition
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/**
 * Procedural, illustrative cloud/fog field. Not a satellite image or a
 * meteorological cloud simulation. Independent of Android and Compose.
 */
internal data class AtmosphereBand(
    val seed: Int,
    val top: Float,
    val height: Float,
    val coverage: Float,
    val opacity: Float,
    val depth: Float,
    val fog: Boolean = false
)

internal fun atmosphereBands(condition: WeatherCondition): List<AtmosphereBand> = when (condition) {
    WeatherCondition.CLEAR -> listOf(
        AtmosphereBand(127, .48f, .30f, .17f, .58f, .28f)
    )
    WeatherCondition.FEW_CLOUDS -> listOf(
        AtmosphereBand(173, .07f, .32f, .36f, .68f, .36f),
        AtmosphereBand(281, .36f, .39f, .49f, .80f, .82f)
    )
    WeatherCondition.CLOUDY -> listOf(
        AtmosphereBand(431, -.08f, .51f, .76f, .85f, .32f),
        AtmosphereBand(587, .16f, .57f, .82f, .86f, .76f)
    )
    WeatherCondition.FOG -> listOf(
        AtmosphereBand(701, .19f, .64f, .86f, .46f, .35f, true),
        AtmosphereBand(907, .39f, .70f, .94f, .52f, .80f, true)
    )
    // Existing rain, lightning and snow engines remain in control.
    else -> emptyList()
}

internal data class AtmosphereTexture(val width: Int, val height: Int, val pixels: IntArray)

internal object AtmosphereRasterizer {
    private const val WIDTH = 384
    private const val HEIGHT = 160

    fun render(band: AtmosphereBand, night: Boolean): AtmosphereTexture {
        val densities = FloatArray(WIDTH * HEIGHT)
        for (y in 0 until HEIGHT) {
            val v = y.toFloat() / (HEIGHT - 1)
            // Soft, completely transparent vertical edges, so bands can overlap.
            val envelope = smooth(0f, .23f, v) * (1f - smooth(.72f, 1f, v))
            for (x in 0 until WIDTH) {
                val u = x.toFloat() / WIDTH
                val macro = fractal(u, v, band.seed)
                val wisps = noise(u, v, 48, 24, band.seed + 71)
                val signal = macro * .89f + wisps * .11f
                val threshold = .68f - band.coverage * .39f
                val density = smooth(threshold - .055f, threshold + .16f, signal)
                densities[y * WIDTH + x] = density * envelope
            }
        }

        val pixels = IntArray(densities.size)
        for (y in 0 until HEIGHT) {
            for (x in 0 until WIDTH) {
                val index = y * WIDTH + x
                val density = densities[index]
                // Approximate illuminated edges and denser cloud shadows.
                val above = densities[(y - 2).coerceAtLeast(0) * WIDTH + (x + 2) % WIDTH]
                val slope = (density - above) * 1.9f
                val light = if (band.fog) {
                    (.66f + density * .22f).coerceIn(0f, 1f)
                } else {
                    (.77f - density * .34f + slope).coerceIn(0f, 1f)
                }
                val alpha = (density * band.opacity * 255f).toInt().coerceIn(0, 255)
                val shadow = if (night) intArrayNightShadow else intArrayDayShadow
                val bright = if (night) intArrayNightLight else intArrayDayLight
                val r = mixByte(shadow[0], bright[0], light)
                val g = mixByte(shadow[1], bright[1], light)
                val b = mixByte(shadow[2], bright[2], light)
                pixels[index] = (alpha shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return AtmosphereTexture(WIDTH, HEIGHT, pixels)
    }

    private val intArrayNightShadow = intArrayOf(25, 39, 59)
    private val intArrayNightLight = intArrayOf(158, 178, 207)
    private val intArrayDayShadow = intArrayOf(105, 129, 152)
    private val intArrayDayLight = intArrayOf(252, 253, 255)

    private fun mixByte(a: Int, b: Int, t: Float): Int =
        (a + (b - a) * t).toInt().coerceIn(0, 255)

    private fun fractal(u: Float, v: Float, seed: Int): Float =
        noise(u, v, 3, 2, seed) * .47f +
            noise(u, v, 6, 4, seed + 11) * .26f +
            noise(u, v, 12, 8, seed + 23) * .15f +
            noise(u, v, 24, 16, seed + 37) * .08f +
            noise(u, v, 48, 32, seed + 53) * .04f

    // Periodic horizontal lattice; opposite edges join continuously.
    internal fun noise(u: Float, v: Float, periodX: Int, periodY: Int, seed: Int): Float {
        val fx = u * periodX
        val fy = v * periodY
        val x0 = floor(fx).toInt()
        val y0 = floor(fy).toInt()
        val tx = ease(fx - x0)
        val ty = ease(fy - y0)
        val a = hash(wrap(x0, periodX), y0, seed)
        val b = hash(wrap(x0 + 1, periodX), y0, seed)
        val c = hash(wrap(x0, periodX), y0 + 1, seed)
        val d = hash(wrap(x0 + 1, periodX), y0 + 1, seed)
        val top = a + (b - a) * tx
        val bottom = c + (d - c) * tx
        return top + (bottom - top) * ty
    }

    private fun wrap(value: Int, period: Int): Int = ((value % period) + period) % period
    private fun ease(value: Float): Float = value * value * (3f - 2f * value)
    private fun smooth(a: Float, b: Float, value: Float): Float =
        ease(((value - a) / (b - a)).coerceIn(0f, 1f))

    private fun hash(x: Int, y: Int, seed: Int): Float {
        var n = (x * 374761393) xor (y * 668265263) xor (seed * 1274126177)
        n = (n xor (n ushr 13)) * 1274126177
        n = n xor (n ushr 16)
        return (n ushr 8) / 16777215f
    }
}

/** Visual drift, bounded against missing or extreme weather inputs. */
internal object AtmosphereMotion {
    fun phase(seconds: Float, speedKmH: Double, windFrom: Float, depth: Float, tilt: Float): Float {
        val time = if (seconds.isFinite()) seconds.coerceAtLeast(0f) else 0f
        val speed = if (speedKmH.isFinite()) speedKmH.coerceIn(0.0, 120.0).toFloat() else 0f
        val angle = if (windFrom.isFinite()) windFrom % 360f else 270f
        // Meteorological direction is where wind comes FROM; east wind drifts left.
        val horizontal = -sin(angle * (PI.toFloat() / 180f))
        val velocity = if (speed < .5f) .0013f else horizontal * (.0013f + speed * .00011f)
        val safeDepth = if (depth.isFinite()) depth.coerceIn(0f, 1f) else .5f
        val safeTilt = if (tilt.isFinite()) tilt.coerceIn(-1f, 1f) else 0f
        val value = -time * velocity * (.45f + safeDepth) - safeTilt * .034f * safeDepth
        return ((value % 1f) + 1f) % 1f
    }
}
