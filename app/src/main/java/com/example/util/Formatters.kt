package com.example.util

import com.example.data.model.CurrencyUnit
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object FlightMath {
    private const val EARTH_RADIUS_KM = 6371.0

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun interpolate(lat1: Double, lon1: Double, lat2: Double, lon2: Double, fraction: Float): Pair<Double, Double> {
        val t = fraction.coerceIn(0f, 1f).toDouble()
        val phi1 = Math.toRadians(lat1)
        val lam1 = Math.toRadians(lon1)
        val phi2 = Math.toRadians(lat2)
        val lam2 = Math.toRadians(lon2)

        val d = 2 * kotlin.math.asin(
            sqrt(sin((phi2 - phi1) / 2).pow(2) + cos(phi1) * cos(phi2) * sin((lam2 - lam1) / 2).pow(2))
        )
        if (d < 1e-6) return lat1 to lon1

        val a = sin((1 - t) * d) / sin(d)
        val b = sin(t * d) / sin(d)
        val x = a * cos(phi1) * cos(lam1) + b * cos(phi2) * cos(lam2)
        val y = a * cos(phi1) * sin(lam1) + b * cos(phi2) * sin(lam2)
        val z = a * sin(phi1) + b * sin(phi2)

        val lat = Math.toDegrees(atan2(z, sqrt(x * x + y * y)))
        val lon = Math.toDegrees(atan2(y, x))
        return lat to lon
    }

    fun bearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dLon = Math.toRadians(lon2 - lon1)
        val y = sin(dLon) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
        val brng = Math.toDegrees(atan2(y, x))
        return ((brng + 360.0) % 360.0).toFloat()
    }

    fun formatDurationFromProgress(totalMinutes: Int, progress: Float): String {
        val rem = (totalMinutes * (1f - progress.coerceIn(0f, 1f))).roundToInt().coerceAtLeast(1)
        val h = rem / 60
        val m = rem % 60
        return "${h}h ${m.toString().padStart(2, '0')}m"
    }

    fun formatCountdownUpper(totalMinutes: Int, progress: Float): String {
        val rem = (totalMinutes * (1f - progress.coerceIn(0f, 1f))).roundToInt().coerceAtLeast(1)
        val h = rem / 60
        val m = rem % 60
        return "${h}H ${m.toString().padStart(2, '0')}M REMAINING"
    }

    fun lonToNormX(lon: Double): Float = ((lon + 180.0) / 360.0).toFloat().coerceIn(0f, 1f)
    fun latToNormY(lat: Double): Float {
        val clamped = lat.coerceIn(-80.0, 82.0)
        val rad = Math.toRadians(clamped)
        val mercN = kotlin.math.ln(kotlin.math.tan(PI / 4.0 + rad / 2.0))
        return (0.5 - mercN / (2.0 * PI)).toFloat().coerceIn(0f, 1f)
    }
}

object CurrencyFormat {
    fun formatInr(amount: Int): String {
        val s = amount.toString()
        if (s.length <= 3) return "₹$s"
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = buildString {
            for (i in rest.indices) {
                append(rest[i])
                val remaining = rest.length - i - 1
                if (remaining > 0 && remaining % 2 == 0) append(',')
            }
        }
        return "₹$grouped,$lastThree"
    }

    fun formatUsd(amountInr: Int): String {
        val usd = (amountInr / 83.1).roundToInt()
        val fmt = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))
        return "$${fmt.format(usd)}"
    }

    fun format(amountInr: Int, unit: CurrencyUnit): String = when (unit) {
        CurrencyUnit.INR -> formatInr(amountInr)
        CurrencyUnit.USD -> formatUsd(amountInr)
    }

    fun formatCompact(amountInr: Int, unit: CurrencyUnit): String = when (unit) {
        CurrencyUnit.INR -> if (amountInr >= 1000) "₹${(amountInr / 100) / 10.0}k" else "₹$amountInr"
        CurrencyUnit.USD -> formatUsd(amountInr)
    }
}
