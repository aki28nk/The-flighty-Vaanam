package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AlertKind
import com.example.data.model.AlertPreferences
import com.example.data.model.CurrencyUnit
import com.example.data.model.FlightAlert
import com.example.data.model.WatchedRoute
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
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFlight = state.selectedFlight ?: state.liveFlights.firstOrNull()
    val currency = state.preferences.currency

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = 118.dp,
        ),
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
                        text = "${state.unreadAlertsCount} unread • ${state.watchedRoutes.count { it.isWatching }} watching",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                }
                if (state.unreadAlertsCount > 0) {
                    IconButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("mark_all_read_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Mark all alerts as read",
                            tint = CrispWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Active Live Activity Card
        if (activeFlight != null) {
            item {
                TactileCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_activity_card"),
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 24.dp,
                    onClick = { onTrackLiveFlight(activeFlight.flightNumber) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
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

                        // Large Dot-Matrix countdown
                        Text(
                            text = activeFlight.remainingCountdown,
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.2.sp,
                            color = CrispWhite,
                        )

                        InlineRouteConnector(
                            originIata = activeFlight.origin.iata,
                            destinationIata = activeFlight.destination.iata,
                        )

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
                                Icon(
                                    imageVector = Icons.Rounded.Radar,
                                    contentDescription = null,
                                    tint = AmoledBlack,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "RADAR",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmoledBlack,
                                )
                            }
                        }
                    }
                }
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("All caught up", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Price drops and delay notifications will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSecondary,
                        )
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
            Spacer(modifier = Modifier.height(4.dp))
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

        // Notifications & Settings Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_settings))
        }

        item {
            TactileCard(backgroundColor = SurfaceMatte, cornerRadius = 20.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingToggleRow(
                        title = "Price Drop Alerts",
                        subtitle = "Push notifications when tracked fares dip",
                        checked = state.preferences.pushPriceDrops,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(pushPriceDrops = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Delay & Gate Warnings",
                        subtitle = "Instant updates for schedule changes",
                        checked = state.preferences.delayWarnings,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(delayWarnings = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Live Activity Tracking",
                        subtitle = "Keep en-route countdown pinned here",
                        checked = state.preferences.liveActivityTracking,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(liveActivityTracking = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Auto-Refresh Radar",
                        subtitle = "Update live aircraft positions every 2.5s",
                        checked = state.preferences.autoRefreshRadar,
                        onCheckedChange = { v -> onUpdatePreferences { it.copy(autoRefreshRadar = v) } },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Currency Unit", style = MaterialTheme.typography.titleMedium)
                            Text("INR (₹) or USD ($)", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(AmoledBlack)
                                .border(1.dp, BorderHairline, RoundedCornerShape(50))
                                .padding(3.dp),
                        ) {
                            CurrencyUnit.entries.forEach { unit ->
                                val active = unit == currency
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) CrispWhite else AmoledBlack)
                                        .clickable { onUpdatePreferences { it.copy(currency = unit) } }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = unit.code,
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
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("alert_card_${alert.id}"),
        backgroundColor = if (alert.isUnread) SurfaceElevated else SurfaceMatte,
        borderColor = if (alert.isUnread) BorderStrong else BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSubtle)
                    .border(1.dp, BorderStrong, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (alert.isUnread) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CrispWhite),
                        )
                    }
                    Text(
                        text = alert.routeTitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SilverSecondary,
                    )
                    StatusPill(text = alert.badgeValue, accentColor = accent)
                }
                Text(
                    text = alert.headline,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = CrispWhite,
                )
                Text(
                    text = alert.detail,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = SilverSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = alert.timeAgo,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextTertiary,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_alert_${alert.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss alert",
                    tint = TextTertiary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun WatchedRouteCard(
    route: WatchedRoute,
    currency: CurrencyUnit,
    onToggleWatch: () -> Unit,
    onClick: () -> Unit,
) {
    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("watched_route_${route.id}"),
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${route.originIata} → ${route.destinationIata}",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 20.sp,
                        letterSpacing = 0.8.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = if (route.isWatching) "(Watching)" else "(Set Alert)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (route.isWatching) StatusPositive else TextTertiary,
                    )
                }
                Text(
                    text = "${route.originCity} to ${route.destinationCity} • ${CurrencyFormat.format(route.currentFareInr, currency)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = SilverSecondary,
                )
            }
            IconButton(
                onClick = onToggleWatch,
                modifier = Modifier.testTag("toggle_watch_${route.id}"),
            ) {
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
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
