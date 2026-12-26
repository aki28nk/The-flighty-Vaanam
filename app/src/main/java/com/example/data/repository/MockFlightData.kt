package com.example.data.repository

import com.example.data.model.Airport
import com.example.data.model.AlertKind
import com.example.data.model.CabinClass
import com.example.data.model.DepartureAvailability
import com.example.data.model.FarePoint
import com.example.data.model.FlightAlert
import com.example.data.model.FlightOffer
import com.example.data.model.LiveFlight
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

    fun build14DayForecast(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
    ): List<FarePoint> {
        val isDefaultRoute = origin.iata == "MAA" && destination.iata == "LHR"
        val baseEconomyInr = if (isDefaultRoute) {
            48200
        } else {
            val km = FlightMath.haversineKm(origin.latitude, origin.longitude, destination.latitude, destination.longitude)
            ((km * 5.65) + 7400).roundToInt().coerceIn(7800, 128000)
        }
        val base = (baseEconomyInr * cabinClass.multiplier).roundToInt()

        val wave = if (isDefaultRoute) {
            listOf(1.13, 1.07, 1.03, 1.09, 1.15, 0.98, 0.882, 0.99, 1.04, 1.11, 1.02, 0.95, 1.06, 1.16)
        } else {
            val seed = abs((origin.iata + destination.iata).hashCode())
            List(14) { i ->
                val harmonic = ((seed + i * 37) % 29) / 100.0
                (0.89 + harmonic).coerceIn(0.86, 1.22)
            }
        }

        val rawPoints = forecastDates.mapIndexed { index, (shortDate, fullDate) ->
            val rawPrice = (base * wave[index] / 100.0).roundToInt() * 100
            val finalPrice = if (isDefaultRoute && index == 6 && cabinClass == CabinClass.ECONOMY) {
                42500
            } else {
                rawPrice
            }
            FarePoint(index, shortDate, fullDate, finalPrice)
        }
        val minPrice = rawPoints.minOf { it.priceInr }
        return rawPoints.map { it.copy(isCheapest = it.priceInr == minPrice) }
    }

    /**
     * Generates ALL 12 major airlines with realistic schedules, durationMinutes (for accurate sorting),
     * aircraft, stops, and fares.
     */
    fun buildOffers(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int,
    ): List<FlightOffer> {
        val isDefault = origin.iata == "MAA" && destination.iata == "LHR"
        val km = FlightMath.haversineKm(origin.latitude, origin.longitude, destination.latitude, destination.longitude)
        val baseHours = (km / 810.0).coerceAtLeast(1.4)
        val dayDelta = ((selectedDayOffset - 6) * 450).coerceIn(-3500, 4200)
        val mult = cabinClass.multiplier

        val baseFare = if (isDefault) (48200.0 * mult) else (((km * 5.65) + 7400).coerceIn(7800.0, 128000.0) * mult)

        data class CarrierSpec(
            val name: String,
            val code: String,
            val num: String,
            val direct: Boolean,
            val hub: String,
            val priceFactor: Double,
            val extraHrs: Double,
            val dep: String,
            val arr: String,
            val nextDay: Int,
            val aircraft: String,
            val badge: String? = null,
            val seats: Int = 6,
        )

        val carriers = listOf(
            CarrierSpec("AIR INDIA", "AI", "129", true, "", 1.00, 0.0, "05:45", "11:30", 0, "B787-8", "BEST VALUE", 4),
            CarrierSpec("INDIGO", "6E", "1051", false, "DXB", 0.91, 3.1, "06:20", "16:10", 0, "A321neo", "BUDGET", 9),
            CarrierSpec("ETIHAD", "EY", "271", false, "AUH", 0.97, 3.4, "21:40", "07:05", 1, "B787-10", null, 7),
            CarrierSpec("QATAR AIRWAYS", "QR", "529", false, "DOH", 1.03, 3.8, "04:10", "13:50", 0, "A350-900", "TOP RATED", 5),
            CarrierSpec("EMIRATES", "EK", "543", false, "DXB", 1.07, 4.7, "03:50", "14:25", 0, "B777-300ER", "POPULAR", 7),
            CarrierSpec("TURKISH AIRLINES", "TK", "717", false, "IST", 1.01, 4.2, "07:05", "17:20", 0, "A350-900", null, 6),
            CarrierSpec("LUFTHANSA", "LH", "759", false, "FRA", 1.11, 3.7, "02:15", "11:45", 0, "A340-300", null, 4),
            CarrierSpec("BRITISH AIRWAYS", "BA", "036", true, "", 1.18, 0.1, "05:25", "11:15", 0, "B787-9", "DIRECT", 3),
            CarrierSpec("VIRGIN ATLANTIC", "VS", "301", true, "", 1.15, 0.25, "13:25", "19:20", 0, "A350-1000", "DIRECT", 5),
            CarrierSpec("SINGAPORE AIRLINES", "SQ", "527", false, "SIN", 1.22, 6.2, "23:15", "16:30", 1, "A350-900", null, 8),
            CarrierSpec("KLM", "KL", "872", false, "AMS", 1.09, 4.1, "01:45", "12:05", 0, "B787-9", null, 6),
            CarrierSpec("AIR FRANCE", "AF", "191", false, "CDG", 1.13, 4.4, "02:55", "13:35", 0, "B777-200", null, 5),
            CarrierSpec("SWISS", "LX", "155", false, "ZRH", 1.16, 4.0, "03:20", "13:15", 0, "A330-300", null, 3),
            CarrierSpec("CATHAY PACIFIC", "CX", "632", false, "HKG", 1.25, 7.0, "19:50", "14:40", 1, "A350-1000", null, 9),
        )

        return carriers.map { c ->
            val totalMins = ((baseHours + c.extraHrs) * 60.0).roundToInt().coerceAtLeast(80)
            val h = totalMins / 60
            val m = (totalMins % 60 / 5) * 5
            val rawFare = (((baseFare * c.priceFactor) + dayDelta * mult) / 100.0).roundToInt() * 100
            val finalFare = if (isDefault && c.code == "AI" && selectedDayOffset == 6 && cabinClass == CabinClass.ECONOMY) {
                42500
            } else {
                rawFare.coerceAtLeast(5400)
            }
            FlightOffer(
                id = "${c.code}${c.num}_${origin.iata}_${destination.iata}",
                airlineName = c.name,
                airlineCode = c.code,
                flightNumber = "${c.code} ${c.num}",
                originIata = origin.iata,
                destinationIata = destination.iata,
                departTime = c.dep,
                arrivalTime = c.arr,
                nextDayOffset = c.nextDay,
                durationText = "${h}h ${m.toString().padStart(2, '0')}m",
                durationMinutes = totalMins,
                stopsText = if (c.direct) "Direct" else "1 Stop • ${c.hub}",
                isDirect = c.direct,
                priceInr = finalFare,
                aircraft = c.aircraft,
                badgeText = c.badge,
                seatsLeft = c.seats,
            )
        }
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
