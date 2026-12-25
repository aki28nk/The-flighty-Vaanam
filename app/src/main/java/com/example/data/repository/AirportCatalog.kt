package com.example.data.repository

import com.example.data.model.Airport

object AirportCatalog {
    val allAirports: List<Airport> = listOf(
        Airport("MAA", "Chennai International", "Chennai", "India", 12.9941, 80.1709, listOf("madras", "tamil nadu", "south india", "tn")),
        Airport("LHR", "Heathrow Airport", "London", "United Kingdom", 51.4700, -0.4543, listOf("uk", "england", "britain", "london uk", "heathrow")),
        Airport("BOM", "Chhatrapati Shivaji Intl", "Mumbai", "India", 19.0896, 72.8656, listOf("bombay", "maharashtra")),
        Airport("BLR", "Kempegowda International", "Bengaluru", "India", 13.1986, 77.7066, listOf("bangalore", "karnataka")),
        Airport("DEL", "Indira Gandhi International", "New Delhi", "India", 28.5562, 77.1000, listOf("delhi", "ncr", "gurgaon", "noida")),
        Airport("DXB", "Dubai International", "Dubai", "UAE", 25.2532, 55.3657, listOf("uae", "emirates", "sharjah", "abudhabi")),
        Airport("SIN", "Changi Airport", "Singapore", "Singapore", 1.3644, 103.9915, listOf("changi", "sg")),
        Airport("IST", "Istanbul Airport", "Istanbul", "Turkey", 41.2753, 28.7519, listOf("turkiye", "constantinople")),
        Airport("DOH", "Hamad International", "Doha", "Qatar", 25.2731, 51.6081, listOf("qatar")),
        Airport("AUH", "Zayed International", "Abu Dhabi", "UAE", 24.4330, 54.6511, listOf("abudhabi", "etihad")),
        Airport("JFK", "John F. Kennedy Intl", "New York", "United States", 40.6413, -73.7781, listOf("nyc", "manhattan", "usa", "us")),
        Airport("SFO", "San Francisco Intl", "San Francisco", "United States", 37.6213, -122.3790, listOf("bay area", "california", "silicon valley")),
        Airport("CDG", "Charles de Gaulle", "Paris", "France", 49.0097, 2.5479, listOf("france", "orly")),
        Airport("FRA", "Frankfurt am Main", "Frankfurt", "Germany", 50.0379, 8.5622, listOf("germany", "hessen")),
        Airport("AMS", "Amsterdam Schiphol", "Amsterdam", "Netherlands", 52.3105, 4.7683, listOf("holland", "schiphol")),
        Airport("CAI", "Cairo International", "Cairo", "Egypt", 30.1219, 31.4056, listOf("egypt")),
        Airport("BKK", "Suvarnabhumi Airport", "Bangkok", "Thailand", 13.6900, 100.7501, listOf("thailand")),
        Airport("KUL", "Kuala Lumpur Intl", "Kuala Lumpur", "Malaysia", 2.7456, 101.7072, listOf("malaysia", "kl")),
        Airport("HND", "Tokyo Haneda", "Tokyo", "Japan", 35.5494, 139.7798, listOf("japan", "narita")),
        Airport("SYD", "Sydney Kingsford Smith", "Sydney", "Australia", -33.9399, 151.1753, listOf("australia", "nsw")),
        Airport("CMB", "Bandaranaike Intl", "Colombo", "Sri Lanka", 7.1808, 79.8841, listOf("sri lanka")),
        Airport("HYD", "Rajiv Gandhi Intl", "Hyderabad", "India", 17.2403, 78.4294, listOf("telangana")),
        Airport("COK", "Cochin International", "Kochi", "India", 10.1520, 76.4019, listOf("cochin", "kerala", "coimbatore")),
        Airport("ZRH", "Zurich Airport", "Zurich", "Switzerland", 47.4647, 8.5492, listOf("switzerland")),
        Airport("MUC", "Munich Airport", "Munich", "Germany", 48.3537, 11.7750, listOf("bavaria")),
    )

    val byIata: Map<String, Airport> = allAirports.associateBy { it.iata }

    val defaultOrigin: Airport = byIata.getValue("MAA")
    val defaultDestination: Airport = byIata.getValue("LHR")

    fun resolve(rawQuery: String): Airport? {
        val cleaned = rawQuery.trim().lowercase()
        if (cleaned.isEmpty()) return null

        // Exact IATA match first
        byIata[cleaned.uppercase()]?.let { return it }

        // Direct city/airport/country/alias match
        allAirports.firstOrNull { airport ->
            airport.city.lowercase() == cleaned ||
                airport.iata.lowercase() == cleaned ||
                airport.aliases.any { it == cleaned }
        }?.let { return it }

        // Substring match against combined label tokens
        val tokens = cleaned.split(",", " ", "-", "/").map { it.trim() }.filter { it.length >= 2 }
        return allAirports
            .mapNotNull { airport ->
                val haystack = "${airport.iata} ${airport.city} ${airport.name} ${airport.country} ${airport.aliases.joinToString(" ")}".lowercase()
                var score = 0
                if (haystack.contains(cleaned)) score += 100
                if (airport.city.lowercase().startsWith(cleaned)) score += 80
                if (airport.iata.lowercase().startsWith(cleaned)) score += 90
                for (token in tokens) {
                    if (airport.iata.lowercase() == token) score += 75
                    if (airport.city.lowercase().contains(token)) score += 50
                    if (airport.country.lowercase().contains(token)) score += 30
                    if (airport.aliases.any { it.contains(token) }) score += 45
                    if (airport.name.lowercase().contains(token)) score += 25
                }
                if (score > 0) airport to score else null
            }
            .maxByOrNull { it.second }
            ?.first
    }

    fun search(rawQuery: String, limit: Int = 5): List<Airport> {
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
                    airport.aliases.any { it.startsWith(cleaned) } -> 140
                    airport.country.lowercase().startsWith(cleaned) -> 110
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
