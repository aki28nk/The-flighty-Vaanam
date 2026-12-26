package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Airport
import com.example.data.model.CabinClass
import com.example.data.model.TripType
import com.example.data.repository.WorldGeoData
import com.example.ui.components.CalendarPickerSheet
import com.example.ui.components.IataTagPill
import com.example.ui.components.PassengersClassSheet
import com.example.ui.components.TactileCard
import com.example.ui.components.VaanamGoLogo
import com.example.util.rememberVaanamHaptics
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixBright
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.FlightMath
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt

@Composable
fun SearchScreen(
    state: VaanamUiState,
    onOpenSettings: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenAppUpdateSheet: () -> Unit,
    onOneClickUpdate: () -> Unit,
    onOpenTripTools: () -> Unit,
    onOpenCurrencyConverter: () -> Unit,
    onOpenAirportPicker: (forOrigin: Boolean) -> Unit,
    onTripTypeChange: (TripType) -> Unit,
    onSwapAirports: () -> Unit,
    onDepartDateChange: (String, String, Long) -> Unit,
    onReturnDateChange: (String, String, Long) -> Unit,
    onClearDates: () -> Unit,
    onPassengersChange: (Int) -> Unit,
    onCabinChange: (CabinClass) -> Unit,
    onSearchFlights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberVaanamHaptics()
    var showDepartPicker by remember { mutableStateOf(false) }
    var showReturnPicker by remember { mutableStateOf(false) }
    var showPaxSheet by remember { mutableStateOf(false) }
    var swapAngle by remember { mutableFloatStateOf(0f) }
    val animatedSwapAngle by animateFloatAsState(
        targetValue = swapAngle,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "swap_angle",
    )

    val query = state.searchQuery

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Header with crisp VaanamGoLogo and catchy Tanglish brand identity
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VaanamGoLogo(size = 34.dp)
                Column {
                    Text(
                        text = stringResource(R.string.brand_header),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = TextTertiary,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        haptics.tick()
                        onOpenCurrencyConverter()
                    },
                    modifier = Modifier.testTag("search_converter_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceSubtle)
                            .border(1.dp, BorderStrong, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = state.activeCurrency.code,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite,
                        )
                    }
                }
                IconButton(
                    onClick = {
                        haptics.tap()
                        onOpenWidgets()
                    },
                    modifier = Modifier.testTag("home_widgets_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = "Open Home Screen Widgets",
                        tint = SilverSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = {
                        haptics.tap()
                        onOpenTripTools()
                    },
                    modifier = Modifier.testTag("home_trip_tools_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = "Open converter, calculator & expense notes",
                        tint = SilverSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = {
                        haptics.tap()
                        onOpenSettings()
                    },
                    modifier = Modifier.testTag("settings_button"),
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = SilverSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        if (state.gitHubSync.state == com.example.data.model.GitHubSyncState.UPDATE_AVAILABLE) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(StatusPositive),
                            )
                        }
                    }
                }
            }
        }

        // Visible App Update banner directly on Home when a newer GitHub Release exists
        if (state.gitHubSync.state == com.example.data.model.GitHubSyncState.UPDATE_AVAILABLE) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, StatusPositive.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.tap()
                        onOpenAppUpdateSheet()
                    }
                    .testTag("home_app_update_banner"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(StatusPositive))
                        Text(
                            text = "UPDATE • ${state.gitHubSync.latestTag ?: "NEW BUILD"}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusPositive,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.confirm()
                                onOneClickUpdate()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("home_one_click_install_button"),
                    ) {
                        Text(
                            text = "INSTALL",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmoledBlack,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Pure vector pixel-accurate dot-matrix World Map Hero with real-time animated flight arc
        LiveDotMatrixWorldHero(
            origin = query.origin,
            destination = query.destination,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Segmented Trip Toggle Pill
        TripTypeSegmentedToggle(
            selected = query.tripType,
            onSelect = onTripTypeChange,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Searchable Country -> Airport stacked selector cards with floating swap button
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CountryAirportSelectorCard(
                    label = stringResource(R.string.label_from),
                    airport = query.origin,
                    isOrigin = true,
                    onClick = { onOpenAirportPicker(true) },
                    testTag = "origin_airport_card",
                )
                CountryAirportSelectorCard(
                    label = stringResource(R.string.label_to),
                    airport = query.destination,
                    isOrigin = false,
                    onClick = { onOpenAirportPicker(false) },
                    testTag = "destination_airport_card",
                )
            }

            IconButton(
                onClick = {
                    haptics.confirm()
                    swapAngle += 180f
                    onSwapAirports()
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .testTag("swap_airports_button"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = CrispWhite,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, AmoledBlack),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = stringResource(R.string.cd_swap_airports),
                            tint = AmoledBlack,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(animatedSwapAngle),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Trip Details 2x2 Grid (dates cleared by default for manual selection)
        val missingDepart = state.dateValidationHint != null && query.departDateLabel == null
        val missingReturn = state.dateValidationHint != null && query.tripType == TripType.ROUND_TRIP && query.returnDateLabel == null

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailGridTile(
                label = stringResource(R.string.label_depart),
                value = query.departDateLabel ?: "SELECT DATE",
                subValue = query.departFullLabel ?: "Tap to choose",
                icon = Icons.Rounded.CalendarMonth,
                isPlaceholder = query.departDateLabel == null,
                highlightBorder = missingDepart,
                modifier = Modifier
                    .weight(1f)
                    .testTag("depart_date_tile"),
                onClick = { showDepartPicker = true },
            )
            DetailGridTile(
                label = stringResource(R.string.label_return),
                value = when {
                    query.tripType == TripType.ONE_WAY -> "—"
                    query.returnDateLabel != null -> query.returnDateLabel
                    else -> "SELECT DATE"
                },
                subValue = when {
                    query.tripType == TripType.ONE_WAY -> "One Way"
                    query.returnFullLabel != null -> query.returnFullLabel
                    else -> "Tap to choose"
                },
                icon = Icons.Rounded.CalendarMonth,
                enabled = query.tripType == TripType.ROUND_TRIP,
                isPlaceholder = query.tripType == TripType.ROUND_TRIP && query.returnDateLabel == null,
                highlightBorder = missingReturn,
                modifier = Modifier
                    .weight(1f)
                    .testTag("return_date_tile"),
                onClick = { if (query.tripType == TripType.ROUND_TRIP) showReturnPicker = true },
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailGridTile(
                label = stringResource(R.string.label_passengers),
                value = "${query.passengers} ${if (query.passengers == 1) "ADULT" else "ADULTS"}",
                subValue = "Tap to adjust",
                icon = Icons.Rounded.Person,
                modifier = Modifier
                    .weight(1f)
                    .testTag("passengers_tile"),
                onClick = { showPaxSheet = true },
            )
            DetailGridTile(
                label = stringResource(R.string.label_class),
                value = query.cabinClass.label.uppercase(),
                subValue = when (query.cabinClass) {
                    CabinClass.ECONOMY -> "Standard seat"
                    CabinClass.BUSINESS -> "Lie-flat suite"
                    CabinClass.FIRST -> "Private cabin"
                },
                icon = Icons.Rounded.Flight,
                modifier = Modifier
                    .weight(1f)
                    .testTag("class_tile"),
                onClick = { showPaxSheet = true },
            )
        }

        AnimatedVisibility(visible = state.dateValidationHint != null, enter = fadeIn(), exit = fadeOut()) {
            Text(
                text = state.dateValidationHint.orEmpty(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = StatusDelay,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // High-contrast tactile CTA
        Button(
            onClick = onSearchFlights,
            enabled = !state.isRouteSearching,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("search_flights_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrispWhite,
                contentColor = AmoledBlack,
                disabledContainerColor = SurfaceSubtle,
                disabledContentColor = SilverSecondary,
            ),
            contentPadding = PaddingValues(horizontal = 24.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
            if (state.isRouteSearching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = AmoledBlack,
                    strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SCANNING FARES...",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                )
            } else {
                Text(
                    text = stringResource(R.string.cta_search_flights),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(114.dp))
    }

    if (showDepartPicker) {
        CalendarPickerSheet(
            title = "DEPARTURE DATE",
            departEpochDay = query.departEpochDay,
            returnEpochDay = query.returnEpochDay,
            selectingReturn = false,
            onSelectDate = onDepartDateChange,
            onClearDates = onClearDates,
            onDismiss = { showDepartPicker = false },
        )
    }
    if (showReturnPicker) {
        CalendarPickerSheet(
            title = "RETURN DATE",
            departEpochDay = query.departEpochDay,
            returnEpochDay = query.returnEpochDay,
            selectingReturn = true,
            onSelectDate = onReturnDateChange,
            onClearDates = onClearDates,
            onDismiss = { showReturnPicker = false },
        )
    }
    if (showPaxSheet) {
        PassengersClassSheet(
            passengers = query.passengers,
            cabinClass = query.cabinClass,
            onPassengersChange = onPassengersChange,
            onCabinChange = onCabinChange,
            onDismiss = { showPaxSheet = false },
        )
    }
}

/**
 * Pure vector dot-matrix world map hero using WorldGeoData.dotMatrixLandPoints.
 * Guaranteed 100% coordinate alignment with origin/destination airports and smooth real-time animation.
 */
@Composable
private fun LiveDotMatrixWorldHero(
    origin: Airport,
    destination: Airport,
) {
    val landDots = remember { WorldGeoData.dotMatrixLandPoints }
    val distanceKm = remember(origin, destination) {
        FlightMath.haversineKm(origin.latitude, origin.longitude, destination.latitude, destination.longitude)
    }
    val estDuration = remember(distanceKm) { FlightMath.estimatedFlightDuration(distanceKm) }

    // Smoothly animate arc endpoints when user changes route
    val animOrigLon by animateFloatAsState(
        targetValue = origin.longitude.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "hero_orig_lon",
    )
    val animOrigLat by animateFloatAsState(
        targetValue = origin.latitude.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "hero_orig_lat",
    )
    val animDestLon by animateFloatAsState(
        targetValue = destination.longitude.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "hero_dest_lon",
    )
    val animDestLat by animateFloatAsState(
        targetValue = destination.latitude.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "hero_dest_lat",
    )

    val infinite = rememberInfiniteTransition(label = "hero_realtime")
    val flightT by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "plane_progress",
    )
    val radarPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radar_pulse",
    )
    val sweepX by infinite.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radar_sweep",
    )

    fun mapNormX(lon: Float): Float = ((lon + 170f) / 344f).coerceIn(0.03f, 0.97f)
    fun mapNormY(lat: Float): Float = ((78f - lat) / 138f).coerceIn(0.08f, 0.88f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF060608))
            .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight

            val ox = mapNormX(animOrigLon)
            val oy = mapNormY(animOrigLat)
            val dx = mapNormX(animDestLon)
            val dy = mapNormY(animDestLat)
            val cx = (ox + dx) / 2f
            val lift = (kotlin.math.abs(dx - ox) * 0.42f).coerceIn(0.11f, 0.28f)
            val cy = (minOf(oy, dy) - lift).coerceAtLeast(0.06f)

            val oneMinusT = 1f - flightT
            val px = oneMinusT * oneMinusT * ox + 2f * oneMinusT * flightT * cx + flightT * flightT * dx
            val py = oneMinusT * oneMinusT * oy + 2f * oneMinusT * flightT * cy + flightT * flightT * dy
            val tx = 2f * oneMinusT * (cx - ox) + 2f * flightT * (dx - cx)
            val ty = 2f * oneMinusT * (cy - oy) + 2f * flightT * (dy - cy)
            val planeAngleDeg = (atan2(ty.toDouble(), tx.toDouble()) * 180.0 / PI).toFloat() + 90f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cw = size.width
                val ch = size.height

                // Faint horizontal latitude guides
                for (i in 1..3) {
                    val y = ch * (i / 4f)
                    drawLine(
                        color = Color(0x0EFFFFFF),
                        start = Offset(0f, y),
                        end = Offset(cw, y),
                        strokeWidth = 1f,
                    )
                }

                // Exact vector dot-matrix world continents (illuminated subtly as radar sweep passes!)
                landDots.forEach { dot ->
                    val xNorm = mapNormX(dot.lon.toFloat())
                    val yNorm = mapNormY(dot.lat.toFloat())
                    val distToSweep = kotlin.math.abs(xNorm - sweepX)
                    val highlight = (1f - (distToSweep / 0.14f)).coerceIn(0f, 1f)
                    val dotColor = Color(
                        red = 0.22f + highlight * 0.28f,
                        green = 0.22f + highlight * 0.28f,
                        blue = 0.25f + highlight * 0.30f,
                        alpha = 0.85f,
                    )
                    drawCircle(
                        color = dotColor,
                        radius = (cw / 295f) * (1f + highlight * 0.28f),
                        center = Offset(cw * xNorm, ch * yNorm),
                    )
                }

                // Soft vertical radar sweep shimmer
                val sweepPx = cw * sweepX
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0x16FFFFFF), Color.Transparent),
                        startX = sweepPx - cw * 0.08f,
                        endX = sweepPx + cw * 0.08f,
                    ),
                )

                val p0 = Offset(cw * ox, ch * oy)
                val p1 = Offset(cw * cx, ch * cy)
                val p2 = Offset(cw * dx, ch * dy)

                // Full dashed route curve
                val fullPath = Path().apply {
                    moveTo(p0.x, p0.y)
                    quadraticTo(p1.x, p1.y, p2.x, p2.y)
                }
                drawPath(
                    path = fullPath,
                    color = Color(0x28FFFFFF),
                    style = Stroke(width = 7f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = fullPath,
                    color = Color(0x66FFFFFF),
                    style = Stroke(
                        width = 2.0f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f), 0f),
                    ),
                )

                // Crisp flown trail behind airplane
                val trailPath = Path()
                val segs = 24
                for (i in 0..segs) {
                    val u = flightT * (i.toFloat() / segs)
                    val om = 1f - u
                    val bx = om * om * p0.x + 2f * om * u * p1.x + u * u * p2.x
                    val by = om * om * p0.y + 2f * om * u * p1.y + u * u * p2.y
                    if (i == 0) trailPath.moveTo(bx, by) else trailPath.lineTo(bx, by)
                }
                drawPath(
                    path = trailPath,
                    color = CrispWhite,
                    style = Stroke(width = 2.8f, cap = StrokeCap.Round),
                )

                // Pulsing radar rings at origin & destination
                val pulseR = 6f + radarPulse * 24f
                val pulseAlpha = (1f - radarPulse) * 0.45f
                drawCircle(color = CrispWhite.copy(alpha = pulseAlpha), radius = pulseR, center = p0, style = Stroke(width = 1.6f))
                drawCircle(color = CrispWhite.copy(alpha = pulseAlpha), radius = pulseR, center = p2, style = Stroke(width = 1.6f))

                drawCircle(color = CrispWhite, radius = 5f, center = p0)
                drawCircle(color = Color(0xFF060608), radius = 5f, center = p2)
                drawCircle(color = CrispWhite, radius = 5f, center = p2, style = Stroke(width = 2f))
            }

            Icon(
                imageVector = Icons.Rounded.Flight,
                contentDescription = null,
                tint = DotMatrixBright,
                modifier = Modifier
                    .offset(x = w * px - 10.dp, y = h * py - 10.dp)
                    .size(20.dp)
                    .rotate(planeAngleDeg),
            )

            // Bottom subtle live telemetry strip
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000)))
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = "${origin.iata} → ${destination.iata}",
                    transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) },
                    label = "hero_route_label",
                ) { routeText ->
                    Text(
                        text = routeText,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = CrispWhite,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(StatusPositive))
                    Text(
                        text = "${"%,d".format(distanceKm.roundToInt())} KM • $estDuration",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = SilverSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TripTypeSegmentedToggle(
    selected: TripType,
    onSelect: (TripType) -> Unit,
) {
    val options = TripType.entries
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(SurfaceMatte)
            .border(1.dp, BorderHairline, RoundedCornerShape(50))
            .padding(4.dp),
    ) {
        val segWidth = maxWidth / options.size
        val index = options.indexOf(selected)
        val thumbOffset by animateDpAsState(
            targetValue = segWidth * index,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
            label = "trip_toggle_offset",
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(CrispWhite),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { option ->
                val isActive = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(option) },
                        )
                        .testTag("trip_toggle_${option.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                        color = if (isActive) AmoledBlack else SilverSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryAirportSelectorCard(
    label: String,
    airport: Airport,
    isOrigin: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    TactileCard(
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 13.dp, bottom = 13.dp, end = 58.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (isOrigin) Icons.Rounded.FlightTakeoff else Icons.Rounded.FlightLand,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "$label • ${airport.flagEmoji} ${airport.country.uppercase()}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                AnimatedContent(
                    targetState = airport,
                    transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) },
                    label = "airport_card_anim",
                ) { ap ->
                    Column {
                        Text(
                            text = "${ap.city}, ${ap.country}",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IataTagPill(code = ap.iata)
                            Text(
                                text = ap.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = SilverSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun DetailGridTile(
    label: String,
    value: String,
    subValue: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPlaceholder: Boolean = false,
    highlightBorder: Boolean = false,
    onClick: () -> Unit,
) {
    TactileCard(
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        backgroundColor = SurfaceMatte,
        borderColor = when {
            highlightBorder -> StatusDelay
            else -> BorderHairline
        },
        cornerRadius = 18.dp,
        onClick = if (enabled) onClick else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(imageVector = icon, contentDescription = null, tint = if (highlightBorder) StatusDelay else TextTertiary, modifier = Modifier.size(13.dp))
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    color = if (highlightBorder) StatusDelay else TextTertiary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = DotMatrixFontFamily,
                fontSize = if (isPlaceholder) 15.sp else 18.sp,
                letterSpacing = 0.5.sp,
                color = if (isPlaceholder) SilverSecondary else CrispWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = if (highlightBorder) StatusDelay.copy(alpha = 0.9f) else TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
