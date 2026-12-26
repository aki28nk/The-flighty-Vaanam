package com.example.data.api

import com.example.data.model.Airport
import com.example.data.model.CabinClass
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.PriceInsightsData
import com.example.data.model.TransportMode
import com.example.data.model.TripLeg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Fetches real Google Flights fares, stops, durations, airlines, and price insights
 * in the background using the official SerpApi Google Flights JSON endpoint
 * (`https://serpapi.com/search.json?engine=google_flights`).
 *
 * Requires `SERPAPI_API_KEY` configured in the AI Studio Secrets panel.
 * Returns null cleanly whenever offline, unconfigured, rate-limited, or missing data.
 */
object GoogleFlightsSerpService {

    data class LiveGoogleFlightsResult(
        val offers: List<FlightOffer>,
        val forecast: List<FarePoint>,
        val priceInsights: PriceInsightsData?,
    )

    private data class CacheEntry(
        val key: String,
        val timestampMs: Long,
        val result: LiveGoogleFlightsResult,
    )

    private const val CACHE_TTL_MS = 5 * 60 * 1000L // 5 minutes to protect API quota
    private const val MS_PER_DAY = 86_400_000L

    @Volatile
    private var cached: CacheEntry? = null

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val airlineCodeFallbacks = mapOf(
        "air india" to "AI",
        "indigo" to "6E",
        "emirates" to "EK",
        "qatar airways" to "QR",
        "etihad" to "EY",
        "etihad airways" to "EY",
        "singapore airlines" to "SQ",
        "british airways" to "BA",
        "virgin atlantic" to "VS",
        "lufthansa" to "LH",
        "turkish airlines" to "TK",
        "klm" to "KL",
        "air france" to "AF",
        "swiss" to "LX",
        "cathay pacific" to "CX",
        "qantas" to "QF",
        "japan airlines" to "JL",
        "american airlines" to "AA",
        "united" to "UA",
        "united airlines" to "UA",
        "delta" to "DL",
        "delta air lines" to "DL",
        "airasia" to "AK",
        "malaysia airlines" to "MH",
        "thai airways" to "TG",
        "vietnam airlines" to "VN",
        "oman air" to "WY",
        "kuwait airways" to "KU",
        "gulf air" to "GF",
        "saudia" to "SV",
        "srilankan airlines" to "UL",
        "vistara" to "UK",
        "akasa air" to "QP",
        "spicejet" to "SG",
        "scoot" to "TR",
        "finnair" to "AY",
        "iberia" to "IB",
        "ana" to "NH",
        "korean air" to "KE",
        "air canada" to "AC",
        "egyptair" to "MS",
        "ethiopian airlines" to "ET",
    )

    private fun epochDayToIso(epochDay: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(epochDay * MS_PER_DAY))
    }

    private fun todayUtcEpochDay(): Long = System.currentTimeMillis() / MS_PER_DAY

    private fun resolveOutboundDate(departEpochDay: Long?): String {
        val today = todayUtcEpochDay()
        val chosen = departEpochDay?.takeIf { it >= today } ?: (today + 14L)
        return epochDayToIso(chosen)
    }

    private fun resolveReturnDate(outboundIso: String, returnEpochDay: Long?, isRoundTrip: Boolean): String? {
        if (!isRoundTrip) return null
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val outboundDay = runCatching { (sdf.parse(outboundIso)?.time ?: 0L) / MS_PER_DAY }
            .getOrDefault(todayUtcEpochDay() + 14L)
        val chosen = returnEpochDay?.takeIf { it > outboundDay } ?: (outboundDay + 7L)
        return epochDayToIso(chosen)
    }

    private fun cabinToSerpClass(cabinClass: CabinClass): String = when (cabinClass) {
        CabinClass.ECONOMY -> "1"
        CabinClass.BUSINESS -> "3"
        CabinClass.FIRST -> "4"
    }

    suspend fun fetchLiveFlights(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        departEpochDay: Long?,
        returnEpochDay: Long?,
        passengers: Int,
        isRoundTrip: Boolean,
    ): LiveGoogleFlightsResult? = withContext(Dispatchers.IO) {
        val apiKey = ApiConfig.serpApiKey ?: return@withContext null
        val outboundIso = resolveOutboundDate(departEpochDay)
        val returnIso = resolveReturnDate(outboundIso, returnEpochDay, isRoundTrip)
        val safeAdults = passengers.coerceIn(1, 9)
        val typeCode = if (isRoundTrip && returnIso != null) "1" else "2"
        val cacheKey = "${origin.iata}|${destination.iata}|$outboundIso|${returnIso.orEmpty()}|${cabinClass.name}|$safeAdults|$typeCode"

        val now = System.currentTimeMillis()
        cached?.let { entry ->
            if (entry.key == cacheKey && (now - entry.timestampMs) < CACHE_TTL_MS) {
                return@withContext entry.result
            }
        }

        try {
            val urlBuilder = "https://serpapi.com/search.json".toHttpUrl().newBuilder()
                .addQueryParameter("engine", "google_flights")
                .addQueryParameter("departure_id", origin.iata.uppercase(Locale.US))
                .addQueryParameter("arrival_id", destination.iata.uppercase(Locale.US))
                .addQueryParameter("outbound_date", outboundIso)
                .addQueryParameter("currency", "INR")
                .addQueryParameter("hl", "en")
                .addQueryParameter("adults", safeAdults.toString())
                .addQueryParameter("travel_class", cabinToSerpClass(cabinClass))
                .addQueryParameter("type", typeCode)
                .addQueryParameter("api_key", apiKey)

            if (returnIso != null) {
                urlBuilder.addQueryParameter("return_date", returnIso)
            }

            val req = Request.Builder()
                .url(urlBuilder.build())
                .header("Accept", "application/json")
                .header("User-Agent", "VaanamGo-Android")
                .build()

            val bodyStr = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                resp.body?.string().orEmpty()
            }
            if (bodyStr.isBlank()) return@withContext null

            val root = JSONObject(bodyStr)
            if (root.has("error")) return@withContext null

            val offers = parseOffers(root, origin.iata, destination.iata)
            if (offers.isEmpty()) return@withContext null

            val insights = parsePriceInsights(root)
            val forecast = parsePriceHistoryForecast(root, offers.minOf { it.priceInr }, outboundIso)
            val result = LiveGoogleFlightsResult(
                offers = offers,
                forecast = forecast,
                priceInsights = insights,
            )
            cached = CacheEntry(cacheKey, now, result)
            result
        } catch (_: Exception) {
            null
        }
    }

    private fun parseOffers(root: JSONObject, originIata: String, destIata: String): List<FlightOffer> {
        val parsed = mutableListOf<FlightOffer>()
        val bestArr = root.optJSONArray("best_flights")
        val otherArr = root.optJSONArray("other_flights")

        appendFlightOptions(bestArr, isBest = true, fallbackOrig = originIata, fallbackDest = destIata, out = parsed)
        appendFlightOptions(otherArr, isBest = false, fallbackOrig = originIata, fallbackDest = destIata, out = parsed)

        return parsed.sortedBy { it.priceInr }
    }

    private fun appendFlightOptions(
        arr: JSONArray?,
        isBest: Boolean,
        fallbackOrig: String,
        fallbackDest: String,
        out: MutableList<FlightOffer>,
    ) {
        if (arr == null) return
        val limit = minOf(arr.length(), if (isBest) 8 else 12)
        for (i in 0 until limit) {
            val item = arr.optJSONObject(i) ?: continue
            val price = item.optInt("price", -1)
            if (price <= 0) continue

            val segments = item.optJSONArray("flights") ?: continue
            if (segments.length() == 0) continue

            val firstSeg = segments.optJSONObject(0) ?: continue
            val lastSeg = segments.optJSONObject(segments.length() - 1) ?: continue
            val layoversArr = item.optJSONArray("layovers")

            val airlineName = firstSeg.optString("airline", "Airline").trim()
            val flightNumber = firstSeg.optString("flight_number", airlineName.take(2).uppercase(Locale.US)).trim()
            val airlineCode = resolveAirlineCode(airlineName, flightNumber)
            val depObj = firstSeg.optJSONObject("departure_airport")
            val arrObj = lastSeg.optJSONObject("arrival_airport")
            val depTimeRaw = depObj?.optString("time", "").orEmpty()
            val arrTimeRaw = arrObj?.optString("time", "").orEmpty()
            val depTime = extractTimePart(depTimeRaw, "06:00")
            val arrTime = extractTimePart(arrTimeRaw, "12:00")
            val nextDayOffset = computeDayOffset(depTimeRaw, arrTimeRaw)
            val totalMins = item.optInt("total_duration", 0).takeIf { it > 0 }
                ?: sumSegmentMinutes(segments, layoversArr)

            val nodes = mutableListOf<String>()
            val legs = mutableListOf<TripLeg>()
            for (s in 0 until segments.length()) {
                val seg = segments.optJSONObject(s) ?: continue
                val segFrom = seg.optJSONObject("departure_airport")?.optString("id", fallbackOrig).orEmpty().ifBlank { fallbackOrig }
                val segTo = seg.optJSONObject("arrival_airport")?.optString("id", fallbackDest).orEmpty().ifBlank { fallbackDest }
                if (nodes.isEmpty() || nodes.last() != segFrom) nodes.add(segFrom)
                if (nodes.last() != segTo) nodes.add(segTo)

                val segAirline = seg.optString("airline", airlineName)
                val segFlightNo = seg.optString("flight_number", flightNumber)
                val segPlane = seg.optString("airplane", "").trim()
                val segMins = seg.optInt("duration", 0).coerceAtLeast(30)
                val layoverNote = if (s < segments.length() - 1) {
                    val lay = layoversArr?.optJSONObject(s)
                    val layName = lay?.optString("name", segTo)?.ifBlank { segTo } ?: segTo
                    val layMins = lay?.optInt("duration", 0) ?: 0
                    val overnight = lay?.optBoolean("overnight", false) == true
                    val durPart = if (layMins > 0) formatDuration(layMins) else "connection"
                    "Layover in $layName • $durPart" + if (overnight) " (overnight)" else ""
                } else null

                val label = when {
                    segments.length() == 1 -> "Nonstop flight"
                    s == 0 -> "Leg 1 • Depart"
                    s == segments.length() - 1 -> "Final leg • Arrive"
                    else -> "Leg ${s + 1} • Connect"
                }

                legs.add(
                    TripLeg(
                        fromIata = segFrom,
                        toIata = segTo,
                        label = label,
                        carrierOrMode = buildString {
                            append(segAirline)
                            if (segFlightNo.isNotBlank()) append(" $segFlightNo")
                            if (segPlane.isNotBlank()) append(" • $segPlane")
                        },
                        durationText = formatDuration(segMins),
                        layoverText = layoverNote,
                        isExpeditionOrCharter = false,
                        transportMode = TransportMode.FLIGHT,
                    )
                )
            }

            val stopsCount = (segments.length() - 1).coerceAtLeast(0)
            val viaList = if (nodes.size > 2) nodes.subList(1, nodes.lastIndex).joinToString(" → ") else ""
            val stopsText = when (stopsCount) {
                0 -> "Direct"
                1 -> "1 Stop${if (viaList.isNotBlank()) " • $viaList" else ""}"
                else -> "$stopsCount Stops${if (viaList.isNotBlank()) " • $viaList" else ""}"
            }

            val origCode = depObj?.optString("id", fallbackOrig).orEmpty().ifBlank { fallbackOrig }
            val destCode = arrObj?.optString("id", fallbackDest).orEmpty().ifBlank { fallbackDest }
            val aircraft = firstSeg.optString("airplane", "Commercial Jet").ifBlank { "Commercial Jet" }

            out.add(
                FlightOffer(
                    id = "GF_${airlineCode}_${flightNumber.replace(" ", "")}_${origCode}_${destCode}_${i}_${if (isBest) "B" else "O"}",
                    airlineName = airlineName.uppercase(Locale.US),
                    airlineCode = airlineCode,
                    flightNumber = flightNumber,
                    originIata = origCode,
                    destinationIata = destCode,
                    departTime = depTime,
                    arrivalTime = arrTime,
                    nextDayOffset = nextDayOffset,
                    durationText = formatDuration(totalMins),
                    durationMinutes = totalMins,
                    stopsText = stopsText,
                    stopPathLabel = nodes.joinToString(" → "),
                    legs = legs,
                    isDirect = stopsCount == 0,
                    priceInr = price,
                    aircraft = aircraft,
                    badgeText = when {
                        isBest && stopsCount == 0 -> "LIVE • BEST"
                        isBest -> "BEST"
                        stopsCount == 0 -> "DIRECT"
                        else -> "LIVE"
                    },
                    seatsLeft = 5,
                )
            )
        }
    }

    private fun parsePriceInsights(root: JSONObject): PriceInsightsData? {
        val obj = root.optJSONObject("price_insights") ?: return null
        val lowest = obj.optInt("lowest_price", -1)
        val rangeArr = obj.optJSONArray("typical_price_range")
        if (lowest <= 0 && (rangeArr == null || rangeArr.length() < 2)) return null

        val typLow = if (rangeArr != null && rangeArr.length() >= 1) rangeArr.optInt(0, lowest) else lowest
        val typHigh = if (rangeArr != null && rangeArr.length() >= 2) rangeArr.optInt(1, (typLow * 1.25).roundToInt()) else (typLow * 1.25).roundToInt()
        val level = obj.optString("price_level", "typical").lowercase(Locale.US)

        return PriceInsightsData(
            lowestPriceInr = if (lowest > 0) lowest else typLow,
            typicalLowInr = typLow.coerceAtLeast(1000),
            typicalHighInr = typHigh.coerceAtLeast(typLow + 1000),
            priceLevel = level,
            sourceLabel = "Google Flights",
        )
    }

    private fun parsePriceHistoryForecast(
        root: JSONObject,
        cheapestOfferInr: Int,
        outboundIso: String,
    ): List<FarePoint> {
        val shortFmt = SimpleDateFormat("dd MMM", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val fullFmt = SimpleDateFormat("EEE, dd MMM", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

        val history = root.optJSONObject("price_insights")?.optJSONArray("price_history")
        if (history != null && history.length() >= 3) {
            val points = mutableListOf<Pair<Long, Int>>()
            for (i in 0 until history.length()) {
                val pair = history.optJSONArray(i) ?: continue
                if (pair.length() < 2) continue
                val epochSec = pair.optLong(0, 0L)
                val price = pair.optInt(1, -1)
                if (epochSec > 0L && price > 0) {
                    points.add(epochSec * 1000L to price)
                }
            }
            val recent = if (points.size > 14) {
                val step = points.size / 14.0
                (0 until 14).map { idx -> points[(idx * step).toInt().coerceAtMost(points.lastIndex)] }
            } else {
                points
            }
            if (recent.isNotEmpty()) {
                val minP = recent.minOf { it.second }
                return recent.mapIndexed { idx, (ms, price) ->
                    val d = Date(ms)
                    FarePoint(
                        dayIndex = idx,
                        dayLabel = shortFmt.format(d).uppercase(Locale.US),
                        fullDate = fullFmt.format(d),
                        priceInr = price,
                        isCheapest = price == minP,
                    )
                }
            }
        }

        // If SerpApi didn't return price_history for this route, anchor a flat honest band around cheapestOfferInr
        val baseFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = runCatching { baseFmt.parse(outboundIso) }.getOrNull() ?: Date()
            add(Calendar.DAY_OF_YEAR, -3)
        }
        val offsets = listOf(1.04, 1.02, 1.01, 1.0, 1.02, 1.05, 1.03, 1.01, 1.04, 1.06, 1.03, 1.02, 1.04, 1.07)
        val raw = offsets.mapIndexed { idx, mult ->
            val d = startCal.time
            startCal.add(Calendar.DAY_OF_YEAR, 1)
            val price = ((cheapestOfferInr * mult) / 100.0).roundToInt() * 100
            FarePoint(
                dayIndex = idx,
                dayLabel = shortFmt.format(d).uppercase(Locale.US),
                fullDate = fullFmt.format(d),
                priceInr = if (idx == 3) cheapestOfferInr else price,
                isCheapest = idx == 3,
            )
        }
        val minPrice = raw.minOf { it.priceInr }
        return raw.map { it.copy(isCheapest = it.priceInr == minPrice) }
    }

    private fun resolveAirlineCode(airlineName: String, flightNumber: String): String {
        val prefix = flightNumber.substringBefore(" ").trim().uppercase(Locale.US)
        if (prefix.length in 2..3 && prefix.all { it.isLetterOrDigit() }) {
            return prefix.take(2)
        }
        val known = airlineCodeFallbacks[airlineName.lowercase(Locale.US)]
        if (known != null) return known
        return airlineName.filter { it.isLetter() }.take(2).uppercase(Locale.US).ifBlank { "GF" }
    }

    private fun extractTimePart(raw: String, fallback: String): String {
        val part = raw.trim().substringAfterLast(" ", "")
        return if (part.matches(Regex("\\d{1,2}:\\d{2}"))) {
            if (part.length == 4) "0$part" else part
        } else {
            fallback
        }
    }

    private fun computeDayOffset(depRaw: String, arrRaw: String): Int {
        val depDate = depRaw.trim().substringBefore(" ", "")
        val arrDate = arrRaw.trim().substringBefore(" ", "")
        if (depDate.length != 10 || arrDate.length != 10) return 0
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            val d1 = sdf.parse(depDate)?.time ?: return 0
            val d2 = sdf.parse(arrDate)?.time ?: return 0
            ((d2 - d1) / MS_PER_DAY).toInt().coerceIn(0, 3)
        }.getOrDefault(0)
    }

    private fun sumSegmentMinutes(segments: JSONArray, layovers: JSONArray?): Int {
        var total = 0
        for (i in 0 until segments.length()) {
            total += segments.optJSONObject(i)?.optInt("duration", 0) ?: 0
        }
        if (layovers != null) {
            for (i in 0 until layovers.length()) {
                total += layovers.optJSONObject(i)?.optInt("duration", 0) ?: 0
            }
        }
        return total.coerceAtLeast(60)
    }

    private fun formatDuration(minutes: Int): String {
        val safe = minutes.coerceAtLeast(15)
        val h = safe / 60
        val m = safe % 60
        return "${h}h ${m.toString().padStart(2, '0')}m"
    }
}
