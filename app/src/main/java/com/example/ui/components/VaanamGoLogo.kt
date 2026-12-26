package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite

/**
 * Exact matching minimalist geometric jet logo used in the Launch Screen, Header, and Adaptive Icon.
 */
@Composable
fun VaanamGoLogo(
    size: Dp = 32.dp,
    showFrame: Boolean = true,
    tint: Color = CrispWhite,
    frameColor: Color = Color(0xFF0A0A0D),
    modifier: Modifier = Modifier,
) {
    val corner = size * 0.28f
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (showFrame) {
                    Modifier
                        .clip(RoundedCornerShape(corner))
                        .background(frameColor)
                        .border(1.dp, BorderStrong, RoundedCornerShape(corner))
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val sx = this.size.width / 100f
            val sy = this.size.height / 100f
            val path = Path().apply {
                moveTo(86f * sx, 14f * sy)
                cubicTo(89.5f * sx, 17.5f * sy, 86.5f * sx, 25f * sy, 80f * sx, 31.5f * sy)
                lineTo(63f * sx, 48.5f * sy)
                lineTo(72f * sx, 86f * sy)
                lineTo(64.5f * sx, 92f * sy)
                lineTo(50f * sx, 61f * sy)
                lineTo(35f * sx, 76f * sy)
                lineTo(37.5f * sx, 89f * sy)
                lineTo(31.5f * sx, 93f * sy)
                lineTo(24f * sx, 80f * sy)
                lineTo(11f * sx, 72.5f * sy)
                lineTo(15f * sx, 66.5f * sy)
                lineTo(28f * sx, 69f * sy)
                lineTo(43f * sx, 54f * sy)
                lineTo(12f * sx, 39.5f * sy)
                lineTo(18f * sx, 32f * sy)
                lineTo(55.5f * sx, 41f * sy)
                lineTo(72.5f * sx, 24f * sy)
                cubicTo(79f * sx, 17.5f * sy, 82.5f * sx, 10.5f * sy, 86f * sx, 14f * sy)
                close()
            }
            drawPath(path = path, color = tint)
            drawCircle(color = tint.copy(alpha = 0.45f), radius = 3.2f * sx, center = Offset(14f * sx, 88f * sy))
            drawCircle(color = tint.copy(alpha = 0.25f), radius = 2.4f * sx, center = Offset(6f * sx, 95f * sy))
        }
    }
}
