package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingFlat
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyOption
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.PriceInsightsData
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextTertiary
import com.example.util.CurrencyFormat
import kotlin.math.roundToInt

/**
 * Google Flights–style price insights range bar rendered under booking partner links
 * inside the flight detail sheet, showing Lowest / Typical / Highest fares and whether
 * now is the best time to book or too expensive.
 */
@Composable
fun AirlinePriceInsightBar(
    offer: FlightOffer,
    forecast: List<FarePoint>,
    allOffers: List<FlightOffer>,
    currency: CurrencyOption,
    liveInsights: PriceInsightsData? = null,
    modifier: Modifier = Modifier,
) {
    val minRouteFare = minOf(
        forecast.minOfOrNull { it.priceInr } ?: offer.priceInr,
        allOffers.minOfOrNull { it.priceInr } ?: offer.priceInr,
        offer.priceInr,
    )
    val maxRouteFare = maxOf(
        forecast.maxOfOrNull { it.priceInr } ?: (offer.priceInr * 1.35).roundToInt(),
        allOffers.maxOfOrNull { it.priceInr } ?: (offer.priceInr * 1.35).roundToInt(),
        offer.priceInr,
    )
    val bestForecastDay = forecast.minByOrNull { it.priceInr }

    val lowInr: Int
    val typicalLowInr: Int
    val typicalHighInr: Int
    val highInr: Int
    if (liveInsights != null) {
        lowInr = minOf(liveInsights.lowestPriceInr, offer.priceInr, liveInsights.typicalLowInr).coerceAtLeast(1500)
        typicalLowInr = liveInsights.typicalLowInr.coerceAtLeast(lowInr)
        typicalHighInr = liveInsights.typicalHighInr.coerceAtLeast(typicalLowInr + 500)
        highInr = maxOf((typicalHighInr * 1.25).roundToInt(), offer.priceInr)
    } else {
        lowInr = (minRouteFare * 0.94).roundToInt().coerceAtLeast(2200)
        val rawHigh = (maxRouteFare * 1.12).roundToInt()
        highInr = rawHigh.coerceAtLeast((lowInr * 1.36).roundToInt())
        val calcSpan = (highInr - lowInr).coerceAtLeast(1000)
        typicalLowInr = (lowInr + calcSpan * 0.30f).roundToInt()
        typicalHighInr = (lowInr + calcSpan * 0.68f).roundToInt()
    }
    val span = (highInr - lowInr).coerceAtLeast(1000)
    val fraction = ((offer.priceInr - lowInr).toFloat() / span.toFloat()).coerceIn(0.03f, 0.97f)

    val (verdictBadge, headline, verdictColor, verdictIcon) = when {
        offer.priceInr <= typicalLowInr || (liveInsights?.priceLevel == "low" && offer.priceInr <= typicalHighInr) -> Quad(
            "BEST TIME TO BOOK",
            "Prices are LOW for ${offer.airlineName} — great time to book now.",
            StatusPositive,
            Icons.Rounded.TrendingDown,
        )
        offer.priceInr <= typicalHighInr -> Quad(
            "TYPICAL • FAIR",
            "Prices are in the normal range for this route — good to book or watch.",
            StatusWarning,
            Icons.Rounded.TrendingFlat,
        )
        else -> Quad(
            "TOO EXPENSIVE • WAIT",
            "Not a good time to book — fare is high compared to typical prices.",
            StatusDelay,
            Icons.Rounded.TrendingUp,
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("airline_price_insight_bar"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = verdictIcon,
                    contentDescription = null,
                    tint = verdictColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "PRICE INSIGHTS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = CrispWhite,
                    maxLines = 1,
                )
            }
            StatusPill(text = verdictBadge, accentColor = verdictColor)
        }

        // Plain-English verdict
        Text(
            text = headline,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = SilverSecondary,
        )

        // Google Flights style 3-zone range bar with live current-fare pin
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val barWidth = maxWidth
            val pinWidth = 14.dp
            val labelWidth = 96.dp
            val pinX = ((barWidth - pinWidth) * fraction).coerceIn(0.dp, barWidth - pinWidth)
            val labelX = ((barWidth * fraction) - (labelWidth / 2))
                .coerceIn(0.dp, (barWidth - labelWidth).coerceAtLeast(0.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                // Floating "NOW" callout pill
                Box(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                    Box(
                        modifier = Modifier
                            .offset(x = labelX)
                            .widthIn(min = 64.dp, max = labelWidth)
                            .clip(RoundedCornerShape(50))
                            .background(verdictColor)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = CurrencyFormat.formatAmount(offer.priceInr, currency),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmoledBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Segmented track + pin
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.32f)
                                .height(8.dp)
                                .background(StatusPositive),
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.36f)
                                .height(8.dp)
                                .background(StatusWarning),
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.32f)
                                .height(8.dp)
                                .background(StatusDelay),
                        )
                    }
                    // Current fare pin
                    Box(
                        modifier = Modifier
                            .offset(x = pinX)
                            .size(pinWidth)
                            .clip(CircleShape)
                            .background(CrispWhite)
                            .border(2.5.dp, AmoledBlack, CircleShape),
                    )
                }
            }
        }

        // Lowest / Typical / Highest breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "LOWEST",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = StatusPositive,
                )
                Text(
                    text = CurrencyFormat.formatAmount(lowInr, currency),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrispWhite,
                )
                Text(
                    text = bestForecastDay?.let { "Best: ${it.dayLabel}" } ?: "Best time",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    color = TextTertiary,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TYPICAL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = StatusWarning,
                )
                Text(
                    text = "${CurrencyFormat.formatAmount(typicalLowInr, currency)}–${CurrencyFormat.formatAmount(typicalHighInr, currency)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CrispWhite,
                    maxLines = 1,
                )
                Text(
                    text = "Fair / normal",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    color = TextTertiary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "HIGHEST",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = StatusDelay,
                )
                Text(
                    text = CurrencyFormat.formatAmount(highInr, currency),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrispWhite,
                )
                Text(
                    text = "Too expensive",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    color = TextTertiary,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
