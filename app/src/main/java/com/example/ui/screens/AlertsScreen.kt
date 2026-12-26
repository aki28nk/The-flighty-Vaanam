package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlertKind
import com.example.data.model.AlertPreferences
import com.example.data.model.CurrencyOption
import com.example.data.model.FlightAlert
import com.example.data.model.GitHubSyncState
import com.example.data.model.TravelPlanAlert
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.components.TactileSwitch
import com.example.ui.components.formatMinutes
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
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
    onMarkAlertRead: (String) -> Unit,
    onDismissAlert: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onRefreshAlerts: () -> Unit,
    onAddTravelPlanAlert: () -> Unit,
    onEditTravelPlanAlert: (TravelPlanAlert) -> Unit,
    onToggleTravelPlanAlert: (String) -> Unit,
    onNotificationPermissionResult: (Boolean) -> Unit,
    onOpenAppUpdateSheet: () -> Unit,
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    onStatusToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = rememberVaanamHaptics()
    val sync = state.gitHubSync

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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Minimal Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ALERTS",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = if (state.unreadAlertsCount > 0) {
                            "${state.unreadAlertsCount} unread • Real updates only"
                        } else {
                            "Real updates only"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.unreadAlertsCount > 0) {
                        IconButton(
                            onClick = {
                                haptics.tick()
                                onMarkAllRead()
                            },
                            modifier = Modifier.testTag("mark_all_read_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = "Mark all alerts as read",
                                tint = SilverSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onRefreshAlerts()
                        },
                        modifier = Modifier.testTag("refresh_live_alerts_button"),
                    ) {
                        if (sync.state == GitHubSyncState.CHECKING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = CrispWhite,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Check for real updates",
                                tint = CrispWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Only appears when Android 13+ notification permission is off
        if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceMatte,
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            haptics.tap()
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .testTag("enable_notifications_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = StatusWarning,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Allow notifications for app updates",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = CrispWhite,
                            )
                        }
                        Text(
                            text = "ALLOW",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusWarning,
                        )
                    }
                }
            }
        }

        // Real App Update Card — only visible when a real newer release exists
        if (sync.state == GitHubSyncState.UPDATE_AVAILABLE) {
            item {
                TactileCard(
                    backgroundColor = SurfaceElevated,
                    borderColor = StatusPositive.copy(alpha = 0.65f),
                    cornerRadius = 18.dp,
                    onClick = {
                        haptics.confirm()
                        onOpenAppUpdateSheet()
                    },
                    modifier = Modifier.testTag("alerts_top_app_update_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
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
                                    .background(StatusPositive.copy(alpha = 0.14f))
                                    .border(1.dp, StatusPositive.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = StatusPositive,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Update available • ${sync.latestTag ?: "New"}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = CrispWhite,
                                )
                                Text(
                                    text = "v${sync.installedVersion} → Tap to view & download",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = SilverSecondary,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open update sheet",
                            tint = StatusPositive,
                        )
                    }
                }
            }
        }

        // Section 1: Recent Real Alerts
        item {
            Text(
                text = "RECENT",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = TextTertiary,
            )
        }

        if (state.alerts.isEmpty()) {
            item {
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderHairline,
                    cornerRadius = 18.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "All quiet",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = CrispWhite,
                            )
                            Text(
                                text = "No alerts right now. Real app updates appear here.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = SilverSecondary,
                            )
                        }
                    }
                }
            }
        } else {
            items(state.alerts, key = { it.id }) { alert ->
                SimpleAlertRow(
                    alert = alert,
                    onClick = {
                        haptics.tap()
                        onMarkAlertRead(alert.id)
                        if (alert.kind == AlertKind.APP_UPDATE) {
                            onOpenAppUpdateSheet()
                        }
                    },
                    onDismiss = {
                        haptics.tick()
                        onDismissAlert(alert.id)
                    },
                )
            }
        }

        // Section 2: Saved Watch Rules (user-created only)
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "WATCHLIST",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = TextTertiary,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            haptics.tap()
                            onAddTravelPlanAlert()
                        }
                        .testTag("add_travel_plan_alert_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = CrispWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Add route",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = CrispWhite,
                        )
                    }
                }
            }
        }

        if (state.travelPlanAlerts.isEmpty()) {
            item {
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderHairline,
                    cornerRadius = 18.dp,
                ) {
                    Text(
                        text = "No saved routes yet. Add a route to keep track of target fares and durations.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(state.travelPlanAlerts, key = { it.id }) { plan ->
                SimpleWatchlistRow(
                    plan = plan,
                    currency = state.activeCurrency,
                    onEdit = {
                        haptics.tap()
                        onEditTravelPlanAlert(plan)
                    },
                    onToggle = {
                        haptics.tick()
                        onToggleTravelPlanAlert(plan.id)
                    },
                )
            }
        }

        // Section 3: App Update & Simple Preferences
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "APP & PREFERENCES",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = TextTertiary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val syncStatusColor = when (sync.state) {
                GitHubSyncState.UPDATE_AVAILABLE -> StatusPositive
                GitHubSyncState.SYNCED -> SilverSecondary
                GitHubSyncState.OFFLINE -> StatusDelay
                else -> TextTertiary
            }
            val syncBadge = when (sync.state) {
                GitHubSyncState.UPDATE_AVAILABLE -> "UPDATE"
                GitHubSyncState.SYNCED -> "CURRENT"
                GitHubSyncState.CHECKING -> "CHECKING"
                GitHubSyncState.NO_RELEASES -> "NONE"
                GitHubSyncState.OFFLINE -> "OFFLINE"
                GitHubSyncState.IDLE -> "CHECK"
            }

            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 18.dp,
                modifier = Modifier.testTag("github_sync_card"),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Row: App Update (opens in-app sheet)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable {
                                haptics.tap()
                                onOpenAppUpdateSheet()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("open_app_update_sheet_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Update",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = CrispWhite,
                            )
                            Text(
                                text = "v${sync.installedVersion} • ${sync.repoSlug}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = SilverSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(text = syncBadge, accentColor = syncStatusColor)
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // Row: System notifications toggle
                    SimpleSwitchRow(
                        title = "System notifications",
                        subtitle = "Allow Android notification alerts",
                        checked = state.preferences.systemNotificationsEnabled,
                        onCheckedChange = { enabled ->
                            haptics.tick()
                            onUpdatePreferences { it.copy(systemNotificationsEnabled = enabled) }
                        },
                        testTag = "toggle_system_notifications",
                    )

                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // Row: Auto-check updates toggle
                    SimpleSwitchRow(
                        title = "Auto-check app updates",
                        subtitle = "Check ${sync.repoSlug} for new builds",
                        checked = state.preferences.autoCheckUpdates,
                        onCheckedChange = { enabled ->
                            haptics.tick()
                            onUpdatePreferences { it.copy(autoCheckUpdates = enabled) }
                        },
                        testTag = "toggle_auto_updates",
                    )
                }
            }
        }

        // Compact Home Screen Widgets row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceMatte,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.tap()
                            val ok = VaanamWidgetUpdater.requestPinLiveWidget(context)
                            onStatusToast(if (ok) "Pinning Live widget..." else "Add widget from your home screen")
                        }
                        .testTag("pin_live_widget_button"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "+ Live Widget",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = SilverSecondary,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceMatte,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.tap()
                            val ok = VaanamWidgetUpdater.requestPinPriceWidget(context)
                            onStatusToast(if (ok) "Pinning Prices widget..." else "Add widget from your home screen")
                        }
                        .testTag("pin_price_widget_button"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "+ Price Widget",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = SilverSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleAlertRow(
    alert: FlightAlert,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = if (alert.kind == AlertKind.APP_UPDATE) StatusPositive else CrispWhite
    TactileCard(
        backgroundColor = SurfaceMatte,
        borderColor = if (alert.isUnread) accent.copy(alpha = 0.5f) else BorderHairline,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (alert.kind == AlertKind.APP_UPDATE) Icons.Rounded.SystemUpdate else Icons.Rounded.Flight,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = alert.headline,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                    color = CrispWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                    fontSize = 9.sp,
                    color = TextTertiary,
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss alert",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SimpleWatchlistRow(
    plan: TravelPlanAlert,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
) {
    val summary = buildList {
        if (plan.notifyOnPriceDrop) add("< ${CurrencyFormat.formatAmount(plan.targetPriceInr, currency)}")
        if (plan.notifyOnShorterDuration) add("< ${formatMinutes(plan.maxDurationMinutes)}")
    }.joinToString(" • ").ifEmpty { "Tap to edit targets" }

    TactileCard(
        backgroundColor = SurfaceMatte,
        borderColor = BorderHairline,
        cornerRadius = 18.dp,
        onClick = onEdit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${plan.originIata} → ${plan.destinationIata}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (plan.isEnabled) CrispWhite else TextTertiary,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = SilverSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            TactileSwitch(
                checked = plan.isEnabled,
                onCheckedChange = { onToggle() },
            )
        }
    }
}

@Composable
private fun SimpleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                color = CrispWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        TactileSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
