package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AlertKind
import com.example.data.model.AlertPreferences
import com.example.data.model.CurrencyOption
import com.example.data.model.DepartureAvailability
import com.example.data.model.FlightAlert
import com.example.data.model.GitHubSyncState
import com.example.data.model.NearbyFlightInfo
import com.example.data.model.WatchedRoute
import com.example.ui.components.AirlineLogoBadge
import com.example.ui.components.InlineRouteConnector
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.RouteProgressTrack
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.components.TactileSwitch
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.CurrencyFormat

@Composable
fun AlertsScreen(
    state: VaanamUiState,
    onTrackLiveFlight: (String) -> Unit,
    onMarkAlertRead: (String) -> Unit,
    onDismissAlert: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onToggleWatchedRoute: (String) -> Unit,
    onOpenWatchedForecast: (WatchedRoute) -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onCheckGitHubSync: () -> Unit,
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFlight = state.selectedFlight ?: state.liveFlights.firstOrNull()
    val currency = state.activeCurrency
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onLocationPermissionResult(granted)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.alerts_title),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = "${state.unreadAlertsCount} unread • ${state.watchedRoutes.count { it.isWatching }} watching • ${currency.code}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                }
                if (state.unreadAlertsCount > 0) {
                    IconButton(onClick = onMarkAllRead, modifier = Modifier.testTag("mark_all_read_button")) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all alerts as read", tint = CrispWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Active Live Activity Card
        if (activeFlight != null) {
            item {
                TactileCard(
                    modifier = Modifier.fillMaxWidth().testTag("live_activity_card"),
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 24.dp,
                    onClick = { onTrackLiveFlight(activeFlight.flightNumber) },
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (activeFlight.isDelayed) StatusDelay else StatusPositive),
                                )
                                Text(
                                    text = "LIVE ACTIVITY • ${activeFlight.flightNumber}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp,
                                    color = CrispWhite,
                                )
                            }
                            StatusPill(
                                text = activeFlight.statusText,
                                accentColor = if (activeFlight.isDelayed) StatusDelay else StatusPositive,
                            )
                        }
                        Text(
                            text = activeFlight.remainingCountdown,
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.2.sp,
                            color = CrispWhite,
                        )
                        InlineRouteConnector(activeFlight.origin.iata, activeFlight.destination.iata)
                        RouteProgressTrack(progress = activeFlight.progress)
                        MonochromeDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "${activeFlight.terminal} • ${activeFlight.gate}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite,
                                )
                                Text(
                                    text = "Baggage ${activeFlight.baggageBelt} • ETA ${activeFlight.etaText}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = SilverSecondary,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(CrispWhite)
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Icon(Icons.Rounded.Radar, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(14.dp))
                                Text("RADAR", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }
            }
        }

        // Location-Based Nearby Live Flights Section
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(
                text = stringResource(R.string.section_nearby_sky),
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (state.locationState.hasPermission) SurfaceElevated else CrispWhite)
                            .border(1.dp, if (state.locationState.hasPermission) BorderStrong else CrispWhite, RoundedCornerShape(50))
                            .clickable {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("enable_location_button"),
                    ) {
                        Icon(
                            imageVector = if (state.locationState.hasPermission) Icons.Rounded.LocationOn else Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = if (state.locationState.hasPermission) StatusPositive else AmoledBlack,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = if (state.locationState.hasPermission) "GPS REFRESH" else "ENABLE GPS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.locationState.hasPermission) CrispWhite else AmoledBlack,
                        )
                    }
                },
            )
        }

        item {
            TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 20.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(7.dp).clip(CircleShape)
                                    .background(if (state.locationState.hasPermission) StatusPositive else SilverSecondary),
                            )
                            Text(
                                text = state.locationState.sourceLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = SilverSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (state.locationState.isLocating) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = CrispWhite)
                        }
                    }

                    state.nearbyFlights.forEachIndexed { idx, nearby ->
                        NearbyFlightRow(
                            info = nearby,
                            onClick = { onTrackLiveFlight(nearby.flight.flightNumber) },
                        )
                        if (idx < state.nearbyFlights.lastIndex) {
                            MonochromeDivider()
                        }
                    }
                }
            }
        }

        // Local Departure Flight Availability
        state.locationState.nearestAirport?.let { nearest ->
            item {
                Spacer(modifier = Modifier.height(2.dp))
                SectionHeaderLabel(text = "${stringResource(R.string.section_availability)} • ${nearest.iata}")
            }
            items(state.departureAvailability, key = { "${nearest.iata}_${it.flightNumber}_${it.destinationIata}" }) { dep ->
                AvailabilityCard(
                    originIata = nearest.iata,
                    item = dep,
                    currency = currency,
                    onClick = { onTrackLiveFlight(dep.flightNumber) },
                )
            }
        }

        // Price Drop & Delay Alerts Section
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_price_drops))
        }

        if (state.alerts.isEmpty()) {
            item {
                TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("All caught up", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Price drops and delay notifications appear here.", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                    }
                }
            }
        } else {
            items(state.alerts, key = { it.id }) { alert ->
                AlertNotificationCard(
                    alert = alert,
                    onClick = {
                        onMarkAlertRead(alert.id)
                        if (alert.kind == AlertKind.DELAY || alert.kind == AlertKind.GATE_CHANGE) {
                            alert.flightNumber?.let(onTrackLiveFlight)
                        } else {
                            state.watchedRoutes.firstOrNull {
                                it.originIata == alert.originIata && it.destinationIata == alert.destinationIata
                            }?.let(onOpenWatchedForecast)
                        }
                    },
                    onDismiss = { onDismissAlert(alert.id) },
                )
            }
        }

        // Watched Flights Section
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_watched_flights))
        }

        items(state.watchedRoutes, key = { it.id }) { route ->
            WatchedRouteCard(
                route = route,
                currency = currency,
                onToggleWatch = { onToggleWatchedRoute(route.id) },
                onClick = { onOpenWatchedForecast(route) },
            )
        }

        // GitHub Release Sync Card
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_github_sync))
        }

        item {
            val sync = state.gitHubSync
            val syncColor = when (sync.state) {
                GitHubSyncState.SYNCED -> StatusPositive
                GitHubSyncState.UPDATE_AVAILABLE -> StatusWarning
                GitHubSyncState.OFFLINE -> StatusDelay
                else -> SilverSecondary
            }
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderStrong,
                cornerRadius = 20.dp,
                modifier = Modifier.testTag("github_sync_card"),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(syncColor))
                            Text(
                                text = sync.repoSlug,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                        StatusPill(
                            text = when (sync.state) {
                                GitHubSyncState.IDLE -> "IDLE"
                                GitHubSyncState.CHECKING -> "CHECKING..."
                                GitHubSyncState.SYNCED -> "SYNCED"
                                GitHubSyncState.UPDATE_AVAILABLE -> "UPDATE READY"
                                GitHubSyncState.NO_RELEASES -> "NO RELEASE"
                                GitHubSyncState.OFFLINE -> "OFFLINE"
                            },
                            accentColor = syncColor,
                        )
                    }
                    Text(
                        text = "Installed v${sync.installedVersion}" +
                            (sync.latestTag?.let { " • Latest $it" } ?: "") +
                            " • ${sync.lastCheckedLabel}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = SilverSecondary,
                    )
                    sync.releaseNotes?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = TextTertiary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderStrong),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onCheckGitHubSync)
                                .testTag("check_github_sync_button"),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                if (sync.state == GitHubSyncState.CHECKING) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = CrispWhite)
                                } else {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CHECK SYNC", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sync.releaseUrl)))
                                    }
                                }
                                .testTag("open_github_releases_button"),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RELEASES", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }
            }
        }

        // Notifications & Settings Section
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_settings))
        }

        item {
            TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 20.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingToggleRow(
                        title = "Price Drop Alerts",
                        subtitle = "Notify when tracked fares dip",
                        checked = state.preferences.pushPriceDrops,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(pushPriceDrops = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Delay & Gate Warnings",
                        subtitle = "Schedule change & stand updates",
                        checked = state.preferences.delayWarnings,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(delayWarnings = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Live Activity Tracking",
                        subtitle = "Pin en-route countdown at top",
                        checked = state.preferences.liveActivityTracking,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(liveActivityTracking = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Auto-Refresh Radar",
                        subtitle = "Stream live aircraft positions",
                        checked = state.preferences.autoRefreshRadar,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(autoRefreshRadar = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenCurrencyPicker)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Currency (${state.currencies.size} supported)", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                            Text(
                                text = if (state.isLiveFxSynced) "Live FX auto-converted" else "Instant conversion active",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = SilverSecondary,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(text = "${currency.symbol} ${currency.code}", filledWhite = true)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SilverSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyFlightRow(
    info: NearbyFlightInfo,
    onClick: () -> Unit,
) {
    val f = info.flight
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${f.flightNumber} • ${f.origin.iata} → ${f.destination.iata}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrispWhite,
                )
                if (f.isDelayed) {
                    StatusPill(text = "+${f.delayMinutes}M", accentColor = StatusDelay)
                }
            }
            Text(
                text = "${f.aircraft} • ${"%,d".format(f.altitudeFt)} ft • ${f.speedKts} kts",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = SilverSecondary,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${info.distanceKm} km ${info.bearingText}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CrispWhite,
            )
            Text(text = "Tap radar", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
        }
    }
}

@Composable
private fun AvailabilityCard(
    originIata: String,
    item: DepartureAvailability,
    currency: CurrencyOption,
    onClick: () -> Unit,
) {
    val statusColor = when (item.statusLabel) {
        "FILLING FAST" -> StatusDelay
        "LIMITED" -> StatusWarning
        else -> StatusPositive
    }
    TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 16.dp, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                AirlineLogoBadge(code = item.airlineCode, size = 36.dp)
                Column {
                    Text(
                        text = "$originIata → ${item.destinationIata} • ${item.flightNumber}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrispWhite,
                    )
                    Text(
                        text = "Dep ${item.departTime} • ${item.seatsAvailable} seats left",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = SilverSecondary,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = CurrencyFormat.formatAmount(item.priceInr, currency),
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 16.sp,
                    color = CrispWhite,
                )
                StatusPill(text = item.statusLabel, accentColor = statusColor)
            }
        }
    }
}

@Composable
private fun AlertNotificationCard(
    alert: FlightAlert,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = when (alert.kind) {
        AlertKind.PRICE_DROP, AlertKind.LOWEST_FARE -> StatusPositive
        AlertKind.DELAY -> StatusDelay
        AlertKind.GATE_CHANGE -> CrispWhite
    }
    val icon = when (alert.kind) {
        AlertKind.PRICE_DROP, AlertKind.LOWEST_FARE -> Icons.Rounded.TrendingDown
        AlertKind.DELAY -> Icons.Rounded.Schedule
        AlertKind.GATE_CHANGE -> Icons.Rounded.Radar
    }

    TactileCard(
        modifier = Modifier.fillMaxWidth().animateContentSize().testTag("alert_card_${alert.id}"),
        backgroundColor = if (alert.isUnread) SurfaceElevated else SurfaceMatte,
        borderColor = if (alert.isUnread) BorderStrong else BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceSubtle).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (alert.isUnread) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CrispWhite))
                    }
                    Text(text = alert.routeTitle, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SilverSecondary)
                    StatusPill(text = alert.badgeValue, accentColor = accent)
                }
                Text(text = alert.headline, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                Text(text = alert.detail, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = SilverSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = alert.timeAgo, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_alert_${alert.id}")) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss alert", tint = TextTertiary, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun WatchedRouteCard(
    route: WatchedRoute,
    currency: CurrencyOption,
    onToggleWatch: () -> Unit,
    onClick: () -> Unit,
) {
    TactileCard(
        modifier = Modifier.fillMaxWidth().testTag("watched_route_${route.id}"),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "${route.originIata} → ${route.destinationIata}", fontFamily = DotMatrixFontFamily, fontSize = 20.sp, letterSpacing = 0.8.sp, color = CrispWhite)
                    Text(
                        text = if (route.isWatching) "(Watching)" else "(Set Alert)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (route.isWatching) StatusPositive else TextTertiary,
                    )
                }
                Text(
                    text = "${route.originCity} to ${route.destinationCity} • ${CurrencyFormat.formatAmount(route.currentFareInr, currency)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = SilverSecondary,
                )
            }
            IconButton(onClick = onToggleWatch, modifier = Modifier.testTag("toggle_watch_${route.id}")) {
                Surface(
                    shape = CircleShape,
                    color = if (route.isWatching) CrispWhite else SurfaceElevated,
                    border = BorderStroke(1.dp, if (route.isWatching) CrispWhite else BorderStrong),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (route.isWatching) Icons.Rounded.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = if (route.isWatching) "Pause route alert" else "Enable route alert",
                            tint = if (route.isWatching) AmoledBlack else CrispWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = SilverSecondary)
        }
        TactileSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
