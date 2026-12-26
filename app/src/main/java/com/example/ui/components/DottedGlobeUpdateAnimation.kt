package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.WorldGeoData
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.TextTertiary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class GlobeDot3D(
    val x: Float,
    val y: Float,
    val z: Float,
    val isBeacon: Boolean = false,
)

private data class ProjectedPoint(
    val sx: Float,
    val sy: Float,
    val z: Float,
)

/**
 * Seamless looping dark AMOLED cinematic dotted globe with illuminated Earth map dots
 * and a continuously orbiting aircraft with depth occlusion, glowing contrail, and strobe.
 */
@Composable
fun DottedGlobeUpdateAnimation(
    modifier: Modifier = Modifier,
    height: Dp = 188.dp,
    isUpdating: Boolean = false,
    isCompleted: Boolean = false,
    badgeText: String? = null,
    subCaption: String? = null,
) {
    // Precompute real Earth continent dots once from WorldGeoData
    val globeDots = remember { buildContinentGlobeDots() }
    val meridianDots = remember { buildSubtleGridDots() }

    val transition = rememberInfiniteTransition(label = "dotted_globe_orbit")
    val spinDuration = if (isUpdating) 7500 else 16000
    val orbitDuration = if (isUpdating) 3400 else 5800

    val spinRad by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spinDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "globe_spin",
    )

    val orbitRad by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = orbitDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "aircraft_orbit",
    )

    val pulsePhase by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beacon_pulse",
    )

    val accentColor = when {
        isCompleted -> StatusPositive
        isUpdating -> StatusPositive
        else -> CrispWhite
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF121215),
                        AmoledBlack,
                    ),
                )
            )
            .border(
                width = 1.dp,
                color = if (isUpdating || isCompleted) StatusPositive.copy(alpha = 0.42f) else BorderHairline,
                shape = RoundedCornerShape(18.dp),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = (minOf(size.width, size.height) * 0.36f).coerceAtLeast(42f)
            val orbitRadius = radius * 1.24f
            val tiltX = 0.34f // Earth axial tilt (~20 deg toward viewer)
            val orbitTiltX = 0.56f
            val orbitTiltZ = -0.32f

            // Ambient atmospheric rim glow behind the globe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isUpdating || isCompleted) 0.16f else 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.65f,
                ),
                center = Offset(cx, cy),
                radius = radius * 1.65f,
            )

            // Back half of the orbital track
            drawOrbitArc(
                cx = cx,
                cy = cy,
                orbitRadius = orbitRadius,
                orbitTiltX = orbitTiltX,
                orbitTiltZ = orbitTiltZ,
                drawFront = false,
                color = accentColor.copy(alpha = 0.14f),
            )

            // Aircraft & contrail on far side of globe (depth-occluded)
            val planePos = projectOrbitPoint(orbitRad, orbitRadius, orbitTiltX, orbitTiltZ, cx, cy)
            if (planePos.z < 0f) {
                drawOrbitTrailAndPlane(
                    orbitRad = orbitRad,
                    orbitRadius = orbitRadius,
                    orbitTiltX = orbitTiltX,
                    orbitTiltZ = orbitTiltZ,
                    cx = cx,
                    cy = cy,
                    accentColor = accentColor,
                    pulsePhase = pulsePhase,
                    isBack = true,
                )
            }

            // Inner dark sphere base so back dots feel recessed
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF141418), Color(0xFF050506)),
                    center = Offset(cx - radius * 0.22f, cy - radius * 0.22f),
                    radius = radius * 1.2f,
                ),
                center = Offset(cx, cy),
                radius = radius,
            )

            // Subtle wireframe grid dots (latitude/longitude structure)
            val cosSpin = cos(spinRad)
            val sinSpin = sin(spinRad)
            val cosTilt = cos(tiltX)
            val sinTilt = sin(tiltX)

            for (dot in meridianDots) {
                val rx = dot.x * cosSpin + dot.z * sinSpin
                val rz1 = -dot.x * sinSpin + dot.z * cosSpin
                val ry = dot.y * cosTilt - rz1 * sinTilt
                val rz = dot.y * sinTilt + rz1 * cosTilt
                if (rz > -0.2f) {
                    val alpha = ((rz + 0.2f) / 1.2f).coerceIn(0f, 1f) * 0.16f
                    drawCircle(
                        color = SilverSecondary.copy(alpha = alpha),
                        radius = 1.15f,
                        center = Offset(cx + rx * radius, cy - ry * radius),
                    )
                }
            }

            // Back-hemisphere land dots (faint, cinematic depth)
            for (dot in globeDots) {
                val rx = dot.x * cosSpin + dot.z * sinSpin
                val rz1 = -dot.x * sinSpin + dot.z * cosSpin
                val ry = dot.y * cosTilt - rz1 * sinTilt
                val rz = dot.y * sinTilt + rz1 * cosTilt
                if (rz < 0f && !dot.isBeacon) {
                    val depth = ((rz + 1f) * 0.5f).coerceIn(0.05f, 0.5f)
                    drawCircle(
                        color = CrispWhite.copy(alpha = depth * 0.16f),
                        radius = (1.15f + depth * 0.9f),
                        center = Offset(cx + rx * radius, cy - ry * radius),
                    )
                }
            }

            // Front-hemisphere illuminated map dots & pulsing city beacons
            for (dot in globeDots) {
                val rx = dot.x * cosSpin + dot.z * sinSpin
                val rz1 = -dot.x * sinSpin + dot.z * cosSpin
                val ry = dot.y * cosTilt - rz1 * sinTilt
                val rz = dot.y * sinTilt + rz1 * cosTilt
                if (rz >= 0f) {
                    val sx = cx + rx * radius
                    val sy = cy - ry * radius
                    if (dot.isBeacon) {
                        val glowAlpha = 0.22f + 0.35f * pulsePhase * rz
                        drawCircle(
                            color = accentColor.copy(alpha = glowAlpha),
                            radius = 6.5f + 2.5f * pulsePhase,
                            center = Offset(sx, sy),
                        )
                        drawCircle(
                            color = if (isUpdating || isCompleted) StatusPositive else CrispWhite,
                            radius = 2.8f + rz * 1.1f,
                            center = Offset(sx, sy),
                        )
                    } else {
                        val intensity = (0.34f + rz * 0.66f).coerceIn(0.3f, 1.0f)
                        drawCircle(
                            color = CrispWhite.copy(alpha = intensity * 0.92f),
                            radius = 1.65f + rz * 1.35f,
                            center = Offset(sx, sy),
                        )
                    }
                }
            }

            // Crisp monochrome atmospheric edge ring
            drawCircle(
                color = accentColor.copy(alpha = if (isUpdating || isCompleted) 0.45f else 0.26f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.3f),
            )

            // Front half of the orbital track
            drawOrbitArc(
                cx = cx,
                cy = cy,
                orbitRadius = orbitRadius,
                orbitTiltX = orbitTiltX,
                orbitTiltZ = orbitTiltZ,
                drawFront = true,
                color = accentColor.copy(alpha = if (isUpdating || isCompleted) 0.40f else 0.25f),
            )

            // Aircraft & contrail on front side of globe
            if (planePos.z >= 0f) {
                drawOrbitTrailAndPlane(
                    orbitRad = orbitRad,
                    orbitRadius = orbitRadius,
                    orbitTiltX = orbitTiltX,
                    orbitTiltZ = orbitTiltZ,
                    cx = cx,
                    cy = cy,
                    accentColor = accentColor,
                    pulsePhase = pulsePhase,
                    isBack = false,
                )
            }
        }

        // Top-left live status pill overlay
        if (!badgeText.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AmoledBlack.copy(alpha = 0.72f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isUpdating || isCompleted) StatusPositive else CrispWhite.copy(alpha = pulsePhase)),
                )
                Text(
                    text = badgeText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = if (isUpdating || isCompleted) StatusPositive else CrispWhite,
                )
            }
        }

        // Bottom caption overlay
        if (!subCaption.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = subCaption,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 0.9.sp,
                    color = TextTertiary,
                )
            }
        }
    }
}

private fun projectOrbitPoint(
    angle: Float,
    orbitRadius: Float,
    tiltX: Float,
    tiltZ: Float,
    cx: Float,
    cy: Float,
): ProjectedPoint {
    val x0 = orbitRadius * cos(angle)
    val z0 = orbitRadius * sin(angle)
    val y0 = 0f

    // Tilt around X
    val y1 = y0 * cos(tiltX) - z0 * sin(tiltX)
    val z1 = y0 * sin(tiltX) + z0 * cos(tiltX)

    // Roll around Z
    val x2 = x0 * cos(tiltZ) - y1 * sin(tiltZ)
    val y2 = x0 * sin(tiltZ) + y1 * cos(tiltZ)

    return ProjectedPoint(
        sx = cx + x2,
        sy = cy + y2,
        z = z1,
    )
}

private fun DrawScope.drawOrbitArc(
    cx: Float,
    cy: Float,
    orbitRadius: Float,
    orbitTiltX: Float,
    orbitTiltZ: Float,
    drawFront: Boolean,
    color: Color,
) {
    val steps = 72
    var prev: ProjectedPoint? = null
    for (i in 0..steps) {
        val a = (i.toFloat() / steps) * (2.0 * PI).toFloat()
        val p = projectOrbitPoint(a, orbitRadius, orbitTiltX, orbitTiltZ, cx, cy)
        val shouldDraw = if (drawFront) p.z >= 0f else p.z < 0f
        if (prev != null && shouldDraw) {
            drawLine(
                color = color,
                start = Offset(prev.sx, prev.sy),
                end = Offset(p.sx, p.sy),
                strokeWidth = if (drawFront) 1.4f else 1.0f,
                cap = StrokeCap.Round,
            )
        }
        prev = p
    }
}

private fun DrawScope.drawOrbitTrailAndPlane(
    orbitRad: Float,
    orbitRadius: Float,
    orbitTiltX: Float,
    orbitTiltZ: Float,
    cx: Float,
    cy: Float,
    accentColor: Color,
    pulsePhase: Float,
    isBack: Boolean,
) {
    val trailSteps = 18
    val trailSpan = 1.05f
    for (i in trailSteps downTo 1) {
        val frac = i.toFloat() / trailSteps
        val a = orbitRad - frac * trailSpan
        val p = projectOrbitPoint(a, orbitRadius, orbitTiltX, orbitTiltZ, cx, cy)
        val alpha = (1f - frac) * (if (isBack) 0.25f else 0.78f)
        drawCircle(
            color = accentColor.copy(alpha = alpha),
            radius = (1f - frac * 0.5f) * (if (isBack) 1.5f else 2.6f),
            center = Offset(p.sx, p.sy),
        )
    }

    val curr = projectOrbitPoint(orbitRad, orbitRadius, orbitTiltX, orbitTiltZ, cx, cy)
    val ahead = projectOrbitPoint(orbitRad + 0.05f, orbitRadius, orbitTiltX, orbitTiltZ, cx, cy)
    val headingDeg = (atan2(ahead.sy - curr.sy, ahead.sx - curr.sx) * 180.0 / PI).toFloat() + 90f
    val depthScale = if (isBack) 0.78f else 1.08f
    val planeAlpha = if (isBack) 0.55f else 1.0f

    // Subtle navigation strobe halo around aircraft
    if (!isBack) {
        drawCircle(
            color = accentColor.copy(alpha = 0.24f * pulsePhase),
            radius = 12f + 4f * pulsePhase,
            center = Offset(curr.sx, curr.sy),
        )
    }

    rotate(degrees = headingDeg, pivot = Offset(curr.sx, curr.sy)) {
        val s = 10.5f * depthScale
        val planePath = Path().apply {
            // Crisp minimalist top-down aircraft silhouette pointing UP (headingDeg already aligns +90°)
            moveTo(curr.sx, curr.sy - s * 1.15f) // Nose
            lineTo(curr.sx + s * 0.20f, curr.sy - s * 0.35f)
            lineTo(curr.sx + s * 1.05f, curr.sy + s * 0.22f) // Right wing tip
            lineTo(curr.sx + s * 1.05f, curr.sy + s * 0.42f)
            lineTo(curr.sx + s * 0.20f, curr.sy + s * 0.16f)
            lineTo(curr.sx + s * 0.17f, curr.sy + s * 0.72f)
            lineTo(curr.sx + s * 0.52f, curr.sy + s * 0.96f) // Right tailplane
            lineTo(curr.sx + s * 0.52f, curr.sy + s * 1.10f)
            lineTo(curr.sx, curr.sy + s * 0.92f)
            lineTo(curr.sx - s * 0.52f, curr.sy + s * 1.10f)
            lineTo(curr.sx - s * 0.52f, curr.sy + s * 0.96f) // Left tailplane
            lineTo(curr.sx - s * 0.17f, curr.sy + s * 0.72f)
            lineTo(curr.sx - s * 0.20f, curr.sy + s * 0.16f)
            lineTo(curr.sx - s * 1.05f, curr.sy + s * 0.42f)
            lineTo(curr.sx - s * 1.05f, curr.sy + s * 0.22f) // Left wing tip
            lineTo(curr.sx - s * 0.20f, curr.sy - s * 0.35f)
            close()
        }
        drawPath(planePath, color = Color.White.copy(alpha = planeAlpha))
        // Strobe tail dot
        drawCircle(
            color = accentColor.copy(alpha = if (isBack) 0.3f else pulsePhase),
            radius = 2.0f * depthScale,
            center = Offset(curr.sx, curr.sy + s * 0.90f),
        )
    }
}

private fun latLonToSphere(latDeg: Double, lonDeg: Double): Triple<Float, Float, Float> {
    val lat = latDeg * PI / 180.0
    val lon = lonDeg * PI / 180.0
    val cosLat = cos(lat)
    val x = (cosLat * sin(lon)).toFloat()
    val y = sin(lat).toFloat()
    val z = (cosLat * cos(lon)).toFloat()
    return Triple(x, y, z)
}

private fun pointInPolygon(lat: Double, lon: Double, poly: List<WorldGeoData.GeoPoint>): Boolean {
    var inside = false
    var j = poly.lastIndex
    for (i in poly.indices) {
        val yi = poly[i].lat
        val xi = poly[i].lon
        val yj = poly[j].lat
        val xj = poly[j].lon
        val intersect = ((yi > lat) != (yj > lat)) &&
            (lon < (xj - xi) * (lat - yi) / ((yj - yi).takeIf { kotlin.math.abs(it) > 1e-9 } ?: 1e-9) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

private fun buildContinentGlobeDots(): List<GlobeDot3D> {
    val result = mutableListOf<GlobeDot3D>()
    val latStep = 6.0
    var lat = -54.0
    while (lat <= 78.0) {
        val cosLat = cos(lat * PI / 180.0).coerceAtLeast(0.2)
        val lonStep = (latStep / cosLat).coerceIn(6.0, 26.0)
        var lon = -180.0
        while (lon < 180.0) {
            val isLand = WorldGeoData.continents.any { poly -> pointInPolygon(lat, lon, poly) }
            if (isLand) {
                val (x, y, z) = latLonToSphere(lat, lon)
                result.add(GlobeDot3D(x, y, z, isBeacon = false))
            }
            lon += lonStep
        }
        lat += latStep
    }

    // Major illuminated hub beacons (Chennai, London, Dubai, Singapore, New York, Tokyo, Sydney)
    val beacons = listOf(
        13.0 to 80.2, // MAA
        51.5 to -0.1, // LHR
        25.2 to 55.3, // DXB
        1.3 to 103.8, // SIN
        40.7 to -74.0, // JFK
        35.6 to 139.7, // HND
        -33.8 to 151.2, // SYD
    )
    beacons.forEach { (bLat, bLon) ->
        val (x, y, z) = latLonToSphere(bLat, bLon)
        result.add(GlobeDot3D(x, y, z, isBeacon = true))
    }

    return result
}

private fun buildSubtleGridDots(): List<GlobeDot3D> {
    val result = mutableListOf<GlobeDot3D>()
    val lats = listOf(-45.0, -22.5, 0.0, 22.5, 45.0, 67.5)
    for (lat in lats) {
        val count = if (lat == 0.0) 36 else 24
        for (i in 0 until count) {
            val lon = -180.0 + (360.0 / count) * i
            val (x, y, z) = latLonToSphere(lat, lon)
            val len = sqrt(x * x + y * y + z * z).coerceAtLeast(0.001f)
            result.add(GlobeDot3D(x / len, y / len, z / len))
        }
    }
    return result
}
