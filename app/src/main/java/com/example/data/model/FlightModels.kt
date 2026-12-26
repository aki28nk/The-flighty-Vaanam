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

enum class MapLayerMode(val label: String) {
    STANDARD("Standard"),
    RADAR("Radar Grid"),
    AIRWAYS("Airways"),
}

@Immutable
data class CurrencyOption(
    val code: String,
    val name: String,
    val symbol: String,
    val rateFromInr: Double,
)

@Immutable
data class CountryGroup(
    val name: String,
    val flagEmoji: String,
    val isoCode: String,
    val airportCount: Int,
)

@Immutable
data class Airport(
    val iata: String,
    val name: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val flagEmoji: String,
    val latitude: Double,
    val longitude: Double,
    val aliases: List<String> = emptyList(),
)

@Immutable
data class SearchQuery(
    val tripType: TripType = TripType.ROUND_TRIP,
    val origin: Airport,
    val destination: Airport,
    // Cleared by default for manual date selection
    val departDateLabel: String? = null,
    val departFullLabel: String? = null,
    val returnDateLabel: String? = null,
    val returnFullLabel: String? = null,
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

@Immutable
data class NearbyFlightInfo(
    val flight: LiveFlight,
    val distanceKm: Int,
    val bearingText: String,
)

@Immutable
data class DepartureAvailability(
    val flightNumber: String,
    val airlineCode: String,
    val destinationIata: String,
    val destinationCity: String,
    val departTime: String,
    val seatsAvailable: Int,
    val statusLabel: String,
    val priceInr: Int,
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
    val currencyCode: String = "INR",
)

enum class GitHubSyncState {
    IDLE,
    CHECKING,
    SYNCED,
    UPDATE_AVAILABLE,
    NO_RELEASES,
    OFFLINE,
}

@Immutable
data class GitHubSyncStatus(
    val state: GitHubSyncState = GitHubSyncState.IDLE,
    val repoSlug: String = "aki28nk/Vaanam",
    val installedVersion: String = "1.0",
    val latestTag: String? = null,
    val releaseNotes: String? = null,
    val releaseUrl: String = "https://github.com/aki28nk/Vaanam/releases",
    val lastCheckedLabel: String = "Not checked yet",
)

@Immutable
data class LocationState(
    val hasPermission: Boolean = false,
    val isLocating: Boolean = false,
    val latitude: Double = 13.0827,
    val longitude: Double = 80.2707,
    val nearestAirport: Airport? = null,
    val distanceToAirportKm: Double? = null,
    val sourceLabel: String = "Tap Enable Location for live local radar",
)

@Immutable
data class DataSourceStatus(
    val isLivePositionsConfigured: Boolean,
    val isLiveFaresConfigured: Boolean,
    val isMapsSdkConfigured: Boolean,
)
