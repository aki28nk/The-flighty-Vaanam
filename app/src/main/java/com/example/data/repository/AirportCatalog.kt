package com.example.data.repository

import com.example.data.model.Airport
import com.example.data.model.CountryGroup

object AirportCatalog {
    val allAirports: List<Airport> = listOf(
        // India
        Airport("MAA", "Chennai International", "Chennai", "India", "IN", "🇮🇳", 12.9941, 80.1709, listOf("madras", "tamil nadu", "tn")),
        Airport("BOM", "Chhatrapati Shivaji Intl", "Mumbai", "India", "IN", "🇮🇳", 19.0896, 72.8656, listOf("bombay", "maharashtra")),
        Airport("BLR", "Kempegowda International", "Bengaluru", "India", "IN", "🇮🇳", 13.1986, 77.7066, listOf("bangalore", "karnataka")),
        Airport("DEL", "Indira Gandhi International", "New Delhi", "India", "IN", "🇮🇳", 28.5562, 77.1000, listOf("delhi", "ncr")),
        Airport("HYD", "Rajiv Gandhi Intl", "Hyderabad", "India", "IN", "🇮🇳", 17.2403, 78.4294, listOf("telangana")),
        Airport("COK", "Cochin International", "Kochi", "India", "IN", "🇮🇳", 10.1520, 76.4019, listOf("cochin", "kerala")),
        Airport("CCU", "Netaji Subhas Chandra Bose", "Kolkata", "India", "IN", "🇮🇳", 22.6547, 88.4467, listOf("calcutta", "bengal")),
        Airport("CJB", "Coimbatore International", "Coimbatore", "India", "IN", "🇮🇳", 11.0300, 77.0434, listOf("kovai", "tamil nadu")),
        // United Kingdom
        Airport("LHR", "Heathrow Airport", "London", "United Kingdom", "GB", "🇬🇧", 51.4700, -0.4543, listOf("uk", "england", "london")),
        Airport("LGW", "Gatwick Airport", "London", "United Kingdom", "GB", "🇬🇧", 51.1537, -0.1821, listOf("gatwick", "uk")),
        Airport("MAN", "Manchester Airport", "Manchester", "United Kingdom", "GB", "🇬🇧", 53.3537, -2.2750, listOf("uk", "england")),
        Airport("EDI", "Edinburgh Airport", "Edinburgh", "United Kingdom", "GB", "🇬🇧", 55.9508, -3.3615, listOf("scotland", "uk")),
        // United Arab Emirates
        Airport("DXB", "Dubai International", "Dubai", "United Arab Emirates", "AE", "🇦🇪", 25.2532, 55.3657, listOf("uae", "dubai", "emirates")),
        Airport("AUH", "Zayed International", "Abu Dhabi", "United Arab Emirates", "AE", "🇦🇪", 24.4330, 54.6511, listOf("uae", "abudhabi")),
        Airport("SHJ", "Sharjah International", "Sharjah", "United Arab Emirates", "AE", "🇦🇪", 25.3286, 55.5172, listOf("uae", "sharjah")),
        // United States
        Airport("JFK", "John F. Kennedy Intl", "New York", "United States", "US", "🇺🇸", 40.6413, -73.7781, listOf("nyc", "usa", "us")),
        Airport("SFO", "San Francisco Intl", "San Francisco", "United States", "US", "🇺🇸", 37.6213, -122.3790, listOf("bay area", "california")),
        Airport("LAX", "Los Angeles Intl", "Los Angeles", "United States", "US", "🇺🇸", 33.9416, -118.4085, listOf("la", "california")),
        Airport("ORD", "O'Hare International", "Chicago", "United States", "US", "🇺🇸", 41.9742, -87.9073, listOf("chicago")),
        // Singapore
        Airport("SIN", "Changi Airport", "Singapore", "Singapore", "SG", "🇸🇬", 1.3644, 103.9915, listOf("changi", "sg")),
        // Qatar
        Airport("DOH", "Hamad International", "Doha", "Qatar", "QA", "🇶🇦", 25.2731, 51.6081, listOf("qatar", "doha")),
        // Saudi Arabia
        Airport("RUH", "King Khalid Intl", "Riyadh", "Saudi Arabia", "SA", "🇸🇦", 24.9576, 46.6988, listOf("ksa", "riyadh")),
        Airport("JED", "King Abdulaziz Intl", "Jeddah", "Saudi Arabia", "SA", "🇸🇦", 21.6796, 39.1565, listOf("jeddah", "ksa")),
        // Turkey
        Airport("IST", "Istanbul Airport", "Istanbul", "Turkey", "TR", "🇹🇷", 41.2753, 28.7519, listOf("turkiye", "istanbul")),
        Airport("SAW", "Sabiha Gokcen Intl", "Istanbul", "Turkey", "TR", "🇹🇷", 40.8986, 29.3092, listOf("istanbul")),
        // France
        Airport("CDG", "Charles de Gaulle", "Paris", "France", "FR", "🇫🇷", 49.0097, 2.5479, listOf("paris")),
        Airport("ORY", "Paris Orly", "Paris", "France", "FR", "🇫🇷", 48.7262, 2.3652, listOf("paris")),
        Airport("NCE", "Nice Cote d'Azur", "Nice", "France", "FR", "🇫🇷", 43.6584, 7.2159, listOf("riviera")),
        // Germany
        Airport("FRA", "Frankfurt am Main", "Frankfurt", "Germany", "DE", "🇩🇪", 50.0379, 8.5622, listOf("frankfurt")),
        Airport("MUC", "Munich Airport", "Munich", "Germany", "DE", "🇩🇪", 48.3537, 11.7750, listOf("munich", "bavaria")),
        Airport("BER", "Berlin Brandenburg", "Berlin", "Germany", "DE", "🇩🇪", 52.3667, 13.5033, listOf("berlin")),
        // Netherlands
        Airport("AMS", "Amsterdam Schiphol", "Amsterdam", "Netherlands", "NL", "🇳🇱", 52.3105, 4.7683, listOf("holland", "schiphol")),
        // Switzerland
        Airport("ZRH", "Zurich Airport", "Zurich", "Switzerland", "CH", "🇨🇭", 47.4647, 8.5492, listOf("zurich")),
        Airport("GVA", "Geneva Airport", "Geneva", "Switzerland", "CH", "🇨🇭", 46.2381, 6.1090, listOf("geneva")),
        // Italy
        Airport("FCO", "Rome Fiumicino", "Rome", "Italy", "IT", "🇮🇹", 41.8003, 12.2389, listOf("rome")),
        Airport("MXP", "Milan Malpensa", "Milan", "Italy", "IT", "🇮🇹", 45.6306, 8.7281, listOf("milan")),
        // Spain
        Airport("MAD", "Adolfo Suarez Barajas", "Madrid", "Spain", "ES", "🇪🇸", 40.4983, -3.5676, listOf("madrid")),
        Airport("BCN", "El Prat Airport", "Barcelona", "Spain", "ES", "🇪🇸", 41.2974, 2.0833, listOf("barcelona")),
        // Egypt
        Airport("CAI", "Cairo International", "Cairo", "Egypt", "EG", "🇪🇬", 30.1219, 31.4056, listOf("cairo")),
        // Sri Lanka
        Airport("CMB", "Bandaranaike Intl", "Colombo", "Sri Lanka", "LK", "🇱🇰", 7.1808, 79.8841, listOf("colombo")),
        // Malaysia
        Airport("KUL", "Kuala Lumpur Intl", "Kuala Lumpur", "Malaysia", "MY", "🇲🇾", 2.7456, 101.7072, listOf("kl", "klia")),
        Airport("PEN", "Penang International", "Penang", "Malaysia", "MY", "🇲🇾", 5.2971, 100.2769, listOf("penang")),
        // Thailand
        Airport("BKK", "Suvarnabhumi Airport", "Bangkok", "Thailand", "TH", "🇹🇭", 13.6900, 100.7501, listOf("bangkok")),
        Airport("HKT", "Phuket International", "Phuket", "Thailand", "TH", "🇹🇭", 8.1132, 98.3169, listOf("phuket")),
        // Japan
        Airport("HND", "Tokyo Haneda", "Tokyo", "Japan", "JP", "🇯🇵", 35.5494, 139.7798, listOf("tokyo")),
        Airport("NRT", "Narita International", "Tokyo", "Japan", "JP", "🇯🇵", 35.7720, 140.3929, listOf("tokyo")),
        Airport("KIX", "Kansai International", "Osaka", "Japan", "JP", "🇯🇵", 34.4320, 135.2304, listOf("osaka")),
        // South Korea
        Airport("ICN", "Incheon International", "Seoul", "South Korea", "KR", "🇰🇷", 37.4602, 126.4407, listOf("seoul")),
        // Australia
        Airport("SYD", "Sydney Kingsford Smith", "Sydney", "Australia", "AU", "🇦🇺", -33.9399, 151.1753, listOf("sydney")),
        Airport("MEL", "Melbourne Tullamarine", "Melbourne", "Australia", "AU", "🇦🇺", -37.6690, 144.8410, listOf("melbourne")),
        // Canada
        Airport("YYZ", "Toronto Pearson Intl", "Toronto", "Canada", "CA", "🇨🇦", 43.6777, -79.6248, listOf("toronto")),
        Airport("YVR", "Vancouver International", "Vancouver", "Canada", "CA", "🇨🇦", 49.1967, -123.1815, listOf("vancouver")),
    )

    val byIata: Map<String, Airport> = allAirports.associateBy { it.iata }

    val defaultOrigin: Airport = byIata.getValue("MAA")
    val defaultDestination: Airport = byIata.getValue("LHR")

    val countries: List<CountryGroup> = allAirports
        .groupBy { it.country }
        .map { (country, list) ->
            CountryGroup(
                name = country,
                flagEmoji = list.first().flagEmoji,
                isoCode = list.first().countryCode,
                airportCount = list.size,
            )
        }
        .sortedBy { it.name }

    fun airportsInCountry(countryName: String): List<Airport> =
        allAirports.filter { it.country.equals(countryName, ignoreCase = true) }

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
        for (a in allAirports) {
            val km = com.example.util.FlightMath.haversineKm(lat, lon, a.latitude, a.longitude)
            if (km < bestKm) {
                bestKm = km
                best = a
            }
        }
        return best to bestKm
    }

    fun resolve(rawQuery: String): Airport? {
        val cleaned = rawQuery.trim().lowercase()
        if (cleaned.isEmpty()) return null
        byIata[cleaned.uppercase()]?.let { return it }
        return allAirports.firstOrNull { airport ->
            airport.city.lowercase() == cleaned ||
                airport.aliases.any { it == cleaned }
        } ?: search(rawQuery, 1).firstOrNull()
    }

    fun search(rawQuery: String, limit: Int = 8): List<Airport> {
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
