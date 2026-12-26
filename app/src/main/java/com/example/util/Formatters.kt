package com.example.util

import com.example.data.model.CurrencyOption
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

    fun cardinalDirection(bearingDeg: Float): String {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = (((bearingDeg + 22.5f) % 360f) / 45f).toInt().coerceIn(0, 7)
        return dirs[idx]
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

    fun estimatedFlightDuration(km: Double): String {
        val mins = ((km / 810.0) * 60.0).roundToInt().coerceAtLeast(50)
        val h = mins / 60
        val m = mins % 60
        return "${h}h ${m.toString().padStart(2, '0')}m"
    }

    fun lonToNormX(lon: Double): Float = ((lon + 180.0) / 360.0).toFloat().coerceIn(0f, 1f)
    fun latToNormY(lat: Double): Float {
        val clamped = lat.coerceIn(-70.0, 80.0)
        val rad = Math.toRadians(clamped)
        val mercN = kotlin.math.ln(kotlin.math.tan(PI / 4.0 + rad / 2.0))
        return (0.5 - mercN / (2.0 * PI)).toFloat().coerceIn(0f, 1f)
    }

    fun normXToLon(nx: Float): Double = (nx.coerceIn(0f, 1f) * 360.0) - 180.0
    fun normYToLat(ny: Float): Double {
        val mercN = (0.5 - ny.coerceIn(0.05f, 0.95f)) * 2.0 * PI
        return Math.toDegrees(2.0 * kotlin.math.atan(kotlin.math.exp(mercN)) - PI / 2.0).coerceIn(-70.0, 80.0)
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

    fun formatAmount(amountInr: Int, currency: CurrencyOption): String {
        if (currency.code == "INR") return formatInr(amountInr)
        val converted = amountInr * currency.rateFromInr
        val fmt = if (converted < 10.0) {
            DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
        } else {
            DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))
        }
        val sym = currency.symbol
        val sep = if (sym.length > 1 && sym.last().isLetter()) " " else ""
        return "$sym$sep${fmt.format(converted)}"
    }

    fun formatSecondary(amountInr: Int, primary: CurrencyOption, fallbackUsdRate: Double): String {
        return if (primary.code == "USD") {
            formatInr(amountInr)
        } else {
            val usd = (amountInr * fallbackUsdRate).roundToInt()
            val fmt = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))
            "$${fmt.format(usd)}"
        }
    }
}
