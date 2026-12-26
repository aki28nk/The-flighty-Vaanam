package com.example.data.repository

import com.example.data.model.Airport
import com.example.data.model.CountryGroup
import java.util.Locale

/**
 * Combines a rich curated catalog of major international airports with ALL ISO-3166 countries
 * from Locale.getISOCountries() so literally every country in the world is selectable.
 */
object AirportCatalog {

    fun flagEmoji(isoCode: String): String {
        val code = isoCode.uppercase(Locale.US)
        if (code.length != 2 || !code.all { it in 'A'..'Z' }) return "🌐"
        return buildString {
            append(Character.toChars(0x1F1E6 + (code[0] - 'A')))
            append(Character.toChars(0x1F1E6 + (code[1] - 'A')))
        }
    }

    private fun a(
        iata: String,
        name: String,
        city: String,
        country: String,
        cc: String,
        lat: Double,
        lon: Double,
        aliases: List<String> = emptyList(),
    ) = Airport(iata, name, city, country, cc, flagEmoji(cc), lat, lon, aliases)

    private val curatedAirports: List<Airport> = listOf(
        // India
        a("MAA", "Chennai International", "Chennai", "India", "IN", 12.9941, 80.1709, listOf("madras", "tamil nadu")),
        a("BOM", "Chhatrapati Shivaji Intl", "Mumbai", "India", "IN", 19.0896, 72.8656, listOf("bombay")),
        a("BLR", "Kempegowda International", "Bengaluru", "India", "IN", 13.1986, 77.7066, listOf("bangalore")),
        a("DEL", "Indira Gandhi International", "New Delhi", "India", "IN", 28.5562, 77.1000, listOf("delhi", "ncr")),
        a("HYD", "Rajiv Gandhi Intl", "Hyderabad", "India", "IN", 17.2403, 78.4294),
        a("COK", "Cochin International", "Kochi", "India", "IN", 10.1520, 76.4019, listOf("cochin", "kerala")),
        a("CCU", "Netaji Subhas Chandra Bose", "Kolkata", "India", "IN", 22.6547, 88.4467, listOf("calcutta")),
        a("CJB", "Coimbatore International", "Coimbatore", "India", "IN", 11.0300, 77.0434, listOf("kovai")),
        a("AMD", "Sardar Vallabhbhai Patel", "Ahmedabad", "India", "IN", 23.0772, 72.6347),
        a("GOI", "Goa Dabolim International", "Goa", "India", "IN", 15.3808, 73.8314),
        // UK
        a("LHR", "Heathrow Airport", "London", "United Kingdom", "GB", 51.4700, -0.4543, listOf("uk", "england")),
        a("LGW", "Gatwick Airport", "London", "United Kingdom", "GB", 51.1537, -0.1821),
        a("MAN", "Manchester Airport", "Manchester", "United Kingdom", "GB", 53.3537, -2.2750),
        a("EDI", "Edinburgh Airport", "Edinburgh", "United Kingdom", "GB", 55.9508, -3.3615, listOf("scotland")),
        // USA
        a("JFK", "John F. Kennedy Intl", "New York", "United States", "US", 40.6413, -73.7781, listOf("nyc", "usa")),
        a("SFO", "San Francisco Intl", "San Francisco", "United States", "US", 37.6213, -122.3790),
        a("LAX", "Los Angeles Intl", "Los Angeles", "United States", "US", 33.9416, -118.4085),
        a("ORD", "O'Hare International", "Chicago", "United States", "US", 41.9742, -87.9073),
        a("MIA", "Miami International", "Miami", "United States", "US", 25.7959, -80.2870),
        a("SEA", "Seattle-Tacoma Intl", "Seattle", "United States", "US", 47.4502, -122.3088),
        // UAE
        a("DXB", "Dubai International", "Dubai", "United Arab Emirates", "AE", 25.2532, 55.3657, listOf("uae")),
        a("AUH", "Zayed International", "Abu Dhabi", "United Arab Emirates", "AE", 24.4330, 54.6511),
        a("SHJ", "Sharjah International", "Sharjah", "United Arab Emirates", "AE", 25.3286, 55.5172),
        // Singapore / SE Asia
        a("SIN", "Changi Airport", "Singapore", "Singapore", "SG", 1.3644, 103.9915),
        a("KUL", "Kuala Lumpur Intl", "Kuala Lumpur", "Malaysia", "MY", 2.7456, 101.7072),
        a("PEN", "Penang International", "Penang", "Malaysia", "MY", 5.2971, 100.2769),
        a("BKK", "Suvarnabhumi Airport", "Bangkok", "Thailand", "TH", 13.6900, 100.7501),
        a("HKT", "Phuket International", "Phuket", "Thailand", "TH", 8.1132, 98.3169),
        a("SGN", "Tan Son Nhat Intl", "Ho Chi Minh City", "Vietnam", "VN", 10.8188, 106.6519),
        a("HAN", "Noi Bai International", "Hanoi", "Vietnam", "VN", 21.2212, 105.8072),
        a("CGK", "Soekarno-Hatta Intl", "Jakarta", "Indonesia", "ID", -6.1256, 106.6559),
        a("DPS", "Ngurah Rai Intl", "Bali", "Indonesia", "ID", -8.7482, 115.1672),
        a("MNL", "Ninoy Aquino Intl", "Manila", "Philippines", "PH", 14.5086, 121.0194),
        // South Asia
        a("CMB", "Bandaranaike Intl", "Colombo", "Sri Lanka", "LK", 7.1808, 79.8841),
        a("MLE", "Velana International", "Male", "Maldives", "MV", 4.1918, 73.5291),
        a("DAC", "Hazrat Shahjalal Intl", "Dhaka", "Bangladesh", "BD", 23.8433, 90.3978),
        a("KTM", "Tribhuvan International", "Kathmandu", "Nepal", "NP", 27.6966, 85.3591),
        a("ISB", "Islamabad International", "Islamabad", "Pakistan", "PK", 33.5490, 72.8256),
        a("KHI", "Jinnah International", "Karachi", "Pakistan", "PK", 24.9065, 67.1608),
        // Middle East
        a("DOH", "Hamad International", "Doha", "Qatar", "QA", 25.2731, 51.6081),
        a("RUH", "King Khalid Intl", "Riyadh", "Saudi Arabia", "SA", 24.9576, 46.6988),
        a("JED", "King Abdulaziz Intl", "Jeddah", "Saudi Arabia", "SA", 21.6796, 39.1565),
        a("MCT", "Muscat International", "Muscat", "Oman", "OM", 23.5933, 58.2844),
        a("BAH", "Bahrain International", "Manama", "Bahrain", "BH", 26.2708, 50.6336),
        a("KWI", "Kuwait International", "Kuwait City", "Kuwait", "KW", 29.2266, 47.9689),
        a("TLV", "Ben Gurion Airport", "Tel Aviv", "Israel", "IL", 32.0055, 34.8854),
        a("AMM", "Queen Alia Intl", "Amman", "Jordan", "JO", 31.7226, 35.9932),
        a("IST", "Istanbul Airport", "Istanbul", "Turkey", "TR", 41.2753, 28.7519),
        // Europe
        a("CDG", "Charles de Gaulle", "Paris", "France", "FR", 49.0097, 2.5479),
        a("ORY", "Paris Orly", "Paris", "France", "FR", 48.7262, 2.3652),
        a("FRA", "Frankfurt am Main", "Frankfurt", "Germany", "DE", 50.0379, 8.5622),
        a("MUC", "Munich Airport", "Munich", "Germany", "DE", 48.3537, 11.7750),
        a("BER", "Berlin Brandenburg", "Berlin", "Germany", "DE", 52.3667, 13.5033),
        a("AMS", "Amsterdam Schiphol", "Amsterdam", "Netherlands", "NL", 52.3105, 4.7683),
        a("ZRH", "Zurich Airport", "Zurich", "Switzerland", "CH", 47.4647, 8.5492),
        a("GVA", "Geneva Airport", "Geneva", "Switzerland", "CH", 46.2381, 6.1090),
        a("FCO", "Rome Fiumicino", "Rome", "Italy", "IT", 41.8003, 12.2389),
        a("MXP", "Milan Malpensa", "Milan", "Italy", "IT", 45.6306, 8.7281),
        a("MAD", "Adolfo Suarez Barajas", "Madrid", "Spain", "ES", 40.4983, -3.5676),
        a("BCN", "El Prat Airport", "Barcelona", "Spain", "ES", 41.2974, 2.0833),
        a("LIS", "Lisbon Humberto Delgado", "Lisbon", "Portugal", "PT", 38.7756, -9.1354),
        a("DUB", "Dublin Airport", "Dublin", "Ireland", "IE", 53.4213, -6.2701),
        a("BRU", "Brussels Airport", "Brussels", "Belgium", "BE", 50.9014, 4.4844),
        a("VIE", "Vienna International", "Vienna", "Austria", "AT", 48.1103, 16.5697),
        a("ARN", "Stockholm Arlanda", "Stockholm", "Sweden", "SE", 59.6519, 17.9186),
        a("OSL", "Oslo Gardermoen", "Oslo", "Norway", "NO", 60.1939, 11.1004),
        a("CPH", "Copenhagen Airport", "Copenhagen", "Denmark", "DK", 55.6180, 12.6560),
        a("HEL", "Helsinki-Vantaa", "Helsinki", "Finland", "FI", 60.3172, 24.9633),
        a("ATH", "Athens International", "Athens", "Greece", "GR", 37.9364, 23.9445),
        a("WAW", "Warsaw Chopin", "Warsaw", "Poland", "PL", 52.1657, 20.9671),
        a("PRG", "Vaclav Havel Prague", "Prague", "Czechia", "CZ", 50.1008, 14.2600),
        a("BUD", "Budapest Ferenc Liszt", "Budapest", "Hungary", "HU", 47.4369, 19.2556),
        a("SVO", "Sheremetyevo Intl", "Moscow", "Russia", "RU", 55.9726, 37.4146),
        // East Asia
        a("HND", "Tokyo Haneda", "Tokyo", "Japan", "JP", 35.5494, 139.7798),
        a("NRT", "Narita International", "Tokyo", "Japan", "JP", 35.7720, 140.3929),
        a("KIX", "Kansai International", "Osaka", "Japan", "JP", 34.4320, 135.2304),
        a("ICN", "Incheon International", "Seoul", "South Korea", "KR", 37.4602, 126.4407),
        a("PEK", "Beijing Capital Intl", "Beijing", "China", "CN", 40.0801, 116.5846),
        a("PVG", "Shanghai Pudong Intl", "Shanghai", "China", "CN", 31.1443, 121.8083),
        a("HKG", "Hong Kong International", "Hong Kong", "Hong Kong", "HK", 22.3080, 113.9185),
        a("TPE", "Taoyuan International", "Taipei", "Taiwan", "TW", 25.0777, 121.2328),
        // Oceania
        a("SYD", "Sydney Kingsford Smith", "Sydney", "Australia", "AU", -33.9399, 151.1753),
        a("MEL", "Melbourne Tullamarine", "Melbourne", "Australia", "AU", -37.6690, 144.8410),
        a("AKL", "Auckland Airport", "Auckland", "New Zealand", "NZ", -37.0082, 174.7850),
        // Africa
        a("CAI", "Cairo International", "Cairo", "Egypt", "EG", 30.1219, 31.4056),
        a("JNB", "O.R. Tambo Intl", "Johannesburg", "South Africa", "ZA", -26.1392, 28.2460),
        a("CPT", "Cape Town International", "Cape Town", "South Africa", "ZA", -33.9715, 18.6021),
        a("NBO", "Jomo Kenyatta Intl", "Nairobi", "Kenya", "KE", -1.3192, 36.9278),
        a("ADD", "Bole International", "Addis Ababa", "Ethiopia", "ET", 8.9779, 38.7993),
        a("LOS", "Murtala Muhammed Intl", "Lagos", "Nigeria", "NG", 6.5774, 3.3212),
        a("CMN", "Mohammed V Intl", "Casablanca", "Morocco", "MA", 33.3675, -7.5899),
        // Americas
        a("YYZ", "Toronto Pearson Intl", "Toronto", "Canada", "CA", 43.6777, -79.6248),
        a("YVR", "Vancouver International", "Vancouver", "Canada", "CA", 49.1967, -123.1815),
        a("MEX", "Benito Juarez Intl", "Mexico City", "Mexico", "MX", 19.4363, -99.0721),
        a("GRU", "Guarulhos Intl", "Sao Paulo", "Brazil", "BR", -23.4356, -46.4731),
        a("EZE", "Ezeiza International", "Buenos Aires", "Argentina", "AR", -34.8222, -58.5358),
        a("SCL", "Arturo Merino Benitez", "Santiago", "Chile", "CL", -33.3930, -70.7858),
        a("BOG", "El Dorado Intl", "Bogota", "Colombia", "CO", 4.7016, -74.1469),
        a("LIM", "Jorge Chavez Intl", "Lima", "Peru", "PE", -12.0219, -77.1143),
        // Additional commercial gateways for multi-modal destinations
        a("NCE", "Nice Cote d'Azur Intl", "Nice", "France", "FR", 43.6584, 7.2159, listOf("monaco gateway", "riviera")),
        a("BLQ", "Bologna Guglielmo Marconi", "Bologna", "Italy", "IT", 44.5354, 11.2887, listOf("san marino gateway")),
        a("PPT", "Faa'a International", "Tahiti", "French Polynesia", "PF", -17.5537, -149.6069, listOf("papeete", "pitcairn gateway")),
        a("PER", "Perth Airport", "Perth", "Australia", "AU", -31.9403, 115.9670, listOf("western australia", "heard gateway")),
        // Polar & Sub-Antarctic Gateways
        a("USH", "Malvinas Argentinas Intl", "Ushuaia", "Argentina", "AR", -54.8433, -68.2958, listOf("patagonia", "antarctica gateway")),
        a("PUQ", "Presidente Carlos Ibanez Intl", "Punta Arenas", "Chile", "CL", -53.0026, -70.8546, listOf("patagonia", "antarctica gateway")),
        // Non-Commercial / Airport-less Multi-Modal Destinations
        a("TNM", "No Commercial Airport (Ship / Polar Charter)", "Antarctica", "Antarctica", "AQ", -62.1908, -58.9867, listOf("antarctica", "south pole", "king george island", "expedition", "polar")),
        a("VAT", "No Airport (Via Rome FCO)", "Vatican City", "Vatican City", "VA", 41.9029, 12.4534, listOf("vatican", "holy see", "st peter", "rome")),
        a("MON", "No Airport (Via Nice NCE)", "Monaco", "Monaco", "MC", 43.7384, 7.4246, listOf("monaco", "monte carlo", "riviera")),
        a("SMR", "No Airport (Via Bologna BLQ)", "San Marino", "San Marino", "SM", 43.9424, 12.4578, listOf("san marino", "rimini")),
        a("AND", "No Airport (Via Barcelona BCN)", "Andorra la Vella", "Andorra", "AD", 42.5063, 1.5218, listOf("andorra", "pyrenees")),
        a("LIE", "No Airport (Via Zurich ZRH)", "Vaduz", "Liechtenstein", "LI", 47.1410, 9.5209, listOf("liechtenstein", "vaduz", "alps")),
        a("SGX", "No Airport (Expedition Ship via USH)", "South Georgia", "South Georgia", "GS", -54.2810, -36.5092, listOf("south georgia", "grytviken", "antarctic")),
        a("PCN", "No Airport (Supply Ship via PPT)", "Pitcairn Islands", "Pitcairn Islands", "PN", -25.0662, -130.1000, listOf("pitcairn", "adamstown", "south pacific")),
        a("BVT", "No Airport (Research Ship via CPT)", "Bouvet Island", "Bouvet Island", "BV", -54.4208, 3.3464, listOf("bouvet", "sub-antarctic")),
        a("HMD", "No Airport (Research Ship via PER)", "Heard Island", "Heard & McDonald", "HM", -53.1000, 73.5000, listOf("heard island", "mcdonald islands")),
    )

    // Territories excluded from fake synthetic airport generation (multi-modal ones are curated above)
    private val nonCommercialIsoCodes = setOf(
        "AQ", // Antarctica (curated TNM)
        "VA", // Vatican City (curated VAT)
        "MC", // Monaco (curated MON)
        "SM", // San Marino (curated SMR)
        "AD", // Andorra (curated AND)
        "LI", // Liechtenstein (curated LIE)
        "GS", // South Georgia (curated SGX)
        "PN", // Pitcairn Islands (curated PCN)
        "BV", // Bouvet Island (curated BVT)
        "HM", // Heard Island (curated HMD)
        "TF", // French Southern Territories
        "IO", // British Indian Ocean Territory
        "UM", // U.S. Minor Outlying Islands
    )

    private val expeditionIataSet: Set<String> = setOf("TNM", "SGX", "BVT", "HMD")
    private val multiModalIataSet: Set<String> = setOf("TNM", "VAT", "MON", "SMR", "AND", "LIE", "SGX", "PCN", "BVT", "HMD")

    private val curatedIataSet: Set<String> by lazy { curatedAirports.map { it.iata }.toSet() }

    fun isCuratedAirport(iata: String): Boolean = iata in curatedIataSet

    fun isExpeditionDestination(airport: Airport): Boolean =
        airport.iata in expeditionIataSet || airport.countryCode.equals("AQ", ignoreCase = true)

    fun isMultiModalDestination(airport: Airport): Boolean =
        airport.iata in multiModalIataSet || airport.countryCode.uppercase(Locale.US) in nonCommercialIsoCodes

    fun isMultiModalIata(iata: String): Boolean =
        iata.uppercase(Locale.US) in multiModalIataSet

    fun isNonCommercialRegion(countryCode: String): Boolean =
        countryCode.uppercase(Locale.US) in nonCommercialIsoCodes

    fun nonCommercialWarning(rawQuery: String): String? {
        val q = rawQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) return null
        return when {
            "french southern" in q || "kerguelen" in q ->
                "Multi-modal access only via special research vessel. Try Antarctica (TNM) or South Georgia (SGX)."
            "minor outlying" in q || "diego garcia" in q ->
                "Restricted island territory without public passenger flights."
            else -> null
        }
    }

    // Generate fallback gateway airports only for inhabited countries with commercial aviation
    val allAirports: List<Airport> by lazy {
        val coveredCodes = curatedAirports.map { it.countryCode }.toSet()
        val extras = Locale.getISOCountries()
            .filter { it.length == 2 && it !in coveredCodes && it !in nonCommercialIsoCodes }
            .mapNotNull { cc ->
                val countryName = runCatching { Locale("", cc).getDisplayCountry(Locale.ENGLISH) }.getOrNull()
                if (countryName.isNullOrBlank()) return@mapNotNull null
                // Deterministic pseudo-spread coordinates within reasonable latitude/longitude if uncurated
                val h = cc.hashCode()
                val lat = ((h % 90) - 35).toDouble().coerceIn(-45.0, 62.0)
                val lon = (((h / 97) % 300) - 140).toDouble().coerceIn(-125.0, 165.0)
                val syntheticIata = "${cc}${countryName.firstOrNull()?.uppercaseChar() ?: 'X'}"
                Airport(
                    iata = syntheticIata,
                    name = "$countryName Main Airport",
                    city = countryName,
                    country = countryName,
                    countryCode = cc,
                    flagEmoji = flagEmoji(cc),
                    latitude = lat,
                    longitude = lon,
                )
            }
        curatedAirports + extras
    }

    val byIata: Map<String, Airport> by lazy { allAirports.associateBy { it.iata } }

    val defaultOrigin: Airport by lazy { byIata.getValue("MAA") }
    val defaultDestination: Airport by lazy { byIata.getValue("LHR") }

    val countries: List<CountryGroup> by lazy {
        allAirports
            .groupBy { it.countryCode }
            .map { (cc, list) ->
                CountryGroup(
                    name = list.first().country,
                    flagEmoji = flagEmoji(cc),
                    isoCode = cc,
                    airportCount = list.size,
                )
            }
            .sortedBy { it.name }
    }

    fun airportsInCountry(isoCode: String): List<Airport> =
        allAirports.filter { it.countryCode.equals(isoCode, ignoreCase = true) }

    fun searchCountries(query: String): List<CountryGroup> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return countries
        return countries.filter {
            it.name.lowercase().contains(q) || it.isoCode.lowercase().contains(q)
        }
    }

    fun nearestTo(lat: Double, lon: Double): Pair<Airport, Double> {
        var best = defaultOrigin
        var bestKm = Double.MAX_VALUE
        for (ap in curatedAirports) {
            val km = com.example.util.FlightMath.haversineKm(lat, lon, ap.latitude, ap.longitude)
            if (km < bestKm) {
                bestKm = km
                best = ap
            }
        }
        return best to bestKm
    }

    fun search(rawQuery: String, limit: Int = 10): List<Airport> {
        val cleaned = rawQuery.trim().lowercase()
        if (cleaned.isEmpty()) {
            return listOf("MAA", "LHR", "DXB", "SIN", "BOM", "BLR", "DEL", "JFK")
                .mapNotNull { byIata[it] }
                .take(limit)
        }
        return allAirports
            .mapNotNull { airport ->
                val haystack = "${airport.iata} ${airport.city} ${airport.name} ${airport.country} ${airport.aliases.joinToString(" ")}".lowercase()
                val score = when {
                    airport.iata.lowercase() == cleaned -> 200
                    airport.city.lowercase().startsWith(cleaned) -> 160
                    airport.country.lowercase().startsWith(cleaned) -> 140
                    airport.aliases.any { it.startsWith(cleaned) } -> 130
                    haystack.contains(cleaned) -> 80
                    else -> 0
                }
                if (score > 0) airport to score else null
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }
}
