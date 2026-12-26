package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GitHubSyncState
import com.example.data.model.GitHubSyncStatus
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
import com.example.util.rememberVaanamHaptics

private fun formatApkSize(bytes: Long?): String? {
    if (bytes == null || bytes <= 0L) return null
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) String.format("%.1f MB", mb) else "${(bytes / 1024L).coerceAtLeast(1L)} KB"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateSheet(
    gitHubSync: GitHubSyncStatus,
    onCheckUpdates: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberVaanamHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val statusColor = when (gitHubSync.state) {
        GitHubSyncState.UPDATE_AVAILABLE -> StatusPositive
        GitHubSyncState.SYNCED -> SilverSecondary
        GitHubSyncState.OFFLINE -> StatusDelay
        GitHubSyncState.NO_RELEASES -> StatusWarning
        else -> CrispWhite
    }

    val statusLabel = when (gitHubSync.state) {
        GitHubSyncState.UPDATE_AVAILABLE -> "UPDATE READY"
        GitHubSyncState.SYNCED -> "UP TO DATE"
        GitHubSyncState.CHECKING -> "CHECKING..."
        GitHubSyncState.NO_RELEASES -> "NO RELEASE"
        GitHubSyncState.OFFLINE -> "OFFLINE"
        GitHubSyncState.IDLE -> "READY"
    }

    val apkUrl = gitHubSync.apkDownloadUrl
    val hasDirectApk = !apkUrl.isNullOrBlank()
    val formattedSize = formatApkSize(gitHubSync.apkSizeBytes)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderStrong),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "App update status",
                            tint = statusColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "APP UPDATE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = CrispWhite,
                        )
                        Text(
                            text = gitHubSync.repoSlug,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = SilverSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("app_update_sheet_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close update sheet",
                        tint = SilverSecondary,
                    )
                }
            }

            // Version & Status Card
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = if (gitHubSync.state == GitHubSyncState.UPDATE_AVAILABLE) {
                    StatusPositive.copy(alpha = 0.65f)
                } else {
                    BorderStrong
                },
                cornerRadius = 18.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "INSTALLED",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = TextTertiary,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = "v${gitHubSync.installedVersion}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                        Text(
                            text = "→",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            color = TextTertiary,
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "LATEST",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = TextTertiary,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = gitHubSync.latestTag ?: "—",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (gitHubSync.state == GitHubSyncState.UPDATE_AVAILABLE) StatusPositive else CrispWhite,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(text = statusLabel, accentColor = statusColor)
                        Text(
                            text = gitHubSync.lastCheckedLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextTertiary,
                        )
                    }

                    if (!gitHubSync.apkAssetName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceSubtle,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = gitHubSync.apkAssetName,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = CrispWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (formattedSize != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formattedSize,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = SilverSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full Release Notes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "RELEASE NOTES",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = SilverSecondary,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp, max = 210.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                    ) {
                        Text(
                            text = gitHubSync.fullReleaseNotes
                                ?: gitHubSync.releaseNotes
                                ?: "Tap Check Updates to load the latest release notes from ${gitHubSync.repoSlug}.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            ),
                            color = CrispWhite.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Transparent OS-verified install guidance
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSubtle)
                    .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = SilverSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 1.dp),
                )
                Text(
                    text = "For Android security compliance, VaanamGo cannot silently auto-install APKs inside the app. Download starts directly from ${gitHubSync.repoSlug} so you can tap the finished APK to confirm installation.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    ),
                    color = SilverSecondary,
                )
            }

            // Primary Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.tap()
                            onCheckUpdates()
                        }
                        .testTag("update_sheet_check_button"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (gitHubSync.state == GitHubSyncState.CHECKING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = CrispWhite,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = CrispWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (gitHubSync.state == GitHubSyncState.CHECKING) "CHECKING..." else "CHECK",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrispWhite,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.confirm()
                            val targetUrl = if (hasDirectApk) apkUrl!! else gitHubSync.releaseUrl
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)),
                                )
                            }
                        }
                        .testTag("update_sheet_download_apk_button"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (hasDirectApk) Icons.Rounded.Download else Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = AmoledBlack,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasDirectApk) "DOWNLOAD APK" else "OPEN RELEASES",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmoledBlack,
                        )
                    }
                }
            }

            if (hasDirectApk) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.tap()
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(gitHubSync.releaseUrl)),
                                )
                            }
                        }
                        .testTag("update_sheet_view_release_page_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "View release page on GitHub",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = SilverSecondary,
                    )
                }
            }
        }
    }
}
