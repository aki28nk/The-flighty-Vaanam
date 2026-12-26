package com.example.data.api

import com.example.data.model.Airport
import com.example.data.model.CabinClass
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.LiveFlight
import com.example.data.model.PriceInsightsData
import com.example.data.repository.AirportCatalog
import com.example.data.repository.MockFlightData

/**
 * Atomic result bundle returned by [FareForecastService.fetchRoutePricing], ensuring the UI
 * accurately labels live Google Flights results vs. calibrated fallback estimates.
 */
data class RouteFareBundle(
    val forecast: List<FarePoint>,
    val offers: List<FlightOffer>,
    val isLive: Boolean,
    val providerName: String,
    val priceInsights: PriceInsightsData? = null,
)

/**
 * Atomic result bundle returned by [FlightPositionService.fetchLiveRadar].
 */
data class LiveRadarBundle(
    val flights: List<LiveFlight>,
    val isLive: Boolean,
    val providerName: String,
)

/**
 * Modular service contract for live flight positions & telemetry.
 * Prioritizes FlightAware AeroAPI (`FLIGHTAWARE_API_KEY`), then AeroDataBox (`AERODATABOX_API_KEY`).
 */
interface FlightPositionService {
    val providerName: String
    suspend fun fetchLiveFlights(): List<LiveFlight>
    suspend fun fetchLiveRadar(anchorAirportIata: String = "MAA", forceRefresh: Boolean = false): LiveRadarBundle
}

/**
 * Modular service contract for flight fares & 14-day forecast predictions.
 * Supports live Google Flights via SerpApi (`SERPAPI_API_KEY`) with automatic fallback
 * to the calibrated route fare model.
 */
interface FareForecastService {
    val providerName: String

    suspend fun fetchRoutePricing(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int? = null,
        departEpochDay: Long? = null,
        returnEpochDay: Long? = null,
        passengers: Int = 1,
        isRoundTrip: Boolean = false,
    ): RouteFareBundle

    suspend fun fetchForecast(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
    ): List<FarePoint>

    suspend fun fetchOffers(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int,
    ): List<FlightOffer>
}

/**
 * Modular service contract for smart city-to-nearest-airport geocoding lookup.
 */
interface AirportGeocodingService {
    fun resolveNearestAirport(query: String): Airport?
    fun searchAirports(query: String, limit: Int = 5): List<Airport>
}

class DefaultFlightPositionService : FlightPositionService {
    override val providerName: String
        get() = when {
            ApiConfig.flightAwareKey != null -> "FlightAware AeroAPI"
            ApiConfig.aeroDataBoxKey != null -> "AeroDataBox"
            ApiConfig.aviationStackKey != null -> "Aviationstack"
            else -> "Simulated Radar"
        }

    override suspend fun fetchLiveFlights(): List<LiveFlight> {
        return fetchLiveRadar().flights
    }

    override suspend fun fetchLiveRadar(
        anchorAirportIata: String,
        forceRefresh: Boolean,
    ): LiveRadarBundle {
        if (ApiConfig.flightAwareKey != null || ApiConfig.aeroDataBoxKey != null) {
            val live = LiveRadarApiService.fetchLiveRadar(anchorAirportIata, forceRefresh)
            if (live != null && live.flights.isNotEmpty()) {
                return LiveRadarBundle(
                    flights = live.flights,
                    isLive = true,
                    providerName = live.providerName,
                )
            }
        }
        return LiveRadarBundle(
            flights = MockFlightData.initialLiveFlights(),
            isLive = false,
            providerName = "Simulated Radar",
        )
    }
}

class DefaultFareForecastService : FareForecastService {
    override val providerName: String
        get() = when {
            ApiConfig.serpApiKey != null -> "Google Flights (SerpApi)"
            ApiConfig.skyscannerKey != null -> "Skyscanner API"
            ApiConfig.duffelToken != null -> "Duffel API"
            ApiConfig.travelpayoutsToken != null -> "Travelpayouts"
            else -> "Calibrated Fare Model"
        }

    override suspend fun fetchRoutePricing(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int?,
        departEpochDay: Long?,
        returnEpochDay: Long?,
        passengers: Int,
        isRoundTrip: Boolean,
    ): RouteFareBundle {
        val isMultiModal = AirportCatalog.isMultiModalDestination(origin) ||
            AirportCatalog.isMultiModalDestination(destination)

        if (!isMultiModal && origin.iata != destination.iata && ApiConfig.serpApiKey != null) {
            val live = GoogleFlightsSerpService.fetchLiveFlights(
                origin = origin,
                destination = destination,
                cabinClass = cabinClass,
                departEpochDay = departEpochDay,
                returnEpochDay = returnEpochDay,
                passengers = passengers,
                isRoundTrip = isRoundTrip,
            )
            if (live != null && live.offers.isNotEmpty()) {
                return RouteFareBundle(
                    forecast = live.forecast,
                    offers = live.offers,
                    isLive = true,
                    providerName = "Google Flights (SerpApi)",
                    priceInsights = live.priceInsights,
                )
            }
        }

        val forecast = MockFlightData.build14DayForecast(origin, destination, cabinClass, isRoundTrip, departEpochDay)
        val cheapestIdx = selectedDayOffset
            ?: forecast.indexOfFirst { it.isCheapest }.takeIf { it >= 0 }
            ?: 0
        val offers = MockFlightData.buildOffers(origin, destination, cabinClass, cheapestIdx, isRoundTrip, departEpochDay)
        return RouteFareBundle(
            forecast = forecast,
            offers = offers,
            isLive = false,
            providerName = "Calibrated Fare Model",
            priceInsights = null,
        )
    }

    override suspend fun fetchForecast(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
    ): List<FarePoint> {
        return fetchRoutePricing(origin, destination, cabinClass).forecast
    }

    override suspend fun fetchOffers(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
        selectedDayOffset: Int,
    ): List<FlightOffer> {
        return MockFlightData.buildOffers(origin, destination, cabinClass, selectedDayOffset)
    }
}

class LocalAirportGeocodingService : AirportGeocodingService {
    override fun resolveNearestAirport(query: String): Airport? = AirportCatalog.search(query, 1).firstOrNull()
    override fun searchAirports(query: String, limit: Int): List<Airport> = AirportCatalog.search(query, limit)
}
