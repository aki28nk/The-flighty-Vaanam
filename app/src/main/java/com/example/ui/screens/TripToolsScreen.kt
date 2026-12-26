package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyOption
import com.example.data.model.ExpenseCategory
import com.example.data.model.TripExpense
import com.example.data.model.TripToolsTab
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.InterFontFamily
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
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun TripToolsScreen(
    state: VaanamUiState,
    initialTab: TripToolsTab,
    onBack: () -> Unit,
    onRefreshRates: () -> Unit,
    onApplyAppCurrency: (String) -> Unit,
    onAddExpense: (title: String, amountInActiveCurrency: Double, category: ExpenseCategory) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onUpdateNote: (String) -> Unit,
    onUpdateBudget: (Double) -> Unit,
    onStatusToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val haptics = rememberVaanamHaptics()
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var sharedAmountForConverter by remember { mutableStateOf("1000") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = {
                    haptics.tap()
                    onBack()
                },
                modifier = Modifier.testTag("trip_tools_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = CrispWhite,
                )
            }
            Text(
                text = "TRIP TOOLS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                color = CrispWhite,
            )
        }

        // 3-Tab Segmented Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceMatte)
                .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TripToolsTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CrispWhite else AmoledBlack.copy(alpha = 0f))
                        .clickable {
                            haptics.tick()
                            activeTab = tab
                        }
                        .testTag("tools_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) AmoledBlack else SilverSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "trip_tools_tab_anim",
            modifier = Modifier.weight(1f),
        ) { tab ->
            when (tab) {
                TripToolsTab.CONVERT -> InlineCurrencyConverterPane(
                    currencies = state.currencies,
                    activeCurrency = state.activeCurrency,
                    initialAmount = sharedAmountForConverter,
                    isLiveFxSynced = state.isLiveFxSynced,
                    onRefreshRates = onRefreshRates,
                    onApplyAppCurrency = onApplyAppCurrency,
                    onAddConvertedExpense = { label, amtInr ->
                        val rate = state.activeCurrency.rateFromInr.coerceAtLeast(0.0001)
                        onAddExpense(label, amtInr * rate, ExpenseCategory.OTHER)
                        onStatusToast("Added to expense list")
                    },
                )

                TripToolsTab.CALC -> TravelCalculatorPane(
                    activeCurrency = state.activeCurrency,
                    onSendToExpenses = { value ->
                        onAddExpense("Calculated item", value, ExpenseCategory.OTHER)
                        activeTab = TripToolsTab.EXPENSES
                        onStatusToast("Added to expenses")
                    },
                    onSendToConverter = { value ->
                        sharedAmountForConverter = if (value % 1.0 == 0.0) {
                            value.toLong().toString()
                        } else {
                            String.format(Locale.US, "%.2f", value)
                        }
                        activeTab = TripToolsTab.CONVERT
                    },
                )

                TripToolsTab.EXPENSES -> ExpensesAndNotesPane(
                    expenses = state.tripExpenses,
                    noteText = state.tripNoteText,
                    budgetInr = state.tripBudgetInr,
                    currency = state.activeCurrency,
                    onAddExpense = onAddExpense,
                    onDeleteExpense = onDeleteExpense,
                    onUpdateNote = onUpdateNote,
                    onUpdateBudget = onUpdateBudget,
                )
            }
        }
    }
}

@Composable
private fun InlineCurrencyConverterPane(
    currencies: List<CurrencyOption>,
    activeCurrency: CurrencyOption,
    initialAmount: String,
    isLiveFxSynced: Boolean,
    onRefreshRates: () -> Unit,
    onApplyAppCurrency: (String) -> Unit,
    onAddConvertedExpense: (String, Double) -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    var amountText by remember(initialAmount) { mutableStateOf(initialAmount) }
    var fromCode by remember { mutableStateOf(activeCurrency.code) }
    var toCode by remember { mutableStateOf(if (activeCurrency.code == "USD") "INR" else "USD") }
    var pickingSide by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val fromCurr = currencies.firstOrNull { it.code == fromCode } ?: activeCurrency
    val toCurr = currencies.firstOrNull { it.code == toCode } ?: activeCurrency
    val numericAmount = amountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val amountInInr = if (fromCurr.rateFromInr > 0) numericAmount / fromCurr.rateFromInr else 0.0
    val converted = amountInInr * toCurr.rateFromInr
    val unitRate = if (fromCurr.rateFromInr > 0) toCurr.rateFromInr / fromCurr.rateFromInr else 1.0
    val fmt = remember { DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)) }
    val filtered = remember(currencies, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) currencies
        else currencies.filter { it.code.lowercase().contains(q) || it.name.lowercase().contains(q) }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (pickingSide != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceMatte,
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) Text("Search currency...", color = TextTertiary, fontSize = 13.sp)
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
            }
            items(filtered, key = { it.code }) { c ->
                TactileCard(
                    backgroundColor = SurfaceMatte,
                    borderColor = BorderHairline,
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.code, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = CrispWhite, fontSize = 13.sp)
                            Text(c.name, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = SilverSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(c.symbol.take(3), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = SilverSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isLiveFxSynced) "Live FX • open.er-api.com" else "Offline FX table (${currencies.size})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = if (isLiveFxSynced) StatusPositive else SilverSecondary,
                    )
                    IconButton(onClick = {
                        haptics.tap()
                        onRefreshRates()
                    }) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Refresh FX rates", tint = CrispWhite, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                TactileCard(backgroundColor = SurfaceMatte, borderColor = BorderStrong, cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FROM (${fromCurr.code})", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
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
                                modifier = Modifier.fillMaxWidth().testTag("tools_converter_input"),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderStrong),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { pickingSide = "FROM" },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(fromCurr.code, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = {
                            haptics.confirm()
                            val tmp = fromCode
                            fromCode = toCode
                            toCode = tmp
                        },
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CrispWhite,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = "Swap currencies", tint = AmoledBlack, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            item {
                TactileCard(backgroundColor = SurfaceElevated, borderColor = BorderHairline, cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TO (${toCurr.code})", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${toCurr.symbol} ${fmt.format(converted)}",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 26.sp,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { pickingSide = "TO" },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(toCurr.code, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmoledBlack)
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1000" to "1K", "10000" to "10K", "50000" to "50K", "100000" to "100K").forEach { (raw, label) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceMatte,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptics.tick()
                                    amountText = raw
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SilverSecondary)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "1 ${fromCurr.code} = ${if (unitRate < 0.01) "%.5f".format(unitRate) else "%.4f".format(unitRate)} ${toCurr.code}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = SilverSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceMatte,
                        border = BorderStroke(1.dp, BorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = amountInInr > 0.0) {
                                haptics.confirm()
                                onAddConvertedExpense("${fmt.format(numericAmount)} ${fromCurr.code}", amountInInr)
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("+ EXPENSE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                        }
                    }
                    Button(
                        onClick = {
                            haptics.confirm()
                            onApplyAppCurrency(toCurr.code)
                        },
                        modifier = Modifier.weight(1.2f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                    ) {
                        Text("USE ${toCurr.code}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TravelCalculatorPane(
    activeCurrency: CurrencyOption,
    onSendToExpenses: (Double) -> Unit,
    onSendToConverter: (Double) -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    var expression by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<Double?>(null) }

    val previewValue = remember(expression) {
        if (expression.isBlank()) null else runCatching { evalSimpleExpression(expression) }.getOrNull()
    }
    val displayResult = remember(previewValue, lastResult) {
        val v = previewValue ?: lastResult ?: 0.0
        formatCalcNumber(v)
    }

    fun onKey(key: String) {
        haptics.tick()
        when (key) {
            "AC" -> {
                expression = ""
                lastResult = null
            }
            "DEL" -> {
                if (expression.isNotEmpty()) expression = expression.dropLast(1)
            }
            "=" -> {
                val res = runCatching { evalSimpleExpression(expression) }.getOrNull()
                if (res != null && res.isFinite()) {
                    lastResult = res
                    expression = formatCalcPlain(res)
                }
            }
            "%" -> {
                if (expression.isNotEmpty() && expression.last().isDigit()) {
                    val res = runCatching { evalSimpleExpression(expression) / 100.0 }.getOrNull()
                    if (res != null && res.isFinite()) {
                        lastResult = res
                        expression = formatCalcPlain(res)
                    }
                }
            }
            "+", "-", "×", "÷" -> {
                if (expression.isEmpty() && key != "-") return
                if (expression.isNotEmpty() && expression.last() in listOf('+', '-', '×', '÷')) {
                    expression = expression.dropLast(1) + key
                } else {
                    expression += key
                }
            }
            "." -> {
                val tail = expression.takeLastWhile { it.isDigit() || it == '.' }
                if (!tail.contains('.')) {
                    expression += if (tail.isEmpty()) "0." else "."
                }
            }
            else -> {
                expression += key
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TactileCard(
            backgroundColor = SurfaceMatte,
            borderColor = BorderStrong,
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 16.sp,
                    color = SilverSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = displayResult,
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 36.sp,
                    color = CrispWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Quick bridge buttons
        val usableVal = previewValue ?: lastResult
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = usableVal != null && usableVal > 0.0) {
                        haptics.confirm()
                        usableVal?.let(onSendToExpenses)
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "+ EXPENSE (${activeCurrency.code})",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (usableVal != null && usableVal > 0.0) CrispWhite else TextTertiary,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = usableVal != null && usableVal > 0.0) {
                        haptics.tap()
                        usableVal?.let(onSendToConverter)
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "CONVERT →",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (usableVal != null && usableVal > 0.0) CrispWhite else TextTertiary,
                    )
                }
            }
        }

        val rows = listOf(
            listOf("AC", "DEL", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", "00", ".", "="),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { key ->
                        val isEquals = key == "="
                        val isOp = key in listOf("÷", "×", "-", "+", "%")
                        val isClear = key in listOf("AC", "DEL")
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isEquals -> CrispWhite
                                isOp -> SurfaceElevated
                                isClear -> SurfaceSubtle
                                else -> SurfaceMatte
                            },
                            border = BorderStroke(1.dp, if (isEquals) CrispWhite else BorderHairline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onKey(key) }
                                .testTag("calc_key_$key"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = if (key.length > 2) 13.sp else 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEquals) AmoledBlack else if (isOp) CrispWhite else SilverSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpensesAndNotesPane(
    expenses: List<TripExpense>,
    noteText: String,
    budgetInr: Double,
    currency: CurrencyOption,
    onAddExpense: (title: String, amountInActiveCurrency: Double, category: ExpenseCategory) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onUpdateNote: (String) -> Unit,
    onUpdateBudget: (Double) -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FLIGHT) }
    var editingBudget by remember { mutableStateOf(false) }
    val rate = currency.rateFromInr.coerceAtLeast(0.0001)
    var budgetDraft by remember(budgetInr, currency.code) {
        mutableStateOf(if (budgetInr > 0.0) (budgetInr * rate).toLong().toString() else "")
    }

    val totalInr = expenses.sumOf { it.amountInr }
    val remainingInr = budgetInr - totalInr
    val progress = if (budgetInr > 0.0) (totalInr / budgetInr).toFloat().coerceIn(0f, 1f) else 0f
    val overBudget = budgetInr > 0.0 && totalInr > budgetInr

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Total & Budget Card
        item {
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = if (overBudget) StatusDelay.copy(alpha = 0.65f) else BorderStrong,
                cornerRadius = 20.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column {
                            Text("TOTAL SPENT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.2.sp, color = TextTertiary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormat.formatAmount(totalInr.toInt(), currency),
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 28.sp,
                                color = CrispWhite,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceMatte,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptics.tap()
                                    editingBudget = !editingBudget
                                },
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (budgetInr > 0.0) "EDIT BUDGET" else "+ BUDGET",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite,
                                )
                            }
                        }
                    }

                    if (editingBudget) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AmoledBlack,
                                border = BorderStroke(1.dp, BorderStrong),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                                    if (budgetDraft.isEmpty()) Text("Budget (${currency.code})", color = TextTertiary, fontSize = 13.sp)
                                    BasicTextField(
                                        value = budgetDraft,
                                        onValueChange = { raw -> budgetDraft = raw.filter { it.isDigit() || it == '.' } },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        cursorBrush = SolidColor(CrispWhite),
                                        textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp, color = CrispWhite),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    haptics.confirm()
                                    val amt = budgetDraft.toDoubleOrNull() ?: 0.0
                                    onUpdateBudget(amt / rate)
                                    editingBudget = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("SAVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (budgetInr > 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(SurfaceMatte),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (overBudget) StatusDelay else StatusPositive),
                            )
                        }
                        Text(
                            text = if (overBudget) {
                                "Over budget by ${CurrencyFormat.formatAmount((-remainingInr).toInt(), currency)}"
                            } else {
                                "${CurrencyFormat.formatAmount(remainingInr.toInt(), currency)} left of ${CurrencyFormat.formatAmount(budgetInr.toInt(), currency)}"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = if (overBudget) StatusDelay else SilverSecondary,
                        )
                    }
                }
            }
        }

        // Quick Add Expense
        item {
            TactileCard(backgroundColor = SurfaceMatte, borderColor = BorderHairline, cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD EXPENSE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = TextTertiary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmoledBlack,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.weight(1.4f).height(48.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                                if (titleInput.isEmpty()) Text("Item (e.g. Taxi)", color = TextTertiary, fontSize = 13.sp)
                                BasicTextField(
                                    value = titleInput,
                                    onValueChange = { titleInput = it },
                                    singleLine = true,
                                    cursorBrush = SolidColor(CrispWhite),
                                    textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 13.sp, color = CrispWhite),
                                    modifier = Modifier.fillMaxWidth().testTag("expense_title_input"),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmoledBlack,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                                if (amountInput.isEmpty()) Text(currency.code, color = TextTertiary, fontSize = 13.sp)
                                BasicTextField(
                                    value = amountInput,
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() || it == '.' }
                                        if (clean.count { it == '.' } <= 1) amountInput = clean
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    cursorBrush = SolidColor(CrispWhite),
                                    textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, color = CrispWhite),
                                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ExpenseCategory.entries.forEach { cat ->
                            val selected = cat == selectedCategory
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) CrispWhite else SurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) CrispWhite else BorderHairline),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptics.tick()
                                        selectedCategory = cat
                                    },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = cat.label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) AmoledBlack else SilverSecondary,
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val amt = amountInput.toDoubleOrNull() ?: 0.0
                            val cleanTitle = titleInput.trim().ifEmpty { selectedCategory.label }
                            if (amt > 0.0) {
                                haptics.confirm()
                                onAddExpense(cleanTitle, amt, selectedCategory)
                                titleInput = ""
                                amountInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_expense_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ADD EXPENSE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Logged Expenses
        if (expenses.isNotEmpty()) {
            item {
                Text("EXPENSE LOG", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = TextTertiary)
            }
            items(expenses, key = { it.id }) { exp ->
                TactileCard(backgroundColor = SurfaceMatte, borderColor = BorderHairline, cornerRadius = 14.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = CrispWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${exp.category.label} • ${exp.createdAtLabel}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = CurrencyFormat.formatAmount(exp.amountInr.toInt(), currency),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite,
                            )
                            IconButton(onClick = {
                                haptics.tick()
                                onDeleteExpense(exp.id)
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete expense", tint = TextTertiary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Mini Travel Note (auto-saved)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("MINI NOTE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = TextTertiary)
                Text("Auto-saved", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = StatusPositive)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceMatte,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    if (noteText.isEmpty()) {
                        Text(
                            text = "PNR, hotel address, packing checklist, reminders...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = TextTertiary,
                        )
                    }
                    BasicTextField(
                        value = noteText,
                        onValueChange = onUpdateNote,
                        cursorBrush = SolidColor(CrispWhite),
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = CrispWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 92.dp)
                            .testTag("mini_travel_note_input"),
                    )
                }
            }
        }
    }
}

private fun formatCalcNumber(value: Double): String {
    if (!value.isFinite()) return "Error"
    return if (value == value.toLong().toDouble() && kotlin.math.abs(value) < 1e12) {
        DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)).format(value.toLong())
    } else {
        DecimalFormat("#,##0.####", DecimalFormatSymbols(Locale.US)).format(value)
    }
}

private fun formatCalcPlain(value: Double): String {
    return if (value == value.toLong().toDouble() && kotlin.math.abs(value) < 1e12) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }
}

/**
 * Safe recursive-descent arithmetic evaluator supporting +, -, ×, ÷ with standard precedence.
 */
private fun evalSimpleExpression(raw: String): Double {
    val expr = raw.replace('×', '*').replace('÷', '/').replace(" ", "")
    var pos = 0

    fun parseNumber(): Double {
        val start = pos
        if (pos < expr.length && expr[pos] == '-') pos++
        while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
        val token = expr.substring(start, pos)
        return token.toDoubleOrNull() ?: 0.0
    }

    fun parseTerm(): Double {
        var result = parseNumber()
        while (pos < expr.length && (expr[pos] == '*' || expr[pos] == '/')) {
            val op = expr[pos++]
            val next = parseNumber()
            result = if (op == '*') result * next else if (next != 0.0) result / next else Double.NaN
        }
        return result
    }

    var result = parseTerm()
    while (pos < expr.length && (expr[pos] == '+' || expr[pos] == '-')) {
        val op = expr[pos++]
        val next = parseTerm()
        result = if (op == '+') result + next else result - next
    }
    return result
}
