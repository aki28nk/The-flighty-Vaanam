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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.util.rememberVaanamHaptics
import com.example.widget.VaanamWidgetUpdater
import kotlin.math.roundToInt

/**
 * Quick-access Home Screen Widgets sheet opened from the top-bar Widgets icon.
 * Displays live AMOLED previews and one-tap Pin buttons for both VaanamGo widgets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsQuickSheet(
    state: VaanamUiState,
    onStatusToast: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberVaanamHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedFlight = state.selectedFlight
    val currency = state.activeCurrency
    val lowPrice = state.offers.minOfOrNull { it.priceInr } ?: 0
    val bestMins = state.offers.minOfOrNull { it.durationMinutes } ?: 0
    val routeTitle = "${state.searchQuery.origin.iata} → ${state.searchQuery.destination.iata}"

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
                .padding(bottom = 26.dp),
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
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(SurfaceElevated)
                            .border(1.dp, BorderStrong, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = "Widgets",
                            tint = CrispWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "HOME WIDGETS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.3.sp,
                            color = CrispWhite,
                        )
                        Text(
                            text = "Tap Pin to place on your Android home screen",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = SilverSecondary,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("widgets_sheet_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close widgets sheet", tint = SilverSecondary)
                }
            }

            // Widget 1: Live Flight Tracker Preview + Pin button
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AmoledBlack,
                border = BorderStroke(1.dp, BorderStrong),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Flight, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(14.dp))
                            Text(
                                text = "LIVE • ${selectedFlight?.flightNumber ?: "AI 129"}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                        Text(
                            text = if (selectedFlight?.isDelayed == true) "DELAY +${selectedFlight.delayMinutes}M" else "ON TIME",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedFlight?.isDelayed == true) StatusDelay else StatusPositive,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedFlight?.origin?.iata ?: "MAA",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 20.sp,
                            color = CrispWhite,
                        )
                        LinearProgressIndicator(
                            progress = { (selectedFlight?.progress ?: 0.56f).coerceIn(0.05f, 0.98f) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = CrispWhite,
                            trackColor = SurfaceSubtle,
                        )
                        Text(
                            text = selectedFlight?.destination?.iata ?: "LHR",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 20.sp,
                            color = CrispWhite,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${selectedFlight?.terminal ?: "T2"} • ${selectedFlight?.gate ?: "G14"} • ${selectedFlight?.altitudeFt?.let { "%,d".format(it) } ?: "38,000"} FT",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.confirm()
                                    val ok = VaanamWidgetUpdater.requestPinLiveWidget(context)
                                    onStatusToast(if (ok) "Pinning Live Flight widget..." else "Long-press home screen → Widgets → VaanamGo")
                                }
                                .testTag("quick_pin_live_widget_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(16.dp))
                                Text("PIN LIVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }
            }

            // Widget 2: Price Watch Preview + Pin button
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AmoledBlack,
                border = BorderStroke(1.dp, BorderStrong),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(14.dp))
                            Text(
                                text = "PRICE WATCH • $routeTitle",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                        }
                        Text(
                            text = if (state.isLiveFareData) "LIVE" else "EST.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isLiveFareData) StatusPositive else SilverSecondary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lowPrice > 0) CurrencyFormat.formatAmount(lowPrice, currency) else "—",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 22.sp,
                                color = CrispWhite,
                            )
                            Text(
                                text = "FASTEST ${if (bestMins > 0) formatMinutes(bestMins) else "—"} • ${state.travelPlanAlerts.count { it.isEnabled }} PLAN${if (state.travelPlanAlerts.count { it.isEnabled } == 1) "" else "S"}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.confirm()
                                    val ok = VaanamWidgetUpdater.requestPinPriceWidget(context)
                                    onStatusToast(if (ok) "Pinning Price Watch widget..." else "Long-press home screen → Widgets → VaanamGo")
                                }
                                .testTag("quick_pin_price_widget_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(16.dp))
                                Text("PIN PRICE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                            }
                        }
                    }
                }
            }
        }
    }
}
