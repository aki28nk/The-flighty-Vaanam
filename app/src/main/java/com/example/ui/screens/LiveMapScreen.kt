package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.FlightMath
import kotlin.math.hypot

@Composable
fun LiveMapScreen(
    state: VaanamUiState,
    onSearchChange: (String) -> Unit,
    onSelectFlight: (String) -> Unit,
    onCycleLayer: () -> Unit,
    onOpenAlertsForFlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Viewport camera state for flat 2D dark-mode map (default framing UK -> Europe -> Middle East -> India -> SE Asia)
    var zoom by remember { mutableFloatStateOf(1.05f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val selectedFlight = state.selectedFlight
    val flightsToRender = state.filteredLiveFlights.ifEmpty { state.liveFlights }
    var mapSize by remember { mutableStateOf(Pair(1f, 1f)) }

    // Default geographic bounds in normalized Mercator space covering ~-12E..112E and -6N..62N
    val minLonNorm = remember { FlightMath.lonToNormX(-12.0) }
    val maxLonNorm = remember { FlightMath.lonToNormX(112.0) }
    val minLatNorm = remember { FlightMath.latToNormY(62.0) }
    val maxLatNorm = remember { FlightMath.latToNormY(-6.0) }

    fun project(lat: Double, lon: Double, w: Float, h: Float): Offset {
        val nx = (FlightMath.lonToNormX(lon) - minLonNorm) / (maxLonNorm - minLonNorm)
        val ny = (FlightMath.latToNormY(lat) - minLatNorm) / (maxLatNorm - minLatNorm)
        val baseX = nx * w
        val baseY = ny * h
        val cx = w / 2f
        val cy = h / 2f
        return Offset(
            x = (baseX - cx) * zoom + cx + panX,
            y = (baseY - cy) * zoom + cy + panY,
        )
    }

    val cityPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(185, 118, 128, 145)
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }
    val majorCityPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(235, 178, 188, 204)
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val callsignPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MapOcean),
    ) {
        // Full-bleed flat 2D dark-mode map canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.8f, 3.8f)
                        zoom = nextZoom
                        val maxPan = 650f * nextZoom
                        panX = (panX + pan.x).coerceIn(-maxPan, maxPan)
                        panY = (panY + pan.y).coerceIn(-maxPan, maxPan)
                    }
                }
                .pointerInput(flightsToRender, zoom, panX, panY) {
                    detectTapGestures { tapOffset ->
                        val (w, h) = mapSize
                        var nearestId: String? = null
                        var bestDist = 72f
                        flightsToRender.forEach { flight ->
                            val pos = FlightMath.interpolate(
                                flight.origin.latitude, flight.origin.longitude,
                                flight.destination.latitude, flight.destination.longitude,
                                flight.progress,
                            )
                            val screen = project(pos.first, pos.second, w, h)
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

            // Base ocean
            drawRect(color = MapOcean)

            // Subtle lat/lon graticule
            val gridColor = if (state.mapLayerMode == MapLayerMode.RADAR) Color(0xFF1F2735) else MapGrid
            for (lon in -10..110 step 15) {
                val p1 = project(64.0, lon.toDouble(), w, h)
                val p2 = project(-8.0, lon.toDouble(), w, h)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }
            for (lat in 0..60 step 10) {
                val p1 = project(lat.toDouble(), -14.0, w, h)
                val p2 = project(lat.toDouble(), 114.0, w, h)
                drawLine(gridColor, p1, p2, strokeWidth = 1f)
            }

            // Landmass polygons (flat dark style like Apple Maps / Google Maps Dark Mode)
            WorldGeoData.continents.forEach { poly ->
                val path = Path()
                poly.forEachIndexed { idx, pt ->
                    val off = project(pt.lat, pt.lon, w, h)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                path.close()
                drawPath(path = path, color = MapLand)
                drawPath(path = path, color = MapBorder, style = Stroke(width = 1.6f))
            }

            // Subtle country border lines
            WorldGeoData.subtleBorders.forEach { border ->
                val path = Path()
                border.forEachIndexed { idx, pt ->
                    val off = project(pt.lat, pt.lon, w, h)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                drawPath(path = path, color = MapBorder.copy(alpha = 0.72f), style = Stroke(width = 1.1f))
            }

            // Radar range rings around selected flight when RADAR layer active
            if (state.mapLayerMode == MapLayerMode.RADAR && selectedFlight != null) {
                val cur = FlightMath.interpolate(
                    selectedFlight.origin.latitude, selectedFlight.origin.longitude,
                    selectedFlight.destination.latitude, selectedFlight.destination.longitude,
                    selectedFlight.progress,
                )
                val center = project(cur.first, cur.second, w, h)
                listOf(95f, 185f, 290f).forEach { r ->
                    drawCircle(
                        color = Color(0x28FFFFFF),
                        radius = r * zoom.coerceAtLeast(0.9f),
                        center = center,
                        style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)),
                    )
                }
            }

            // Subtle city labels & pins
            WorldGeoData.cityLabels.forEach { city ->
                val p = project(city.lat, city.lon, w, h)
                if (p.x in -40f..(w + 40f) && p.y in 60f..(h - 60f)) {
                    drawCircle(
                        color = if (city.isMajor) MapLabelMajor else MapLabel,
                        radius = if (city.isMajor) 3.5f else 2.2f,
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

            // Faint airway corridors for AIRWAYS layer
            if (state.mapLayerMode == MapLayerMode.AIRWAYS) {
                flightsToRender.forEach { flight ->
                    drawFlightArc(
                        flight = flight,
                        color = Color(0x28FFFFFF),
                        width = 1.6f,
                        dashed = true,
                        projectFn = { lat, lon -> project(lat, lon, w, h) },
                    )
                }
            }

            // Selected flight highlighted trajectory (solid flown + crisp dashed remaining)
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
                    val pt = project(pos.first, pos.second, w, h)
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
                // Connect smoothly from current point
                val cur = FlightMath.interpolate(
                    flight.origin.latitude, flight.origin.longitude,
                    flight.destination.latitude, flight.destination.longitude,
                    flight.progress,
                )
                val curPt = project(cur.first, cur.second, w, h)
                flownPath.lineTo(curPt.x, curPt.y)

                drawPath(
                    path = flownPath,
                    color = CrispWhite,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = remPath,
                    color = CrispWhite.copy(alpha = 0.72f),
                    style = Stroke(
                        width = 2.6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    ),
                )

                val origPt = project(flight.origin.latitude, flight.origin.longitude, w, h)
                val destPt = project(flight.destination.latitude, flight.destination.longitude, w, h)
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
                val screen = project(pos.first, pos.second, w, h)
                if (screen.x !in -40f..(w + 40f) || screen.y !in -40f..(h + 40f)) return@forEach

                if (isSelected) {
                    drawCircle(color = Color(0x28FFFFFF), radius = 26f, center = screen)
                    drawCircle(color = Color(0x55FFFFFF), radius = 17f, center = screen, style = Stroke(width = 1.4f))
                }
                drawAircraftGlyph(
                    center = screen,
                    headingDeg = flight.headingDeg,
                    scale = if (isSelected) 1.25f else 0.9f,
                    color = when {
                        isSelected -> CrispWhite
                        flight.isDelayed -> StatusDelay.copy(alpha = 0.85f)
                        else -> Color(0xFFB5BDC9)
                    },
                )
                if (isSelected || zoom >= 1.45f) {
                    drawContext.canvas.nativeCanvas.drawText(
                        flight.flightNumber,
                        screen.x + 18f,
                        screen.y + 6f,
                        callsignPaint,
                    )
                }
            }
        }

        // Top Header + Search Bar overlay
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
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(StatusPositive),
                    )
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

            // Sleek matte-dark rounded search bar
            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, BorderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = SilverSecondary,
                        modifier = Modifier.size(18.dp),
                    )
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
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                color = CrispWhite,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("radar_search_input"),
                        )
                    }
                    AnimatedVisibility(visible = state.radarSearchQuery.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = SilverSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Quick-pick flight chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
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
                            .clickable { onSelectFlight(flight.id) },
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

        // Right-edge minimal map controls (+, -, layer toggle, recenter)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp, bottom = 72.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MapControlButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_zoom_in),
                onClick = { zoom = (zoom + 0.35f).coerceAtMost(3.8f) },
                testTag = "map_zoom_in",
            )
            MapControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.cd_zoom_out),
                onClick = { zoom = (zoom - 0.35f).coerceAtLeast(0.8f) },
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
                    zoom = 1.05f
                    panX = 0f
                    panY = 0f
                },
                testTag = "map_recenter",
            )
        }

        // Bottom Selected Flight Card floating cleanly above glass nav pill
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${flight.flightNumber} | ${flight.airlineName}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = CrispWhite,
                            )
                        }
                        StatusPill(
                            text = if (flight.isDelayed) "DELAYED ${flight.delayMinutes}M" else "ON TIME",
                            accentColor = if (flight.isDelayed) StatusDelay else StatusPositive,
                        )
                    }

                    InlineRouteConnector(
                        originIata = flight.origin.iata,
                        destinationIata = flight.destination.iata,
                        compact = true,
                    )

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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "DEP ${flight.departTime} • ${flight.origin.city}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextTertiary,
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
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
    ) {
        Surface(
            shape = CircleShape,
            color = SurfaceMatte,
            border = BorderStroke(1.dp, BorderStrong),
            shadowElevation = 4.dp,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = CrispWhite,
                    modifier = Modifier.size(20.dp),
                )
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
        style = Stroke(
            width = width,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f) else null,
        ),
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
