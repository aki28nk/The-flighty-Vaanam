package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppTab
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.GlassActiveChip
import com.example.ui.theme.GlassPillBorder
import com.example.ui.theme.GlassPillFill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary

@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceMatte,
    borderColor: Color = BorderHairline,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = CrispWhite.copy(alpha = 0.14f)),
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        contentColor = CrispWhite,
    ) {
        Column(content = content)
    }
}

/**
 * Compact floating frosted-glass bottom pill exclusively for top-level navigation.
 * Strictly respects WindowInsets.navigationBars.
 */
@Composable
fun FloatingGlassNavBar(
    activeTab: AppTab,
    unreadAlertsCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = AppTab.entries
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        val pillShape = RoundedCornerShape(34.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(pillShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD91A1A1D),
                            GlassPillFill,
                            Color(0xE00A0A0B),
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassPillBorder,
                            Color(0x18FFFFFF),
                            Color(0x28FFFFFF),
                        )
                    ),
                    shape = pillShape,
                )
                .padding(5.dp),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tabWidth = maxWidth / tabs.size
                val selectedIdx = tabs.indexOf(activeTab).coerceAtLeast(0)
                val pillOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIdx,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "nav_pill_offset",
                )

                // Sliding frosted active capsule
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .background(GlassActiveChip)
                        .border(0.75.dp, Color(0x30FFFFFF), RoundedCornerShape(28.dp))
                )

                val haptics = com.example.util.rememberVaanamHaptics()
                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { tab ->
                        val isSelected = tab == activeTab
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) CrispWhite else SilverSecondary,
                            label = "nav_item_color",
                        )
                        val icon = when (tab) {
                            AppTab.SEARCH -> if (isSelected) Icons.Rounded.Search else Icons.Outlined.Search
                            AppTab.PRICES -> Icons.Outlined.AttachMoney
                            AppTab.LIVE_MAP -> if (isSelected) Icons.Rounded.Map else Icons.Outlined.Map
                            AppTab.ALERTS -> if (isSelected) Icons.Rounded.Notifications else Icons.Outlined.Notifications
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = CrispWhite.copy(alpha = 0.16f)),
                                    onClick = {
                                        haptics.tick()
                                        onSelectTab(tab)
                                    },
                                )
                                .testTag("nav_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = contentColor,
                                        modifier = Modifier.size(21.dp),
                                    )
                                    if (tab == AppTab.ALERTS && unreadAlertsCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(CrispWhite)
                                                .border(1.dp, AmoledBlack, CircleShape)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        letterSpacing = 0.2.sp,
                                    ),
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
fun IataTagPill(
    code: String,
    modifier: Modifier = Modifier,
    inverted: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (inverted) CrispWhite else SurfaceSubtle)
            .border(1.dp, if (inverted) CrispWhite else BorderStrong, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = "[$code]",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (inverted) AmoledBlack else CrispWhite,
            maxLines = 1,
        )
    }
}

@Composable
fun AirlineLogoBadge(
    code: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderStrong, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            when (code.uppercase()) {
                "AI" -> {
                    // Geometric wing arc emblem
                    drawArc(
                        color = Color(0x38FFFFFF),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        style = Stroke(width = 1.6f, cap = StrokeCap.Round),
                    )
                }
                "EK" -> {
                    drawLine(
                        color = Color(0x30FFFFFF),
                        start = Offset(4f, 4f),
                        end = Offset(this.size.width - 4f, this.size.height - 4f),
                        strokeWidth = 1.2f,
                    )
                }
                "BA" -> {
                    drawLine(
                        color = Color(0x45FFFFFF),
                        start = Offset(4f, this.size.height - 6f),
                        end = Offset(this.size.width - 4f, this.size.height - 6f),
                        strokeWidth = 1.6f,
                    )
                }
                else -> {
                    drawCircle(
                        color = Color(0x22FFFFFF),
                        radius = this.size.minDimension / 2.2f,
                        style = Stroke(width = 1.1f),
                    )
                }
            }
        }
        Text(
            text = code.uppercase().take(2),
            fontFamily = DotMatrixFontFamily,
            fontSize = 15.sp,
            letterSpacing = 1.sp,
            color = CrispWhite,
            maxLines = 1,
        )
    }
}

@Composable
fun RouteProgressTrack(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    activeColor: Color = CrispWhite,
    trackColor: Color = BorderStrong,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.CenterStart,
    ) {
        val clamped = progress.coerceIn(0.04f, 0.96f)
        val trackW = maxWidth
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) {
            val cy = size.height / 2f
            val endX = size.width
            val splitX = endX * clamped

            // Remaining dashed track
            drawLine(
                color = trackColor,
                start = Offset(splitX, cy),
                end = Offset(endX - 4f, cy),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
            )
            // Flown crisp track
            drawLine(
                color = activeColor,
                start = Offset(4f, cy),
                end = Offset(splitX, cy),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
            // Origin & Destination endpoints
            drawCircle(color = activeColor, radius = 4.5f, center = Offset(4.5f, cy))
            drawCircle(color = SurfaceMatte, radius = 4.5f, center = Offset(endX - 4.5f, cy))
            drawCircle(
                color = activeColor,
                radius = 4.5f,
                center = Offset(endX - 4.5f, cy),
                style = Stroke(width = 2f),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Flight,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier
                .offset(x = (trackW * clamped - 9.dp).coerceAtLeast(0.dp))
                .size(18.dp)
                .rotate(90f),
        )
    }
}

@Composable
fun InlineRouteConnector(
    originIata: String,
    destinationIata: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = originIata,
            fontFamily = DotMatrixFontFamily,
            fontSize = if (compact) 24.sp else 30.sp,
            letterSpacing = 1.sp,
            color = CrispWhite,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            ) {
                drawLine(
                    color = BorderHighlightColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f),
                )
            }
            Box(
                modifier = Modifier
                    .background(SurfaceMatte)
                    .padding(horizontal = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flight,
                    contentDescription = null,
                    tint = CrispWhite,
                    modifier = Modifier
                        .size(if (compact) 16.dp else 20.dp)
                        .rotate(90f),
                )
            }
        }
        Text(
            text = destinationIata,
            fontFamily = DotMatrixFontFamily,
            fontSize = if (compact) 24.sp else 30.sp,
            letterSpacing = 1.sp,
            color = CrispWhite,
            maxLines = 1,
        )
    }
}

private val BorderHighlightColor = Color(0xFF4A4A50)

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = CrispWhite,
    filledWhite: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (filledWhite) CrispWhite else SurfaceSubtle)
            .border(1.dp, if (filledWhite) CrispWhite else BorderStrong, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (filledWhite) AmoledBlack else accentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun SectionHeaderLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
            color = TextTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        trailing?.invoke()
    }
}

@Composable
fun MonochromeDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BorderHairline),
    )
}

@Composable
fun TactileSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "switch_thumb",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) CrispWhite else SurfaceSubtle,
        label = "switch_track",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) CrispWhite else BorderStrong,
        label = "switch_border",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) AmoledBlack else SilverPrimary,
        label = "switch_thumb_color",
    )

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
                .border(1.dp, borderColor, RoundedCornerShape(50)),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}
