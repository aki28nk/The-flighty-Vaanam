package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlightOffer
import com.example.data.model.TripLeg
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.TextTertiary

/**
 * Displays an automatic step-by-step multi-stop trip plan card above search results.
 */
@Composable
fun AutoTripPlanCard(
    offer: FlightOffer,
    isExpeditionRoute: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        isExpeditionRoute -> StatusWarning
        offer.isDirect -> StatusPositive
        else -> CrispWhite
    }
    val subtitle = when {
        isExpeditionRoute -> "No direct commercial flights • Expedition gateway stopover required"
        offer.isDirect -> "Nonstop service available • Fastest single-leg plan"
        else -> "No direct flights • Automatic multi-stop plan from origin to destination"
    }

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("auto_trip_plan_card"),
        backgroundColor = SurfaceMatte,
        borderColor = if (isExpeditionRoute) StatusWarning.copy(alpha = 0.55f) else BorderStrong,
        cornerRadius = 20.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isExpeditionRoute) Icons.Rounded.WarningAmber else Icons.Rounded.AltRoute,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "AUTO TRIP PLAN",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = CrispWhite,
                    )
                }
                StatusPill(
                    text = if (isExpeditionRoute) "EXPEDITION GATEWAY" else offer.stopsText.uppercase(),
                    accentColor = accent,
                )
            }

            if (offer.stopPathLabel.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = offer.stopPathLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = SilverSecondary,
            )

            if (offer.legs.isNotEmpty()) {
                MonochromeDivider()
                TripPlanTimeline(legs = offer.legs)
            }
        }
    }
}

/**
 * Vertical timeline showing each leg, carrier/mode, duration, and transit layover.
 */
@Composable
fun TripPlanTimeline(
    legs: List<TripLeg>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        legs.forEachIndexed { index, leg ->
            val isLast = index == legs.lastIndex
            val nodeColor = if (leg.isExpeditionOrCharter) StatusWarning else CrispWhite
            val lineColor = if (leg.isExpeditionOrCharter) StatusWarning.copy(alpha = 0.45f) else BorderStrong

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Timeline rail
                Column(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(nodeColor),
                    )
                    if (!isLast || leg.layoverText != null) {
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .weight(1f)
                                .padding(vertical = 3.dp)
                                .background(lineColor),
                        )
                    }
                }

                // Leg content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 2.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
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
                                imageVector = if (leg.isExpeditionOrCharter) Icons.Rounded.WarningAmber else Icons.Rounded.Flight,
                                contentDescription = null,
                                tint = nodeColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${leg.fromIata} → ${leg.toIata}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = nodeColor,
                            )
                            Text(
                                text = "• ${leg.label}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = SilverSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = leg.durationText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (leg.isExpeditionOrCharter) StatusWarning else CrispWhite,
                        )
                    }

                    Text(
                        text = leg.carrierOrMode,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = if (leg.isExpeditionOrCharter) StatusWarning.copy(alpha = 0.9f) else TextTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (leg.layoverText != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceElevated)
                                .border(1.dp, BorderHairline, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = leg.layoverText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                color = SilverSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
