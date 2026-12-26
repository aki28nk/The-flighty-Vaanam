package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Sync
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
import com.example.data.model.AlertPreferences
import com.example.data.model.GitHubSyncState
import com.example.data.model.TripToolsTab
import com.example.ui.components.MonochromeDivider
import com.example.ui.components.StatusPill
import com.example.ui.components.TactileCard
import com.example.ui.components.TactileSwitch
import com.example.ui.components.VaanamGoLogo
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
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.VaanamUiState
import com.example.util.rememberVaanamHaptics
import com.example.widget.VaanamWidgetUpdater

@Composable
fun SettingsScreen(
    state: VaanamUiState,
    onBack: () -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onOpenTripTools: (TripToolsTab) -> Unit,
    onCheckGitHubSync: () -> Unit,
    onOpenAppUpdateSheet: () -> Unit,
    onNotificationPermissionResult: (Boolean) -> Unit,
    onUpdatePreferences: ((AlertPreferences) -> AlertPreferences) -> Unit,
    onStatusToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptics = rememberVaanamHaptics()
    val sync = state.gitHubSync
    val syncColor = when (sync.state) {
        GitHubSyncState.UPDATE_AVAILABLE -> StatusPositive
        GitHubSyncState.SYNCED -> SilverSecondary
        GitHubSyncState.OFFLINE -> StatusDelay
        else -> TextTertiary
    }
    val syncLabel = when (sync.state) {
        GitHubSyncState.UPDATE_AVAILABLE -> "UPDATE READY"
        GitHubSyncState.SYNCED -> "UP TO DATE"
        GitHubSyncState.CHECKING -> "CHECKING..."
        GitHubSyncState.NO_RELEASES -> "NO RELEASE"
        GitHubSyncState.OFFLINE -> "OFFLINE"
        GitHubSyncState.IDLE -> "READY"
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
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top App Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = {
                        haptics.tap()
                        onBack()
                    },
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = CrispWhite,
                    )
                }
                Text(
                    text = "SETTINGS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = CrispWhite,
                )
            }
        }

        // Brand Identity Card
        item {
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderStrong,
                cornerRadius = 20.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    VaanamGoLogo(size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VaanamGo",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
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
                    StatusPill(text = "v${sync.installedVersion}", accentColor = CrispWhite)
                }
            }
        }

        // Section: Travel Tools
        item {
            SettingsSectionLabel("TRAVEL TOOLS")
            Spacer(modifier = Modifier.height(8.dp))
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.CurrencyExchange,
                        title = "Currency Converter",
                        subtitle = "${state.currencies.size} world currencies • ${if (state.isLiveFxSynced) "Live FX" else "Offline rates"}",
                        onClick = {
                            haptics.tap()
                            onOpenTripTools(TripToolsTab.CONVERT)
                        },
                        testTag = "settings_open_converter",
                    )
                    MonochromeDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavRow(
                        icon = Icons.Rounded.Calculate,
                        title = "Calc & Expense Notes",
                        subtitle = if (state.tripExpenses.isEmpty()) {
                            "Travel calculator, budget & mini note"
                        } else {
                            "${state.tripExpenses.size} logged expense${if (state.tripExpenses.size == 1) "" else "s"} • Mini note saved"
                        },
                        onClick = {
                            haptics.tap()
                            onOpenTripTools(TripToolsTab.EXPENSES)
                        },
                        testTag = "settings_open_expenses",
                    )
                }
            }
        }

        // Section: App Currency
        item {
            SettingsSectionLabel("DISPLAY")
            Spacer(modifier = Modifier.height(8.dp))
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 18.dp,
            ) {
                SettingsNavRow(
                    icon = Icons.Rounded.CurrencyExchange,
                    title = "Default Currency",
                    subtitle = "${state.activeCurrency.symbol} ${state.activeCurrency.code} • ${state.activeCurrency.name}",
                    trailingText = state.activeCurrency.code,
                    onClick = {
                        haptics.tap()
                        onOpenCurrencyPicker()
                    },
                    testTag = "settings_currency_row",
                )
            }
        }

        // Section: App Update & GitHub Repo
        item {
            SettingsSectionLabel("APP UPDATE")
            Spacer(modifier = Modifier.height(8.dp))
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = if (sync.state == GitHubSyncState.UPDATE_AVAILABLE) StatusPositive.copy(alpha = 0.65f) else BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .background(syncColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = syncColor,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = sync.latestTag?.let { "Installed v${sync.installedVersion} → $it" } ?: "Installed v${sync.installedVersion}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                    color = CrispWhite,
                                )
                                Text(
                                    text = "${sync.repoSlug} • ${sync.lastCheckedLabel}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TextTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        StatusPill(text = syncLabel, accentColor = syncColor)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderStrong),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.tap()
                                    onCheckGitHubSync()
                                }
                                .testTag("settings_check_updates_button"),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (sync.state == GitHubSyncState.CHECKING) {
                                    CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = CrispWhite)
                                } else {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (sync.state == GitHubSyncState.CHECKING) "CHECKING" else "CHECK",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.confirm()
                                    onOpenAppUpdateSheet()
                                }
                                .testTag("settings_download_update_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (sync.state == GitHubSyncState.UPDATE_AVAILABLE) "UPDATE APP" else "DETAILS",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmoledBlack,
                                )
                            }
                        }
                    }

                    MonochromeDivider()

                    SettingsToggleRow(
                        title = "Auto-check updates",
                        subtitle = "Quietly check for new releases",
                        checked = state.preferences.autoCheckUpdates,
                        onCheckedChange = { enabled ->
                            haptics.tick()
                            onUpdatePreferences { it.copy(autoCheckUpdates = enabled) }
                        },
                        testTag = "settings_toggle_auto_updates",
                    )
                }
            }
        }

        // Section: Notifications
        item {
            SettingsSectionLabel("NOTIFICATIONS")
            Spacer(modifier = Modifier.height(8.dp))
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SettingsToggleRow(
                        title = "System notifications",
                        subtitle = "Deliver real app update alerts",
                        checked = state.preferences.systemNotificationsEnabled,
                        onCheckedChange = { enabled ->
                            haptics.tick()
                            onUpdatePreferences { it.copy(systemNotificationsEnabled = enabled) }
                        },
                        testTag = "settings_toggle_notifications",
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !state.hasNotificationPermission) {
                        MonochromeDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    haptics.tap()
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                                Text("Permission required", style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                            }
                            Text("ALLOW", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusWarning)
                        }
                    }
                }
            }
        }

        // Section: Widgets
        item {
            SettingsSectionLabel("HOME SCREEN WIDGETS")
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            onStatusToast(if (ok) "Pinning Live widget..." else "Add widget from home screen")
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Live Flight", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = CrispWhite)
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
                            onStatusToast(if (ok) "Pinning Price widget..." else "Add widget from home screen")
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Price Watch", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = CrispWhite)
                    }
                }
            }
        }

        // Section: Diagnostics
        item {
            SettingsSectionLabel("ABOUT & DATA")
            Spacer(modifier = Modifier.height(8.dp))
            TactileCard(
                backgroundColor = SurfaceMatte,
                borderColor = BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsInfoRow(
                        "Flight Pricing",
                        when {
                            state.isLiveFareData -> "SerpApi • Live"
                            com.example.data.api.ApiConfig.serpApiKey != null -> "SerpApi (Ready)"
                            else -> "Calibrated Fare Model"
                        }
                    )
                    SettingsInfoRow(
                        "Live Flight Radar",
                        when {
                            state.isLiveRadarData -> "${state.radarProviderLabel} • Live"
                            com.example.data.api.ApiConfig.flightAwareKey != null -> "FlightAware (Ready)"
                            com.example.data.api.ApiConfig.aeroDataBoxKey != null -> "AeroDataBox (Ready)"
                            else -> "Simulated Radar"
                        }
                    )
                    SettingsInfoRow(
                        "Map Provider",
                        if (state.isGoogleMapsActive) "Google Maps API" else "AMOLED Vector Map"
                    )
                    SettingsInfoRow("FX Rates", if (state.isLiveFxSynced) "open.er-api.com (Live)" else "Offline Table")
                    SettingsInfoRow("Repository", sync.repoSlug)
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        color = TextTertiary,
    )
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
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
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (trailingText != null) {
                Text(trailingText, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = TextTertiary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        TactileSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = SilverSecondary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = CrispWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
