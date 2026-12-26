package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.api.ApiConfig
import com.example.data.api.GoogleMapsTileHelper
import com.example.data.model.LiveFlight
import com.example.data.model.MapLayerMode
import com.example.data.repository.WorldGeoData
import com.example.ui.components.InlineRouteConnector
import com.example.ui.components.LiveFlightPickerSheet
import com.example.ui.components.RouteProgressTrack
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MapBorder
import com.example.ui.theme.MapGrid
import com.example.ui.theme.MapLabel
import com.example.ui.theme.MapLabelMajor
import com.example.ui.theme.MapLand
import com.example.ui.theme.MapOcean
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.FlightMath
import com.example.util.rememberVaanamHaptics
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Aspect-ratio-preserving flat 2D radar map with 4 distinct views:
 * DARK, SATELLITE (ocean bathymetry + biome tones + night-light clusters),
 * TERRAIN (topographic elevation contours + mountain ridges), and RADAR (monochrome AMOLED grid).
 */
@Composable
fun LiveMapScreen(
    state: VaanamUiState,
    onSearchChange: (String) -> Unit,
    onSelectFlight: (String) -> Unit,
    onRefreshFlights: () -> Unit,
    onSetMapLayer: (MapLayerMode) -> Unit,
    onCycleLayer: () -> Unit,
    onOpenAlertsForFlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberVaanamHaptics()
    var showFlightPicker by remember { mutableStateOf(false) }

    var targetCenterX by remember { mutableFloatStateOf(FlightMath.lonToNormX(48.0)) }
    var targetCenterY by remember { mutableFloatStateOf(FlightMath.latToNormY(28.0)) }
    var targetZoom by remember { mutableFloatStateOf(2.1f) }

    val animCenterX by animateFloatAsState(
        targetValue = targetCenterX,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "map_cx",
    )
    val animCenterY by animateFloatAsState(
        targetValue = targetCenterY,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "map_cy",
    )
    val animZoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "map_zoom",
    )

    val selectedFlight = state.selectedFlight
    val flightsToRender = state.filteredLiveFlights.ifEmpty { state.liveFlights }
    var mapSize by remember { mutableStateOf(1f to 1f) }

    fun focusOnFlight(flight: LiveFlight) {
        val midLon = (flight.origin.longitude + flight.destination.longitude) / 2.0
        val midLat = (flight.origin.latitude + flight.destination.latitude) / 2.0
        val lonSpan = abs(flight.origin.longitude - flight.destination.longitude).coerceAtLeast(18.0)
        val fitZoom = (170.0 / lonSpan).toFloat().coerceIn(1.35f, 4.2f)
        targetCenterX = FlightMath.lonToNormX(midLon).coerceIn(0.1f, 0.9f)
        targetCenterY = FlightMath.latToNormY(midLat).coerceIn(0.15f, 0.85f)
        targetZoom = fitZoom
    }

    LaunchedEffect(selectedFlight?.id) {
        selectedFlight?.let { focusOnFlight(it) }
    }

    val googleMapsConfigured = remember { ApiConfig.mapsApiKey != null }
    var googleMapLoaded by remember { mutableStateOf(false) }

    fun project(lat: Double, lon: Double, w: Float, h: Float, cx: Float, cy: Float, z: Float): Offset {
        val worldSide = if (googleMapsConfigured) {
            val gmZoom = (kotlin.math.ln((maxOf(w, h) * z) / 256.0) / kotlin.math.ln(2.0)).toInt().coerceIn(2, 10)
            (256.0 * Math.pow(2.0, gmZoom.toDouble())).toFloat()
        } else {
            maxOf(w, h) * z
        }
        val nx = FlightMath.lonToNormX(lon)
        val ny = FlightMath.latToNormY(lat)
        val screenCenterY = if (googleMapsConfigured) h * 0.5f else h * 0.44f
        return Offset(
            x = (nx - cx) * worldSide + w * 0.5f,
            y = (ny - cy) * worldSide + screenCenterY,
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "radar_aircraft_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse_ring",
    )
    val strobe by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "nav_strobe",
    )

    val cityPaint = remember(state.mapLayerMode) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> android.graphics.Color.argb(225, 255, 232, 185)
                MapLayerMode.TERRAIN -> android.graphics.Color.argb(220, 212, 224, 200)
                else -> android.graphics.Color.argb(185, 132, 142, 160)
            }
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }
    val majorCityPaint = remember(state.mapLayerMode) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> android.graphics.Color.argb(255, 255, 245, 215)
                MapLayerMode.TERRAIN -> android.graphics.Color.argb(255, 236, 244, 226)
                else -> android.graphics.Color.argb(240, 202, 210, 222)
            }
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val callsignPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 21f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    val oceanBg = when (state.mapLayerMode) {
        MapLayerMode.SATELLITE -> Color(0xFF07192C)
        MapLayerMode.TERRAIN -> Color(0xFF0C1E28)
        MapLayerMode.RADAR -> AmoledBlack
        MapLayerMode.DARK -> MapOcean
    }

    val satelliteAridZones = remember {
        listOf(
            Triple(23.0, 12.0, 180f),   // Sahara
            Triple(23.0, 46.0, 110f),   // Arabia
            Triple(36.0, 62.0, 95f),    // Central Asia
            Triple(-25.0, 133.0, 105f), // Australia outback
            Triple(35.0, -112.0, 75f),  // SW North America
        )
    }

    val terrainMountainZones = remember {
        listOf(
            Triple(32.0, 84.0, 125f),   // Himalayas
            Triple(46.0, 10.0, 70f),    // Alps
            Triple(42.0, -108.0, 90f),  // Rockies
            Triple(-22.0, -68.0, 85f),  // Andes
            Triple(39.0, 42.0, 75f),    // Anatolia / Caucasus
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(oceanBg),
    ) {
        val density = LocalDensity.current
        val boxWPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val boxHPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
        // Google Static Maps API base layer (prioritized automatically when MAPS_API_KEY is set)
        if (googleMapsConfigured) {
            val gmZoom = remember(boxWPx, boxHPx, targetZoom) {
                (kotlin.math.ln((maxOf(boxWPx, boxHPx) * targetZoom) / 256.0) / kotlin.math.ln(2.0))
                    .toInt()
                    .coerceIn(2, 10)
            }
            val mapUrl = remember(targetCenterX, targetCenterY, gmZoom, state.mapLayerMode, boxWPx, boxHPx) {
                val centerLat = FlightMath.normYToLat(targetCenterY)
                val centerLon = FlightMath.normXToLon(targetCenterX)
                val maxReq = 640
                val ratio = boxWPx / boxHPx
                val reqW = if (ratio >= 1f) maxReq else (maxReq * ratio).toInt().coerceIn(240, maxReq)
                val reqH = if (ratio >= 1f) (maxReq / ratio).toInt().coerceIn(240, maxReq) else maxReq
                GoogleMapsTileHelper.buildStaticMapUrl(
                    centerLat = centerLat,
                    centerLon = centerLon,
                    zoom = gmZoom,
                    widthPx = reqW,
                    heightPx = reqH,
                    layerMode = state.mapLayerMode,
                )
            }
            if (mapUrl != null) {
                AsyncImage(
                    model = mapUrl,
                    contentDescription = "Google Maps live radar base layer",
                    contentScale = ContentScale.FillBounds,
                    onSuccess = { googleMapLoaded = true },
                    onError = { googleMapLoaded = false },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val (w, h) = mapSize
                        val nextZoom = (targetZoom * gestureZoom).coerceIn(1.0f, 6.5f)
                        val worldSide = maxOf(w, h) * nextZoom
                        targetZoom = nextZoom
                        targetCenterX = (targetCenterX - pan.x / worldSide).coerceIn(0.05f, 0.95f)
                        targetCenterY = (targetCenterY - pan.y / worldSide).coerceIn(0.12f, 0.88f)
                    }
                }
                .pointerInput(flightsToRender, animCenterX, animCenterY, animZoom) {
                    detectTapGestures { tapOffset ->
                        val (w, h) = mapSize
                        var nearestId: String? = null
                        var bestDist = 80f
                        flightsToRender.forEach { flight ->
                            val pos = FlightMath.interpolate(
                                flight.origin.latitude, flight.origin.longitude,
                                flight.destination.latitude, flight.destination.longitude,
                                flight.progress,
                            )
                            val screen = project(pos.first, pos.second, w, h, animCenterX, animCenterY, animZoom)
                            val d = hypot(screen.x - tapOffset.x, screen.y - tapOffset.y)
                            if (d < bestDist) {
                                bestDist = d
                                nearestId = flight.id
                            }
                        }
                        nearestId?.let {
                            haptics.tap()
                            onSelectFlight(it)
                        }
                    }
                }
                .testTag("live_radar_map_canvas"),
        ) {
            val w = size.width
            val h = size.height
            mapSize = w to h

            // 1. Ocean backdrop per layer mode (kept transparent when Google Maps API layer loaded)
            if (!(googleMapsConfigured && googleMapLoaded)) {
                when (state.mapLayerMode) {
                    MapLayerMode.SATELLITE -> {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF0A223A), Color(0xFF07192C), Color(0xFF05111F))
                            )
                        )
                    }
                    MapLayerMode.TERRAIN -> {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF102A38), Color(0xFF0B1F2A), Color(0xFF081720))
                            )
                        )
                    }
                    MapLayerMode.RADAR -> drawRect(color = AmoledBlack)
                    MapLayerMode.DARK -> drawRect(color = MapOcean)
                }
            }

            // 2. Crisp lat/lon graticule
            val gridColor = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> Color(0x185BA8E8)
                MapLayerMode.TERRAIN -> Color(0x20689F98)
                MapLayerMode.RADAR -> Color(0xFF1A1F28)
                MapLayerMode.DARK -> MapGrid
            }
            for (lon in -160..160 step 20) {
                val p1 = project(75.0, lon.toDouble(), w, h, animCenterX, animCenterY, animZoom)
                val p2 = project(-60.0, lon.toDouble(), w, h, animCenterX, animCenterY, animZoom)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }
            for (lat in -40..70 step 15) {
                val p1 = project(lat.toDouble(), -175.0, w, h, animCenterX, animCenterY, animZoom)
                val p2 = project(lat.toDouble(), 175.0, w, h, animCenterX, animCenterY, animZoom)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }

            // 3. Continents + Layer-specific geography
            val landColor = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> Color(0xFF1A3A28)
                MapLayerMode.TERRAIN -> Color(0xFF28342A)
                MapLayerMode.RADAR -> Color(0xFF0C0E11)
                MapLayerMode.DARK -> MapLand
            }
            val coastGlow = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> Color(0x553B82B8)
                MapLayerMode.TERRAIN -> Color(0x554E7D70)
                MapLayerMode.RADAR -> Color(0x40FFFFFF)
                MapLayerMode.DARK -> MapBorder
            }

            if (!(googleMapsConfigured && googleMapLoaded)) {
                WorldGeoData.continents.forEach { poly ->
                    val path = Path()
                    poly.forEachIndexed { idx, pt ->
                        val off = project(pt.lat, pt.lon, w, h, animCenterX, animCenterY, animZoom)
                        if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                    }
                    path.close()

                    if (state.mapLayerMode == MapLayerMode.SATELLITE || state.mapLayerMode == MapLayerMode.TERRAIN) {
                        drawPath(path = path, color = coastGlow.copy(alpha = 0.28f), style = Stroke(width = 7f))
                    }
                    drawPath(path = path, color = landColor)
                    drawPath(path = path, color = coastGlow, style = Stroke(width = if (state.mapLayerMode == MapLayerMode.RADAR) 1.2f else 1.8f))
                }
            }

            // 4. Satellite arid biomes & warm night-light clusters
            if (state.mapLayerMode == MapLayerMode.SATELLITE) {
                satelliteAridZones.forEach { (lat, lon, baseRadius) ->
                    val c = project(lat, lon, w, h, animCenterX, animCenterY, animZoom)
                    val r = baseRadius * (animZoom * 0.48f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x558B6F47), Color(0x22695638), Color.Transparent),
                            center = c,
                            radius = r,
                        ),
                        radius = r,
                        center = c,
                    )
                }
            }

            // 5. Terrain elevation contours & mountain ridge shading
            if (state.mapLayerMode == MapLayerMode.TERRAIN) {
                terrainMountainZones.forEach { (lat, lon, baseRadius) ->
                    val c = project(lat, lon, w, h, animCenterX, animCenterY, animZoom)
                    val r = baseRadius * (animZoom * 0.52f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x66A8B29F), Color(0x446B7258), Color(0x224A5643), Color.Transparent),
                            center = c,
                            radius = r,
                        ),
                        radius = r,
                        center = c,
                    )
                    // Topographic contour rings
                    listOf(0.32f, 0.58f, 0.84f).forEach { frac ->
                        drawCircle(
                            color = Color(0x44D2DEC6),
                            radius = r * frac,
                            center = c,
                            style = Stroke(width = 1.1f),
                        )
                    }
                }
            }

            // Country border hairlines
            val borderColor = when (state.mapLayerMode) {
                MapLayerMode.SATELLITE -> Color(0x44FFFFFF)
                MapLayerMode.TERRAIN -> Color(0x44B4C2A6)
                MapLayerMode.RADAR -> Color(0x33FFFFFF)
                MapLayerMode.DARK -> MapBorder.copy(alpha = 0.7f)
            }
            WorldGeoData.subtleBorders.forEach { border ->
                val path = Path()
                border.forEachIndexed { idx, pt ->
                    val off = project(pt.lat, pt.lon, w, h, animCenterX, animCenterY, animZoom)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                drawPath(path = path, color = borderColor, style = Stroke(width = 1.1f))
            }

            // Radar range rings & sweeping beam
            if (state.mapLayerMode == MapLayerMode.RADAR && selectedFlight != null) {
                val cur = FlightMath.interpolate(
                    selectedFlight.origin.latitude, selectedFlight.origin.longitude,
                    selectedFlight.destination.latitude, selectedFlight.destination.longitude,
                    selectedFlight.progress,
                )
                val center = project(cur.first, cur.second, w, h, animCenterX, animCenterY, animZoom)
                listOf(80f, 160f, 250f, 340f).forEach { r ->
                    drawCircle(
                        color = Color(0x2EFFFFFF),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)),
                    )
                }
                drawCircle(
                    color = StatusPositive.copy(alpha = (1f - pulse) * 0.25f),
                    radius = pulse * 290f,
                    center = center,
                    style = Stroke(width = 2f),
                )
            }

            // Subtle city labels (+ warm night light halos on Satellite mode)
            WorldGeoData.cityLabels.forEach { city ->
                val p = project(city.lat, city.lon, w, h, animCenterX, animCenterY, animZoom)
                if (p.x in -30f..(w + 30f) && p.y in 80f..(h - 140f)) {
                    if (state.mapLayerMode == MapLayerMode.SATELLITE) {
                        val glowR = if (city.isMajor) 24f else 12f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0x88FFCF70), Color(0x22FFAE42), Color.Transparent),
                                center = p,
                                radius = glowR,
                            ),
                            radius = glowR,
                            center = p,
                        )
                    }
                    drawCircle(
                        color = when (state.mapLayerMode) {
                            MapLayerMode.SATELLITE -> Color(0xFFFFE5A0)
                            MapLayerMode.TERRAIN -> Color(0xFFDDE8D0)
                            else -> if (city.isMajor) MapLabelMajor else MapLabel
                        },
                        radius = if (city.isMajor) 3.4f else 2.2f,
                        center = p,
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        city.name,
                        p.x + 8f,
                        p.y - 6f,
                        if (city.isMajor) majorCityPaint else cityPaint,
                    )
                }
            }

            // Subtle faint airways for non-selected flights
            if (state.mapLayerMode == MapLayerMode.RADAR || animZoom >= 1.8f) {
                flightsToRender.forEach { flight ->
                    if (flight.id != selectedFlight?.id) {
                        drawFlightArc(
                            flight = flight,
                            color = Color(0x18FFFFFF),
                            width = 1.1f,
                            dashed = true,
                            projectFn = { lat, lon -> project(lat, lon, w, h, animCenterX, animCenterY, animZoom) },
                        )
                    }
                }
            }

            // Selected flight crisp trajectory + contrail
            selectedFlight?.let { flight ->
                val flownPath = Path()
                val remPath = Path()
                val steps = 40
                var firstRem = true
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val pos = FlightMath.interpolate(
                        flight.origin.latitude, flight.origin.longitude,
                        flight.destination.latitude, flight.destination.longitude,
                        t,
                    )
                    val pt = project(pos.first, pos.second, w, h, animCenterX, animCenterY, animZoom)
                    if (t <= flight.progress) {
                        if (i == 0) flownPath.moveTo(pt.x, pt.y) else flownPath.lineTo(pt.x, pt.y)
                    } else {
                        if (firstRem) {
                            remPath.moveTo(pt.x, pt.y)
                            firstRem = false
                        } else {
                            remPath.lineTo(pt.x, pt.y)
                        }
                    }
                }
                val cur = FlightMath.interpolate(
                    flight.origin.latitude, flight.origin.longitude,
                    flight.destination.latitude, flight.destination.longitude,
                    flight.progress,
                )
                val curPt = project(cur.first, cur.second, w, h, animCenterX, animCenterY, animZoom)
                flownPath.lineTo(curPt.x, curPt.y)

                drawPath(path = flownPath, color = CrispWhite, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                drawPath(
                    path = remPath,
                    color = CrispWhite.copy(alpha = 0.72f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)),
                )

                val origPt = project(flight.origin.latitude, flight.origin.longitude, w, h, animCenterX, animCenterY, animZoom)
                val destPt = project(flight.destination.latitude, flight.destination.longitude, w, h, animCenterX, animCenterY, animZoom)
                drawCircle(CrispWhite, radius = 5.5f, center = origPt)
                drawCircle(oceanBg, radius = 6f, center = destPt)
                drawCircle(CrispWhite, radius = 6f, center = destPt, style = Stroke(width = 2.4f))
            }

            // Live moving aircraft markers with contrails and strobe lights
            flightsToRender.forEach { flight ->
                val isSelected = flight.id == selectedFlight?.id
                val pos = FlightMath.interpolate(
                    flight.origin.latitude, flight.origin.longitude,
                    flight.destination.latitude, flight.destination.longitude,
                    flight.progress,
                )
                val screen = project(pos.first, pos.second, w, h, animCenterX, animCenterY, animZoom)
                if (screen.x !in -40f..(w + 40f) || screen.y !in -40f..(h + 40f)) return@forEach

                // Subtle live contrail tail
                val tailProgress = (flight.progress - 0.045f).coerceAtLeast(0f)
                val tailGeo = FlightMath.interpolate(
                    flight.origin.latitude, flight.origin.longitude,
                    flight.destination.latitude, flight.destination.longitude,
                    tailProgress,
                )
                val tailScreen = project(tailGeo.first, tailGeo.second, w, h, animCenterX, animCenterY, animZoom)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, if (isSelected) Color(0x99FFFFFF) else Color(0x44FFFFFF)),
                        start = tailScreen,
                        end = screen,
                    ),
                    start = tailScreen,
                    end = screen,
                    strokeWidth = if (isSelected) 3.2f else 1.8f,
                    cap = StrokeCap.Round,
                )

                if (isSelected) {
                    drawCircle(
                        color = CrispWhite.copy(alpha = (1f - pulse) * 0.45f),
                        radius = 16f + pulse * 28f,
                        center = screen,
                        style = Stroke(width = 1.6f),
                    )
                    drawCircle(color = Color(0x30FFFFFF), radius = 22f, center = screen)
                    // Blinking aircraft beacon strobe
                    drawCircle(
                        color = (if (flight.isDelayed) StatusDelay else StatusPositive).copy(alpha = 0.35f + strobe * 0.65f),
                        radius = 3.8f,
                        center = screen,
                    )
                }

                drawAircraftGlyph(
                    center = screen,
                    headingDeg = flight.headingDeg,
                    scale = if (isSelected) 1.32f else 0.94f,
                    color = when {
                        isSelected -> CrispWhite
                        flight.isDelayed -> StatusDelay.copy(alpha = 0.9f)
                        else -> Color(0xFFD0D6E0)
                    },
                )
                if (isSelected || animZoom >= 2.0f) {
                    drawContext.canvas.nativeCanvas.drawText(
                        flight.flightNumber,
                        screen.x + 18f,
                        screen.y + 6f,
                        callsignPaint,
                    )
                }
            }
        }

        // Top Header + Search Bar + Map Layer Switcher + Flight Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(if (state.isLiveRadarData) StatusPositive else Color(0xFFFFB020)))
                    Text(
                        text = stringResource(R.string.live_radar_title),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = buildString {
                            append(if (state.isLiveRadarData) state.radarProviderLabel.uppercase(Locale.US).substringBefore(" ") else "SIM")
                            if (googleMapsConfigured) append(" • GMAPS")
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isLiveRadarData || googleMapsConfigured) StatusPositive else SilverSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CrispWhite,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.tap()
                                showFlightPicker = true
                            }
                            .testTag("map_choose_flight_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Flight, contentDescription = "Choose flight", tint = AmoledBlack, modifier = Modifier.size(12.dp))
                            Text(
                                text = "CHOOSE (${flightsToRender.size})",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmoledBlack,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceMatte,
                        border = BorderStroke(1.dp, BorderStrong),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.confirm()
                                onRefreshFlights()
                            }
                            .testTag("map_refresh_flights_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh live flights", tint = CrispWhite, modifier = Modifier.size(12.dp))
                            Text(
                                text = "FRESH",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, BorderStrong),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.radarSearchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.live_radar_search_hint),
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = state.radarSearchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            cursorBrush = SolidColor(CrispWhite),
                            textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 14.sp, color = CrispWhite),
                            modifier = Modifier.fillMaxWidth().testTag("radar_search_input"),
                        )
                    }
                    AnimatedVisibility(visible = state.radarSearchQuery.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = SilverSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Clear 4-mode Map Layer Selector Row (DARK | SATELLITE | TERRAIN | RADAR)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MapLayerMode.entries.forEach { mode ->
                    val active = state.mapLayerMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) CrispWhite else SurfaceMatte.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, if (active) CrispWhite else BorderStrong),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.tap()
                                onSetMapLayer(mode)
                            }
                            .testTag("map_layer_${mode.name.lowercase()}"),
                    ) {
                        Text(
                            text = mode.label.uppercase(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = if (active) AmoledBlack else SilverSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // Flight Chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                flightsToRender.forEach { flight ->
                    val active = flight.id == selectedFlight?.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) CrispWhite else SurfaceMatte.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, if (active) CrispWhite else BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.tap()
                                onSelectFlight(flight.id)
                                focusOnFlight(flight)
                            },
                    ) {
                        Text(
                            text = "${flight.flightNumber} • ${flight.origin.iata}→${flight.destination.iata}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) AmoledBlack else SilverSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Right-edge minimal zoom/layer/recenter controls
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp, bottom = 76.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MapControlButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_zoom_in),
                onClick = {
                    haptics.tick()
                    targetZoom = (targetZoom * 1.35f).coerceAtMost(6.5f)
                },
                testTag = "map_zoom_in",
            )
            MapControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.cd_zoom_out),
                onClick = {
                    haptics.tick()
                    targetZoom = (targetZoom / 1.35f).coerceAtLeast(1.0f)
                },
                testTag = "map_zoom_out",
            )
            MapControlButton(
                icon = Icons.Rounded.Layers,
                contentDescription = stringResource(R.string.cd_toggle_layers),
                onClick = {
                    haptics.tap()
                    onCycleLayer()
                },
                testTag = "map_layer_toggle",
            )
            MapControlButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = stringResource(R.string.cd_recenter_map),
                onClick = {
                    haptics.tap()
                    if (selectedFlight != null) focusOnFlight(selectedFlight)
                    else {
                        targetCenterX = FlightMath.lonToNormX(48.0)
                        targetCenterY = FlightMath.latToNormY(28.0)
                        targetZoom = 2.1f
                    }
                },
                testTag = "map_recenter",
            )
        }

        // Bottom Selected Flight Card with live coordinates & heading
        selectedFlight?.let { flight ->
            val livePos = FlightMath.interpolate(
                flight.origin.latitude, flight.origin.longitude,
                flight.destination.latitude, flight.destination.longitude,
                flight.progress,
            )
            TactileCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 104.dp)
                    .testTag("selected_flight_card"),
                backgroundColor = SurfaceMatte,
                borderColor = BorderStrong,
                cornerRadius = 22.dp,
                onClick = {
                    haptics.tap()
                    onOpenAlertsForFlight()
                },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${flight.flightNumber} | ${flight.airlineName}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = CrispWhite,
                        )
                        StatusPill(
                            text = if (flight.isDelayed) "DELAYED ${flight.delayMinutes}M" else "ON TIME",
                            accentColor = if (flight.isDelayed) StatusDelay else StatusPositive,
                        )
                    }
                    InlineRouteConnector(flight.origin.iata, flight.destination.iata, compact = true)
                    Text(
                        text = "${flight.aircraft} • ALT: ${"%,d".format(flight.altitudeFt)} FT • ${flight.speedKts} KTS • HDG ${flight.headingDeg.toInt()}°",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.3.sp,
                        color = SilverSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    RouteProgressTrack(progress = flight.progress, height = 18.dp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.US, "%.2f°, %.2f° • ETA %s", livePos.first, livePos.second, flight.etaText),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = TextTertiary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "SWITCH",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusPositive,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        haptics.tap()
                                        showFlightPicker = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("card_switch_flight_button"),
                            )
                            Text(
                                text = "${flight.terminal} • ${flight.gate}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                    }
                }
            }
        }

        if (showFlightPicker) {
            LiveFlightPickerSheet(
                flights = state.liveFlights,
                selectedFlightId = selectedFlight?.id,
                lastRefreshedLabel = state.lastLiveTickTime,
                onSelectFlight = { picked ->
                    onSelectFlight(picked.id)
                    focusOnFlight(picked)
                    showFlightPicker = false
                },
                onRefreshFlights = {
                    onRefreshFlights()
                },
                onDismiss = { showFlightPicker = false },
            )
        }
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(testTag)) {
        Surface(
            shape = CircleShape,
            color = SurfaceMatte,
            border = BorderStroke(1.dp, BorderStrong),
            shadowElevation = 4.dp,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = contentDescription, tint = CrispWhite, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private fun DrawScope.drawFlightArc(
    flight: LiveFlight,
    color: Color,
    width: Float,
    dashed: Boolean,
    projectFn: (Double, Double) -> Offset,
) {
    val path = Path()
    val steps = 20
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val pos = FlightMath.interpolate(
            flight.origin.latitude, flight.origin.longitude,
            flight.destination.latitude, flight.destination.longitude,
            t,
        )
        val pt = projectFn(pos.first, pos.second)
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f) else null),
    )
}

private fun DrawScope.drawAircraftGlyph(
    center: Offset,
    headingDeg: Float,
    scale: Float,
    color: Color,
) {
    translate(left = center.x, top = center.y) {
        rotate(degrees = headingDeg, pivot = Offset.Zero) {
            val s = 12f * scale
            val path = Path().apply {
                moveTo(0f, -s * 1.15f)
                lineTo(s * 0.22f, -s * 0.35f)
                lineTo(s * 1.08f, s * 0.28f)
                lineTo(s * 1.08f, s * 0.52f)
                lineTo(s * 0.22f, s * 0.2f)
                lineTo(s * 0.16f, s * 0.85f)
                lineTo(s * 0.52f, s * 1.12f)
                lineTo(s * 0.52f, s * 1.28f)
                lineTo(0f, s * 1.08f)
                lineTo(-s * 0.52f, s * 1.28f)
                lineTo(-s * 0.52f, s * 1.12f)
                lineTo(-s * 0.16f, s * 0.85f)
                lineTo(-s * 0.22f, s * 0.2f)
                lineTo(-s * 1.08f, s * 0.52f)
                lineTo(-s * 1.08f, s * 0.28f)
                lineTo(-s * 0.22f, -s * 0.35f)
                close()
            }
            drawPath(path = path, color = color)
        }
    }
}
