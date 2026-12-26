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

    val departureDateChoices: List<Pair<String, String>> = listOf(
        "28 JUN" to "Sun, 28 Jun",
        "30 JUN" to "Tue, 30 Jun",
        "02 JUL" to "Thu, 02 Jul",
        "05 JUL" to "Sun, 05 Jul",
        "08 JUL" to "Wed, 08 Jul",
        "10 JUL" to "Fri, 10 Jul",
    ) + forecastDates + listOf(
        "28 JUL" to "Tue, 28 Jul",
        "01 AUG" to "Sat, 01 Aug",
        "05 AUG" to "Wed, 05 Aug",
        "10 AUG" to "Mon, 10 Aug",
        "15 AUG" to "Sat, 15 Aug",
        "22 AUG" to "Sat, 22 Aug",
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
            FarePoint(
                dayIndex = index,
                dayLabel = shortDate,
                fullDate = fullDate,
                priceInr = finalPrice,
            )
        }
        val minPrice = rawPoints.minOf { it.priceInr }
        return rawPoints.map { it.copy(isCheapest = it.priceInr == minPrice) }
    }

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

        if (isDefault && cabinClass == CabinClass.ECONOMY) {
            return listOf(
                FlightOffer(
                    id = "AI129",
                    airlineName = "AIR INDIA",
                    airlineCode = "AI",
                    flightNumber = "AI 129",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "05:45",
                    arrivalTime = "11:30",
                    durationText = "10h 15m",
                    stopsText = "Direct",
                    isDirect = true,
                    priceInr = (48200 + if (selectedDayOffset == 6) -5700 else dayDelta).coerceAtLeast(42500),
                    aircraft = "B787-8",
                    badgeText = "BEST VALUE",
                    seatsLeft = 4,
                ),
                FlightOffer(
                    id = "EK543",
                    airlineName = "EMIRATES",
                    airlineCode = "EK",
                    flightNumber = "EK 543",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "03:50",
                    arrivalTime = "14:25",
                    durationText = "15h 05m",
                    stopsText = "1 Stop • DXB",
                    isDirect = false,
                    priceInr = (51400 + dayDelta).coerceAtLeast(44900),
                    aircraft = "B777-300ER",
                    badgeText = "POPULAR",
                    seatsLeft = 7,
                ),
                FlightOffer(
                    id = "BA036",
                    airlineName = "BRITISH AIRWAYS",
                    airlineCode = "BA",
                    flightNumber = "BA 036",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "05:25",
                    arrivalTime = "11:15",
                    durationText = "10h 20m",
                    stopsText = "Direct",
                    isDirect = true,
                    priceInr = (56800 + dayDelta).coerceAtLeast(49200),
                    aircraft = "B787-9",
                    seatsLeft = 3,
                ),
                FlightOffer(
                    id = "QR529",
                    airlineName = "QATAR AIRWAYS",
                    airlineCode = "QR",
                    flightNumber = "QR 529",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "04:10",
                    arrivalTime = "13:50",
                    durationText = "14h 10m",
                    stopsText = "1 Stop • DOH",
                    isDirect = false,
                    priceInr = (49600 + dayDelta).coerceAtLeast(43800),
                    aircraft = "A350-900",
                    seatsLeft = 5,
                ),
                FlightOffer(
                    id = "EY271",
                    airlineName = "ETIHAD",
                    airlineCode = "EY",
                    flightNumber = "EY 271",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "21:40",
                    arrivalTime = "07:05",
                    nextDayOffset = 1,
                    durationText = "13h 55m",
                    stopsText = "1 Stop • AUH",
                    isDirect = false,
                    priceInr = (46900 + dayDelta).coerceAtLeast(41900),
                    aircraft = "B787-10",
                    seatsLeft = 9,
                ),
                FlightOffer(
                    id = "LH759",
                    airlineName = "LUFTHANSA",
                    airlineCode = "LH",
                    flightNumber = "LH 759",
                    originIata = origin.iata,
                    destinationIata = destination.iata,
                    departTime = "02:15",
                    arrivalTime = "11:45",
                    durationText = "14h 00m",
                    stopsText = "1 Stop • FRA",
                    isDirect = false,
                    priceInr = (53700 + dayDelta).coerceAtLeast(46800),
                    aircraft = "A340-300",
                    seatsLeft = 6,
                ),
            )
        }

        val templates = listOf(
            Triple("AIR INDIA", "AI", "129") to true,
            Triple("EMIRATES", "EK", "543") to false,
            Triple("BRITISH AIRWAYS", "BA", "036") to true,
            Triple("QATAR AIRWAYS", "QR", "529") to false,
            Triple("SINGAPORE AIRLINES", "SQ", "527") to false,
        )
        val baseFare = (((km * 5.65) + 7400).coerceIn(7800.0, 128000.0) * mult).roundToInt()

        return templates.mapIndexed { idx, (carrier, isDirect) ->
            val extraHours = if (isDirect) 0.0 else (2.4 + idx * 0.45)
            val totalMins = ((baseHours + extraHours) * 60).roundToInt()
            val h = totalMins / 60
            val m = (totalMins % 60 / 5) * 5
            val factor = listOf(1.0, 1.09, 1.18, 1.03, 1.14)[idx]
            val price = (((baseFare * factor) + dayDelta * mult) / 100.0).roundToInt() * 100
            val stopHub = when (carrier.second) {
                "EK" -> "DXB"
                "QR" -> "DOH"
                "SQ" -> "SIN"
                else -> "DXB"
            }
            FlightOffer(
                id = "${carrier.second}${carrier.third}_${origin.iata}_${destination.iata}",
                airlineName = carrier.first,
                airlineCode = carrier.second,
                flightNumber = "${carrier.second} ${carrier.third}",
                originIata = origin.iata,
                destinationIata = destination.iata,
                departTime = listOf("05:45", "03:50", "08:20", "14:10", "22:05")[idx],
                arrivalTime = listOf("11:30", "14:25", "16:40", "23:15", "06:30")[idx],
                nextDayOffset = if (idx == 4) 1 else 0,
                durationText = "${h}h ${m.toString().padStart(2, '0')}m",
                stopsText = if (isDirect) "Direct" else "1 Stop • $stopHub",
                isDirect = isDirect,
                priceInr = price.coerceAtLeast(6200),
                aircraft = listOf("B787-8", "B777-300ER", "A350-900", "B787-9", "A350-1000")[idx],
                badgeText = if (idx == 0) "BEST VALUE" else null,
                seatsLeft = (3 + idx * 2).coerceAtMost(9),
            )
        }.sortedBy { it.priceInr }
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
            eta: String,
            countdown: String,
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
                etaText = eta,
                remainingCountdown = countdown,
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
            create("AI129", "AI 129", "AIR INDIA", "AI", "MAA", "LHR", "B787-8", 36000, 495, 0.44f, "05h 42m", "3H 12M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 4", "Gate 14", "05:45", "11:30", "Belt 7"),
            create("EK543", "EK 543", "EMIRATES", "EK", "MAA", "DXB", "B777-300ER", 38000, 512, 0.62f, "01h 38m", "1H 38M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate B21", "03:50", "06:35", "Belt 3"),
            create("BA036", "BA 036", "BRITISH AIRWAYS", "BA", "LHR", "MAA", "B787-9", 37000, 504, 0.31f, "06h 54m", "6H 54M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate 08", "13:15", "04:10", "Belt 2"),
            create("QR529", "QR 529", "QATAR AIRWAYS", "QR", "BOM", "DOH", "A350-900", 39000, 518, 0.56f, "01h 24m", "1H 24M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate C12", "04:10", "05:45", "Belt 5"),
            create("EK565", "EK 565", "EMIRATES", "EK", "BLR", "DXB", "A380-800", 40000, 526, 0.28f, "02h 55m", "2H 55M REMAINING", "DELAYED 20M", true, 20, "Terminal 3", "Gate A09", "10:25", "12:55", "Belt 6"),
            create("LH759", "LH 759", "LUFTHANSA", "LH", "DEL", "FRA", "A350-900", 38000, 501, 0.68f, "02h 40m", "2H 40M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate Z54", "02:15", "07:10", "Belt 9"),
            create("SQ527", "SQ 527", "SINGAPORE AIR", "SQ", "MAA", "SIN", "A350-900", 35000, 488, 0.16f, "03h 18m", "3H 18M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate B4", "23:15", "06:00", "Belt 34"),
            create("TK717", "TK 717", "TURKISH AIR", "TK", "IST", "BOM", "B787-9", 37000, 498, 0.53f, "03h 11m", "3H 11M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 2", "Gate 42", "20:00", "04:30", "Belt 1"),
            create("VS003", "VS 003", "VIRGIN ATLANTIC", "VS", "LHR", "JFK", "A350-1000", 39000, 520, 0.42f, "04h 12m", "4H 12M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 3", "Gate 22", "09:30", "12:25", "Belt 6"),
            create("QF002", "QF 002", "QANTAS", "QF", "SIN", "SYD", "A380-800", 41000, 535, 0.51f, "03h 48m", "3H 48M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 55", "19:35", "06:10", "Belt 8"),
            create("JL005", "JL 005", "JAPAN AIRLINES", "JL", "HND", "JFK", "A350-1000", 40000, 532, 0.37f, "07h 45m", "7H 45M REMAINING", "IN FLIGHT • ON TIME", false, 0, "Terminal 1", "Gate 11", "11:05", "10:40", "Belt 4"),
        )
    }

    fun buildDepartureAvailability(nearestAirport: Airport): List<DepartureAvailability> {
        val destinations = AirportCatalog.allAirports
            .filter { it.iata != nearestAirport.iata && it.country != nearestAirport.country }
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
            timeAgo = "4m ago",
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
            timeAgo = "18m ago",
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
            timeAgo = "42m ago",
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
            timeAgo = "2h ago",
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
