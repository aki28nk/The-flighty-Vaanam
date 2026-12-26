package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.DataSourceStatus

/**
 * Safely reads Secrets Gradle Plugin values injected into BuildConfig from `.env` / `.env.example`.
 * Mock mode remains automatically active whenever keys are blank or left as placeholders.
 */
object ApiConfig {
    private fun isRealKey(value: String?): Boolean {
        if (value.isNullOrBlank()) return false
        val normalized = value.trim().uppercase()
        return !normalized.startsWith("YOUR_") &&
            !normalized.startsWith("MY_") &&
            !normalized.contains("PLACEHOLDER")
    }

    val aeroDataBoxKey: String? get() = BuildConfig.AERODATABOX_API_KEY.takeIf(::isRealKey)
    val flightAwareKey: String? get() = BuildConfig.FLIGHTAWARE_API_KEY.takeIf(::isRealKey)
    val aviationStackKey: String? get() = BuildConfig.AVIATIONSTACK_API_KEY.takeIf(::isRealKey)
    val serpApiKey: String? get() = BuildConfig.SERPAPI_API_KEY.takeIf(::isRealKey)
    val skyscannerKey: String? get() = BuildConfig.SKYSCANNER_API_KEY.takeIf(::isRealKey)
    val duffelToken: String? get() = BuildConfig.DUFFEL_API_TOKEN.takeIf(::isRealKey)
    val travelpayoutsToken: String? get() = BuildConfig.TRAVELPAYOUTS_API_TOKEN.takeIf(::isRealKey)
    val mapsApiKey: String? get() = BuildConfig.MAPS_API_KEY.takeIf(::isRealKey)

    fun currentStatus(): DataSourceStatus = DataSourceStatus(
        isLivePositionsConfigured = aeroDataBoxKey != null || flightAwareKey != null || aviationStackKey != null,
        isLiveFaresConfigured = serpApiKey != null || skyscannerKey != null || duffelToken != null || travelpayoutsToken != null,
        isMapsSdkConfigured = mapsApiKey != null,
    )
}
