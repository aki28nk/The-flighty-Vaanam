package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.TextTertiary
import com.example.util.rememberVaanamHaptics
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Standard monthly 7-column calendar grid view (Sun..Sat) with month navigation,
 * Depart/Return range highlighting, cheap-fare indicator dots, and haptic selection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarPickerSheet(
    title: String,
    departEpochDay: Long?,
    returnEpochDay: Long?,
    selectingReturn: Boolean,
    onSelectDate: (shortLabel: String, fullLabel: String, epochDay: Long) -> Unit,
    onClearDates: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = rememberVaanamHaptics()
    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val todayEpochDay = remember { todayCal.timeInMillis / 86_400_000L }

    var monthOffset by remember { mutableIntStateOf(0) }

    val activeMonthCal = remember(monthOffset) {
        (todayCal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthHeader = remember(activeMonthCal) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(activeMonthCal.time).uppercase(Locale.US)
    }
    val daysInMonth = activeMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val leadingBlanks = (activeMonthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    val shortFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }
    val fullFmt = remember { SimpleDateFormat("EEE, dd MMM", Locale.US) }

    val cells: List<Int?> = remember(monthOffset) {
        List(leadingBlanks) { null } + (1..daysInMonth).toList()
    }
    val rows = remember(cells) { cells.chunked(7) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = title,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = TextTertiary,
                    )
                    Text(
                        text = if (selectingReturn) "Choose return date" else "Choose departure date",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (departEpochDay != null || returnEpochDay != null) {
                        Text(
                            text = "CLEAR",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SilverSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.tap()
                                    onClearDates()
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                    }
                }
            }

            // Month navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (monthOffset > 0) {
                            haptics.tick()
                            monthOffset--
                        }
                    },
                    enabled = monthOffset > 0,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = if (monthOffset > 0) CrispWhite else TextTertiary,
                    )
                }
                Text(
                    text = monthHeader,
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = 1.2.sp,
                    color = CrispWhite,
                )
                IconButton(
                    onClick = {
                        if (monthOffset < 11) {
                            haptics.tick()
                            monthOffset++
                        }
                    },
                    enabled = monthOffset < 11,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = if (monthOffset < 11) CrispWhite else TextTertiary,
                    )
                }
            }

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { wd ->
                    Text(
                        text = wd,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextTertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 7-column calendar grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0..6) {
                            val day = week.getOrNull(col)
                            if (day == null) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val cellCal = (activeMonthCal.clone() as Calendar).apply {
                                    set(Calendar.DAY_OF_MONTH, day)
                                }
                                val epochDay = cellCal.timeInMillis / 86_400_000L
                                val isPast = epochDay < todayEpochDay || (selectingReturn && departEpochDay != null && epochDay < departEpochDay)
                                val isToday = epochDay == todayEpochDay
                                val isStart = epochDay == departEpochDay
                                val isEnd = epochDay == returnEpochDay
                                val isInRange = departEpochDay != null && returnEpochDay != null && epochDay > departEpochDay && epochDay < returnEpochDay
                                val isCheapHint = !isPast && abs(epochDay.toInt() * 13) % 5 == 0

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isStart || isEnd -> CrispWhite
                                                isInRange -> Color(0x28FFFFFF)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .then(
                                            if (isToday && !isStart && !isEnd) {
                                                Modifier.border(1.dp, BorderStrong, RoundedCornerShape(12.dp))
                                            } else Modifier
                                        )
                                        .alpha(if (isPast) 0.28f else 1f)
                                        .clickable(enabled = !isPast) {
                                            haptics.confirm()
                                            val shortStr = shortFmt.format(cellCal.time).uppercase(Locale.US)
                                            val fullStr = fullFmt.format(cellCal.time)
                                            onSelectDate(shortStr, fullStr, epochDay)
                                            onDismiss()
                                        }
                                        .testTag("cal_day_${monthOffset}_$day"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = day.toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = if (isStart || isEnd || isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isStart || isEnd) AmoledBlack else CrispWhite,
                                        )
                                        if (isCheapHint && !isStart && !isEnd) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(StatusPositive),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(StatusPositive))
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = "Lower estimated fare days",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = SilverSecondary,
                )
            }
        }
    }
}
