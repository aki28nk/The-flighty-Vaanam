package com.example.data.api

import com.example.data.model.Airport
import com.example.data.model.CabinClass
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.LiveFlight
import com.example.data.repository.AirportCatalog
import com.example.data.repository.MockFlightData

/**
 * Modular service contract for live flight positions & telemetry.
 * Ready to back with AeroDataBox, FlightAware AeroAPI, or Aviationstack.
 */
interface FlightPositionService {
    val providerName: String
    suspend fun fetchLiveFlights(): List<LiveFlight>
}

/**
 * Modular service contract for flight fares & 14-day forecast predictions.
 * Ready to back with Skyscanner API, Duffel, or Travelpayouts.
 */
interface FareForecastService {
    val providerName: String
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
            ApiConfig.aeroDataBoxKey != null -> "AeroDataBox"
            ApiConfig.flightAwareKey != null -> "FlightAware AeroAPI"
            ApiConfig.aviationStackKey != null -> "Aviationstack"
            else -> "Vaanam Mock Radar"
        }

    override suspend fun fetchLiveFlights(): List<LiveFlight> {
        // When a live API key is configured in Secrets, swap in Retrofit call to AeroDataBox / FlightAware / Aviationstack.
        return MockFlightData.initialLiveFlights()
    }
}

class DefaultFareForecastService : FareForecastService {
    override val providerName: String
        get() = when {
            ApiConfig.skyscannerKey != null -> "Skyscanner API"
            ApiConfig.duffelToken != null -> "Duffel API"
            ApiConfig.travelpayoutsToken != null -> "Travelpayouts"
            else -> "Vaanam Mock Fare Engine"
        }

    override suspend fun fetchForecast(
        origin: Airport,
        destination: Airport,
        cabinClass: CabinClass,
    ): List<FarePoint> {
        return MockFlightData.build14DayForecast(origin, destination, cabinClass)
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
