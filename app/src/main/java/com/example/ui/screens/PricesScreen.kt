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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.components.AirlineLogoBadge
import com.example.ui.components.MonochromeDivider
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
import kotlin.math.roundToInt

@Composable
fun PricesScreen(
    state: VaanamUiState,
    onSelectForecastDay: (Int) -> Unit,
    onOfferClick: (FlightOffer) -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onToggleWatchRoute: () -> Unit,
    onEditSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = state.activeCurrency
    val forecast = state.forecast
    val selectedDay = forecast.getOrNull(state.selectedForecastIndex)
    val cheapestDay = forecast.minByOrNull { it.priceInr }
    val baseCurrentFare = state.offers.minOfOrNull { it.priceInr } ?: selectedDay?.priceInr ?: 48200
    val liveCurrentFare = (baseCurrentFare + state.livePriceTickOffset).coerceAtLeast(4200)
    var directOnly by remember { mutableStateOf(false) }

    val displayedOffers = remember(state.offers, directOnly) {
        if (directOnly) state.offers.filter { it.isDirect } else state.offers
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header with All-Currencies picker button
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
                            text = (if (state.isLiveFxSynced) "LIVE FX" else "LIVE FARE") +
                                " • ${state.searchQuery.cabinClass.label} • ${state.searchQuery.passengers} Pax",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = SilverSecondary,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenCurrencyPicker,
                        modifier = Modifier.testTag("currency_picker_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceElevated)
                                .border(1.dp, BorderStrong, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "${currency.code} ▾",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                    }
                    IconButton(onClick = onEditSearch, modifier = Modifier.testTag("edit_search_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Modify route search",
                            tint = SilverSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Top Summary Card with animated live converted price
        item {
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 22.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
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
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AnimatedContent(
                                    targetState = CurrencyFormat.formatAmount(liveCurrentFare, currency),
                                    transitionSpec = {
                                        (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                            (slideOutVertically { -it / 2 } + fadeOut())
                                    },
                                    label = "live_fare_anim",
                                ) { priceStr ->
                                    Text(
                                        text = priceStr,
                                        fontFamily = DotMatrixFontFamily,
                                        fontSize = 32.sp,
                                        letterSpacing = 0.6.sp,
                                        color = CrispWhite,
                                        maxLines = 1,
                                    )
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
                        IconButton(onClick = onToggleWatchRoute, modifier = Modifier.testTag("watch_route_button")) {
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
                                    contentDescription = "Toggle price alert for this route",
                                    tint = if (state.isCurrentRouteWatched) AmoledBlack else CrispWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceSubtle)
                            .border(1.dp, BorderStrong, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (selectedDay?.isCheapest == true || liveCurrentFare <= 49000) {
                                "LOWEST IN 30 DAYS - BOOK NOW"
                            } else {
                                "TYPICAL FARE • MONITOR 14-DAY DIP"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = CrispWhite,
                        )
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
                    onSelectDay = onSelectForecastDay,
                )
            }
        }

        // Section Header + Direct Filter Chip
        item {
            SectionHeaderLabel(
                text = "AIRLINE BREAKDOWN (${displayedOffers.size})",
                trailing = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (directOnly) CrispWhite else SurfaceElevated)
                            .border(1.dp, if (directOnly) CrispWhite else BorderStrong, RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = CrispWhite.copy(alpha = 0.14f)),
                                onClick = { directOnly = !directOnly },
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                            .testTag("direct_filter_chip"),
                    ) {
                        Text(
                            text = if (directOnly) "DIRECT ✓" else "DIRECT ONLY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = if (directOnly) AmoledBlack else SilverSecondary,
                        )
                    }
                },
            )
        }

        // Airline Offer Cards
        items(displayedOffers, key = { it.id }) { offer ->
            AirlineOfferCard(
                offer = offer,
                liveOffset = state.livePriceTickOffset,
                currency = currency,
                onClick = { onOfferClick(offer) },
            )
        }

        if (displayedOffers.isEmpty()) {
            item {
                TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("No direct flights found", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Tap 'DIRECT ✓' above to view connecting options.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSecondary,
                        )
                    }
                }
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
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 22.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.forecast_title),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    color = TextTertiary,
                )
                Text(
                    text = "TAP BAR",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.0.sp,
                    color = SilverSecondary,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val chartW = maxWidth
                val barCount = forecast.size
                val slotW = chartW / barCount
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
                                    val idx = ((offset.x / size.width) * forecast.size)
                                        .toInt()
                                        .coerceIn(0, forecast.lastIndex)
                                    onSelectDay(idx)
                                }
                            }
                            .testTag("forecast_dot_matrix_chart"),
                    ) {
                        val n = forecast.size
                        val slotPx = size.width / n
                        val dotRows = 12
                        val dotSpacingY = (size.height - 10f) / dotRows
                        val dotRadius = (slotPx * 0.23f).coerceIn(3.5f, 6.2f)
                        val trendPoints = mutableListOf<Offset>()

                        drawLine(
                            color = BorderHairline,
                            start = Offset(0f, size.height - 1f),
                            end = Offset(size.width, size.height - 1f),
                            strokeWidth = 1.5f,
                        )

                        forecast.forEachIndexed { idx, pt ->
                            val norm = ((pt.priceInr - minPrice).toFloat() / (maxPrice - minPrice).toFloat()).coerceIn(0f, 1f)
                            val activeRows = (3 + (norm * (dotRows - 3)).roundToInt()).coerceIn(3, dotRows)
                            val cx = slotPx * (idx + 0.5f)
                            val isHighlighted = idx == selectedIndex
                            val isCheapest = pt.isCheapest

                            val topDotY = size.height - 4f - (activeRows - 1) * dotSpacingY - dotSpacingY * 0.4f
                            trendPoints.add(Offset(cx, topDotY))

                            for (r in 0 until activeRows) {
                                val cy = size.height - 8f - r * dotSpacingY
                                val color = when {
                                    isHighlighted -> DotMatrixBright
                                    isCheapest -> CrispWhite.copy(alpha = 0.85f)
                                    r >= activeRows - 2 -> DotMatrixMid
                                    else -> DotMatrixDim
                                }
                                drawCircle(
                                    color = color,
                                    radius = if (isHighlighted) dotRadius * 1.08f else dotRadius,
                                    center = Offset(cx, cy),
                                )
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
                            drawPath(
                                path = path,
                                color = Color(0x99FFFFFF),
                                style = Stroke(
                                    width = 2.2f,
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
                                ),
                            )
                            val activePt = trendPoints[selectedIndex]
                            drawCircle(color = AmoledBlack, radius = 7.5f, center = activePt)
                            drawCircle(color = CrispWhite, radius = 5f, center = activePt)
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
                                        maxLines = 1,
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
    onClick: () -> Unit,
) {
    val liveFare = (offer.priceInr + liveOffset / 2).coerceAtLeast(4200)
    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offer_card_${offer.id}"),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 20.dp,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                }
                Spacer(modifier = Modifier.width(10.dp))
                AirlineLogoBadge(code = offer.airlineCode, size = 44.dp)
            }

            MonochromeDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = offer.departTime, fontFamily = DotMatrixFontFamily, fontSize = 20.sp, color = CrispWhite)
                    Text(text = "—", color = TextTertiary)
                    Text(
                        text = offer.arrivalTime + if (offer.nextDayOffset > 0) "+${offer.nextDayOffset}" else "",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 20.sp,
                        color = CrispWhite,
                    )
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
                    Text(
                        text = "Per Adult • ${offer.seatsLeft} left",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = TextTertiary,
                    )
                }
            }
        }
    }
}
