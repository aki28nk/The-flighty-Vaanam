package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CurrencyOption
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.util.rememberVaanamHaptics
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Interactive Currency Converter supporting ALL world ISO-4217 currencies with instant cross-rate math,
 * swap button, quick amount presets, live FX refresh, and one-tap "Use as App Currency".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterSheet(
    currencies: List<CurrencyOption>,
    initialFromCode: String,
    isLiveFxSynced: Boolean,
    onRefreshRates: () -> Unit,
    onApplyAppCurrency: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    var amountText by remember { mutableStateOf("48200") }
    var fromCode by remember { mutableStateOf(initialFromCode) }
    var toCode by remember { mutableStateOf(if (initialFromCode == "USD") "INR" else "USD") }
    var pickingSide by remember { mutableStateOf<String?>(null) } // "FROM" or "TO"
    var searchQuery by remember { mutableStateOf("") }
    var swapAngle by remember { mutableFloatStateOf(0f) }
    val animSwap by animateFloatAsState(swapAngle, spring(dampingRatio = 0.65f), label = "conv_swap")

    val fromCurr = currencies.firstOrNull { it.code == fromCode } ?: currencies.first()
    val toCurr = currencies.firstOrNull { it.code == toCode } ?: currencies.first()

    val numericAmount = amountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val amountInInr = if (fromCurr.rateFromInr > 0) numericAmount / fromCurr.rateFromInr else 0.0
    val converted = amountInInr * toCurr.rateFromInr
    val unitRate = if (fromCurr.rateFromInr > 0) toCurr.rateFromInr / fromCurr.rateFromInr else 1.0

    val fmt = remember { DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)) }
    val fmtWhole = remember { DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)) }

    val filteredCurrencies = remember(currencies, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) currencies
        else currencies.filter {
            it.code.lowercase().contains(q) || it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q)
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "CURRENCY CONVERTER • ${currencies.size} LIVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp,
                        color = TextTertiary,
                    )
                    Text(
                        text = if (isLiveFxSynced) "Live FX synced • open.er-api.com" else "Instant offline FX engine",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = if (isLiveFxSynced) StatusPositive else SilverSecondary,
                    )
                }
                Row {
                    IconButton(onClick = {
                        haptics.tap()
                        onRefreshRates()
                    }) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Refresh FX", tint = CrispWhite)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                    }
                }
            }

            if (pickingSide != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmoledBlack,
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) Text("Search $pickingSide currency...", color = TextTertiary, fontSize = 13.sp)
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                cursorBrush = SolidColor(CrispWhite),
                                textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 14.sp, color = CrispWhite),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filteredCurrencies, key = { it.code }) { c ->
                        TactileCard(
                            backgroundColor = SurfaceElevated,
                            cornerRadius = 12.dp,
                            onClick = {
                                haptics.tick()
                                if (pickingSide == "FROM") fromCode = c.code else toCode = c.code
                                pickingSide = null
                                searchQuery = ""
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    Text(c.symbol.take(3), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = CrispWhite, fontSize = 13.sp)
                                    Column {
                                        Text(c.code, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = CrispWhite, fontSize = 13.sp)
                                        Text(c.name, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Converter main cards
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // FROM card
                        TactileCard(backgroundColor = SurfaceElevated, borderColor = BorderStrong, cornerRadius = 18.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp).padding(end = 36.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AMOUNT (${fromCurr.code})", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.2.sp, color = TextTertiary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    BasicTextField(
                                        value = amountText,
                                        onValueChange = { raw ->
                                            val clean = raw.filter { it.isDigit() || it == '.' }
                                            if (clean.count { it == '.' } <= 1) amountText = clean
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        cursorBrush = SolidColor(CrispWhite),
                                        textStyle = TextStyle(fontFamily = DotMatrixFontFamily, fontSize = 26.sp, color = CrispWhite),
                                        modifier = Modifier.fillMaxWidth().testTag("converter_amount_input"),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceSubtle,
                                    border = BorderStroke(1.dp, BorderStrong),
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable {
                                        haptics.tap()
                                        pickingSide = "FROM"
                                    },
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(fromCurr.code, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // TO card
                        TactileCard(backgroundColor = SurfaceElevated, borderColor = BorderHairline, cornerRadius = 18.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp).padding(end = 36.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("CONVERTED (${toCurr.code})", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.2.sp, color = TextTertiary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedContent(
                                        targetState = "${toCurr.symbol} ${if (converted < 100.0) fmt.format(converted) else fmtWhole.format(converted)}",
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "conv_out",
                                    ) { result ->
                                        Text(
                                            text = result,
                                            fontFamily = DotMatrixFontFamily,
                                            fontSize = 26.sp,
                                            color = CrispWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CrispWhite,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable {
                                        haptics.tap()
                                        pickingSide = "TO"
                                    },
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(toCurr.code, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.confirm()
                            swapAngle += 180f
                            val tmp = fromCode
                            fromCode = toCode
                            toCode = tmp
                        },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CrispWhite,
                            border = BorderStroke(2.dp, SurfaceMatte),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = "Swap currencies", tint = AmoledBlack, modifier = Modifier.size(20.dp).rotate(animSwap))
                            }
                        }
                    }
                }

                // Quick preset amounts
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("10000" to "10K", "25000" to "25K", "48200" to "48.2K", "100000" to "100K").forEach { (raw, label) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceSubtle,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).clickable {
                                haptics.tick()
                                amountText = raw
                            },
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SilverSecondary)
                            }
                        }
                    }
                }

                Text(
                    text = "1 ${fromCurr.code} = ${if (unitRate < 0.01) "%.5f".format(unitRate) else "%.4f".format(unitRate)} ${toCurr.code}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = SilverSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )

                Button(
                    onClick = {
                        haptics.confirm()
                        onApplyAppCurrency(toCurr.code)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("apply_converted_currency_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                ) {
                    Text(
                        text = "USE ${toCurr.code} FOR ALL PRICES",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    )
                }
            }
        }
    }
}
