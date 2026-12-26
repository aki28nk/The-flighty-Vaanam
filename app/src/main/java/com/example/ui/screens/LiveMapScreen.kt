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
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LiveFlight
import com.example.data.model.MapLayerMode
import com.example.data.repository.WorldGeoData
import com.example.ui.components.InlineRouteConnector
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
import kotlin.math.hypot

/**
 * Aspect-ratio-preserving flat 2D dark-mode radar map that fits ANY screen size without stretching.
 * Smoothly pans/zooms to frame the selected flight and renders real-time heading-rotated traffic.
 */
@Composable
fun LiveMapScreen(
    state: VaanamUiState,
    onSearchChange: (String) -> Unit,
    onSelectFlight: (String) -> Unit,
    onCycleLayer: () -> Unit,
    onOpenAlertsForFlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Camera centered in normalized world Mercator space (0..1)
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

    // Smoothly focus camera on selected flight whenever selection changes
    fun focusOnFlight(flight: LiveFlight) {
        val midLon = (flight.origin.longitude + flight.destination.longitude) / 2.0
        val midLat = (flight.origin.latitude + flight.destination.latitude) / 2.0
        val lonSpan = kotlin.math.abs(flight.origin.longitude - flight.destination.longitude).coerceAtLeast(18.0)
        val fitZoom = (170.0 / lonSpan).toFloat().coerceIn(1.35f, 4.2f)
        targetCenterX = FlightMath.lonToNormX(midLon).coerceIn(0.1f, 0.9f)
        targetCenterY = FlightMath.latToNormY(midLat).coerceIn(0.15f, 0.85f)
        targetZoom = fitZoom
    }

    LaunchedEffect(selectedFlight?.id) {
        selectedFlight?.let { focusOnFlight(it) }
    }

    // Uniform scale projection (square world Mercator box scaled equally on X and Y!)
    fun project(lat: Double, lon: Double, w: Float, h: Float, cx: Float, cy: Float, z: Float): Offset {
        val worldSide = maxOf(w, h) * z
        val nx = FlightMath.lonToNormX(lon)
        val ny = FlightMath.latToNormY(lat)
        // Slight upward bias so selected route sits cleanly above bottom telemetry card
        val screenCenterY = h * 0.44f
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

    val cityPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(180, 125, 136, 154)
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }
    val majorCityPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(235, 190, 200, 214)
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MapOcean),
    ) {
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
                        var bestDist = 76f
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
                        nearestId?.let(onSelectFlight)
                    }
                }
                .testTag("live_radar_map_canvas"),
        ) {
            val w = size.width
            val h = size.height
            mapSize = w to h

            drawRect(color = MapOcean)

            // Crisp lat/lon graticule
            val gridColor = if (state.mapLayerMode == MapLayerMode.RADAR) Color(0xFF1F2A3A) else MapGrid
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

            // Proportional flat dark-mode landmasses
            WorldGeoData.continents.forEach { poly ->
                val path = Path()
                poly.forEachIndexed { idx, pt ->
                    val off = project(pt.lat, pt.lon, w, h, animCenterX, animCenterY, animZoom)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                path.close()
                drawPath(path = path, color = MapLand)
                drawPath(path = path, color = MapBorder, style = Stroke(width = 1.5f))
            }

            // Country border hairlines
            WorldGeoData.subtleBorders.forEach { border ->
                val path = Path()
                border.forEachIndexed { idx, pt ->
                    val off = project(pt.lat, pt.lon, w, h, animCenterX, animCenterY, animZoom)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                drawPath(path = path, color = MapBorder.copy(alpha = 0.7f), style = Stroke(width = 1.1f))
            }

            // Radar range rings
            if (state.mapLayerMode == MapLayerMode.RADAR && selectedFlight != null) {
                val cur = FlightMath.interpolate(
                    selectedFlight.origin.latitude, selectedFlight.origin.longitude,
                    selectedFlight.destination.latitude, selectedFlight.destination.longitude,
                    selectedFlight.progress,
                )
                val center = project(cur.first, cur.second, w, h, animCenterX, animCenterY, animZoom)
                listOf(80f, 160f, 250f).forEach { r ->
                    drawCircle(
                        color = Color(0x2EFFFFFF),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)),
                    )
                }
            }

            // Subtle city labels
            WorldGeoData.cityLabels.forEach { city ->
                val p = project(city.lat, city.lon, w, h, animCenterX, animCenterY, animZoom)
                if (p.x in -30f..(w + 30f) && p.y in 80f..(h - 140f)) {
                    drawCircle(
                        color = if (city.isMajor) MapLabelMajor else MapLabel,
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

            // Airways corridor overlay
            if (state.mapLayerMode == MapLayerMode.AIRWAYS) {
                flightsToRender.forEach { flight ->
                    drawFlightArc(
                        flight = flight,
                        color = Color(0x26FFFFFF),
                        width = 1.4f,
                        dashed = true,
                        projectFn = { lat, lon -> project(lat, lon, w, h, animCenterX, animCenterY, animZoom) },
                    )
                }
            }

            // Selected flight crisp trajectory
            selectedFlight?.let { flight ->
                val flownPath = Path()
                val remPath = Path()
                val steps = 36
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
                    color = CrispWhite.copy(alpha = 0.7f),
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)),
                )

                val origPt = project(flight.origin.latitude, flight.origin.longitude, w, h, animCenterX, animCenterY, animZoom)
                val destPt = project(flight.destination.latitude, flight.destination.longitude, w, h, animCenterX, animCenterY, animZoom)
                drawCircle(CrispWhite, radius = 5.5f, center = origPt)
                drawCircle(MapOcean, radius = 6f, center = destPt)
                drawCircle(CrispWhite, radius = 6f, center = destPt, style = Stroke(width = 2.4f))
            }

            // Live aircraft markers rotated by heading
            flightsToRender.forEach { flight ->
                val isSelected = flight.id == selectedFlight?.id
                val pos = FlightMath.interpolate(
                    flight.origin.latitude, flight.origin.longitude,
                    flight.destination.latitude, flight.destination.longitude,
                    flight.progress,
                )
                val screen = project(pos.first, pos.second, w, h, animCenterX, animCenterY, animZoom)
                if (screen.x !in -40f..(w + 40f) || screen.y !in -40f..(h + 40f)) return@forEach

                if (isSelected) {
                    drawCircle(
                        color = CrispWhite.copy(alpha = (1f - pulse) * 0.4f),
                        radius = 16f + pulse * 26f,
                        center = screen,
                        style = Stroke(width = 1.6f),
                    )
                    drawCircle(color = Color(0x30FFFFFF), radius = 22f, center = screen)
                }
                drawAircraftGlyph(
                    center = screen,
                    headingDeg = flight.headingDeg,
                    scale = if (isSelected) 1.3f else 0.92f,
                    color = when {
                        isSelected -> CrispWhite
                        flight.isDelayed -> StatusDelay.copy(alpha = 0.88f)
                        else -> Color(0xFFB5BDC9)
                    },
                )
                if (isSelected || animZoom >= 2.2f) {
                    drawContext.canvas.nativeCanvas.drawText(
                        flight.flightNumber,
                        screen.x + 18f,
                        screen.y + 6f,
                        callsignPaint,
                    )
                }
            }
        }

        // Top Header + Search Bar + Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(StatusPositive))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.live_radar_title),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = CrispWhite,
                    )
                }
                StatusPill(text = "${flightsToRender.size} LIVE • ${state.mapLayerMode.label.uppercase()}")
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

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                flightsToRender.forEach { flight ->
                    val active = flight.id == selectedFlight?.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) CrispWhite else SurfaceMatte.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, if (active) CrispWhite else BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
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
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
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
                onClick = { targetZoom = (targetZoom * 1.35f).coerceAtMost(6.5f) },
                testTag = "map_zoom_in",
            )
            MapControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.cd_zoom_out),
                onClick = { targetZoom = (targetZoom / 1.35f).coerceAtLeast(1.0f) },
                testTag = "map_zoom_out",
            )
            MapControlButton(
                icon = Icons.Rounded.Layers,
                contentDescription = stringResource(R.string.cd_toggle_layers),
                onClick = onCycleLayer,
                testTag = "map_layer_toggle",
            )
            MapControlButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = stringResource(R.string.cd_recenter_map),
                onClick = {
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

        // Bottom Selected Flight Card
        selectedFlight?.let { flight ->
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
                onClick = onOpenAlertsForFlight,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        text = "${flight.aircraft} • ALT: ${"%,d".format(flight.altitudeFt)} FT • SPEED: ${flight.speedKts} KTS • ETA: ${flight.etaText}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp,
                        color = SilverSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    RouteProgressTrack(progress = flight.progress, height = 18.dp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "DEP ${flight.departTime} • ${flight.origin.city}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
                        Text(text = "${flight.terminal} • ${flight.gate}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                    }
                }
            }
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
