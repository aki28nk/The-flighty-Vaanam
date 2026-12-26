package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CurrencyOption
import com.example.data.model.TravelPlanAlert
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.util.CurrencyFormat
import com.example.util.rememberVaanamHaptics
import kotlin.math.roundToInt

/**
 * Tactile AMOLED bottom sheet for configuring a travel-plan alert rule:
 * notifies on cheaper prices (below target threshold) and/or shorter flight hours.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelPlanAlertSheet(
    draft: TravelPlanAlert,
    currency: CurrencyOption,
    onSave: (TravelPlanAlert) -> Unit,
    onTestNotification: (TravelPlanAlert) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var notifyPrice by remember(draft.id) { mutableStateOf(draft.notifyOnPriceDrop) }
    var notifyShorter by remember(draft.id) { mutableStateOf(draft.notifyOnShorterDuration) }

    val minPrice = (draft.lastSeenPriceInr * 0.55f).roundToInt().coerceAtLeast(3500)
    val maxPrice = (draft.lastSeenPriceInr * 1.15f).roundToInt().coerceAtLeast(minPrice + 2000)
    var targetPrice by remember(draft.id) {
        mutableFloatStateOf(draft.targetPriceInr.coerceIn(minPrice, maxPrice).toFloat())
    }

    val minHours = 120f // 2h 00m
    val maxHours = 1200f // 20h 00m
    var maxDurationMins by remember(draft.id) {
        mutableFloatStateOf(draft.maxDurationMinutes.coerceIn(minHours.toInt(), maxHours.toInt()).toFloat())
    }

    val roundedPrice = ((targetPrice / 500f).roundToInt() * 500).coerceIn(minPrice, maxPrice)
    val roundedMins = ((maxDurationMins / 15f).roundToInt() * 15).coerceIn(120, 1200)
    val savingsPct = if (draft.lastSeenPriceInr > 0) {
        (((draft.lastSeenPriceInr - roundedPrice).toDouble() / draft.lastSeenPriceInr) * 100).roundToInt()
    } else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TRAVEL PLAN ALERT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = CrispWhite,
                    )
                    Text(
                        text = "${draft.originCity} to ${draft.destinationCity}" +
                            (draft.travelDateLabel?.let { " • $it" } ?: " • Flexible dates"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                }
            }

            // Route Banner
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = BorderStrong,
                cornerRadius = 18.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InlineRouteConnector(draft.originIata, draft.destinationIata, compact = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "CURRENT LOW ${CurrencyFormat.formatAmount(draft.lastSeenPriceInr, currency)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = SilverSecondary,
                        )
                        Text(
                            text = "BEST ${formatMinutes(draft.lastSeenBestMinutes)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = SilverSecondary,
                        )
                    }
                }
            }

            // Cheaper Price Rule Card
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = if (notifyPrice) StatusPositive.copy(alpha = 0.55f) else BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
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
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderStrong, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.TrendingDown,
                                    contentDescription = null,
                                    tint = if (notifyPrice) StatusPositive else TextTertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text("Cheaper Price Alert", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                                Text("Notify when fare drops below target", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary)
                            }
                        }
                        TactileSwitch(
                            checked = notifyPrice,
                            onCheckedChange = {
                                haptics.tap()
                                notifyPrice = it
                            },
                        )
                    }

                    if (notifyPrice) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = CurrencyFormat.formatAmount(roundedPrice, currency),
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 24.sp,
                                color = CrispWhite,
                            )
                            StatusPill(
                                text = if (savingsPct > 0) "SAVE ~$savingsPct%" else "AT CURRENT",
                                accentColor = if (savingsPct > 0) StatusPositive else SilverSecondary,
                            )
                        }
                        Slider(
                            value = targetPrice,
                            onValueChange = { targetPrice = it },
                            valueRange = minPrice.toFloat()..maxPrice.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = CrispWhite,
                                activeTrackColor = StatusPositive,
                                inactiveTrackColor = BorderStrong,
                            ),
                            modifier = Modifier.testTag("target_price_slider"),
                        )
                    }
                }
            }

            // Shorter Flight Hours Rule Card
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = if (notifyShorter) StatusWarning.copy(alpha = 0.55f) else BorderHairline,
                cornerRadius = 18.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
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
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderStrong, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (notifyShorter) StatusWarning else TextTertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text("Shorter Flight Hours", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = CrispWhite)
                                Text("Notify when a faster flight opens", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary)
                            }
                        }
                        TactileSwitch(
                            checked = notifyShorter,
                            onCheckedChange = {
                                haptics.tap()
                                notifyShorter = it
                            },
                        )
                    }

                    if (notifyShorter) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "UNDER ${formatMinutes(roundedMins)}",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 22.sp,
                                color = CrispWhite,
                            )
                            val diff = draft.lastSeenBestMinutes - roundedMins
                            StatusPill(
                                text = if (diff > 0) "${formatMinutes(diff)} FASTER" else "ANY FASTER",
                                accentColor = StatusWarning,
                            )
                        }
                        Slider(
                            value = maxDurationMins,
                            onValueChange = { maxDurationMins = it },
                            valueRange = minHours..maxHours,
                            colors = SliderDefaults.colors(
                                thumbColor = CrispWhite,
                                activeTrackColor = StatusWarning,
                                inactiveTrackColor = BorderStrong,
                            ),
                            modifier = Modifier.testTag("max_duration_slider"),
                        )
                    }
                }
            }

            // Save button
            val updatedPlan = draft.copy(
                notifyOnPriceDrop = notifyPrice,
                targetPriceInr = roundedPrice,
                notifyOnShorterDuration = notifyShorter,
                maxDurationMinutes = roundedMins,
                isEnabled = notifyPrice || notifyShorter,
            )

            Button(
                onClick = {
                    haptics.confirm()
                    onSave(updatedPlan)
                },
                enabled = notifyPrice || notifyShorter,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrispWhite,
                    contentColor = AmoledBlack,
                    disabledContainerColor = SurfaceSubtle,
                    disabledContentColor = TextTertiary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_travel_plan_alert_button"),
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAVE TRAVEL PLAN ALERT",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }

            // Test notification button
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
                            onTestNotification(updatedPlan)
                        }
                        .testTag("test_alert_notification_button"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TEST NOTIFICATION",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite,
                        )
                    }
                }
                if (onDelete != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.heavy()
                                onDelete(draft.id)
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("delete_travel_plan_alert_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "DELETE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SilverSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatMinutes(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (m == 0) "${h}h" else "${h}h ${m.toString().padStart(2, '0')}m"
}
