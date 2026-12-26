package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.data.model.TravelPlanAlert
import com.example.data.model.WatchedRoute
import com.example.ui.components.AirlineLogoBadge
import com.example.ui.components.InlineRouteConnector
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.RouteProgressTrack
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.components.TactileSwitch
import com.example.ui.components.formatMinutes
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
import com.example.util.rememberVaanamHaptics
import com.example.widget.VaanamWidgetUpdater

@Composable
fun AlertsScreen(
    state: VaanamUiState,
    onTrackLiveFlight: (String) -> Unit,
    onMarkAlertRead: (String) -> Unit,
    onDismissAlert: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onRefreshAlerts: () -> Unit,
    onAddTravelPlanAlert: () -> Unit,
    onEditTravelPlanAlert: (TravelPlanAlert) -> Unit,
    onToggleTravelPlanAlert: (String) -> Unit,
    onToggleWatchedRoute: (String) -> Unit,
    onOpenWatchedForecast: (WatchedRoute) -> Unit,
    onOpenCurrencyConverter: () -> Unit,
    onNotificationPermissionResult: (Boolean) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onCheckGitHubSync: () -> Unit,
    onTestUpdatePush: () -> Unit,
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    onStatusToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberVaanamHaptics()
    val activeFlight = state.selectedFlight ?: state.liveFlights.firstOrNull()
    val currency = state.activeCurrency
    val context = LocalContext.current

    val pulseTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val liveAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "live_alpha",
    )

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onLocationPermissionResult(granted)
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onNotificationPermissionResult(granted)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header with live ticking timestamp & manual scan/refresh action
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(liveAlpha)
                                .clip(CircleShape)
                                .background(StatusPositive),
                        )
                        Text(
                            text = stringResource(R.string.alerts_title),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = CrispWhite,
                        )
                    }
                    Text(
                        text = "${state.lastLiveTickTime} • ${state.unreadAlertsCount} unread • ${state.travelPlanAlerts.count { it.isEnabled }} plans",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = SilverSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptics.confirm()
                            onRefreshAlerts()
                        },
                        modifier = Modifier.testTag("refresh_live_alerts_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Scan live prices & flights", tint = CrispWhite, modifier = Modifier.size(20.dp))
                    }
                    if (state.unreadAlertsCount > 0) {
                        IconButton(
                            onClick = {
                                haptics.tick()
                                onMarkAllRead()
                            },
                            modifier = Modifier.testTag("mark_all_read_button"),
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all alerts as read", tint = CrispWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Notification Permission Banner (Android 13+)
        if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                TactileCard(
                    backgroundColor = SurfaceElevated,
                    borderColor = StatusWarning.copy(alpha = 0.55f),
                    cornerRadius = 18.dp,
                    onClick = {
                        haptics.tap()
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    modifier = Modifier.testTag("enable_notifications_banner"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StatusWarning.copy(alpha = 0.14f))
                                    .border(1.dp, StatusWarning.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Enable Live Notifications", style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite)
                                Text("Get instant alerts for price drops & faster flights", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CrispWhite,
                        ) {
                            Text(
                                text = "ALLOW",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmoledBlack,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Prominent Top App Update Card when a newer GitHub Release exists
        if (state.gitHubSync.state == GitHubSyncState.UPDATE_AVAILABLE) {
            item {
                val sync = state.gitHubSync
                TactileCard(
                    backgroundColor = SurfaceElevated,
                    borderColor = StatusPositive.copy(alpha = 0.7f),
                    cornerRadius = 20.dp,
                    onClick = {
                        haptics.confirm()
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sync.releaseUrl)))
                        }
                    },
                    modifier = Modifier.testTag("alerts_top_app_update_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StatusPositive.copy(alpha = 0.14f))
                                    .border(1.dp, StatusPositive.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("App Update Ready • ${sync.latestTag ?: "New Build"}", style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite)
                                Text("Installed v${sync.installedVersion} → Tap to download APK", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary)
                            }
                        }
                        Surface(shape = RoundedCornerShape(50), color = CrispWhite) {
                            Text(
                                text = "UPDATE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmoledBlack,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Active Live Activity Card (real-time ticking countdown & telemetry)
        if (activeFlight != null) {
            item {
                TactileCard(
                    modifier = Modifier.fillMaxWidth().testTag("live_activity_card"),
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 24.dp,
                    onClick = {
                        haptics.tap()
                        onTrackLiveFlight(activeFlight.flightNumber)
                    },
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .alpha(liveAlpha)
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
                        Text(
                            text = "${activeFlight.aircraft} • ALT ${"%,d".format(activeFlight.altitudeFt)} FT • ${activeFlight.speedKts} KTS • HDG ${activeFlight.headingDeg.toInt()}°",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = SilverSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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

        // Travel Plan Alerts (Cheaper Price & Shorter Flight Hours)
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(
                text = stringResource(R.string.section_travel_plans),
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CrispWhite,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics.tap()
                                onAddTravelPlanAlert()
                            }
                            .testTag("add_travel_plan_alert_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(13.dp))
                            Text(
                                text = "NEW PLAN",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmoledBlack,
                            )
                        }
                    }
                },
            )
        }

        if (state.travelPlanAlerts.isEmpty()) {
            item {
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    cornerRadius = 18.dp,
                    onClick = onAddTravelPlanAlert,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Create a Travel Plan Alert", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Get notified when prices drop or shorter-hour flights appear.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSecondary,
                        )
                    }
                }
            }
        } else {
            items(state.travelPlanAlerts, key = { it.id }) { plan ->
                TravelPlanAlertCard(
                    plan = plan,
                    currency = currency,
                    onEdit = {
                        haptics.tap()
                        onEditTravelPlanAlert(plan)
                    },
                    onToggle = {
                        haptics.tap()
                        onToggleTravelPlanAlert(plan.id)
                    },
                )
            }
        }

        // Home Screen Widgets Section (Live Preview + 1-Tap Pin)
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(text = stringResource(R.string.section_widgets))
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Live Flight Tracker Widget Card
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 20.dp,
                    modifier = Modifier.testTag("widget_preview_live"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderStrong, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Widgets, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("Live Flight Widget (4×2)", style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite)
                                Text(
                                    text = activeFlight?.let { "${it.flightNumber} • ${it.origin.iata}→${it.destination.iata} • ${it.terminal} ${it.gate}" }
                                        ?: "Real-time countdown & progress",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = SilverSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CrispWhite,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptics.confirm()
                                    val pinned = VaanamWidgetUpdater.requestPinLiveWidget(context)
                                    onStatusToast(if (pinned) "Confirm widget on home screen" else "Add from launcher Widgets menu")
                                }
                                .testTag("pin_live_widget_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(12.dp))
                                Text("ADD", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }

                // Price Watch & Shorter Hours Widget Card
                val leadPlan = state.travelPlanAlerts.firstOrNull { it.isEnabled } ?: state.travelPlanAlerts.firstOrNull()
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderStrong,
                    cornerRadius = 20.dp,
                    modifier = Modifier.testTag("widget_preview_price"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderStrong, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("Price Watch Widget (4×2)", style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite)
                                Text(
                                    text = leadPlan?.let { "${it.originIata}→${it.destinationIata} • ${CurrencyFormat.formatAmount(it.lastSeenPriceInr, currency)} • ${formatMinutes(it.lastSeenBestMinutes)}" }
                                        ?: "Cheapest fare & fastest hours",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = SilverSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CrispWhite,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptics.confirm()
                                    val pinned = VaanamWidgetUpdater.requestPinPriceWidget(context)
                                    onStatusToast(if (pinned) "Confirm widget on home screen" else "Add from launcher Widgets menu")
                                }
                                .testTag("pin_price_widget_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(12.dp))
                                Text("ADD", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }
            }
        }

        // Price Drop, Shorter Flight & Delay Alerts Feed
        item {
            Spacer(modifier = Modifier.height(2.dp))
            SectionHeaderLabel(
                text = stringResource(R.string.section_price_drops),
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceElevated)
                            .border(1.dp, BorderStrong, RoundedCornerShape(50))
                            .clickable {
                                haptics.confirm()
                                onRefreshAlerts()
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(12.dp))
                        Text("SCAN NOW", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                    }
                },
            )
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
                        Text("Price drops, shorter flights, and delay alerts appear here.", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                    }
                }
            }
        } else {
            items(state.alerts, key = { it.id }) { alert ->
                AlertNotificationCard(
                    alert = alert,
                    onClick = {
                        haptics.tap()
                        onMarkAlertRead(alert.id)
                        if (alert.kind == AlertKind.APP_UPDATE) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(state.gitHubSync.releaseUrl)))
                            }
                        } else if (alert.kind == AlertKind.DELAY || alert.kind == AlertKind.GATE_CHANGE) {
                            alert.flightNumber?.let(onTrackLiveFlight)
                        } else {
                            state.watchedRoutes.firstOrNull {
                                it.originIata == alert.originIata && it.destinationIata == alert.destinationIata
                            }?.let(onOpenWatchedForecast)
                        }
                    },
                    onDismiss = {
                        haptics.tick()
                        onDismissAlert(alert.id)
                    },
                )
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
                                haptics.tap()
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
                            onClick = {
                                haptics.tap()
                                onTrackLiveFlight(nearby.flight.flightNumber)
                            },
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
                    onClick = {
                        haptics.tap()
                        onTrackLiveFlight(dep.flightNumber)
                    },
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
                onToggleWatch = {
                    haptics.tap()
                    onToggleWatchedRoute(route.id)
                },
                onClick = {
                    haptics.tap()
                    onOpenWatchedForecast(route)
                },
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
                                .clickable {
                                    haptics.tap()
                                    onCheckGitHubSync()
                                }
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
                                Text("CHECK UPDATES", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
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
                                    haptics.tap()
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
                                Text(
                                    text = if (sync.state == GitHubSyncState.UPDATE_AVAILABLE) "UPDATE APP" else "RELEASES",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmoledBlack,
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptics.confirm()
                                onTestUpdatePush()
                            }
                            .testTag("alerts_test_update_push_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "TEST APP UPDATE NOTIFICATION",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusPositive,
                            )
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
                        subtitle = "Notify when fares drop below target",
                        checked = state.preferences.pushPriceDrops,
                        onCheckedChange = { v ->
                            haptics.tap()
                            onUpdatePreferences { it.copy(pushPriceDrops = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Shorter Flight Hours",
                        subtitle = "Notify when faster routes appear",
                        checked = state.preferences.shorterDurationAlerts,
                        onCheckedChange = { v ->
                            haptics.tap()
                            onUpdatePreferences { it.copy(shorterDurationAlerts = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "System Notifications",
                        subtitle = "Deliver live alerts to notification shade",
                        checked = state.preferences.systemNotificationsEnabled,
                        onCheckedChange = { v ->
                            haptics.tap()
                            if (v && !state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onUpdatePreferences { it.copy(systemNotificationsEnabled = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Delay & Gate Warnings",
                        subtitle = "Schedule change & stand updates",
                        checked = state.preferences.delayWarnings,
                        onCheckedChange = { v ->
                            haptics.tap()
                            onUpdatePreferences { it.copy(delayWarnings = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Auto-Refresh Radar",
                        subtitle = "Stream live aircraft movement",
                        checked = state.preferences.autoRefreshRadar,
                        onCheckedChange = { v ->
                            haptics.tap()
                            onUpdatePreferences { it.copy(autoRefreshRadar = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleRow(
                        title = "Auto App Update Alerts",
                        subtitle = "Notify automatically on new GitHub Release",
                        checked = state.preferences.autoCheckUpdates,
                        onCheckedChange = { v ->
                            haptics.tap()
                            if (v && !state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onUpdatePreferences { it.copy(autoCheckUpdates = v) }
                        },
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.tap()
                                onOpenCurrencyConverter()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Currency Converter (${state.currencies.size})", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                                Text(
                                    text = if (state.isLiveFxSynced) "Live FX auto-converted" else "Instant conversion active",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = SilverSecondary,
                                )
                            }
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
private fun TravelPlanAlertCard(
    plan: TravelPlanAlert,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
) {
    TactileCard(
        modifier = Modifier.fillMaxWidth().testTag("travel_plan_card_${plan.id}"),
        backgroundColor = if (plan.isEnabled) SurfaceElevated else SurfaceMatte,
        borderColor = if (plan.isEnabled) BorderStrong else BorderHairline,
        cornerRadius = 18.dp,
        onClick = onEdit,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${plan.originIata} → ${plan.destinationIata}",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 20.sp,
                            color = CrispWhite,
                        )
                        plan.travelDateLabel?.let {
                            StatusPill(text = it.uppercase(), accentColor = SilverSecondary)
                        }
                    }
                    Text(
                        text = "${plan.originCity} to ${plan.destinationCity}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                }
                TactileSwitch(checked = plan.isEnabled, onCheckedChange = { onToggle() })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (plan.notifyOnPriceDrop) {
                    StatusPill(
                        text = "↓ < ${CurrencyFormat.formatAmount(plan.targetPriceInr, currency)}",
                        accentColor = StatusPositive,
                    )
                }
                if (plan.notifyOnShorterDuration) {
                    StatusPill(
                        text = "⏱ < ${formatMinutes(plan.maxDurationMinutes)}",
                        accentColor = StatusWarning,
                    )
                }
            }

            plan.lastTriggeredNote?.let { note ->
                Text(
                    text = note,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
        AlertKind.PRICE_DROP, AlertKind.LOWEST_FARE, AlertKind.APP_UPDATE -> StatusPositive
        AlertKind.SHORTER_FLIGHT -> StatusWarning
        AlertKind.DELAY -> StatusDelay
        AlertKind.GATE_CHANGE -> CrispWhite
    }
    val icon = when (alert.kind) {
        AlertKind.PRICE_DROP, AlertKind.LOWEST_FARE -> Icons.Rounded.TrendingDown
        AlertKind.APP_UPDATE -> Icons.Rounded.SystemUpdate
        AlertKind.SHORTER_FLIGHT -> Icons.Rounded.Schedule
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
