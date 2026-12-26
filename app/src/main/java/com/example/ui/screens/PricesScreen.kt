package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CurrencyOption
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.FlightSortOption
import com.example.data.repository.AirportCatalog
import com.example.ui.components.AirlineLogoBadge
import com.example.ui.components.AutoTripPlanCard
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.MultiModalStatusBanner
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixBright
import com.example.ui.theme.DotMatrixDim
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.DotMatrixMid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.CurrencyFormat
import com.example.util.rememberVaanamHaptics
import kotlin.math.roundToInt

@Composable
fun PricesScreen(
    state: VaanamUiState,
    onSelectForecastDay: (Int) -> Unit,
    onSortOptionChange: (FlightSortOption) -> Unit,
    onToggleDirectOnly: () -> Unit,
    onOfferClick: (FlightOffer) -> Unit,
    onOpenCurrencyConverter: () -> Unit,
    onToggleWatchRoute: () -> Unit,
    onConfigureTravelPlanAlert: () -> Unit,
    onEditSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberVaanamHaptics()
    val currency = state.activeCurrency
    val forecast = state.forecast
    val selectedDay = forecast.getOrNull(state.selectedForecastIndex)
    val cheapestDay = forecast.minByOrNull { it.priceInr }
    val displayedOffers = state.sortedOffers
    val baseCurrentFare = state.offers.minOfOrNull { it.priceInr } ?: selectedDay?.priceInr ?: 31500
    val liveCurrentFare = (baseCurrentFare + state.livePriceTickOffset).coerceAtLeast(1500)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header with Currency Converter button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${state.searchQuery.origin.iata} → ${state.searchQuery.destination.iata} • ${stringResource(R.string.prices_title_suffix)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(StatusPositive))
                        Text(
                            text = "${state.searchQuery.origin.flagEmoji}→${state.searchQuery.destination.flagEmoji} • ${state.offers.size} airlines • ${if (state.isLiveFxSynced) "LIVE FX" else "LIVE"}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = SilverSecondary,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onOpenCurrencyConverter()
                        },
                        modifier = Modifier.testTag("prices_converter_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceElevated)
                                .border(1.dp, BorderStrong, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(12.dp))
                                Text(currency.code, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                            }
                        }
                    }
                    IconButton(onClick = {
                        haptics.tick()
                        onEditSearch()
                    }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Modify route search", tint = SilverSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Top Summary Card
        item {
            TactileCard(backgroundColor = SurfaceMatte, borderColor = BorderHairline, cornerRadius = 22.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stringResource(R.string.current_fare)} (${currency.code})",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.4.sp,
                                color = TextTertiary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AnimatedContent(
                                    targetState = CurrencyFormat.formatAmount(liveCurrentFare, currency),
                                    transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) },
                                    label = "live_fare_anim",
                                ) { priceStr ->
                                    Text(text = priceStr, fontFamily = DotMatrixFontFamily, fontSize = 32.sp, color = CrispWhite, maxLines = 1)
                                }
                                Text(
                                    text = "(${CurrencyFormat.formatSecondary(liveCurrentFare, currency, state.usdRateFromInr)})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    color = SilverSecondary,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            }
                        }
                        IconButton(onClick = {
                            haptics.confirm()
                            onToggleWatchRoute()
                        }) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (state.isCurrentRouteWatched) CrispWhite else SurfaceElevated)
                                    .border(1.dp, if (state.isCurrentRouteWatched) CrispWhite else BorderStrong, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (state.isCurrentRouteWatched) Icons.Rounded.NotificationsActive else Icons.Outlined.Notifications,
                                    contentDescription = "Toggle price alert",
                                    tint = if (state.isCurrentRouteWatched) AmoledBlack else CrispWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(SurfaceSubtle)
                                .border(1.dp, BorderStrong, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = if (state.isLiveFareData) StatusPositive else CrispWhite, modifier = Modifier.size(13.dp))
                            Text(
                                text = when {
                                    state.isLiveFareData -> "LIVE GOOGLE FLIGHTS"
                                    else -> "EST. FARE MODEL • VERIFY ON BOOKING"
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CrispWhite)
                                .clickable {
                                    haptics.tap()
                                    onConfigureTravelPlanAlert()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("prices_set_plan_alert_button"),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(13.dp))
                            Text(
                                text = "ALERT RULE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = AmoledBlack,
                            )
                        }
                    }
                }
            }
        }

        // 14-Day Dot-Matrix Forecast Card
        if (forecast.isNotEmpty()) {
            item {
                DotMatrixForecastCard(
                    forecast = forecast,
                    selectedIndex = state.selectedForecastIndex,
                    cheapestDay = cheapestDay,
                    currency = currency,
                    onSelectDay = {
                        haptics.tick()
                        onSelectForecastDay(it)
                    },
                )
            }
        }

        // Sort & Filter Options Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeaderLabel(text = "ALL AIRLINES (${displayedOffers.size}) • SORT BY ${state.sortOption.label.uppercase()}")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlightSortOption.entries.forEach { option ->
                        val active = option == state.sortOption
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) CrispWhite else SurfaceElevated)
                                .border(1.dp, if (active) CrispWhite else BorderHairline, RoundedCornerShape(50))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = CrispWhite.copy(alpha = 0.14f)),
                                    onClick = {
                                        haptics.tick()
                                        onSortOptionChange(option)
                                    },
                                )
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                                .testTag("sort_chip_${option.name.lowercase()}"),
                        ) {
                            Text(
                                text = option.label.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = if (active) AmoledBlack else SilverSecondary,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (state.directOnly) StatusPositive else SurfaceElevated)
                            .border(1.dp, if (state.directOnly) StatusPositive else BorderStrong, RoundedCornerShape(50))
                            .clickable {
                                haptics.tick()
                                onToggleDirectOnly()
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp)
                            .testTag("direct_filter_chip"),
                    ) {
                        Text(
                            text = if (state.directOnly) "DIRECT ONLY ✓" else "DIRECT ONLY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = if (state.directOnly) AmoledBlack else CrispWhite,
                        )
                    }
                }
            }
        }

        // Multi-modal status banner + automatic step-by-step trip plan card
        val planOffer = displayedOffers.firstOrNull() ?: state.offers.firstOrNull()
        val isExpeditionRoute = AirportCatalog.isExpeditionDestination(state.searchQuery.origin) ||
            AirportCatalog.isExpeditionDestination(state.searchQuery.destination)
        val multiInfo = planOffer?.multiModalInfo
        if (multiInfo != null) {
            item {
                MultiModalStatusBanner(
                    message = multiInfo.bannerMessage,
                    modeSummary = multiInfo.modeSummary,
                    accentMode = multiInfo.primaryNonFlightMode,
                )
            }
        }
        if (planOffer != null && planOffer.legs.isNotEmpty()) {
            item {
                AutoTripPlanCard(
                    offer = planOffer,
                    isExpeditionRoute = isExpeditionRoute,
                )
            }
        }

        // Handle empty lists honestly instead of fabricating flights
        if (state.offers.isEmpty()) {
            item {
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 18.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "No scheduled commercial flights found",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite,
                        )
                        Text(
                            text = "This route does not have regular commercial passenger service in our directory. Try selecting a nearby major hub airport.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = SilverSecondary,
                        )
                    }
                }
            }
        } else if (state.directOnly && displayedOffers.isEmpty()) {
            item {
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 18.dp,
                    onClick = {
                        haptics.tap()
                        onToggleDirectOnly()
                    },
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "No direct flights on this route",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite,
                        )
                        Text(
                            text = "Tap to show connecting flights (${state.offers.size} options via major hubs).",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = SilverSecondary,
                        )
                    }
                }
            }
        } else {
            // Route-realistic Airline Offer Cards with smooth reorder animation
            items(displayedOffers, key = { it.id }) { offer ->
                AirlineOfferCard(
                    offer = offer,
                    liveOffset = state.livePriceTickOffset,
                    currency = currency,
                    tripTypeLabel = state.searchQuery.tripType.label,
                    modifier = Modifier.animateItem(),
                    onClick = {
                        haptics.tap()
                        onOfferClick(offer)
                    },
                )
            }
        }
    }
}

@Composable
private fun DotMatrixForecastCard(
    forecast: List<FarePoint>,
    selectedIndex: Int,
    cheapestDay: FarePoint?,
    currency: CurrencyOption,
    onSelectDay: (Int) -> Unit,
) {
    val activePoint = forecast.getOrNull(selectedIndex) ?: cheapestDay ?: forecast.first()
    val minPrice = forecast.minOf { it.priceInr }
    val maxPrice = forecast.maxOf { it.priceInr }.coerceAtLeast(minPrice + 1000)

    TactileCard(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 22.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.forecast_title), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, color = TextTertiary)
                Text(text = "TAP BAR", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.0.sp, color = SilverSecondary)
            }
            Spacer(modifier = Modifier.height(14.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val chartW = maxWidth
                val slotW = chartW / forecast.size
                val pillWidth = 184.dp
                val centerX = slotW * (selectedIndex + 0.5f)
                val pillOffsetX = (centerX - pillWidth / 2).coerceIn(0.dp, (chartW - pillWidth).coerceAtLeast(0.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                        Box(
                            modifier = Modifier
                                .offset(x = pillOffsetX)
                                .width(pillWidth)
                                .clip(RoundedCornerShape(50))
                                .background(CrispWhite)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val prefix = if (activePoint.isCheapest) "CHEAPEST: " else ""
                            Text(
                                text = "$prefix${activePoint.dayLabel} - ${CurrencyFormat.formatAmount(activePoint.priceInr, currency)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp,
                                color = AmoledBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .pointerInput(forecast) {
                                detectTapGestures { offset ->
                                    val idx = ((offset.x / size.width) * forecast.size).toInt().coerceIn(0, forecast.lastIndex)
                                    onSelectDay(idx)
                                }
                            },
                    ) {
                        val n = forecast.size
                        val slotPx = size.width / n
                        val dotRows = 12
                        val dotSpacingY = (size.height - 10f) / dotRows
                        val dotRadius = (slotPx * 0.23f).coerceIn(3.5f, 6.2f)
                        val trendPoints = mutableListOf<Offset>()
                        drawLine(BorderHairline, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1.5f)
                        forecast.forEachIndexed { idx, pt ->
                            val norm = ((pt.priceInr - minPrice).toFloat() / (maxPrice - minPrice).toFloat()).coerceIn(0f, 1f)
                            val activeRows = (3 + (norm * (dotRows - 3)).roundToInt()).coerceIn(3, dotRows)
                            val cx = slotPx * (idx + 0.5f)
                            val isHighlighted = idx == selectedIndex
                            val isCheapest = pt.isCheapest
                            trendPoints.add(Offset(cx, size.height - 4f - (activeRows - 1) * dotSpacingY - dotSpacingY * 0.4f))
                            for (r in 0 until activeRows) {
                                val cy = size.height - 8f - r * dotSpacingY
                                val color = when {
                                    isHighlighted -> DotMatrixBright
                                    isCheapest -> CrispWhite.copy(alpha = 0.85f)
                                    r >= activeRows - 2 -> DotMatrixMid
                                    else -> DotMatrixDim
                                }
                                drawCircle(color, if (isHighlighted) dotRadius * 1.08f else dotRadius, Offset(cx, cy))
                            }
                        }
                        if (trendPoints.size > 1) {
                            val path = Path().apply {
                                moveTo(trendPoints.first().x, trendPoints.first().y)
                                for (i in 1 until trendPoints.size) {
                                    val prev = trendPoints[i - 1]
                                    val curr = trendPoints[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                                }
                            }
                            drawPath(path, Color(0x99FFFFFF), style = Stroke(2.2f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)))
                            val activePt = trendPoints[selectedIndex]
                            drawCircle(AmoledBlack, 7.5f, activePt)
                            drawCircle(CrispWhite, 5f, activePt)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        forecast.forEachIndexed { idx, pt ->
                            val showLabel = idx == 0 || idx == selectedIndex || idx == forecast.lastIndex || idx == 6
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (showLabel) {
                                    Text(
                                        text = pt.dayLabel.substringBefore(" "),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                                        color = if (idx == selectedIndex) CrispWhite else TextTertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AirlineOfferCard(
    offer: FlightOffer,
    liveOffset: Int,
    currency: CurrencyOption,
    tripTypeLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val liveFare = (offer.priceInr + liveOffset / 2).coerceAtLeast(1500)
    TactileCard(
        modifier = modifier.fillMaxWidth().testTag("offer_card_${offer.id}"),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 20.dp,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${offer.airlineName} • ${offer.flightNumber}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "${offer.originIata} → ${offer.destinationIata}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SilverSecondary)
                        Text(
                            text = "• ${offer.stopsText} • ${offer.durationText}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = if (offer.isDirect) StatusPositive.copy(alpha = 0.9f) else SilverSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!offer.isDirect && offer.stopPathLabel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = offer.stopPathLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp,
                            color = CrispWhite.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                AirlineLogoBadge(code = offer.airlineCode, size = 44.dp)
            }
            MonochromeDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = offer.departTime, fontFamily = DotMatrixFontFamily, fontSize = 20.sp, color = CrispWhite)
                    Text(text = "—", color = TextTertiary)
                    Text(text = offer.arrivalTime + if (offer.nextDayOffset > 0) "+${offer.nextDayOffset}" else "", fontFamily = DotMatrixFontFamily, fontSize = 20.sp, color = CrispWhite)
                    if (offer.badgeText != null) StatusPill(text = offer.badgeText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    AnimatedContent(
                        targetState = CurrencyFormat.formatAmount(liveFare, currency),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "offer_price_anim",
                    ) { str ->
                        Text(text = str, fontFamily = DotMatrixFontFamily, fontSize = 21.sp, color = CrispWhite)
                    }
                    Text(text = "$tripTypeLabel • ${offer.seatsLeft} left", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                }
            }
        }
    }
}
