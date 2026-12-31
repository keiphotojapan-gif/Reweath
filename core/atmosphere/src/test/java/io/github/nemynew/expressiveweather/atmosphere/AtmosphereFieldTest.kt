package io.github.nemynew.expressiveweather.atmosphere

import io.github.nemynew.expressiveweather.data.WeatherCondition
import org.junit.Assert.*
import org.junit.Test

class AtmosphereFieldTest {
    @Test fun precipitationKeepsExistingRenderer() {
        listOf(WeatherCondition.RAIN, WeatherCondition.HEAVY_RAIN, WeatherCondition.THUNDERSTORM, WeatherCondition.SNOW)
            .forEach { assertTrue(atmosphereBands(it).isEmpty()) }
        assertEquals(2, atmosphereBands(WeatherCondition.CLOUDY).size)
        assertEquals(2, atmosphereBands(WeatherCondition.FOG).size)
    }

    @Test fun periodicNoiseJoinsAcrossTileBoundary() {
        for (i in 0..32) {
            val v = i / 32f
            assertEquals(AtmosphereRasterizer.noise(0f, v, 12, 8, 42),
                AtmosphereRasterizer.noise(1f, v, 12, 8, 42), .000001f)
        }
    }

    @Test fun texturesAreDeterministicAndHaveTransparentVerticalEdges() {
        val band = atmosphereBands(WeatherCondition.CLOUDY).first()
        val first = AtmosphereRasterizer.render(band, false)
        val second = AtmosphereRasterizer.render(band, false)
        assertArrayEquals(first.pixels, second.pixels)
        assertEquals(384 * 160, first.pixels.size)
        assertTrue(first.pixels.take(first.width).all { (it ushr 24) == 0 })
        assertTrue(first.pixels.takeLast(first.width).all { (it ushr 24) == 0 })
        assertTrue(first.pixels.any { (it ushr 24) > 100 })
        val night = AtmosphereRasterizer.render(band, true)
        assertFalse(first.pixels.contentEquals(night.pixels))
    }

    @Test fun windAndInvalidInputsAreBounded() {
        val west = AtmosphereMotion.phase(10f, 40.0, 270f, .8f, 0f)
        val east = AtmosphereMotion.phase(10f, 40.0, 90f, .8f, 0f)
        assertTrue(west > .5f)
        assertTrue(east < .5f)
        val invalid = AtmosphereMotion.phase(Float.NaN, Double.NaN, Float.NaN, Float.NaN, Float.NaN)
        assertTrue(invalid.isFinite() && invalid >= 0f && invalid < 1f)
    }
}
