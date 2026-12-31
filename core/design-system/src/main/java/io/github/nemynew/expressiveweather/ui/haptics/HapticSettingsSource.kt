package io.github.nemynew.expressiveweather.ui.haptics

import io.github.nemynew.expressiveweather.data.HapticIntensity
import kotlinx.coroutines.flow.StateFlow

/** Host supplies live preferences without coupling rendering to forecast persistence. */
interface HapticSettingsSource {
    val hapticSettingsVersion: StateFlow<Long>
    fun readHapticSettings(): Pair<HapticIntensity, Boolean>
}
