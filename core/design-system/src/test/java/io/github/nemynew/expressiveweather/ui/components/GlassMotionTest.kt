package io.github.nemynew.expressiveweather.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassMotionTest {
    @Test fun toolbarNeverExceedsAvailableWidth() {
        for (width in listOf(0f, 80f, 240f, 320f, 360f, 600f)) {
            for (step in 0..100) {
                val slots = calculateGlassToolbarWidths(width, 56f, 8f, step / 100f)
                assertTrue(slots.main >= 0f && slots.settings >= 0f && slots.gap >= 0f)
                assertTrue(slots.main + slots.settings + slots.gap <= width + 0.001f)
            }
        }
    }
    @Test fun expandedModeUsesFullWidth() {
        val slots = calculateGlassToolbarWidths(328f, 56f, 8f, 0f)
        assertEquals(328f, slots.main, 0.001f)
        assertEquals(0f, slots.settings, 0.001f)
        assertEquals(0f, slots.gap, 0.001f)
    }
    @Test fun normalModeReservesSettingsAndGap() {
        val slots = calculateGlassToolbarWidths(328f, 56f, 8f, 1f)
        assertEquals(264f, slots.main, 0.001f)
        assertEquals(56f, slots.settings, 0.001f)
        assertEquals(8f, slots.gap, 0.001f)
    }
    @Test fun nonFiniteInputsAreSafe() {
        val slots = calculateGlassToolbarWidths(Float.NaN, 56f, 8f, Float.NaN)
        assertEquals(0f, slots.main + slots.settings + slots.gap, 0.001f)
    }
}
