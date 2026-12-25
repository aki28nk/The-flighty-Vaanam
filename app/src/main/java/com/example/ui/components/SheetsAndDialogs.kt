package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AlertPreferences
import com.example.data.model.CabinClass
import com.example.data.model.CurrencyUnit
import com.example.data.model.DataSourceStatus
import com.example.data.model.FlightOffer
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.util.CurrencyFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: AlertPreferences,
    dataSourceStatus: DataSourceStatus,
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(BorderStrong),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "SETTINGS",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = TextTertiary,
                    )
                    Text(
                        text = "Vaanam Preferences",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = SilverSecondary,
                    )
                }
            }

            // Currency switcher
            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "Display Currency", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Shown across forecasts & alerts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSecondary,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AmoledBlack)
                            .padding(3.dp),
                    ) {
                        CurrencyUnit.entries.forEach { unit ->
                            val active = unit == preferences.currency
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) CrispWhite else AmoledBlack)
                                    .clickable {
                                        onUpdatePreferences { it.copy(currency = unit) }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = "${unit.symbol} ${unit.code}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) AmoledBlack else SilverSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Read-only data feed diagnostics (no API key entry UI)
            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(StatusPositive),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DATA FEED STATUS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CrispWhite,
                        )
                    }
                    StatusDiagRow("Positions & Radar", if (dataSourceStatus.isLivePositionsConfigured) "Live API Active" else "Mock Telemetry")
                    StatusDiagRow("14-Day Fare Engine", if (dataSourceStatus.isLiveFaresConfigured) "Live API Active" else "Mock Forecast")
                    StatusDiagRow("Airport Lookup", "Global IATA Catalog")
                    StatusDiagRow("Radar Basemap", "Flat 2D Vector Dark")
                }
            }
        }
    }
}

@Composable
private fun StatusDiagRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = CrispWhite,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerSheet(
    title: String,
    choices: List<Pair<String, String>>,
    selectedShortLabel: String,
    onSelect: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = title,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = SilverSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(choices) { (shortLabel, fullLabel) ->
                    val selected = shortLabel == selectedShortLabel
                    TactileCard(
                        backgroundColor = if (selected) CrispWhite else SurfaceElevated,
                        borderColor = if (selected) CrispWhite else BorderHairline,
                        cornerRadius = 14.dp,
                        onClick = {
                            onSelect(shortLabel, fullLabel)
                            onDismiss()
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = fullLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) AmoledBlack else CrispWhite,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = AmoledBlack,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = shortLabel,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = TextTertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengersClassSheet(
    passengers: Int,
    cabinClass: CabinClass,
    onPassengersChange: (Int) -> Unit,
    onCabinChange: (CabinClass) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "PASSENGERS & CABIN",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = SilverSecondary,
            )

            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "Adults", style = MaterialTheme.typography.titleMedium)
                        Text(text = "12+ years", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = { onPassengersChange(passengers - 1) },
                            enabled = passengers > 1,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SurfaceSubtle,
                                border = BorderStroke(1.dp, BorderStrong),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease passengers", tint = if (passengers > 1) CrispWhite else TextTertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Text(
                            text = passengers.toString(),
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 24.sp,
                            color = CrispWhite,
                        )
                        IconButton(
                            onClick = { onPassengersChange(passengers + 1) },
                            enabled = passengers < 9,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CrispWhite,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase passengers", tint = AmoledBlack, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CABIN CLASS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = TextTertiary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CabinClass.entries.forEach { cabin ->
                        val selected = cabin == cabinClass
                        TactileCard(
                            modifier = Modifier.weight(1f),
                            backgroundColor = if (selected) CrispWhite else SurfaceElevated,
                            borderColor = if (selected) CrispWhite else BorderHairline,
                            cornerRadius = 14.dp,
                            onClick = { onCabinChange(cabin) },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cabin.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) AmoledBlack else CrispWhite,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrispWhite,
                    contentColor = AmoledBlack,
                ),
            ) {
                Text(
                    text = "APPLY",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightOfferDetailSheet(
    offer: FlightOffer,
    currency: CurrencyUnit,
    onTrackLive: () -> Unit,
    onWatchRoute: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "${offer.airlineName} • ${offer.flightNumber}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 1.1.sp,
                        color = SilverSecondary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormat.format(offer.priceInr, currency),
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 30.sp,
                        color = CrispWhite,
                    )
                }
                AirlineLogoBadge(code = offer.airlineCode, size = 50.dp)
            }

            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InlineRouteConnector(offer.originIata, offer.destinationIata, compact = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(offer.departTime, style = MaterialTheme.typography.titleLarge)
                            Text("Departure", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(offer.durationText, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = CrispWhite)
                            Text(offer.stopsText, style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = offer.arrivalTime + if (offer.nextDayOffset > 0) " +${offer.nextDayOffset}" else "",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text("Arrival", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                    }
                    MonochromeDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Aircraft: ${offer.aircraft}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SilverSecondary)
                        Text("${offer.seatsLeft} seats left at fare", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = CrispWhite)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = {
                            onWatchRoute()
                            onDismiss()
                        }),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderStrong),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "SET ALERT",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            color = CrispWhite,
                        )
                    }
                }
                Button(
                    onClick = onTrackLive,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                ) {
                    Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TRACK LIVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                    )
                }
            }
        }
    }
}
