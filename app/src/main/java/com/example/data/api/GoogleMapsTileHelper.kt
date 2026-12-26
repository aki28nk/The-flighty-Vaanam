package com.example.data.api

import com.example.data.model.MapLayerMode
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.util.Locale

/**
 * Builds crisp Google Maps Static API URLs using `MAPS_API_KEY` from AI Studio Secrets.
 * Supports DARK (AMOLED obsidian), SATELLITE, TERRAIN, and RADAR (high-contrast monochrome)
 * layers matching VaanamGo's theme. Returns null whenever `MAPS_API_KEY` is unconfigured.
 */
object GoogleMapsTileHelper {

    fun isConfigured(): Boolean = ApiConfig.mapsApiKey != null

    fun buildStaticMapUrl(
        centerLat: Double,
        centerLon: Double,
        zoom: Int,
        widthPx: Int,
        heightPx: Int,
        layerMode: MapLayerMode,
    ): String? {
        val key = ApiConfig.mapsApiKey ?: return null
        val safeZoom = zoom.coerceIn(1, 16)
        // Google Static Maps caps logical size at 640x640 (scale=2 yields sharp 1280x1280 retina output)
        val reqW = widthPx.coerceIn(240, 640)
        val reqH = heightPx.coerceIn(240, 640)
        val mapType = when (layerMode) {
            MapLayerMode.SATELLITE -> "hybrid"
            MapLayerMode.TERRAIN -> "terrain"
            MapLayerMode.DARK, MapLayerMode.RADAR -> "roadmap"
        }

        val builder = "https://maps.googleapis.com/maps/api/staticmap".toHttpUrl().newBuilder()
            .addQueryParameter(
                "center",
                String.format(Locale.US, "%.4f,%.4f", centerLat.coerceIn(-70.0, 80.0), centerLon.coerceIn(-180.0, 180.0)),
            )
            .addQueryParameter("zoom", safeZoom.toString())
            .addQueryParameter("size", "${reqW}x${reqH}")
            .addQueryParameter("scale", "2")
            .addQueryParameter("maptype", mapType)
            .addQueryParameter("format", "png")
            .addQueryParameter("key", key)

        if (layerMode == MapLayerMode.DARK || layerMode == MapLayerMode.RADAR) {
            val landColor = if (layerMode == MapLayerMode.RADAR) "0x0e0f12" else "0x151619"
            val waterColor = if (layerMode == MapLayerMode.RADAR) "0x000000" else "0x050608"
            val borderColor = if (layerMode == MapLayerMode.RADAR) "0x3c3e44" else "0x2c2d32"
            val labelColor = if (layerMode == MapLayerMode.RADAR) "0x8a8f98" else "0x9aa0a6"
            builder.addQueryParameter("style", "element:geometry|color:$landColor")
            builder.addQueryParameter("style", "feature:water|element:geometry|color:$waterColor")
            builder.addQueryParameter("style", "feature:administrative.country|element:geometry.stroke|color:$borderColor")
            builder.addQueryParameter("style", "feature:road|visibility:off")
            builder.addQueryParameter("style", "feature:poi|visibility:off")
            builder.addQueryParameter("style", "feature:transit|visibility:off")
            builder.addQueryParameter("style", "element:labels.text.fill|color:$labelColor")
            builder.addQueryParameter("style", "element:labels.text.stroke|color:0x000000")
            builder.addQueryParameter("style", "element:labels.icon|visibility:off")
        }

        return builder.build().toString()
    }
}
