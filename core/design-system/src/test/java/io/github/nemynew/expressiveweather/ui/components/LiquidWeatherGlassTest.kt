package io.github.nemynew.expressiveweather.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidWeatherGlassTest {
    @Test fun refractionRequiresAndroid13() {
        assertFalse(supportsLiquidWeatherGlass(24))
        assertFalse(supportsLiquidWeatherGlass(31))
        assertFalse(supportsLiquidWeatherGlass(32))
        assertTrue(supportsLiquidWeatherGlass(33))
        assertTrue(supportsLiquidWeatherGlass(36))
    }
}
