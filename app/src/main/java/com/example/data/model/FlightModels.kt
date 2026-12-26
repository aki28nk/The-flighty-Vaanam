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

enum class FlightSortOption(val label: String) {
    CHEAPEST("Cheapest"),
    FASTEST("Fastest"),
    EARLIEST("Earliest"),
    LATEST("Latest"),
    AIRLINE("Airline A–Z"),
}

enum class MapLayerMode(val label: String) {
    DARK("Dark"),
    SATELLITE("Satellite"),
    TERRAIN("Terrain"),
    RADAR("Radar"),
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
    val departDateLabel: String? = null,
    val departFullLabel: String? = null,
    val departEpochDay: Long? = null,
    val returnDateLabel: String? = null,
    val returnFullLabel: String? = null,
    val returnEpochDay: Long? = null,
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
data class PriceInsightsData(
    val lowestPriceInr: Int,
    val typicalLowInr: Int,
    val typicalHighInr: Int,
    val priceLevel: String = "typical",
    val sourceLabel: String = "Google Flights",
)

enum class TransportMode(val label: String, val badge: String) {
    FLIGHT("Flight", "FLIGHT"),
    SHIP("Expedition Cruise Ship", "SHIP"),
    FERRY("Ferry / Supply Ship", "FERRY"),
    RAIL("Rail / Train", "RAIL"),
    ROAD("Road Transfer", "ROAD"),
}

@Immutable
data class MultiModalInfo(
    val destinationName: String,
    val gatewayCity: String,
    val gatewayIata: String,
    val primaryNonFlightMode: TransportMode,
    val modeSummary: String,
    val bannerMessage: String,
    val travelerNotes: List<String>,
)

@Immutable
data class TripLeg(
    val fromIata: String,
    val toIata: String,
    val label: String,
    val carrierOrMode: String,
    val durationText: String,
    val layoverText: String? = null,
    val isExpeditionOrCharter: Boolean = false,
    val transportMode: TransportMode = TransportMode.FLIGHT,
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
    val durationMinutes: Int = 600,
    val stopsText: String,
    val stopPathLabel: String = "",
    val legs: List<TripLeg> = emptyList(),
    val multiModalInfo: MultiModalInfo? = null,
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
    val totalMinutes: Int = 360,
    val etaText: String,
    val remainingSeconds: Int = 11520,
    val statusText: String,
    val isDelayed: Boolean = false,
    val delayMinutes: Int = 0,
    val terminal: String,
    val gate: String,
    val departTime: String,
    val arrivalTime: String,
    val baggageBelt: String = "Belt 4",
) {
    val remainingCountdown: String
        get() {
            val s = remainingSeconds.coerceAtLeast(0)
            val h = s / 3600
            val m = (s % 3600) / 60
            val sec = s % 60
            return "${h}H ${m.toString().padStart(2, '0')}M ${sec.toString().padStart(2, '0')}S"
        }
}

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
    SHORTER_FLIGHT,
    APP_UPDATE,
}

@Immutable
data class TravelPlanAlert(
    val id: String,
    val originIata: String,
    val originCity: String,
    val destinationIata: String,
    val destinationCity: String,
    val travelDateLabel: String? = null,
    val notifyOnPriceDrop: Boolean = true,
    val targetPriceInr: Int = 44000,
    val lastSeenPriceInr: Int = 48200,
    val notifyOnShorterDuration: Boolean = true,
    val maxDurationMinutes: Int = 600,
    val lastSeenBestMinutes: Int = 615,
    val isEnabled: Boolean = true,
    val lastTriggeredNote: String? = null,
)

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
    val shorterDurationAlerts: Boolean = true,
    val delayWarnings: Boolean = true,
    val liveActivityTracking: Boolean = true,
    val autoRefreshRadar: Boolean = true,
    val systemNotificationsEnabled: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val currencyCode: String = "INR",
)

@Immutable
data class InAppPushBanner(
    val id: String,
    val kind: AlertKind,
    val title: String,
    val body: String,
    val actionLabel: String = "VIEW",
    val actionUrl: String? = null,
    val targetTab: AppTab? = null,
    val openUpdateSheet: Boolean = false,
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
    val repoSlug: String = "aki28nk/The-flighty-Vaanam",
    val installedVersion: String = "1.0.11",
    val latestTag: String? = null,
    val releaseNotes: String? = null,
    val fullReleaseNotes: String? = null,
    val releaseUrl: String = "https://github.com/aki28nk/The-flighty-Vaanam/releases",
    val apkDownloadUrl: String? = null,
    val apkAssetName: String? = null,
    val apkSizeBytes: Long? = null,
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
    val sourceLabel: String = "Tap Enable GPS for live local radar",
)

@Immutable
data class DataSourceStatus(
    val isLivePositionsConfigured: Boolean,
    val isLiveFaresConfigured: Boolean,
    val isMapsSdkConfigured: Boolean,
)

enum class TripToolsTab(val label: String) {
    CONVERT("Convert"),
    CALC("Calc"),
    EXPENSES("Notes & Budget"),
}

enum class ExpenseCategory(val label: String) {
    FLIGHT("Flight"),
    HOTEL("Hotel"),
    FOOD("Food"),
    TRANSIT("Transit"),
    OTHER("Other"),
}

@Immutable
data class TripExpense(
    val id: String,
    val title: String,
    val amountInr: Double,
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val createdAtLabel: String = "Today",
)
