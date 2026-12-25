package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppTab(val label: String) {
    SEARCH("Search"),
    PRICES("Prices"),
    LIVE_MAP("Live Map"),
    ALERTS("Alerts"),
}

enum class TripType(val label: String) {
    ROUND_TRIP("Round Trip"),
    ONE_WAY("One Way"),
}

enum class CabinClass(val label: String, val multiplier: Double) {
    ECONOMY("Economy", 1.0),
    BUSINESS("Business", 2.85),
    FIRST("First", 4.6),
}

enum class CurrencyUnit(val symbol: String, val code: String, val rateFromInr: Double) {
    INR("₹", "INR", 1.0),
    USD("$", "USD", 1.0 / 83.1),
}

enum class MapLayerMode(val label: String) {
    STANDARD("Standard"),
    RADAR("Radar Grid"),
    AIRWAYS("Airways"),
}

@Immutable
data class Airport(
    val iata: String,
    val name: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val aliases: List<String> = emptyList(),
)

@Immutable
data class SearchQuery(
    val tripType: TripType = TripType.ROUND_TRIP,
    val originInput: String = "Chennai, India",
    val origin: Airport,
    val destinationInput: String = "London, UK",
    val destination: Airport,
    val departDateLabel: String = "18 JUL",
    val departFullLabel: String = "Sat, 18 Jul",
    val returnDateLabel: String = "28 JUL",
    val returnFullLabel: String = "Tue, 28 Jul",
    val passengers: Int = 1,
    val cabinClass: CabinClass = CabinClass.ECONOMY,
)

@Immutable
data class FarePoint(
    val dayIndex: Int,
    val dayLabel: String,
    val fullDate: String,
    val priceInr: Int,
    val isCheapest: Boolean = false,
)

@Immutable
data class FlightOffer(
    val id: String,
    val airlineName: String,
    val airlineCode: String,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    val departTime: String,
    val arrivalTime: String,
    val nextDayOffset: Int = 0,
    val durationText: String,
    val stopsText: String,
    val isDirect: Boolean,
    val priceInr: Int,
    val aircraft: String,
    val badgeText: String? = null,
    val seatsLeft: Int = 6,
)

@Immutable
data class LiveFlight(
    val id: String,
    val flightNumber: String,
    val airlineName: String,
    val airlineCode: String,
    val origin: Airport,
    val destination: Airport,
    val aircraft: String,
    val altitudeFt: Int,
    val speedKts: Int,
    val headingDeg: Float,
    val progress: Float,
    val etaText: String,
    val remainingCountdown: String,
    val statusText: String,
    val isDelayed: Boolean = false,
    val delayMinutes: Int = 0,
    val terminal: String,
    val gate: String,
    val departTime: String,
    val arrivalTime: String,
    val baggageBelt: String = "Belt 4",
)

enum class AlertKind {
    PRICE_DROP,
    DELAY,
    GATE_CHANGE,
    LOWEST_FARE,
}

@Immutable
data class FlightAlert(
    val id: String,
    val kind: AlertKind,
    val routeTitle: String,
    val headline: String,
    val detail: String,
    val timeAgo: String,
    val badgeValue: String,
    val originIata: String,
    val destinationIata: String,
    val flightNumber: String? = null,
    val isUnread: Boolean = true,
)

@Immutable
data class WatchedRoute(
    val id: String,
    val originIata: String,
    val destinationIata: String,
    val originCity: String,
    val destinationCity: String,
    val currentFareInr: Int,
    val targetFareInr: Int,
    val isWatching: Boolean,
    val trendDeltaPct: Int,
)

@Immutable
data class AlertPreferences(
    val pushPriceDrops: Boolean = true,
    val delayWarnings: Boolean = true,
    val liveActivityTracking: Boolean = true,
    val autoRefreshRadar: Boolean = true,
    val currency: CurrencyUnit = CurrencyUnit.INR,
)

@Immutable
data class DataSourceStatus(
    val isLivePositionsConfigured: Boolean,
    val isLiveFaresConfigured: Boolean,
    val isMapsSdkConfigured: Boolean,
) {
    val activeProviderSummary: String
        get() = buildString {
            append(if (isLivePositionsConfigured) "Live Aero API" else "Simulated Radar Feed")
            append(" • ")
            append(if (isLiveFaresConfigured) "Live Fare Engine" else "Cached Forecast Model")
        }
}
