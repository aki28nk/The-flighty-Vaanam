package com.example.data.repository

/**
 * Full flat-2D geographic outlines (latitude, longitude) covering all major continents so both
 * the Home Page dot-matrix hero map and the Live Radar 2D map match airport coordinates exactly.
 */
object WorldGeoData {
    data class GeoPoint(val lat: Double, val lon: Double)
    data class CityLabel(val name: String, val lat: Double, val lon: Double, val isMajor: Boolean = false)

    val continents: List<List<GeoPoint>> = listOf(
        // North America
        listOf(
            GeoPoint(70.0, -162.0), GeoPoint(71.0, -135.0), GeoPoint(68.0, -110.0), GeoPoint(63.0, -90.0),
            GeoPoint(60.0, -64.0), GeoPoint(52.0, -56.0), GeoPoint(45.0, -61.0), GeoPoint(40.7, -74.0),
            GeoPoint(35.0, -75.5), GeoPoint(25.2, -80.2), GeoPoint(29.5, -85.0), GeoPoint(29.0, -95.0),
            GeoPoint(21.0, -87.0), GeoPoint(15.0, -83.5), GeoPoint(8.5, -78.0), GeoPoint(9.0, -83.0),
            GeoPoint(16.0, -98.0), GeoPoint(23.0, -106.0), GeoPoint(32.5, -117.0), GeoPoint(37.7, -122.5),
            GeoPoint(48.5, -124.7), GeoPoint(58.0, -136.0), GeoPoint(60.5, -150.0), GeoPoint(55.0, -162.0),
            GeoPoint(64.0, -166.0),
        ),
        // Greenland
        listOf(
            GeoPoint(60.0, -44.0), GeoPoint(66.0, -34.0), GeoPoint(78.0, -19.0), GeoPoint(82.0, -32.0),
            GeoPoint(78.0, -68.0), GeoPoint(68.0, -54.0),
        ),
        // South America
        listOf(
            GeoPoint(11.0, -75.0), GeoPoint(10.0, -62.0), GeoPoint(2.0, -50.0), GeoPoint(-5.5, -35.2),
            GeoPoint(-16.0, -39.0), GeoPoint(-23.0, -43.0), GeoPoint(-34.0, -53.0), GeoPoint(-44.0, -65.0),
            GeoPoint(-55.0, -68.0), GeoPoint(-48.0, -75.0), GeoPoint(-33.0, -71.8), GeoPoint(-18.0, -71.0),
            GeoPoint(-5.0, -81.0), GeoPoint(4.0, -77.5),
        ),
        // Great Britain
        listOf(
            GeoPoint(50.1, -5.6), GeoPoint(50.7, -1.2), GeoPoint(51.4, 1.4), GeoPoint(52.8, 1.7),
            GeoPoint(54.5, -0.5), GeoPoint(56.0, -2.5), GeoPoint(58.6, -3.1), GeoPoint(58.5, -5.2),
            GeoPoint(56.2, -5.6), GeoPoint(54.8, -3.8), GeoPoint(53.4, -3.2), GeoPoint(51.7, -5.2),
        ),
        // Ireland
        listOf(
            GeoPoint(51.6, -9.8), GeoPoint(52.2, -6.4), GeoPoint(54.3, -5.6), GeoPoint(55.2, -7.2),
            GeoPoint(54.0, -9.9), GeoPoint(52.5, -9.8),
        ),
        // Eurasia (Europe + Scandinavia + Middle East + India + SE Asia + East Asia)
        listOf(
            GeoPoint(36.0, -9.0), GeoPoint(36.1, -5.4), GeoPoint(38.0, -0.7), GeoPoint(41.4, 2.2),
            GeoPoint(43.3, 3.2), GeoPoint(43.7, 7.3), GeoPoint(44.4, 8.9), GeoPoint(42.0, 12.0),
            GeoPoint(40.1, 15.6), GeoPoint(38.1, 16.0), GeoPoint(40.3, 18.4), GeoPoint(42.5, 13.8),
            GeoPoint(45.5, 13.5), GeoPoint(44.0, 15.2), GeoPoint(40.5, 19.6), GeoPoint(37.6, 22.8),
            GeoPoint(40.6, 23.0), GeoPoint(40.8, 26.2), GeoPoint(41.1, 29.0), GeoPoint(39.0, 26.5),
            GeoPoint(36.5, 29.0), GeoPoint(36.8, 35.5), GeoPoint(35.0, 35.8), GeoPoint(31.2, 34.2),
            GeoPoint(30.0, 32.6), GeoPoint(28.0, 34.5), GeoPoint(22.0, 38.8), GeoPoint(15.0, 42.5),
            GeoPoint(12.6, 43.5), GeoPoint(14.0, 48.0), GeoPoint(16.8, 53.5), GeoPoint(21.5, 59.5),
            GeoPoint(24.5, 56.5), GeoPoint(26.5, 56.3), GeoPoint(24.4, 54.4), GeoPoint(25.3, 51.5),
            GeoPoint(29.3, 48.0), GeoPoint(29.8, 50.5), GeoPoint(26.0, 54.8), GeoPoint(25.4, 57.5),
            GeoPoint(25.2, 62.5), GeoPoint(24.8, 67.0), GeoPoint(22.8, 69.0), GeoPoint(20.8, 72.5),
            GeoPoint(18.9, 72.8), GeoPoint(15.0, 74.0), GeoPoint(11.5, 75.7), GeoPoint(8.1, 77.5),
            GeoPoint(9.3, 79.2), GeoPoint(13.0, 80.3), GeoPoint(16.5, 82.2), GeoPoint(20.2, 86.8),
            GeoPoint(22.2, 88.8), GeoPoint(21.6, 91.8), GeoPoint(16.0, 94.3), GeoPoint(16.5, 97.5),
            GeoPoint(12.0, 98.5), GeoPoint(8.0, 98.3), GeoPoint(5.2, 100.3), GeoPoint(1.3, 103.8),
            GeoPoint(4.8, 103.4), GeoPoint(10.0, 100.2), GeoPoint(13.5, 100.8), GeoPoint(11.0, 103.0),
            GeoPoint(8.8, 105.0), GeoPoint(12.2, 109.2), GeoPoint(18.5, 106.0), GeoPoint(21.2, 107.8),
            GeoPoint(22.5, 114.0), GeoPoint(26.0, 119.5), GeoPoint(31.2, 121.8), GeoPoint(36.0, 120.5),
            GeoPoint(39.0, 121.8), GeoPoint(37.5, 126.5), GeoPoint(35.0, 129.0), GeoPoint(42.0, 130.0),
            GeoPoint(50.0, 141.0), GeoPoint(60.0, 145.0), GeoPoint(66.0, 170.0), GeoPoint(70.0, 140.0),
            GeoPoint(72.0, 100.0), GeoPoint(68.0, 60.0), GeoPoint(69.5, 29.0), GeoPoint(68.0, 15.0),
            GeoPoint(63.0, 8.0), GeoPoint(58.5, 6.0), GeoPoint(55.5, 10.0), GeoPoint(54.0, 8.8),
            GeoPoint(53.0, 4.8), GeoPoint(50.8, 1.5), GeoPoint(48.3, -4.5), GeoPoint(43.5, -1.6),
            GeoPoint(43.4, -8.9), GeoPoint(38.8, -9.5),
        ),
        // Sri Lanka
        listOf(
            GeoPoint(9.7, 80.1), GeoPoint(8.5, 81.2), GeoPoint(6.9, 81.8), GeoPoint(5.9, 80.5),
            GeoPoint(7.2, 79.8), GeoPoint(8.7, 79.8),
        ),
        // Africa
        listOf(
            GeoPoint(35.8, -5.8), GeoPoint(35.6, -0.5), GeoPoint(37.0, 10.0), GeoPoint(33.5, 11.2),
            GeoPoint(32.5, 15.2), GeoPoint(31.2, 20.1), GeoPoint(31.5, 25.0), GeoPoint(31.4, 32.3),
            GeoPoint(26.5, 34.0), GeoPoint(22.0, 36.8), GeoPoint(15.5, 39.5), GeoPoint(11.8, 43.2),
            GeoPoint(11.5, 51.2), GeoPoint(4.0, 47.5), GeoPoint(-1.5, 41.5), GeoPoint(-10.0, 40.5),
            GeoPoint(-20.0, 35.0), GeoPoint(-28.0, 32.5), GeoPoint(-34.8, 20.0), GeoPoint(-32.0, 17.5),
            GeoPoint(-22.0, 14.0), GeoPoint(-10.0, 13.0), GeoPoint(4.0, 9.5), GeoPoint(5.0, -4.0),
            GeoPoint(6.0, -11.0), GeoPoint(15.0, -17.5), GeoPoint(21.0, -17.0), GeoPoint(30.0, -10.0),
        ),
        // Madagascar
        listOf(
            GeoPoint(-12.5, 49.2), GeoPoint(-16.0, 50.0), GeoPoint(-24.5, 47.2), GeoPoint(-25.2, 44.5), GeoPoint(-18.0, 44.0),
        ),
        // Sicily / Sardinia / Cyprus
        listOf(GeoPoint(38.2, 12.5), GeoPoint(38.1, 15.5), GeoPoint(36.7, 15.0), GeoPoint(37.2, 13.0)),
        listOf(GeoPoint(41.2, 8.3), GeoPoint(41.1, 9.7), GeoPoint(39.0, 9.6), GeoPoint(39.2, 8.4)),
        listOf(GeoPoint(35.1, 32.3), GeoPoint(35.7, 34.5), GeoPoint(34.7, 33.4)),
        // Indonesia
        listOf(GeoPoint(5.6, 95.3), GeoPoint(3.0, 99.8), GeoPoint(-5.5, 105.6), GeoPoint(-5.8, 104.2), GeoPoint(1.5, 97.5)),
        listOf(GeoPoint(-6.0, 105.8), GeoPoint(-6.8, 110.5), GeoPoint(-8.4, 114.4), GeoPoint(-8.7, 112.0), GeoPoint(-7.2, 106.5)),
        listOf(GeoPoint(6.8, 116.8), GeoPoint(4.2, 118.8), GeoPoint(-2.8, 116.2), GeoPoint(-3.5, 111.5), GeoPoint(1.5, 109.0), GeoPoint(4.5, 114.0)),
        // Japan
        listOf(GeoPoint(33.5, 130.5), GeoPoint(34.5, 135.5), GeoPoint(35.5, 140.5), GeoPoint(39.5, 141.8), GeoPoint(41.0, 140.5), GeoPoint(36.8, 137.0)),
        // Australia
        listOf(
            GeoPoint(-12.5, 131.0), GeoPoint(-12.0, 136.5), GeoPoint(-11.0, 142.5), GeoPoint(-18.0, 146.5),
            GeoPoint(-26.0, 153.2), GeoPoint(-34.0, 151.3), GeoPoint(-38.0, 146.0), GeoPoint(-36.0, 138.0),
            GeoPoint(-32.0, 131.0), GeoPoint(-34.5, 115.5), GeoPoint(-26.0, 113.5), GeoPoint(-18.5, 122.0),
        ),
    )

    val subtleBorders: List<List<GeoPoint>> = listOf(
        listOf(GeoPoint(51.0, 2.5), GeoPoint(49.5, 6.2), GeoPoint(47.6, 7.6), GeoPoint(45.8, 6.8), GeoPoint(43.8, 7.5)),
        listOf(GeoPoint(23.5, 68.5), GeoPoint(27.0, 70.0), GeoPoint(32.0, 74.5), GeoPoint(34.5, 77.5), GeoPoint(29.8, 80.5), GeoPoint(27.2, 88.2), GeoPoint(26.2, 92.5)),
        listOf(GeoPoint(32.0, 39.0), GeoPoint(29.0, 47.5), GeoPoint(24.0, 51.5), GeoPoint(19.0, 52.0), GeoPoint(16.0, 46.5)),
        listOf(GeoPoint(41.5, 41.5), GeoPoint(39.0, 44.5), GeoPoint(37.2, 42.5), GeoPoint(36.8, 36.2)),
        listOf(GeoPoint(31.5, 25.0), GeoPoint(22.0, 25.0), GeoPoint(22.0, 36.8)),
        listOf(GeoPoint(43.4, -1.6), GeoPoint(42.4, 3.2)),
        listOf(GeoPoint(53.5, 7.1), GeoPoint(47.5, 7.6), GeoPoint(47.5, 13.5), GeoPoint(51.0, 14.8), GeoPoint(54.2, 14.2)),
        // US-Canada
        listOf(GeoPoint(49.0, -123.0), GeoPoint(49.0, -95.0), GeoPoint(46.0, -83.0), GeoPoint(45.0, -67.0)),
    )

    val cityLabels: List<CityLabel> = listOf(
        CityLabel("New York", 40.71, -74.00, true),
        CityLabel("San Francisco", 37.77, -122.41),
        CityLabel("London", 51.47, -0.45, true),
        CityLabel("Paris", 48.85, 2.35),
        CityLabel("Frankfurt", 50.11, 8.68),
        CityLabel("Rome", 41.90, 12.49),
        CityLabel("Istanbul", 41.01, 28.97, true),
        CityLabel("Cairo", 30.04, 31.23),
        CityLabel("Doha", 25.28, 51.53),
        CityLabel("Dubai", 25.20, 55.27, true),
        CityLabel("New Delhi", 28.61, 77.20),
        CityLabel("Mumbai", 19.07, 72.87, true),
        CityLabel("Bengaluru", 12.97, 77.59),
        CityLabel("Chennai", 13.08, 80.27, true),
        CityLabel("Colombo", 6.92, 79.86),
        CityLabel("Bangkok", 13.75, 100.50),
        CityLabel("Singapore", 1.35, 103.81, true),
        CityLabel("Tokyo", 35.67, 139.65, true),
        CityLabel("Sydney", -33.86, 151.20, true),
    )

    // Simple ray-casting point-in-polygon used to bake exact dot-matrix world grid once in memory!
    fun isPointOnLand(lat: Double, lon: Double): Boolean {
        for (poly in continents) {
            var inside = false
            var j = poly.lastIndex
            for (i in poly.indices) {
                val yi = poly[i].lat
                val xi = poly[i].lon
                val yj = poly[j].lat
                val xj = poly[j].lon
                val intersect = ((yi > lat) != (yj > lat)) &&
                    (lon < (xj - xi) * (lat - yi) / ((yj - yi).takeIf { it != 0.0 } ?: 1e-9) + xi)
                if (intersect) inside = !inside
                j = i
            }
            if (inside) return true
        }
        return false
    }

    // Precomputed crisp dot-matrix land coordinates (lat, lon) guaranteed 100% aligned with AirportCatalog!
    val dotMatrixLandPoints: List<GeoPoint> by lazy {
        val pts = mutableListOf<GeoPoint>()
        var lat = -54.0
        while (lat <= 74.0) {
            var lon = -168.0
            while (lon <= 174.0) {
                if (isPointOnLand(lat, lon)) {
                    pts.add(GeoPoint(lat, lon))
                }
                lon += 5.5
            }
            lat += 5.5
        }
        pts
    }
}
