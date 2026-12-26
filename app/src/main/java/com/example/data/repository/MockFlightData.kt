package com.example.data.repository

import com.example.data.model.Airport
import com.example.data.model.AlertKind
import com.example.data.model.CabinClass
import com.example.data.model.DepartureAvailability
import com.example.data.model.FarePoint
import com.example.data.model.FlightAlert
import com.example.data.model.FlightOffer
import com.example.data.model.LiveFlight
import com.example.data.model.MultiModalInfo
import com.example.data.model.TransportMode
import com.example.data.model.TripLeg
import com.example.data.model.WatchedRoute
import com.example.util.FlightMath
import kotlin.math.abs
import kotlin.math.roundToInt

object MockFlightData {

    val forecastDates: List<Pair<String, String>> = listOf(
        "12 JUL" to "Sun, 12 Jul",
        "13 JUL" to "Mon, 13 Jul",
        "14 JUL" to "Tue, 14 Jul",
        "15 JUL" to "Wed, 15 Jul",
        "16 JUL" to "Thu, 16 Jul",
        "17 JUL" to "Fri, 17 Jul",
        "18 JUL" to "Sat, 18 Jul",
        "19 JUL" to "Sun, 19 Jul",
        "20 JUL" to "Mon, 20 Jul",
        "21 JUL" to "Tue, 21 Jul",
        "22 JUL" to "Wed, 22 Jul",
        "23 JUL" to "Thu, 23 Jul",
        "24 JUL" to "Fri, 24 Jul",
        "25 JUL" to "Sat, 25 Jul",
    )

    /**
     * Real-world typical one-way Economy INR anchor fares for major corridors.
     * Used only when live Google Flights (SerpApi) data is unavailable or unconfigured.
     */
    private val corridorOneWayInr: Map<String, Int> = mapOf(
        // India domestic
        "MAA-BLR" to 2800, "MAA-HYD" to 3400, "MAA-COK" to 3100, "MAA-BOM" to 4300,
        "MAA-GOI" to 4400, "MAA-DEL" to 5200, "MAA-CCU" to 5400,
        "DEL-BOM" to 4800, "DEL-BLR" to 5400, "DEL-HYD" to 4600, "DEL-CCU" to 4800,
        "DEL-GOI" to 4900, "DEL-COK" to 5800,
        "BOM-BLR" to 3600, "BOM-HYD" to 3200, "BOM-GOI" to 2900, "BOM-CCU" to 5400,
        "BOM-COK" to 4200,
        "BLR-HYD" to 2900, "BLR-COK" to 2800, "BLR-GOI" to 3400, "BLR-CCU" to 5600,
        // India <-> Middle East
        "MAA-DXB" to 11500, "MAA-AUH" to 11800, "MAA-DOH" to 12500, "MAA-MCT" to 10500, "MAA-RUH" to 14200,
        "DEL-DXB" to 12500, "DEL-DOH" to 14000, "DEL-AUH" to 12800,
        "BOM-DXB" to 10200, "BOM-AUH" to 10500, "BOM-DOH" to 12200,
        "BLR-DXB" to 12800, "COK-DXB" to 10000,
        // India <-> South / SE Asia
        "MAA-CMB" to 7500, "MAA-SIN" to 11200, "MAA-KUL" to 9200, "MAA-BKK" to 11500,
        "MAA-HKT" to 13500, "MAA-MLE" to 12800, "MAA-CGK" to 18500, "MAA-SGN" to 13500, "MAA-HAN" to 14000,
        "DEL-SIN" to 14500, "DEL-BKK" to 12000, "DEL-KUL" to 12500, "DEL-CMB" to 12500, "DEL-HKG" to 18500,
        "BOM-SIN" to 13500, "BOM-BKK" to 11800, "BOM-KUL" to 11200,
        "BLR-SIN" to 11800, "BLR-BKK" to 11500, "BLR-KUL" to 9800, "BLR-CMB" to 9200,
        // India <-> Europe
        "MAA-LHR" to 31500, "MAA-CDG" to 29500, "MAA-FRA" to 30500, "MAA-AMS" to 31000,
        "MAA-ZRH" to 32000, "MAA-FCO" to 28500, "MAA-IST" to 24500, "MAA-MXP" to 28500,
        "MAA-BCN" to 31000, "MAA-MUC" to 31500,
        "DEL-LHR" to 29500, "DEL-CDG" to 27500, "DEL-FRA" to 28500, "DEL-AMS" to 28500,
        "DEL-IST" to 23500, "DEL-ZRH" to 30000, "DEL-FCO" to 27000,
        "BOM-LHR" to 28500, "BOM-CDG" to 27500, "BOM-FRA" to 28500, "BOM-AMS" to 29000, "BOM-IST" to 23000,
        "BLR-LHR" to 31000, "BLR-FRA" to 29500, "BLR-AMS" to 30500, "BLR-CDG" to 29500,
        // India <-> East Asia
        "MAA-HKG" to 17500, "MAA-HND" to 27500, "MAA-NRT" to 26500, "MAA-ICN" to 24500,
        "DEL-HND" to 26000, "DEL-NRT" to 25000, "DEL-ICN" to 23500,
        "BOM-HKG" to 18000, "BOM-HND" to 27000, "BLR-NRT" to 25500,
        // India <-> Oceania
        "MAA-SYD" to 34000, "MAA-MEL" to 33000, "MAA-PER" to 27000,
        "DEL-SYD" to 36000, "DEL-MEL" to 35000, "BOM-SYD" to 35500, "BLR-SYD" to 34000,
        // India <-> North America
        "MAA-JFK" to 44000, "MAA-SFO" to 46500, "MAA-LAX" to 48000, "MAA-ORD" to 45000, "MAA-YYZ" to 47000,
        "DEL-JFK" to 41500, "DEL-SFO" to 43500, "DEL-LAX" to 45000, "DEL-ORD" to 42000, "DEL-YYZ" to 44500,
        "BOM-JFK" to 41000, "BOM-SFO" to 44000, "BOM-EWR" to 40500,
        "BLR-SFO" to 44500, "BLR-JFK" to 43000,
        // India <-> Africa / South America
        "MAA-NBO" to 23500, "MAA-JNB" to 28500, "MAA-CAI" to 21000, "MAA-EZE" to 68000,
        "DEL-CAI" to 20500, "BOM-NBO" to 22000,
        // Global major corridors
        "LHR-JFK" to 27500, "LHR-CDG" to 5800, "LHR-DXB" to 26000, "LHR-SIN" to 34000, "LHR-SYD" to 56000,
        "DXB-SIN" to 19500, "SIN-SYD" to 21000, "SIN-NRT" to 19500,
        "JFK-LAX" to 11500, "JFK-SFO" to 12500,
    )

    private fun lookupAnchoredOneWayInr(origin: Airport, destination: Airport): Int? {
        val a = origin.iata.uppercase()
        val b = destination.iata.uppercase()
        return corridorOneWayInr["$a-$b"] ?: corridorOneWayInr["$b-$a"]
    }

    private const val MS_PER_DAY = 86_400_000L

    /**
     * Real-world airline yield curve: last-minute bookings and peak holiday months
     * (especially December and July–August) surge 25–90% over 60-day advance base fares.
     */
    private fun seasonalAndLeadTimeMultiplier(departEpochDay: Long?): Double {
        val todayUtc = System.currentTimeMillis() / MS_PER_DAY
        val targetDay = departEpochDay ?: (todayUtc + 14L)
        val daysAhead = (targetDay - todayUtc).coerceAtLeast(0L)
        val leadMult = when {
            daysAhead <= 3 -> 1.55
            daysAhead <= 7 -> 1.38
            daysAhead <= 14 -> 1.22
            daysAhead <= 29 -> 1.08
            daysAhead <= 75 -> 1.00
            else -> 1.04
        }
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = targetDay * MS_PER_DAY
        }
        val monthMult = when (cal.get(java.util.Calendar.MONTH)) {
            java.util.Calendar.DECEMBER -> 1.28 // Peak Christmas / New Year surge
            java.util.Calendar.JULY, java.util.Calendar.AUGUST -> 1.14 // Summer peak
            java.util.Calendar.MAY, java.util.Calendar.JUNE -> 1.10
            java.util.Calendar.JANUARY, java.util.Calendar.FEBRUARY, java.util.Calendar.NOVEMBER -> 0.96
            else -> 1.00
        }
        return leadMult * monthMult
    }

    /**
     * Calibrated economy base fare shared by both the 14-day forecast chart and airline offers.
     * Matches typical real-world INR market fares including booking-window & seasonal surges.
     */
    private fun estimateEconomyBaseInr(
        origin: Airport,
        destination: Airport,
        isRoundTrip: Boolean = false,
        departEpochDay: Long? = null,
    ): Int {
        val oneWay = lookupAnchoredOneWayInr(origin, destination) ?: run {
            val km = FlightMath.haversineKm(origin.latitude, origin.longitude, destination.latitude, destination.longitude)
            val isDomesticIndia = origin.countryCode == "IN" && destination.countryCode == "IN"
            when {
                isDomesticIndia -> ((km * 2.1) + 2100.0).roundToInt().coerceIn(2600, 9500)
                km < 1600.0 -> ((km * 3.8) + 3600.0).roundToInt().coerceIn(4500, 14500)
                km < 4500.0 -> ((km * 3.1) + 3800.0).roundToInt().coerceIn(8500, 22000)
                km < 9500.0 -> ((km * 3.0) + 5200.0).roundToInt().coerceIn(19000, 42000)
                else -> ((km * 3.1) + 6400.0).roundToInt().coerceIn(32000, 92000)
            }
        }
        val tripAdjusted = if (isRoundTrip) (oneWay * 1.82) else oneWay.toDouble()
        val withDemand = tripAdjusted * seasonalAndLeadTimeMultiplier(departEpochDay)
        return ((withDemand / 100.0).roundToInt() * 100).coerceAtLeast(2400)
    }

    fun build14DayForecast(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        isRoundTrip: Boolean = false,
        departEpochDay: Long? = null,
    ): List<FarePoint> {
        val isDefaultRoute = origin.iata == "MAA" && destination.iata == "LHR"
        val baseEconomyInr = estimateEconomyBaseInr(origin, destination, isRoundTrip, departEpochDay)
        val base = (baseEconomyInr * cabinClass.multiplier).roundToInt()

        val wave = if (isDefaultRoute) {
            listOf(1.11, 1.05, 1.01, 1.07, 1.12, 0.97, 0.91, 0.98, 1.03, 1.09, 1.01, 0.95, 1.04, 1.13)
        } else {
            val seed = abs((origin.iata + destination.iata).hashCode())
            List(14) { i ->
                val harmonic = ((seed + i * 31) % 24) / 100.0
                (0.91 + harmonic).coerceIn(0.90, 1.16)
            }
        }

        val rawPoints = forecastDates.mapIndexed { index, (shortDate, fullDate) ->
            val rawPrice = (base * wave[index] / 100.0).roundToInt() * 100
            FarePoint(index, shortDate, fullDate, rawPrice.coerceAtLeast(2400))
        }
        val minPrice = rawPoints.minOf { it.priceInr }
        return rawPoints.map { it.copy(isCheapest = it.priceInr == minPrice) }
    }

    private enum class WorldRegion {
        INDIA, MIDDLE_EAST, EUROPE, SE_ASIA, EAST_ASIA, OCEANIA, NORTH_AMERICA, SOUTH_AMERICA, AFRICA
    }

    private fun regionForCountry(cc: String): WorldRegion {
        return when (cc.uppercase()) {
            "IN", "LK", "NP", "BD", "PK", "MV" -> WorldRegion.INDIA
            "AE", "QA", "OM", "BH", "KW", "SA", "JO", "IL", "TR" -> WorldRegion.MIDDLE_EAST
            "SG", "MY", "TH", "VN", "ID", "PH", "KH", "LA", "MM", "BN" -> WorldRegion.SE_ASIA
            "JP", "KR", "CN", "HK", "TW", "MO", "MN" -> WorldRegion.EAST_ASIA
            "AU", "NZ", "FJ", "PG", "WS", "TO", "VU" -> WorldRegion.OCEANIA
            "US", "CA", "MX" -> WorldRegion.NORTH_AMERICA
            "BR", "AR", "CL", "CO", "PE", "EC", "UY", "PY", "BO", "VE" -> WorldRegion.SOUTH_AMERICA
            "GB", "IE", "FR", "DE", "NL", "BE", "CH", "AT", "IT", "ES", "PT", "SE", "NO", "DK", "FI", "PL", "CZ", "GR", "HU", "RO", "IS" -> WorldRegion.EUROPE
            "EG", "ZA", "KE", "ET", "NG", "MA", "GH", "TZ", "UG", "DZ", "TN", "MU", "SC" -> WorldRegion.AFRICA
            else -> WorldRegion.EUROPE
        }
    }

    /**
     * Generates route-realistic airline options based on actual carrier networks, hubs,
     * served world regions, and aircraft range limits. Never invents direct flights on
     * non-hub or out-of-range pairs, and returns empty for non-commercial territories.
     */
    fun buildOffers(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int,
        isRoundTrip: Boolean = false,
        departEpochDay: Long? = null,
    ): List<FlightOffer> {
        if (origin.iata == destination.iata) return emptyList()
        if (AirportCatalog.isMultiModalDestination(origin) ||
            AirportCatalog.isMultiModalDestination(destination)
        ) {
            return buildMultiModalOffers(origin, destination, cabinClass, selectedDayOffset, isRoundTrip, departEpochDay)
        }

        val bothCurated = AirportCatalog.isCuratedAirport(origin.iata) &&
            AirportCatalog.isCuratedAirport(destination.iata)
        val origRegion = regionForCountry(origin.countryCode)
        val destRegion = regionForCountry(destination.countryCode)
        val isDomesticIndia = origin.countryCode == "IN" && destination.countryCode == "IN"

        val km = FlightMath.haversineKm(origin.latitude, origin.longitude, destination.latitude, destination.longitude)
        val baseHours = (km / 810.0).coerceAtLeast(1.1)
        val dayStep = if (isDomesticIndia) 180 else 350
        val dayDelta = ((selectedDayOffset - 6) * dayStep).coerceIn(-2500, 3200)
        val mult = cabinClass.multiplier
        val baseFare = estimateEconomyBaseInr(origin, destination, isRoundTrip, departEpochDay).toDouble() * mult

        data class CarrierNetwork(
            val name: String,
            val code: String,
            val num: String,
            val hubIatas: Set<String>,
            val hubCountryCodes: Set<String>,
            val primaryHubLabel: String,
            val servedRegions: Set<WorldRegion>,
            val maxDirectRangeKm: Double,
            val priceFactor: Double,
            val connectExtraHrs: Double,
            val dep: String,
            val arr: String,
            val nextDay: Int,
            val aircraft: String,
            val shortHaulAircraft: String,
            val seats: Int = 6,
        )

        val networks = listOf(
            CarrierNetwork(
                "AIR INDIA", "AI", "129",
                hubIatas = setOf("DEL", "BOM", "MAA", "BLR", "HYD"),
                hubCountryCodes = setOf("IN"),
                primaryHubLabel = "DEL",
                servedRegions = setOf(WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.EUROPE, WorldRegion.SE_ASIA, WorldRegion.EAST_ASIA, WorldRegion.OCEANIA, WorldRegion.NORTH_AMERICA),
                maxDirectRangeKm = 14500.0,
                priceFactor = 1.00, connectExtraHrs = 3.2, dep = "05:45", arr = "11:30", nextDay = 0,
                aircraft = "B787-8", shortHaulAircraft = "A320neo", seats = 4,
            ),
            CarrierNetwork(
                "INDIGO", "6E", "1051",
                hubIatas = setOf("DEL", "BOM", "MAA", "BLR", "HYD", "CCU"),
                hubCountryCodes = setOf("IN"),
                primaryHubLabel = "DEL",
                // Strictly short/medium-haul regional network (never long-haul US/AU/SA)
                servedRegions = setOf(WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.SE_ASIA),
                maxDirectRangeKm = 4600.0,
                priceFactor = 0.86, connectExtraHrs = 2.8, dep = "06:20", arr = "11:45", nextDay = 0,
                aircraft = "A321neo", shortHaulAircraft = "A320neo", seats = 9,
            ),
            CarrierNetwork(
                "EMIRATES", "EK", "543",
                hubIatas = setOf("DXB"), hubCountryCodes = setOf("AE"), primaryHubLabel = "DXB",
                servedRegions = WorldRegion.entries.toSet(),
                maxDirectRangeKm = 14200.0,
                priceFactor = 1.08, connectExtraHrs = 3.9, dep = "03:50", arr = "14:25", nextDay = 0,
                aircraft = "B777-300ER", shortHaulAircraft = "B777-300ER", seats = 7,
            ),
            CarrierNetwork(
                "QATAR AIRWAYS", "QR", "529",
                hubIatas = setOf("DOH"), hubCountryCodes = setOf("QA"), primaryHubLabel = "DOH",
                servedRegions = WorldRegion.entries.toSet(),
                maxDirectRangeKm = 14600.0,
                priceFactor = 1.05, connectExtraHrs = 3.6, dep = "04:10", arr = "13:50", nextDay = 0,
                aircraft = "A350-900", shortHaulAircraft = "A320", seats = 5,
            ),
            CarrierNetwork(
                "ETIHAD", "EY", "271",
                hubIatas = setOf("AUH"), hubCountryCodes = setOf("AE"), primaryHubLabel = "AUH",
                servedRegions = setOf(WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.EUROPE, WorldRegion.SE_ASIA, WorldRegion.EAST_ASIA, WorldRegion.OCEANIA, WorldRegion.NORTH_AMERICA, WorldRegion.AFRICA),
                maxDirectRangeKm = 13800.0,
                priceFactor = 0.99, connectExtraHrs = 3.4, dep = "21:40", arr = "07:05", nextDay = 1,
                aircraft = "B787-10", shortHaulAircraft = "A321", seats = 7,
            ),
            CarrierNetwork(
                "SINGAPORE AIRLINES", "SQ", "527",
                hubIatas = setOf("SIN"), hubCountryCodes = setOf("SG"), primaryHubLabel = "SIN",
                servedRegions = setOf(WorldRegion.INDIA, WorldRegion.SE_ASIA, WorldRegion.EAST_ASIA, WorldRegion.OCEANIA, WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.MIDDLE_EAST, WorldRegion.AFRICA),
                maxDirectRangeKm = 15400.0,
                priceFactor = 1.18, connectExtraHrs = 4.6, dep = "23:15", arr = "16:30", nextDay = 1,
                aircraft = "A350-900", shortHaulAircraft = "B787-10", seats = 8,
            ),
            CarrierNetwork(
                "BRITISH AIRWAYS", "BA", "036",
                hubIatas = setOf("LHR", "LGW"), hubCountryCodes = setOf("GB"), primaryHubLabel = "LHR",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.AFRICA, WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA),
                maxDirectRangeKm = 12200.0,
                priceFactor = 1.16, connectExtraHrs = 3.8, dep = "05:25", arr = "11:15", nextDay = 0,
                aircraft = "B787-9", shortHaulAircraft = "A320neo", seats = 3,
            ),
            CarrierNetwork(
                "VIRGIN ATLANTIC", "VS", "301",
                hubIatas = setOf("LHR", "MAN"), hubCountryCodes = setOf("GB"), primaryHubLabel = "LHR",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.INDIA),
                maxDirectRangeKm = 10500.0,
                priceFactor = 1.14, connectExtraHrs = 3.5, dep = "13:25", arr = "19:20", nextDay = 0,
                aircraft = "A350-1000", shortHaulAircraft = "A330-900", seats = 5,
            ),
            CarrierNetwork(
                "LUFTHANSA", "LH", "759",
                hubIatas = setOf("FRA", "MUC"), hubCountryCodes = setOf("DE"), primaryHubLabel = "FRA",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA, WorldRegion.AFRICA),
                maxDirectRangeKm = 12400.0,
                priceFactor = 1.11, connectExtraHrs = 3.6, dep = "02:15", arr = "11:45", nextDay = 0,
                aircraft = "A350-900", shortHaulAircraft = "A321neo", seats = 4,
            ),
            CarrierNetwork(
                "TURKISH AIRLINES", "TK", "717",
                hubIatas = setOf("IST"), hubCountryCodes = setOf("TR"), primaryHubLabel = "IST",
                servedRegions = WorldRegion.entries.toSet(),
                maxDirectRangeKm = 12200.0,
                priceFactor = 1.02, connectExtraHrs = 3.9, dep = "07:05", arr = "17:20", nextDay = 0,
                aircraft = "B787-9", shortHaulAircraft = "A321neo", seats = 6,
            ),
            CarrierNetwork(
                "KLM", "KL", "872",
                hubIatas = setOf("AMS"), hubCountryCodes = setOf("NL"), primaryHubLabel = "AMS",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA, WorldRegion.AFRICA),
                maxDirectRangeKm = 11800.0,
                priceFactor = 1.09, connectExtraHrs = 3.8, dep = "01:45", arr = "12:05", nextDay = 0,
                aircraft = "B787-9", shortHaulAircraft = "B737-800", seats = 6,
            ),
            CarrierNetwork(
                "AIR FRANCE", "AF", "191",
                hubIatas = setOf("CDG"), hubCountryCodes = setOf("FR"), primaryHubLabel = "CDG",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.INDIA, WorldRegion.MIDDLE_EAST, WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA, WorldRegion.AFRICA),
                maxDirectRangeKm = 12200.0,
                priceFactor = 1.13, connectExtraHrs = 4.1, dep = "02:55", arr = "13:35", nextDay = 0,
                aircraft = "B777-200", shortHaulAircraft = "A220-300", seats = 5,
            ),
            CarrierNetwork(
                "SWISS", "LX", "155",
                hubIatas = setOf("ZRH"), hubCountryCodes = setOf("CH"), primaryHubLabel = "ZRH",
                servedRegions = setOf(WorldRegion.EUROPE, WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.INDIA, WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA, WorldRegion.AFRICA),
                maxDirectRangeKm = 11800.0,
                priceFactor = 1.16, connectExtraHrs = 3.7, dep = "03:20", arr = "13:15", nextDay = 0,
                aircraft = "A330-300", shortHaulAircraft = "A220-300", seats = 3,
            ),
            CarrierNetwork(
                "CATHAY PACIFIC", "CX", "632",
                hubIatas = setOf("HKG"), hubCountryCodes = setOf("HK"), primaryHubLabel = "HKG",
                servedRegions = setOf(WorldRegion.INDIA, WorldRegion.SE_ASIA, WorldRegion.EAST_ASIA, WorldRegion.OCEANIA, WorldRegion.NORTH_AMERICA, WorldRegion.EUROPE),
                maxDirectRangeKm = 13500.0,
                priceFactor = 1.21, connectExtraHrs = 4.5, dep = "19:50", arr = "14:40", nextDay = 1,
                aircraft = "A350-1000", shortHaulAircraft = "A330-300", seats = 9,
            ),
            CarrierNetwork(
                "QANTAS", "QF", "002",
                hubIatas = setOf("SYD", "MEL"), hubCountryCodes = setOf("AU"), primaryHubLabel = "SYD",
                servedRegions = setOf(WorldRegion.OCEANIA, WorldRegion.SE_ASIA, WorldRegion.EAST_ASIA, WorldRegion.NORTH_AMERICA, WorldRegion.EUROPE, WorldRegion.INDIA),
                maxDirectRangeKm = 14500.0,
                priceFactor = 1.19, connectExtraHrs = 4.2, dep = "19:35", arr = "06:10", nextDay = 1,
                aircraft = "A380-800", shortHaulAircraft = "B737-800", seats = 4,
            ),
            CarrierNetwork(
                "JAPAN AIRLINES", "JL", "005",
                hubIatas = setOf("HND", "NRT"), hubCountryCodes = setOf("JP"), primaryHubLabel = "HND",
                servedRegions = setOf(WorldRegion.EAST_ASIA, WorldRegion.SE_ASIA, WorldRegion.NORTH_AMERICA, WorldRegion.EUROPE, WorldRegion.OCEANIA, WorldRegion.INDIA),
                maxDirectRangeKm = 13200.0,
                priceFactor = 1.17, connectExtraHrs = 4.4, dep = "11:05", arr = "10:40", nextDay = 1,
                aircraft = "A350-1000", shortHaulAircraft = "B737-800", seats = 5,
            ),
            CarrierNetwork(
                "AMERICAN AIRLINES", "AA", "100",
                hubIatas = setOf("JFK", "LAX", "ORD", "DFW", "MIA"), hubCountryCodes = setOf("US"), primaryHubLabel = "JFK",
                servedRegions = setOf(WorldRegion.NORTH_AMERICA, WorldRegion.SOUTH_AMERICA, WorldRegion.EUROPE, WorldRegion.EAST_ASIA, WorldRegion.INDIA),
                maxDirectRangeKm = 13200.0,
                priceFactor = 1.12, connectExtraHrs = 3.9, dep = "18:20", arr = "06:35", nextDay = 1,
                aircraft = "B777-300ER", shortHaulAircraft = "A321", seats = 6,
            ),
        )

        // Strict eligibility: carrier must realistically serve BOTH origin and destination regions
        val eligible = networks.filter { c ->
            origRegion in c.servedRegions && destRegion in c.servedRegions
        }

        // Known curated non-hub direct routes (e.g. BA/VS/AI on MAA ↔ LHR)
        val isIndiaUkPair = (origin.countryCode == "IN" && destination.countryCode == "GB") ||
            (origin.countryCode == "GB" && destination.countryCode == "IN")

        return eligible.map { c ->
            val touchesCarrierHub = origin.iata in c.hubIatas || destination.iata in c.hubIatas
            val touchesCarrierCountry = origin.countryCode in c.hubCountryCodes || destination.countryCode in c.hubCountryCodes
            val withinRange = km <= c.maxDirectRangeKm

            val canFlyDirect = bothCurated && withinRange && when {
                isDomesticIndia && (c.code == "AI" || c.code == "6E") -> true
                c.code == "6E" -> touchesCarrierCountry && km <= 4200.0
                isIndiaUkPair && (c.code == "BA" || c.code == "AI") -> true
                else -> touchesCarrierHub
            }

            // Determine honest stop count
            val stopsCount = when {
                canFlyDirect -> 0
                km > 14500.0 || !bothCurated -> 2
                else -> 1
            }

            val extraHrs = when (stopsCount) {
                0 -> 0.0
                1 -> c.connectExtraHrs
                else -> c.connectExtraHrs + 3.4
            }
            val stopsLabel = when (stopsCount) {
                0 -> "Direct"
                1 -> "1 Stop • ${c.primaryHubLabel}"
                else -> "2 Stops • via ${c.primaryHubLabel}"
            }

            val totalMins = ((baseHours + extraHrs) * 60.0).roundToInt().coerceAtLeast(65)
            val h = totalMins / 60
            val m = (totalMins % 60 / 5) * 5
            val rawFare = (((baseFare * c.priceFactor) + (if (stopsCount == 2) 3200.0 * mult else 0.0) + dayDelta * mult) / 100.0).roundToInt() * 100
            val finalFare = rawFare.coerceAtLeast(2400)

            val secondHub = if (stopsCount == 2) {
                pickSecondaryHub(destRegion, c.primaryHubLabel, origin.iata, destination.iata)
            } else null
            val routeNodes = buildList {
                add(origin.iata)
                if (stopsCount >= 1 && c.primaryHubLabel != origin.iata && c.primaryHubLabel != destination.iata) {
                    add(c.primaryHubLabel)
                }
                if (secondHub != null && secondHub != last() && secondHub != destination.iata) {
                    add(secondHub)
                }
                if (last() != destination.iata) add(destination.iata)
            }
            val actualStops = (routeNodes.size - 2).coerceAtLeast(0)
            val stopPath = routeNodes.joinToString(" → ")
            val resolvedStopsLabel = when (actualStops) {
                0 -> "Direct"
                1 -> "1 Stop • ${routeNodes[1]}"
                else -> "$actualStops Stops • ${routeNodes.subList(1, routeNodes.lastIndex).joinToString(" → ")}"
            }
            val legAircraft = if (km < 3800.0) c.shortHaulAircraft else c.aircraft
            val legs = buildCommercialLegs(
                nodes = routeNodes,
                totalMins = totalMins,
                airlineLabel = "${c.name} ${c.code} ${c.num} • $legAircraft",
            )

            FlightOffer(
                id = "${c.code}${c.num}_${origin.iata}_${destination.iata}",
                airlineName = c.name,
                airlineCode = c.code,
                flightNumber = "${c.code} ${c.num}",
                originIata = origin.iata,
                destinationIata = destination.iata,
                departTime = c.dep,
                arrivalTime = c.arr,
                nextDayOffset = if (actualStops >= 2 && c.nextDay == 0) 1 else c.nextDay,
                durationText = "${h}h ${m.toString().padStart(2, '0')}m",
                durationMinutes = totalMins,
                stopsText = resolvedStopsLabel,
                stopPathLabel = stopPath,
                legs = legs,
                isDirect = actualStops == 0,
                priceInr = finalFare,
                aircraft = legAircraft,
                badgeText = if (actualStops == 0) "DIRECT" else "AUTO PLAN",
                seatsLeft = c.seats,
            )
        }.sortedWith(compareByDescending<FlightOffer> { it.isDirect }.thenBy { it.priceInr })
    }

    private fun pickSecondaryHub(
        destRegion: WorldRegion,
        primaryHub: String,
        originIata: String,
        destIata: String,
    ): String? {
        val candidate = when (destRegion) {
            WorldRegion.SOUTH_AMERICA -> "EZE"
            WorldRegion.NORTH_AMERICA -> "JFK"
            WorldRegion.OCEANIA -> "SYD"
            WorldRegion.EAST_ASIA -> "HKG"
            WorldRegion.SE_ASIA -> "SIN"
            WorldRegion.MIDDLE_EAST -> "DXB"
            WorldRegion.INDIA -> "DEL"
            WorldRegion.AFRICA -> "DOH"
            WorldRegion.EUROPE -> "FRA"
        }
        return candidate.takeIf { it != primaryHub && it != originIata && it != destIata }
    }

    private fun buildCommercialLegs(
        nodes: List<String>,
        totalMins: Int,
        airlineLabel: String,
    ): List<TripLeg> {
        val legCount = (nodes.size - 1).coerceAtLeast(1)
        val layoverCount = (legCount - 1).coerceAtLeast(0)
        val layoverMins = if (layoverCount > 0) (totalMins / (legCount * 3)).coerceIn(95, 240) else 0
        val flyingMins = (totalMins - (layoverMins * layoverCount)).coerceAtLeast(legCount * 55)
        val baseLegMins = flyingMins / legCount
        val remainder = flyingMins % legCount

        return (0 until legCount).map { idx ->
            val from = nodes[idx]
            val to = nodes[idx + 1]
            val thisMins = baseLegMins + if (idx == 0) remainder else 0
            val label = when {
                legCount == 1 -> "Nonstop flight"
                idx == 0 -> "Leg 1 • Depart to hub"
                idx == legCount - 1 -> "Final leg • Arrive at destination"
                else -> "Leg ${idx + 1} • Hub transfer"
            }
            val layover = if (idx < legCount - 1) {
                val lh = layoverMins / 60
                val lm = ((layoverMins % 60) / 5) * 5
                "Transit stop in $to • ${lh}h ${lm.toString().padStart(2, '0')}m layover"
            } else null

            TripLeg(
                fromIata = from,
                toIata = to,
                label = label,
                carrierOrMode = airlineLabel,
                durationText = formatMinutes(thisMins),
                layoverText = layover,
                isExpeditionOrCharter = false,
            )
        }
    }

    private data class MultiModalSpec(
        val destinationLabel: String,
        val defaultGatewayIata: String,
        val gatewayCity: String,
        val primaryMode: TransportMode,
        val modeSummary: String,
        val transferCarrier: String,
        val transferDurationText: String,
        val transferMinutes: Int,
        val transferLegLabel: String,
        val transferFareInr: Int,
        val travelerNotes: List<String>,
        val layoverNote: String,
    )

    private fun multiModalSpecFor(airport: Airport): MultiModalSpec {
        return when (airport.iata.uppercase()) {
            "TNM" -> MultiModalSpec(
                destinationLabel = "Antarctica",
                defaultGatewayIata = "USH",
                gatewayCity = "Ushuaia",
                primaryMode = TransportMode.SHIP,
                modeSummary = "Expedition Cruise Ship",
                transferCarrier = "IAATO Expedition Cruise Ship (or Polar Charter)",
                transferDurationText = "~2d sailing (48h) / ~2h 15m charter",
                transferMinutes = 2880,
                transferLegLabel = "Expedition cruise across Drake Passage",
                transferFareInr = 28000,
                layoverNote = "Board Expedition Cruise Ship / Polar Charter at port (weather-dependent overnight buffer)",
                travelerNotes = listOf(
                    "Seasonal window: Best expedition sailings operate November – March (Austral summer).",
                    "Separate booking: Reserve the ship or polar charter directly with an IAATO-licensed operator.",
                    "Visa & entry: Check Argentina (USH) or Chile (PUQ) transit/entry rules before departure.",
                    "Packing: Polar outerwear, motion-sickness gear, and expedition insurance are required.",
                ),
            )
            "SGX" -> MultiModalSpec(
                destinationLabel = "South Georgia",
                defaultGatewayIata = "USH",
                gatewayCity = "Ushuaia",
                primaryMode = TransportMode.SHIP,
                modeSummary = "Expedition Cruise Ship",
                transferCarrier = "South Atlantic Expedition Vessel",
                transferDurationText = "~3d sailing",
                transferMinutes = 4320,
                transferLegLabel = "Ocean crossing to Grytviken",
                transferFareInr = 34000,
                layoverNote = "Embargo / port check-in in Ushuaia • Allow 1 extra day buffer for weather",
                travelerNotes = listOf(
                    "Seasonal access: Voyages typically run October – March only.",
                    "Separate booking: South Georgia permits and landing fees are bundled by expedition operators.",
                    "Biosecurity: Strict gear vacuuming & cleaning required prior to island landing.",
                ),
            )
            "VAT" -> MultiModalSpec(
                destinationLabel = "Vatican City",
                defaultGatewayIata = "FCO",
                gatewayCity = "Rome",
                primaryMode = TransportMode.RAIL,
                modeSummary = "Rail / Road",
                transferCarrier = "Leonardo Express Train + Rome Metro Line A (or Taxi)",
                transferDurationText = "~50m",
                transferMinutes = 50,
                transferLegLabel = "Rail & city transfer to Vatican City",
                transferFareInr = 1900,
                layoverNote = "Exit Rome Fiumicino (FCO) → Follow signs for Trenitalia Rail Station",
                travelerNotes = listOf(
                    "No border airport: Vatican City is reached overland through Rome (FCO/CIA).",
                    "Visa: A valid Schengen visa is required to enter Italy before walking into Vatican City.",
                    "Separate tickets: Buy Leonardo Express / Metro tickets at the station or Trenitalia app.",
                    "Dress code: Shoulders and knees must be covered inside St. Peter's Basilica.",
                ),
            )
            "MON" -> MultiModalSpec(
                destinationLabel = "Monaco",
                defaultGatewayIata = "NCE",
                gatewayCity = "Nice",
                primaryMode = TransportMode.RAIL,
                modeSummary = "Rail / Road",
                transferCarrier = "SNCF TER Coastal Rail (or A8 Express Bus / Taxi)",
                transferDurationText = "~25m",
                transferMinutes = 25,
                transferLegLabel = "Coastal rail transfer to Monte Carlo",
                transferFareInr = 1200,
                layoverNote = "From Nice Airport (NCE) transfer to Nice Saint-Augustin station for TER train",
                travelerNotes = listOf(
                    "Frequent service: Coastal trains run every 15–30 minutes year-round along the Riviera.",
                    "Visa: Schengen visa covering France grants overland entry into Monaco.",
                    "Tip: Sit on the right side departing Nice for Mediterranean sea views; book taxis separately.",
                ),
            )
            "SMR" -> MultiModalSpec(
                destinationLabel = "San Marino",
                defaultGatewayIata = "BLQ",
                gatewayCity = "Bologna",
                primaryMode = TransportMode.ROAD,
                modeSummary = "Rail / Road",
                transferCarrier = "Trenitalia to Rimini + Bonelli Express Shuttle",
                transferDurationText = "~2h 05m",
                transferMinutes = 125,
                transferLegLabel = "Rail + mountain shuttle to San Marino",
                transferFareInr = 2600,
                layoverNote = "Take Marconi Express → Bologna Centrale → Rimini station → Bonelli bus",
                travelerNotes = listOf(
                    "Year-round access: Hourly trains connect Bologna to Rimini, then 50m bus uphill.",
                    "Visa: Schengen visa required for entry into Italy.",
                    "Tickets: Purchase Rimini–San Marino shuttle tickets onboard or via Bonelli Bus.",
                ),
            )
            "AND" -> MultiModalSpec(
                destinationLabel = "Andorra",
                defaultGatewayIata = "BCN",
                gatewayCity = "Barcelona",
                primaryMode = TransportMode.ROAD,
                modeSummary = "Road Transfer",
                transferCarrier = "AndBus / DirectBus Express Coach (or Rental Car)",
                transferDurationText = "~3h 15m",
                transferMinutes = 195,
                transferLegLabel = "Scenic Pyrenees coach to Andorra la Vella",
                transferFareInr = 3400,
                layoverNote = "Board direct coach right outside Barcelona El Prat (BCN) Terminal 1/2",
                travelerNotes = listOf(
                    "Multiple-entry Schengen visa: Required since you exit Spain into Andorra and return via Spain/France.",
                    "Seasonal weather: Carry snow chains if driving independently in winter (Dec – Mar).",
                    "Separate booking: Reserve AndBus or DirectBus seats online in advance during ski season.",
                ),
            )
            "LIE" -> MultiModalSpec(
                destinationLabel = "Liechtenstein",
                defaultGatewayIata = "ZRH",
                gatewayCity = "Zurich",
                primaryMode = TransportMode.RAIL,
                modeSummary = "Rail / Road",
                transferCarrier = "SBB InterCity Train to Sargans + LIEmobil Bus #11",
                transferDurationText = "~1h 40m",
                transferMinutes = 100,
                transferLegLabel = "Alpine rail + bus transfer to Vaduz",
                transferFareInr = 3100,
                layoverNote = "Board SBB train from Zurich Airport (ZRH) underground station → change at Sargans",
                travelerNotes = listOf(
                    "Year-round service: SBB trains and yellow LIEmobil buses run smoothly every 30 minutes.",
                    "Visa: Liechtenstein is in the Schengen Area — Swiss entry covers Vaduz.",
                    "Tickets: Swiss Travel Pass or SBB Mobile app covers the full train + bus journey.",
                ),
            )
            "PCN" -> MultiModalSpec(
                destinationLabel = "Pitcairn Islands",
                defaultGatewayIata = "PPT",
                gatewayCity = "Tahiti",
                primaryMode = TransportMode.FERRY,
                modeSummary = "Ferry / Supply Ship",
                transferCarrier = "Domestic Flight to Mangareva + MV Silver Supporter Supply Ship",
                transferDurationText = "~32h sea voyage",
                transferMinutes = 1920,
                transferLegLabel = "Supply vessel crossing to Adamstown",
                transferFareInr = 45000,
                layoverNote = "Overnight in Tahiti (PPT) • Connect to weekly Mangareva flight & quarterly supply ship",
                travelerNotes = listOf(
                    "Limited schedule: Supply vessel runs only a few times per quarter — book months ahead.",
                    "Separate booking: Confirm berths directly with Pitcairn Island Tourism Office.",
                    "Clearance: Advance landing clearance and travel medical evacuation insurance are mandatory.",
                ),
            )
            "BVT" -> MultiModalSpec(
                destinationLabel = "Bouvet Island",
                defaultGatewayIata = "CPT",
                gatewayCity = "Cape Town",
                primaryMode = TransportMode.SHIP,
                modeSummary = "Expedition Cruise Ship",
                transferCarrier = "Ice-Class Research / Expedition Vessel",
                transferDurationText = "~7d ocean voyage",
                transferMinutes = 10080,
                transferLegLabel = "Remote sub-Antarctic voyage",
                transferFareInr = 65000,
                layoverNote = "Expedition staging in Cape Town (CPT) • Strictly weather & permit dependent",
                travelerNotes = listOf(
                    "Restricted reserve: No public port or regular passenger ferries exist on Bouvet Island.",
                    "Permits: Special Norwegian Polar Institute authorization is required to land.",
                    "Seasonality: Accessible only on rare summer scientific/expedition charters.",
                ),
            )
            "HMD" -> MultiModalSpec(
                destinationLabel = "Heard Island",
                defaultGatewayIata = "PER",
                gatewayCity = "Perth",
                primaryMode = TransportMode.SHIP,
                modeSummary = "Expedition Cruise Ship",
                transferCarrier = "Southern Ocean Expedition Research Vessel",
                transferDurationText = "~10d ocean voyage",
                transferMinutes = 14400,
                transferLegLabel = "Southern Ocean crossing from Australia",
                transferFareInr = 72000,
                layoverNote = "Expedition departure from Fremantle/Perth (PER) • Long-range vessel staging",
                travelerNotes = listOf(
                    "Permit required: Australian Antarctic Division strictly controls island landings.",
                    "No infrastructure: Zero airstrips, harbors, or hotels — vessel acts as your base.",
                    "Timing: Plan trips 12–18 months ahead with specialized expedition operators.",
                ),
            )
            else -> MultiModalSpec(
                destinationLabel = airport.city,
                defaultGatewayIata = "DXB",
                gatewayCity = "Dubai",
                primaryMode = TransportMode.FERRY,
                modeSummary = "Ship / Ferry / Road",
                transferCarrier = "Regional Ferry / Charter Transfer",
                transferDurationText = "~2–6h transfer",
                transferMinutes = 240,
                transferLegLabel = "Final ground/sea transfer to destination",
                transferFareInr = 5500,
                layoverNote = "Exit nearest commercial gateway airport for onward sea or ground connection",
                travelerNotes = listOf(
                    "Separate booking: Arrange the non-flight transfer independently with local operators.",
                    "Visa: Verify transit and entry rules at the gateway city before booking flights.",
                ),
            )
        }
    }

    /**
     * Never returns empty for non-commercial or airport-less destinations.
     * Combines commercial flight legs (Origin -> Hub(s) -> Gateway) with a clearly
     * labeled alternative transport leg (Ship / Ferry / Rail / Road) and Traveler Notes.
     */
    private fun buildMultiModalOffers(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int,
        isRoundTrip: Boolean = false,
        departEpochDay: Long? = null,
    ): List<FlightOffer> {
        val toSpecial = AirportCatalog.isMultiModalDestination(destination)
        val specialAirport = if (toSpecial) destination else origin
        val commercialEnd = if (toSpecial) origin else destination
        val spec = multiModalSpecFor(specialAirport)
        val by = AirportCatalog.byIata
        val isAntarctica = specialAirport.iata == "TNM"

        val bannerMessage = if (toSpecial) {
            "Direct/commercial flights are not available to ${spec.destinationLabel}, but you can reach it using a combination of flights and ${spec.modeSummary}."
        } else {
            "Direct/commercial flights do not depart from ${spec.destinationLabel}. Start with ${spec.modeSummary} to ${spec.gatewayCity} (${spec.defaultGatewayIata}), then fly onward to ${destination.city}."
        }

        val dayDelta = ((selectedDayOffset - 6) * 900).coerceIn(-4500, 6500)
        val mult = cabinClass.multiplier

        // For Antarctica, offer both Ushuaia (USH) and Punta Arenas (PUQ) polar gateways
        data class CorridorOption(
            val airline: String,
            val code: String,
            val flightNo: String,
            val hubs: List<String>,
            val gatewayIata: String,
            val gatewayCity: String,
            val aircraft: String,
            val dep: String,
            val arr: String,
            val priceFactor: Double,
            val seats: Int,
        )

        val corridors = if (isAntarctica) {
            listOf(
                CorridorOption("QATAR AIRWAYS", "QR", "773", listOf("DOH", "EZE"), "USH", "Ushuaia", "A350-900", "04:10", "15:10", 0.98, 5),
                CorridorOption("EMIRATES", "EK", "247", listOf("DXB", "EZE"), "USH", "Ushuaia", "B777-300ER", "03:50", "14:20", 1.04, 6),
                CorridorOption("TURKISH AIRLINES", "TK", "015", listOf("IST", "EZE"), "USH", "Ushuaia", "B787-9", "07:05", "16:45", 0.94, 4),
                CorridorOption("AIR FRANCE", "AF", "406", listOf("CDG", "SCL"), "PUQ", "Punta Arenas", "B777-200", "02:55", "16:20", 1.02, 5),
                CorridorOption("BRITISH AIRWAYS", "BA", "251", listOf("LHR", "SCL"), "PUQ", "Punta Arenas", "B787-9", "05:25", "17:10", 1.08, 4),
                CorridorOption("LUFTHANSA", "LH", "510", listOf("FRA", "EZE"), "USH", "Ushuaia", "A350-900", "02:15", "15:00", 1.07, 3),
            )
        } else {
            val gw = spec.defaultGatewayIata
            val gwCity = spec.gatewayCity
            listOf(
                CorridorOption("EMIRATES", "EK", "543", listOf("DXB"), gw, gwCity, "B777-300ER", "03:50", "14:25", 1.02, 7),
                CorridorOption("QATAR AIRWAYS", "QR", "529", listOf("DOH"), gw, gwCity, "A350-900", "04:10", "13:50", 0.99, 5),
                CorridorOption("LUFTHANSA", "LH", "759", listOf("FRA"), gw, gwCity, "A350-900", "02:15", "11:45", 1.04, 4),
                CorridorOption("AIR FRANCE", "AF", "191", listOf("CDG"), gw, gwCity, "B777-200", "02:55", "13:35", 1.06, 6),
                CorridorOption("TURKISH AIRLINES", "TK", "717", listOf("IST"), gw, gwCity, "B787-9", "07:05", "17:20", 0.95, 6),
                CorridorOption("ETIHAD", "EY", "271", listOf("AUH"), gw, gwCity, "B787-10", "21:40", "07:05", 0.97, 7),
            )
        }

        val gwApFallback = by[spec.defaultGatewayIata] ?: destination
        val baseFlightFare = estimateEconomyBaseInr(commercialEnd, gwApFallback, isRoundTrip, departEpochDay).toDouble()

        return corridors.map { c ->
            val rawFlightChain = if (toSpecial) {
                listOf(origin.iata) + c.hubs + listOf(c.gatewayIata)
            } else {
                listOf(c.gatewayIata) + c.hubs.reversed() + listOf(destination.iata)
            }
            val flightNodes = rawFlightChain.fold(mutableListOf<String>()) { acc, code ->
                if (acc.isEmpty() || acc.last() != code) acc.add(code)
                acc
            }
            val allNodes = if (toSpecial) {
                flightNodes + listOf(destination.iata)
            } else {
                listOf(origin.iata) + flightNodes
            }
            val cleanedNodes = allNodes.fold(mutableListOf<String>()) { acc, code ->
                if (acc.isEmpty() || acc.last() != code) acc.add(code)
                acc
            }

            // Build flight legs
            val flightLegs = mutableListOf<TripLeg>()
            var totalFlightMins = 0
            for (i in 0 until (flightNodes.size - 1)) {
                val from = flightNodes[i]
                val to = flightNodes[i + 1]
                val fAp = by[from]
                val tAp = by[to]
                val legKm = if (fAp != null && tAp != null) {
                    FlightMath.haversineKm(fAp.latitude, fAp.longitude, tAp.latitude, tAp.longitude)
                } else 2800.0
                val estMins = ((legKm / 810.0) * 60.0).roundToInt().coerceAtLeast(85)
                totalFlightMins += estMins

                val isLastFlightLeg = (i == flightNodes.lastIndex - 1)
                val carrierText = when {
                    isAntarctica && (to == c.gatewayIata || from == c.gatewayIata) ->
                        "Regional connector • Aerolíneas / LATAM"
                    else -> "${c.airline} ${c.code} ${c.flightNo} • ${c.aircraft}"
                }
                val label = when {
                    to == c.gatewayIata && toSpecial -> "Flight to gateway (${c.gatewayCity})"
                    from == c.gatewayIata && !toSpecial -> "Depart gateway (${c.gatewayCity})"
                    i == 0 && toSpecial -> "Flight to layover hub"
                    i == flightNodes.lastIndex - 1 && !toSpecial -> "Final flight to ${destination.city}"
                    else -> "Connecting flight leg"
                }
                val layover = when {
                    isLastFlightLeg && toSpecial -> spec.layoverNote
                    isLastFlightLeg && !toSpecial -> null
                    else -> "Transit layover in $to • ~2h 45m"
                }
                if (!isLastFlightLeg || toSpecial) totalFlightMins += 165

                flightLegs += TripLeg(
                    fromIata = from,
                    toIata = to,
                    label = label,
                    carrierOrMode = carrierText,
                    durationText = formatMinutes(estMins),
                    layoverText = layover,
                    isExpeditionOrCharter = false,
                    transportMode = TransportMode.FLIGHT,
                )
            }

            // Build non-flight transfer leg
            val transferLeg = TripLeg(
                fromIata = if (toSpecial) c.gatewayIata else origin.iata,
                toIata = if (toSpecial) destination.iata else c.gatewayIata,
                label = "${spec.primaryMode.label} • ${spec.transferLegLabel}",
                carrierOrMode = spec.transferCarrier,
                durationText = spec.transferDurationText,
                layoverText = if (!toSpecial) "Check-in at ${c.gatewayCity} (${c.gatewayIata}) airport for flight" else null,
                isExpeditionOrCharter = spec.primaryMode == TransportMode.SHIP || spec.primaryMode == TransportMode.FERRY,
                transportMode = spec.primaryMode,
            )

            val allLegs = if (toSpecial) flightLegs + transferLeg else listOf(transferLeg) + flightLegs
            val totalMins = (totalFlightMins + spec.transferMinutes).coerceAtLeast(180)
            val totalFare = ((((baseFlightFare * c.priceFactor) + spec.transferFareInr + dayDelta) * mult) / 100.0).roundToInt() * 100
            val flightStopCount = (flightNodes.size - 2).coerceAtLeast(0)
            val stopsLabel = if (flightStopCount == 0) {
                "1 Flight + ${spec.primaryMode.badge}"
            } else {
                "$flightStopCount Stop${if (flightStopCount > 1) "s" else ""} + ${spec.primaryMode.badge}"
            }

            val multiInfo = MultiModalInfo(
                destinationName = spec.destinationLabel,
                gatewayCity = c.gatewayCity,
                gatewayIata = c.gatewayIata,
                primaryNonFlightMode = spec.primaryMode,
                modeSummary = spec.modeSummary,
                bannerMessage = bannerMessage,
                travelerNotes = spec.travelerNotes,
            )

            FlightOffer(
                id = "${c.code}${c.flightNo}_${origin.iata}_${destination.iata}_MM",
                airlineName = c.airline,
                airlineCode = c.code,
                flightNumber = "${c.code} ${c.flightNo}",
                originIata = origin.iata,
                destinationIata = destination.iata,
                departTime = c.dep,
                arrivalTime = c.arr,
                nextDayOffset = (totalMins / (24 * 60)).coerceIn(0, 3),
                durationText = formatMinutesLong(totalMins),
                durationMinutes = totalMins,
                stopsText = stopsLabel,
                stopPathLabel = cleanedNodes.joinToString(" → "),
                legs = allLegs,
                multiModalInfo = multiInfo,
                isDirect = false,
                priceInr = totalFare.coerceAtLeast(6500),
                aircraft = "${c.aircraft} + ${spec.primaryMode.badge}",
                badgeText = "FLIGHT + ${spec.primaryMode.badge}",
                seatsLeft = c.seats,
            )
        }.sortedBy { it.priceInr }
    }

    private fun formatMinutes(minutes: Int): String {
        val rounded = (minutes / 5) * 5
        val h = rounded / 60
        val m = rounded % 60
        return "${h}h ${m.toString().padStart(2, '0')}m"
    }

    private fun formatMinutesLong(minutes: Int): String {
        val d = minutes / (24 * 60)
        val h = (minutes % (24 * 60)) / 60
        val m = ((minutes % 60) / 5) * 5
        return if (d > 0) "${d}d ${h}h" else "${h}h ${m.toString().padStart(2, '0')}m"
    }

    fun initialLiveFlights(): List<LiveFlight> {
        val by = AirportCatalog.byIata
        fun create(
            id: String,
            flightNo: String,
            airline: String,
            code: String,
            from: String,
            to: String,
            aircraft: String,
            alt: Int,
            spd: Int,
            progress: Float,
            totalMins: Int,
            status: String,
            delayed: Boolean,
            delayMins: Int,
            term: String,
            gate: String,
            dep: String,
            arr: String,
            belt: String = "Belt 4",
        ): LiveFlight {
            val orig = by.getValue(from)
            val dest = by.getValue(to)
            val pos = FlightMath.interpolate(orig.latitude, orig.longitude, dest.latitude, dest.longitude, progress)
            val bearing = FlightMath.bearingDeg(pos.first, pos.second, dest.latitude, dest.longitude)
            val remSec = ((totalMins * 60) * (1f - progress)).roundToInt().coerceAtLeast(180)
            return LiveFlight(
                id = id,
                flightNumber = flightNo,
                airlineName = airline,
                airlineCode = code,
                origin = orig,
                destination = dest,
                aircraft = aircraft,
                altitudeFt = alt,
                speedKts = spd,
                headingDeg = bearing,
                progress = progress,
                totalMinutes = totalMins,
                etaText = FlightMath.formatDurationFromProgress(totalMins, progress),
                remainingSeconds = remSec,
                statusText = status,
                isDelayed = delayed,
                delayMinutes = delayMins,
                terminal = term,
                gate = gate,
                departTime = dep,
                arrivalTime = arr,
                baggageBelt = belt,
            )
        }

        return listOf(
            create("AI129", "AI 129", "AIR INDIA", "AI", "MAA", "LHR", "B787-8", 36000, 495, 0.44f, 615, "IN FLIGHT • ON TIME", false, 0, "Terminal 4", "Gate 14", "05:45", "11:30", "Belt 7"),
            create("EK543", "EK 543", "EMIRATES", "EK", "MAA", "DXB", "B777-300ER", 38000, 512, 0.62f, 240, "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate B21", "03:50", "06:35", "Belt 3"),
            create("BA036", "BA 036", "BRITISH AIRWAYS", "BA", "LHR", "MAA", "B787-9", 37000, 504, 0.31f, 620, "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate 08", "13:15", "04:10", "Belt 2"),
            create("QR529", "QR 529", "QATAR AIRWAYS", "QR", "BOM", "DOH", "A350-900", 39000, 518, 0.56f, 210, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate C12", "04:10", "05:45", "Belt 5"),
            create("EK565", "EK 565", "EMIRATES", "EK", "BLR", "DXB", "A380-800", 40000, 526, 0.28f, 235, "DELAYED 20M", true, 20, "Terminal 3", "Gate A09", "10:25", "12:55", "Belt 6"),
            create("LH759", "LH 759", "LUFTHANSA", "LH", "DEL", "FRA", "A350-900", 38000, 501, 0.68f, 510, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate Z54", "02:15", "07:10", "Belt 9"),
            create("SQ527", "SQ 527", "SINGAPORE AIR", "SQ", "MAA", "SIN", "A350-900", 35000, 488, 0.22f, 255, "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate B4", "23:15", "06:00", "Belt 34"),
            create("TK717", "TK 717", "TURKISH AIR", "TK", "IST", "BOM", "B787-9", 37000, 498, 0.53f, 420, "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate 42", "20:00", "04:30", "Belt 1"),
            create("VS003", "VS 003", "VIRGIN ATLANTIC", "VS", "LHR", "JFK", "A350-1000", 39000, 520, 0.42f, 475, "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate 22", "09:30", "12:25", "Belt 6"),
            create("QF002", "QF 002", "QANTAS", "QF", "SIN", "SYD", "A380-800", 41000, 535, 0.51f, 470, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 55", "19:35", "06:10", "Belt 8"),
            create("JL005", "JL 005", "JAPAN AIRLINES", "JL", "HND", "JFK", "A350-1000", 40000, 532, 0.37f, 760, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 11", "11:05", "10:40", "Belt 4"),
            create("AF191", "AF 191", "AIR FRANCE", "AF", "BLR", "CDG", "B777-200", 38000, 508, 0.59f, 595, "IN FLIGHT • ON TIME", false, 0, "Terminal 2E", "Gate K42", "02:55", "09:10", "Belt 21"),
            create("KL872", "KL 872", "KLM", "KL", "DEL", "AMS", "B787-9", 36000, 492, 0.47f, 525, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate E18", "01:45", "07:00", "Belt 12"),
            create("EY271", "EY 271", "ETIHAD", "EY", "HYD", "AUH", "B787-10", 39000, 514, 0.35f, 225, "IN FLIGHT • ON TIME", false, 0, "Terminal A", "Gate C8", "21:40", "00:25", "Belt 3"),
            create("CX632", "CX 632", "CATHAY PACIFIC", "CX", "MAA", "HKG", "A350-1000", 37000, 506, 0.29f, 330, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 61", "19:50", "04:15", "Belt 9"),
            create("6E1051", "6E 1051", "INDIGO", "6E", "MAA", "KUL", "A321neo", 35000, 468, 0.48f, 220, "IN FLIGHT • ON TIME", false, 0, "KLIA T1", "Gate G4", "08:15", "14:40", "Belt 2"),
            create("LX155", "LX 155", "SWISS", "LX", "BOM", "ZRH", "A330-300", 37000, 499, 0.64f, 540, "IN FLIGHT • ON TIME", false, 0, "Terminal E", "Gate E33", "03:20", "08:40", "Belt 16"),
            create("AA100", "AA 100", "AMERICAN AIR", "AA", "JFK", "LHR", "B777-300ER", 39000, 524, 0.61f, 435, "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate 19", "18:20", "06:35", "Belt 8"),
        )
    }

    /**
     * Rotates fresh active international flights into the Live Radar when the user refreshes.
     */
    fun freshLiveFlightsBatch(batchIndex: Int): List<LiveFlight> {
        val base = initialLiveFlights()
        val by = AirportCatalog.byIata
        fun extra(
            id: String,
            flightNo: String,
            airline: String,
            code: String,
            from: String,
            to: String,
            aircraft: String,
            alt: Int,
            spd: Int,
            progress: Float,
            totalMins: Int,
            status: String,
            delayed: Boolean,
            delayMins: Int,
            term: String,
            gate: String,
            dep: String,
            arr: String,
        ): LiveFlight? {
            val orig = by[from] ?: return null
            val dest = by[to] ?: return null
            val pos = FlightMath.interpolate(orig.latitude, orig.longitude, dest.latitude, dest.longitude, progress)
            val bearing = FlightMath.bearingDeg(pos.first, pos.second, dest.latitude, dest.longitude)
            val remSec = ((totalMins * 60) * (1f - progress)).roundToInt().coerceAtLeast(180)
            return LiveFlight(
                id = id,
                flightNumber = flightNo,
                airlineName = airline,
                airlineCode = code,
                origin = orig,
                destination = dest,
                aircraft = aircraft,
                altitudeFt = alt,
                speedKts = spd,
                headingDeg = bearing,
                progress = progress,
                totalMinutes = totalMins,
                etaText = FlightMath.formatDurationFromProgress(totalMins, progress),
                remainingSeconds = remSec,
                statusText = status,
                isDelayed = delayed,
                delayMinutes = delayMins,
                terminal = term,
                gate = gate,
                departTime = dep,
                arrivalTime = arr,
                baggageBelt = "Belt ${(id.hashCode() and 7) + 1}",
            )
        }

        val extrasPool = listOfNotNull(
            extra("AI101", "AI 101", "AIR INDIA", "AI", "DEL", "JFK", "A350-900", 39000, 522, 0.34f, 890, "IN FLIGHT • ON TIME", false, 0, "Terminal 4", "Gate A5", "01:40", "07:00"),
            extra("EK501", "EK 501", "EMIRATES", "EK", "BOM", "DXB", "A380-800", 38000, 508, 0.55f, 195, "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate B14", "04:30", "06:15"),
            extra("SQ529", "SQ 529", "SINGAPORE AIR", "SQ", "BLR", "SIN", "B787-10", 37000, 496, 0.41f, 270, "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate F31", "23:45", "06:45"),
            extra("QR579", "QR 579", "QATAR AIRWAYS", "QR", "DEL", "DOH", "B777-300ER", 40000, 514, 0.67f, 255, "DELAYED 15M", true, 15, "Terminal 1", "Gate C8", "09:50", "11:45"),
            extra("BA143", "BA 143", "BRITISH AIRWAYS", "BA", "DEL", "LHR", "B787-9", 36000, 502, 0.29f, 570, "IN FLIGHT • ON TIME", false, 0, "Terminal 5", "Gate B34", "10:15", "15:10"),
            extra("AF225", "AF 225", "AIR FRANCE", "AF", "DEL", "CDG", "A350-900", 38000, 510, 0.52f, 540, "IN FLIGHT • ON TIME", false, 0, "Terminal 2E", "Gate M24", "01:20", "06:45"),
            extra("LH761", "LH 761", "LUFTHANSA", "LH", "DEL", "FRA", "B747-8", 39000, 526, 0.61f, 515, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate Z62", "03:00", "07:45"),
            extra("JL740", "JL 740", "JAPAN AIRLINES", "JL", "DEL", "NRT", "B787-8", 37000, 505, 0.48f, 470, "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate 84", "19:45", "06:55"),
            extra("QF068", "QF 068", "QANTAS", "QF", "BLR", "SYD", "A330-200", 40000, 519, 0.23f, 675, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 52", "18:10", "10:35"),
            extra("TK721", "TK 721", "TURKISH AIR", "TK", "BOM", "IST", "B777-300ER", 38000, 504, 0.44f, 415, "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate A12", "06:55", "11:20"),
            extra("EY205", "EY 205", "ETIHAD", "EY", "BOM", "AUH", "A350-1000", 37000, 498, 0.72f, 200, "IN FLIGHT • ON TIME", false, 0, "Terminal A", "Gate C17", "05:10", "07:05"),
            extra("6E1403", "6E 1403", "INDIGO", "6E", "MAA", "DXB", "A321neo", 35000, 466, 0.36f, 255, "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate D04", "19:00", "21:45"),
        )

        val pickedExtras = extrasPool.drop((batchIndex * 4) % extrasPool.size).take(6) +
            extrasPool.take((batchIndex * 4) % extrasPool.size).take((6 - (extrasPool.size - (batchIndex * 4) % extrasPool.size)).coerceAtLeast(0))

        // Slightly shift progress so positions visibly update as fresh telemetry
        val phaseShift = ((batchIndex % 5) + 1) * 0.04f
        val shiftedBase = base.take(12).mapIndexed { i, f ->
            val np = ((f.progress + phaseShift + (i % 3) * 0.01f) % 0.84f).coerceIn(0.10f, 0.90f)
            val pos = FlightMath.interpolate(f.origin.latitude, f.origin.longitude, f.destination.latitude, f.destination.longitude, np)
            f.copy(
                progress = np,
                headingDeg = FlightMath.bearingDeg(pos.first, pos.second, f.destination.latitude, f.destination.longitude),
                etaText = FlightMath.formatDurationFromProgress(f.totalMinutes, np),
                remainingSeconds = ((f.totalMinutes * 60) * (1f - np)).roundToInt().coerceAtLeast(180),
            )
        }
        return (pickedExtras + shiftedBase).distinctBy { it.id }
    }

    fun buildDepartureAvailability(nearestAirport: Airport): List<DepartureAvailability> {
        val destinations = AirportCatalog.allAirports
            .filter { it.iata != nearestAirport.iata && it.countryCode != nearestAirport.countryCode && it.iata.length == 3 }
            .take(4)
            .ifEmpty { AirportCatalog.allAirports.filter { it.iata != nearestAirport.iata }.take(4) }

        val carriers = listOf("AI" to "AI 129", "EK" to "EK 543", "SQ" to "SQ 527", "BA" to "BA 036")
        val times = listOf("05:45", "11:20", "16:50", "22:15")
        val seats = listOf(4, 12, 2, 7)

        return destinations.mapIndexed { idx, dest ->
            val km = FlightMath.haversineKm(nearestAirport.latitude, nearestAirport.longitude, dest.latitude, dest.longitude)
            val fare = ((km * 5.2) + 6900).roundToInt().coerceIn(7200, 118000)
            val seatCount = seats[idx % seats.size]
            val status = when {
                seatCount <= 3 -> "FILLING FAST"
                seatCount <= 6 -> "LIMITED"
                else -> "OPEN"
            }
            DepartureAvailability(
                flightNumber = carriers[idx % carriers.size].second,
                airlineCode = carriers[idx % carriers.size].first,
                destinationIata = dest.iata,
                destinationCity = dest.city,
                departTime = times[idx % times.size],
                seatsAvailable = seatCount,
                statusLabel = status,
                priceInr = fare,
            )
        }
    }

    fun initialAlerts(): List<FlightAlert> = listOf(
        FlightAlert(
            id = "al_1",
            kind = AlertKind.PRICE_DROP,
            routeTitle = "MAA → LHR",
            headline = "Price dropped to ₹48,200 (-12%)",
            detail = "Air India AI 129 nonstop hit its lowest fare in 30 days. Cheapest date is 18 JUL at ₹42,500.",
            timeAgo = "LIVE • 2m ago",
            badgeValue = "-12%",
            originIata = "MAA",
            destinationIata = "LHR",
            flightNumber = "AI 129",
            isUnread = true,
        ),
        FlightAlert(
            id = "al_2",
            kind = AlertKind.DELAY,
            routeTitle = "BLR → DXB",
            headline = "Delayed 20m • Flight EK 565",
            detail = "Late inbound aircraft turnaround at Kempegowda Intl. Revised departure 10:45 IST, Gate A09.",
            timeAgo = "LIVE • 9m ago",
            badgeValue = "+20M",
            originIata = "BLR",
            destinationIata = "DXB",
            flightNumber = "EK 565",
            isUnread = true,
        ),
        FlightAlert(
            id = "al_3",
            kind = AlertKind.GATE_CHANGE,
            routeTitle = "MAA → LHR",
            headline = "Gate assigned • Terminal 4, Gate 14",
            detail = "Arrival stand confirmed at London Heathrow Terminal 4. Baggage reclaim scheduled at Belt 7.",
            timeAgo = "24m ago",
            badgeValue = "G14",
            originIata = "MAA",
            destinationIata = "LHR",
            flightNumber = "AI 129",
            isUnread = false,
        ),
        FlightAlert(
            id = "al_4",
            kind = AlertKind.LOWEST_FARE,
            routeTitle = "MAA → SIN",
            headline = "Lowest fare window opening • ₹18,400",
            detail = "Singapore Airlines round-trip dipped ₹2,100 below monthly average for late July departures.",
            timeAgo = "1h ago",
            badgeValue = "LOW",
            originIata = "MAA",
            destinationIata = "SIN",
            flightNumber = "SQ 527",
            isUnread = false,
        ),
    )

    fun initialWatchedRoutes(): List<WatchedRoute> = listOf(
        WatchedRoute("w_1", "MAA", "SIN", "Chennai", "Singapore", 18400, 17500, true, -6),
        WatchedRoute("w_2", "BOM", "JFK", "Mumbai", "New York", 78000, 72000, false, 3),
        WatchedRoute("w_3", "MAA", "LHR", "Chennai", "London", 48200, 45000, true, -12),
        WatchedRoute("w_4", "DEL", "DXB", "New Delhi", "Dubai", 21600, 19800, true, -4),
    )
}
