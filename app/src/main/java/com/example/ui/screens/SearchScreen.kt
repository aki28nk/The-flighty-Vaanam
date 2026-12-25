package com.example.ui.screens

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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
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
import androidx.compose.material3.ripple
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Airport
import com.example.data.model.SearchQuery
import com.example.data.model.TripType
import com.example.data.repository.MockFlightData
import com.example.ui.components.DatePickerSheet
import com.example.ui.components.IataTagPill
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.PassengersClassSheet
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt

@Composable
fun SearchScreen(
    state: VaanamUiState,
    onOpenSettings: () -> Unit,
    onTripTypeChange: (TripType) -> Unit,
    onOriginChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onOriginFocused: (Boolean) -> Unit,
    onDestinationFocused: (Boolean) -> Unit,
    onSelectOrigin: (Airport) -> Unit,
    onSelectDestination: (Airport) -> Unit,
    onSwapAirports: () -> Unit,
    onDepartDateChange: (String, String) -> Unit,
    onReturnDateChange: (String, String) -> Unit,
    onPassengersChange: (Int) -> Unit,
    onCabinChange: (com.example.data.model.CabinClass) -> Unit,
    onSearchFlights: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        Spacer(modifier = Modifier.height(8.dp))

        // Header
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
                        .background(CrispWhite),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.brand_header),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = CrispWhite,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = SilverSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Hero Monochrome World Map Graphic with Curved White Flight Arc & Gliding Airplane
        WorldMapHeroCard(
            origin = query.origin,
            destination = query.destination,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Segmented Trip Toggle Pill
        TripTypeSegmentedToggle(
            selected = query.tripType,
            onSelect = onTripTypeChange,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Smart Auto-Airport Stacked Cards with Floating Circular Swap Button
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AirportInputCard(
                    label = stringResource(R.string.label_from),
                    value = query.originInput,
                    resolvedAirport = query.origin,
                    isOrigin = true,
                    onValueChange = onOriginChange,
                    onFocusChanged = onOriginFocused,
                    suggestions = if (state.isOriginFocused) state.originSuggestions else emptyList(),
                    onSelectSuggestion = onSelectOrigin,
                    testTag = "origin_airport_input",
                )
                AirportInputCard(
                    label = stringResource(R.string.label_to),
                    value = query.destinationInput,
                    resolvedAirport = query.destination,
                    isOrigin = false,
                    onValueChange = onDestinationChange,
                    onFocusChanged = onDestinationFocused,
                    suggestions = if (state.isDestinationFocused) state.destinationSuggestions else emptyList(),
                    onSelectSuggestion = onSelectDestination,
                    testTag = "destination_airport_input",
                )
            }

            // Floating circular swap button overlapping right edge
            IconButton(
                onClick = {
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

        // Trip Details 2x2 Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailGridTile(
                label = stringResource(R.string.label_depart),
                value = query.departDateLabel,
                subValue = query.departFullLabel,
                icon = Icons.Rounded.CalendarMonth,
                modifier = Modifier
                    .weight(1f)
                    .testTag("depart_date_tile"),
                onClick = { showDepartPicker = true },
            )
            DetailGridTile(
                label = stringResource(R.string.label_return),
                value = if (query.tripType == TripType.ONE_WAY) "—" else query.returnDateLabel,
                subValue = if (query.tripType == TripType.ONE_WAY) "One Way" else query.returnFullLabel,
                icon = Icons.Rounded.CalendarMonth,
                enabled = query.tripType == TripType.ROUND_TRIP,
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
                    com.example.data.model.CabinClass.ECONOMY -> "Standard seat"
                    com.example.data.model.CabinClass.BUSINESS -> "Lie-flat suite"
                    com.example.data.model.CabinClass.FIRST -> "Private cabin"
                },
                icon = Icons.Rounded.Flight,
                modifier = Modifier
                    .weight(1f)
                    .testTag("class_tile"),
                onClick = { showPaxSheet = true },
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Primary Tactile High-Contrast CTA Button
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

        // Bottom clearance for floating glass nav pill
        Spacer(modifier = Modifier.height(112.dp))
    }

    if (showDepartPicker) {
        DatePickerSheet(
            title = "SELECT DEPARTURE DATE",
            choices = MockFlightData.departureDateChoices,
            selectedShortLabel = query.departDateLabel,
            onSelect = onDepartDateChange,
            onDismiss = { showDepartPicker = false },
        )
    }
    if (showReturnPicker) {
        DatePickerSheet(
            title = "SELECT RETURN DATE",
            choices = MockFlightData.departureDateChoices,
            selectedShortLabel = query.returnDateLabel,
            onSelect = onReturnDateChange,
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

@Composable
private fun WorldMapHeroCard(
    origin: Airport,
    destination: Airport,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_world_map_hero_1798223582776)
    } else {
        null
    }

    val infinite = rememberInfiniteTransition(label = "hero_arc")
    val flightT by infinite.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "plane_t",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .background(AmoledBlack)
            .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_world_map_hero_1798223582776,
            contentDescription = stringResource(R.string.cd_world_map_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.88f),
        )

        // Subtle pure-black edge vignette so dot-matrix world melts into AMOLED frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99000000),
                            Color(0x10000000),
                            Color(0xCC000000),
                        )
                    )
                ),
        )

        // Map equirectangular overlay for flight arc + airplane
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight

            fun mapX(lon: Double): Float = ((lon + 170.0) / 340.0).toFloat().coerceIn(0.08f, 0.92f)
            fun mapY(lat: Double): Float = ((80.0 - lat) / 138.0).toFloat().coerceIn(0.14f, 0.84f)

            val ox = mapX(origin.longitude)
            val oy = mapY(origin.latitude)
            val dx = mapX(destination.longitude)
            val dy = mapY(destination.latitude)

            val cx = (ox + dx) / 2f
            val cy = (minOf(oy, dy) - 0.16f).coerceAtLeast(0.08f)

            // Quadratic Bezier point & tangent
            val oneMinusT = 1f - flightT
            val px = oneMinusT * oneMinusT * ox + 2f * oneMinusT * flightT * cx + flightT * flightT * dx
            val py = oneMinusT * oneMinusT * oy + 2f * oneMinusT * flightT * cy + flightT * flightT * dy
            val tx = 2f * oneMinusT * (cx - ox) + 2f * flightT * (dx - cx)
            val ty = 2f * oneMinusT * (cy - oy) + 2f * flightT * (dy - cy)
            val planeAngleDeg = (atan2(ty.toDouble(), tx.toDouble()) * 180.0 / PI).toFloat() + 90f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val p0 = Offset(size.width * ox, size.height * oy)
                val p1 = Offset(size.width * cx, size.height * cy)
                val p2 = Offset(size.width * dx, size.height * dy)

                // Soft glowing arc path
                val path = Path().apply {
                    moveTo(p0.x, p0.y)
                    quadraticTo(p1.x, p1.y, p2.x, p2.y)
                }
                drawPath(
                    path = path,
                    color = Color(0x28FFFFFF),
                    style = Stroke(width = 7f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = path,
                    color = CrispWhite.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 2.6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f),
                    ),
                )

                // Endpoint nodes
                drawCircle(color = Color(0x30FFFFFF), radius = 14f, center = p0)
                drawCircle(color = CrispWhite, radius = 5.5f, center = p0)
                drawCircle(color = Color(0x30FFFFFF), radius = 14f, center = p2)
                drawCircle(color = CrispWhite, radius = 5.5f, center = p2)
            }

            Icon(
                imageVector = Icons.Rounded.Flight,
                contentDescription = null,
                tint = CrispWhite,
                modifier = Modifier
                    .offset(x = w * px - 10.dp, y = h * py - 10.dp)
                    .size(20.dp)
                    .rotate(planeAngleDeg),
            )

            // Bottom route overlay readout
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = origin.iata,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = "→",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = SilverSecondary,
                    )
                    Text(
                        text = destination.iata,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = CrispWhite,
                    )
                }
                Text(
                    text = "${origin.city.uppercase()} TO ${destination.city.uppercase()}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = SilverSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (isActive) AmoledBlack else SilverSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AirportInputCard(
    label: String,
    value: String,
    resolvedAirport: Airport,
    isOrigin: Boolean,
    onValueChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    suggestions: List<Airport>,
    onSelectSuggestion: (Airport) -> Unit,
    testTag: String,
) {
    TactileCard(
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp)
                .padding(end = 42.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (isOrigin) Icons.Rounded.FlightTakeoff else Icons.Rounded.FlightLand,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = TextTertiary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                cursorBrush = SolidColor(CrispWhite),
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CrispWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { onFocusChanged(it.isFocused) }
                    .testTag(testTag),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = "City, country, or IATA...",
                                color = TextMuted,
                                fontSize = 16.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IataTagPill(code = resolvedAirport.iata)
                Column {
                    Text(
                        text = resolvedAirport.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.sp,
                            color = CrispWhite.copy(alpha = 0.85f),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.label_auto_resolved),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp,
                        color = TextTertiary,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = suggestions.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceElevated),
            ) {
                MonochromeDivider()
                suggestions.forEachIndexed { idx, airport ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = CrispWhite.copy(alpha = 0.12f)),
                                onClick = { onSelectSuggestion(airport) },
                            )
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${airport.city}, ${airport.country}",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = airport.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = SilverSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IataTagPill(code = airport.iata)
                    }
                    if (idx < suggestions.lastIndex) {
                        MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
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
    onClick: () -> Unit,
) {
    TactileCard(
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
        onClick = if (enabled) onClick else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    color = TextTertiary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = DotMatrixFontFamily,
                fontSize = 18.sp,
                letterSpacing = 0.6.sp,
                color = CrispWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = SilverSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
