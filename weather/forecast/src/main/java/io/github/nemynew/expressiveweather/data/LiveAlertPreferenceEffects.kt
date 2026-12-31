package io.github.nemynew.expressiveweather.data

/** Implemented by the application composition root; no dependency on Android notification UI. */
interface LiveAlertPreferenceEffects {
    fun onLiveAlertsEnabled()
}
