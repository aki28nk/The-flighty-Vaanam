package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveFlight
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.TextTertiary
import com.example.util.rememberVaanamHaptics

private enum class LiveFlightFilter(val label: String) {
    ALL("ALL"),
    ON_TIME("ON TIME"),
    DELAYED("DELAYED"),
    INDIA("INDIA"),
}

/**
 * Full searchable picker allowing users to choose any live flight to focus on the radar map
 * and refresh with a fresh live batch of flights.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveFlightPickerSheet(
    flights: List<LiveFlight>,
    selectedFlightId: String?,
    lastRefreshedLabel: String,
    onSelectFlight: (LiveFlight) -> Unit,
    onRefreshFlights: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(LiveFlightFilter.ALL) }

    val filtered = remember(flights, query, activeFilter) {
        val q = query.trim().lowercase()
        flights.filter { f ->
            val matchesFilter = when (activeFilter) {
                LiveFlightFilter.ALL -> true
                LiveFlightFilter.ON_TIME -> !f.isDelayed
                LiveFlightFilter.DELAYED -> f.isDelayed
                LiveFlightFilter.INDIA -> f.origin.countryCode == "IN" || f.destination.countryCode == "IN"
            }
            val matchesQuery = q.isEmpty() ||
                f.flightNumber.lowercase().contains(q) ||
                f.airlineName.lowercase().contains(q) ||
                f.origin.iata.lowercase().contains(q) ||
                f.destination.iata.lowercase().contains(q) ||
                f.origin.city.lowercase().contains(q) ||
                f.destination.city.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE RADAR • ${flights.size} ACTIVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp,
                        color = StatusPositive,
                    )
                    Text(
                        text = "Choose Flight to Track",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                    )
                    Text(
                        text = "Updated $lastRefreshedLabel",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        color = TextTertiary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderStrong),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.confirm()
                                onRefreshFlights()
                            }
                            .testTag("flight_picker_refresh_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Load fresh flights",
                                tint = CrispWhite,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "FRESH",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SilverSecondary)
                    }
                }
            }

            // Search box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AmoledBlack,
                border = BorderStroke(1.dp, BorderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search flight #, airline, city, or IATA...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextTertiary,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(CrispWhite),
                            textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 14.sp, color = CrispWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_flight_picker_search"),
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = SilverSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiveFlightFilter.entries.forEach { filter ->
                    val active = activeFilter == filter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) CrispWhite else SurfaceElevated,
                        border = BorderStroke(1.dp, if (active) CrispWhite else BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.tick()
                                activeFilter = filter
                            }
                            .testTag("live_filter_${filter.name.lowercase()}"),
                    ) {
                        Text(
                            text = filter.label,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) AmoledBlack else SilverSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // Scrollable flights list
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { it.id }) { flight ->
                    val selected = flight.id == selectedFlightId
                    TactileCard(
                        backgroundColor = if (selected) CrispWhite else SurfaceElevated,
                        borderColor = if (selected) CrispWhite else BorderHairline,
                        cornerRadius = 14.dp,
                        onClick = {
                            haptics.tap()
                            onSelectFlight(flight)
                        },
                        modifier = Modifier.testTag("live_picker_item_${flight.id}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Flight,
                                        contentDescription = null,
                                        tint = if (selected) AmoledBlack else CrispWhite,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${flight.flightNumber} • ${flight.airlineName}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) AmoledBlack else CrispWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                StatusPill(
                                    text = if (flight.isDelayed) "DELAY +${flight.delayMinutes}M" else "ON TIME",
                                    accentColor = if (flight.isDelayed) StatusDelay else StatusPositive,
                                    filledWhite = false,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${flight.origin.iata} (${flight.origin.city}) → ${flight.destination.iata} (${flight.destination.city})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = if (selected) AmoledBlack.copy(alpha = 0.78f) else SilverSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ETA ${flight.etaText}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) AmoledBlack else CrispWhite,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${flight.aircraft} • ${"%,d".format(flight.altitudeFt)} FT • ${flight.speedKts} KTS",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    color = if (selected) AmoledBlack.copy(alpha = 0.65f) else TextTertiary,
                                )
                                Text(
                                    text = "${(flight.progress * 100).toInt()}% EN ROUTE",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) AmoledBlack.copy(alpha = 0.7f) else SilverSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
