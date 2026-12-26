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
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlightOffer
import com.example.data.model.TransportMode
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

private val RailAccent = Color(0xFF64B5F6)

private fun TransportMode.icon(): ImageVector = when (this) {
    TransportMode.FLIGHT -> Icons.Rounded.Flight
    TransportMode.SHIP -> Icons.Rounded.DirectionsBoat
    TransportMode.FERRY -> Icons.Rounded.DirectionsBoat
    TransportMode.RAIL -> Icons.Rounded.Train
    TransportMode.ROAD -> Icons.Rounded.DirectionsBus
}

private fun TransportMode.accentColor(): Color = when (this) {
    TransportMode.FLIGHT -> CrispWhite
    TransportMode.SHIP -> StatusWarning
    TransportMode.FERRY -> StatusWarning
    TransportMode.RAIL -> RailAccent
    TransportMode.ROAD -> StatusPositive
}

/**
 * Displays the multi-modal availability status banner when direct/commercial flights
 * cannot land at the destination (Antarctica, microstates, or remote islands).
 */
@Composable
fun MultiModalStatusBanner(
    message: String,
    modeSummary: String,
    accentMode: TransportMode,
    modifier: Modifier = Modifier,
) {
    val accent = accentMode.accentColor()
    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multimodal_status_banner"),
        backgroundColor = accent.copy(alpha = 0.09f),
        borderColor = accent.copy(alpha = 0.45f),
        cornerRadius = 16.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = accentMode.icon(),
                    contentDescription = modeSummary,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "MULTI-MODAL ROUTE • FLIGHT + ${accentMode.badge}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = accent,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp),
                    color = CrispWhite.copy(alpha = 0.92f),
                )
            }
        }
    }
}

/**
 * Displays a brief "Traveler Notes" block covering seasonal windows, separate operator
 * booking, and transit visa requirements for non-flight legs.
 */
@Composable
fun TravelerNotesCard(
    notes: List<String>,
    accentMode: TransportMode,
    modifier: Modifier = Modifier,
) {
    if (notes.isEmpty()) return
    val accent = accentMode.accentColor()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("traveler_notes_card"),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "TRAVELER NOTES",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = CrispWhite,
            )
        }
        notes.forEach { note ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                    color = SilverSecondary,
                )
            }
        }
    }
}

/**
 * Displays an automatic step-by-step multi-stop or multi-modal trip plan card above search results.
 */
@Composable
fun AutoTripPlanCard(
    offer: FlightOffer,
    isExpeditionRoute: Boolean,
    modifier: Modifier = Modifier,
) {
    val mm = offer.multiModalInfo
    val accent = when {
        mm != null -> mm.primaryNonFlightMode.accentColor()
        isExpeditionRoute -> StatusWarning
        offer.isDirect -> StatusPositive
        else -> CrispWhite
    }
    val subtitle = when {
        mm != null -> "Flight(s) to ${mm.gatewayCity} (${mm.gatewayIata}) + ${mm.primaryNonFlightMode.label}"
        isExpeditionRoute -> "No direct commercial flights • Expedition gateway stopover required"
        offer.isDirect -> "Nonstop service available • Fastest single-leg plan"
        else -> "No direct flights • Automatic multi-stop plan from origin to destination"
    }

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("auto_trip_plan_card"),
        backgroundColor = SurfaceMatte,
        borderColor = if (mm != null || isExpeditionRoute) accent.copy(alpha = 0.50f) else BorderStrong,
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
                        imageVector = mm?.primaryNonFlightMode?.icon()
                            ?: if (isExpeditionRoute) Icons.Rounded.WarningAmber else Icons.Rounded.AltRoute,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (mm != null) "MULTI-MODAL PLAN" else "AUTO TRIP PLAN",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = CrispWhite,
                    )
                }
                StatusPill(
                    text = if (mm != null) "FLIGHT + ${mm.primaryNonFlightMode.badge}"
                    else if (isExpeditionRoute) "EXPEDITION GATEWAY"
                    else offer.stopsText.uppercase(),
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

            if (mm != null && mm.travelerNotes.isNotEmpty()) {
                TravelerNotesCard(
                    notes = mm.travelerNotes,
                    accentMode = mm.primaryNonFlightMode,
                )
            }
        }
    }
}

/**
 * Vertical timeline showing each leg with distinct icons for Flight vs Ship / Ferry / Rail / Road,
 * plus an unmistakable mode-switch pill whenever the journey transitions transport modes.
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
            val prevMode = legs.getOrNull(index - 1)?.transportMode
            val modeSwitched = prevMode != null && prevMode != leg.transportMode
            val isLast = index == legs.lastIndex
            val mode = leg.transportMode
            val nodeColor = mode.accentColor()
            val lineColor = nodeColor.copy(alpha = 0.40f)

            if (modeSwitched) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(nodeColor.copy(alpha = 0.14f))
                            .border(1.dp, nodeColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = nodeColor,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "MODE SWITCH • ${prevMode.badge} → ${mode.badge}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = nodeColor,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(BorderHairline),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Timeline rail with distinct transport mode icon badge
                Column(
                    modifier = Modifier
                        .width(26.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(nodeColor.copy(alpha = 0.15f))
                            .border(1.dp, nodeColor.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = mode.icon(),
                            contentDescription = mode.label,
                            tint = nodeColor,
                            modifier = Modifier.size(13.dp),
                        )
                    }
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

                // Leg details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 2.dp else 14.dp),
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
                            Text(
                                text = "${leg.fromIata} → ${leg.toIata}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = nodeColor,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(nodeColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = mode.badge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = nodeColor,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = leg.durationText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = nodeColor,
                            maxLines = 1,
                        )
                    }

                    Text(
                        text = leg.label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Medium),
                        color = CrispWhite.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = leg.carrierOrMode,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = if (mode != TransportMode.FLIGHT) nodeColor.copy(alpha = 0.88f) else TextTertiary,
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
