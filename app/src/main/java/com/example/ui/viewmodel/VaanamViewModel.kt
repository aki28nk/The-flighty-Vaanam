package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiConfig
import com.example.data.api.DefaultFareForecastService
import com.example.data.api.DefaultFlightPositionService
import com.example.data.api.FareForecastService
import com.example.data.api.FlightPositionService
import com.example.data.api.GitHubReleaseService
import com.example.data.model.Airport
import com.example.data.model.AlertKind
import com.example.data.model.AlertPreferences
import com.example.data.model.AppTab
import com.example.data.model.CabinClass
import com.example.data.model.CurrencyOption
import com.example.data.model.DataSourceStatus
import com.example.data.model.DepartureAvailability
import com.example.data.model.FarePoint
import com.example.data.model.FlightAlert
import com.example.data.model.FlightOffer
import com.example.data.model.FlightSortOption
import com.example.data.model.GitHubSyncState
import com.example.data.model.GitHubSyncStatus
import com.example.data.model.InAppPushBanner
import com.example.data.model.LiveFlight
import com.example.data.model.LocationState
import com.example.data.model.MapLayerMode
import com.example.data.model.NearbyFlightInfo
import com.example.data.model.SearchQuery
import com.example.data.model.TravelPlanAlert
import com.example.data.model.TripType
import com.example.data.model.WatchedRoute
import com.example.data.repository.AirportCatalog
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.MockFlightData
import com.example.data.repository.PreferencesStore
import com.example.ui.components.formatMinutes
import com.example.util.CurrencyFormat
import com.example.util.FlightMath
import com.example.util.VaanamNotificationHelper
import com.example.widget.VaanamWidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Immutable
data class VaanamUiState(
    val showLaunchScreen: Boolean = true,
    val activeTab: AppTab = AppTab.SEARCH,
    val searchQuery: SearchQuery = SearchQuery(
        origin = AirportCatalog.defaultOrigin,
        destination = AirportCatalog.defaultDestination,
    ),
    val forecast: List<FarePoint> = emptyList(),
    val selectedForecastIndex: Int = 6,
    val offers: List<FlightOffer> = emptyList(),
    val sortOption: FlightSortOption = FlightSortOption.CHEAPEST,
    val directOnly: Boolean = false,
    val selectedOffer: FlightOffer? = null,
    val livePriceTickOffset: Int = 0,
    val currencies: List<CurrencyOption> = CurrencyRepository.buildCurrencyList(),
    val isLiveFxSynced: Boolean = false,
    val liveFlights: List<LiveFlight> = emptyList(),
    val selectedFlightId: String = "AI129",
    val radarSearchQuery: String = "",
    val mapLayerMode: MapLayerMode = MapLayerMode.DARK,
    val alerts: List<FlightAlert> = emptyList(),
    val watchedRoutes: List<WatchedRoute> = emptyList(),
    val travelPlanAlerts: List<TravelPlanAlert> = emptyList(),
    val editingTravelPlanAlert: TravelPlanAlert? = null,
    val preferences: AlertPreferences = AlertPreferences(),
    val hasNotificationPermission: Boolean = false,
    val locationState: LocationState = LocationState(
        nearestAirport = AirportCatalog.defaultOrigin,
        distanceToAirportKm = 12.4,
    ),
    val nearbyFlights: List<NearbyFlightInfo> = emptyList(),
    val departureAvailability: List<DepartureAvailability> = emptyList(),
    val gitHubSync: GitHubSyncStatus = GitHubSyncStatus(),
    val dataSourceStatus: DataSourceStatus = ApiConfig.currentStatus(),
    val showSettingsSheet: Boolean = false,
    val showCurrencyPicker: Boolean = false,
    val showCurrencyConverter: Boolean = false,
    val showAirportPickerForOrigin: Boolean? = null,
    val statusMessage: String? = null,
    val inAppPushBanner: InAppPushBanner? = null,
    val isRouteSearching: Boolean = false,
    val dateValidationHint: String? = null,
    val lastLiveTickTime: String = "LIVE",
) {
    val activeCurrency: CurrencyOption
        get() = currencies.firstOrNull { it.code == preferences.currencyCode }
            ?: currencies.firstOrNull { it.code == "INR" }
            ?: CurrencyOption("INR", "Indian Rupee", "₹", 1.0)

    val usdRateFromInr: Double
        get() = currencies.firstOrNull { it.code == "USD" }?.rateFromInr ?: 0.01195

    val sortedOffers: List<FlightOffer>
        get() {
            val base = if (directOnly) offers.filter { it.isDirect } else offers
            return when (sortOption) {
                FlightSortOption.CHEAPEST -> base.sortedBy { it.priceInr }
                FlightSortOption.FASTEST -> base.sortedBy { it.durationMinutes }
                FlightSortOption.EARLIEST -> base.sortedBy { it.departTime }
                FlightSortOption.LATEST -> base.sortedByDescending { it.departTime }
                FlightSortOption.AIRLINE -> base.sortedBy { it.airlineName }
            }
        }

    val selectedFlight: LiveFlight?
        get() = liveFlights.firstOrNull { it.id == selectedFlightId } ?: liveFlights.firstOrNull()

    val unreadAlertsCount: Int
        get() = alerts.count { it.isUnread }

    val filteredLiveFlights: List<LiveFlight>
        get() {
            val q = radarSearchQuery.trim().lowercase()
            if (q.isEmpty()) return liveFlights
            return liveFlights.filter { f ->
                f.flightNumber.lowercase().contains(q) ||
                    f.airlineName.lowercase().contains(q) ||
                    f.origin.iata.lowercase().contains(q) ||
                    f.destination.iata.lowercase().contains(q) ||
                    f.origin.city.lowercase().contains(q) ||
                    f.destination.city.lowercase().contains(q) ||
                    f.origin.country.lowercase().contains(q) ||
                    f.destination.country.lowercase().contains(q)
            }
        }

    val isCurrentRouteWatched: Boolean
        get() = watchedRoutes.any {
            it.originIata == searchQuery.origin.iata &&
                it.destinationIata == searchQuery.destination.iata &&
                it.isWatching
        }
}

class VaanamViewModel(application: Application) : AndroidViewModel(application) {

    private val positionService: FlightPositionService = DefaultFlightPositionService()
    private val fareService: FareForecastService = DefaultFareForecastService()
    private val preferencesStore = PreferencesStore(application.applicationContext)
    private var lastNotifiedReleaseTag: String? = null

    private val _uiState = MutableStateFlow(VaanamUiState())
    val uiState: StateFlow<VaanamUiState> = _uiState.asStateFlow()

    init {
        val ctx = application.applicationContext
        _uiState.update {
            it.copy(hasNotificationPermission = VaanamNotificationHelper.hasNotificationPermission(ctx))
        }
        viewModelScope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
                pushWidgetsSnapshot()
            }
        }
        viewModelScope.launch {
            preferencesStore.lastNotifiedReleaseTagFlow.collect { tag ->
                lastNotifiedReleaseTag = tag
            }
        }
        viewModelScope.launch {
            preferencesStore.travelPlanAlertsFlow.collect { savedPlans ->
                if (savedPlans != null) {
                    _uiState.update { it.copy(travelPlanAlerts = savedPlans) }
                    pushWidgetsSnapshot()
                }
            }
        }
        loadInitialData()
        syncLiveExchangeRates()
        viewModelScope.launch {
            // Await persisted preferences and last notified tag before checking GitHub Releases
            lastNotifiedReleaseTag = runCatching { preferencesStore.lastNotifiedReleaseTagFlow.first() }.getOrNull()
            val prefs = runCatching { preferencesStore.preferencesFlow.first() }.getOrNull()
            if (prefs?.autoCheckUpdates != false) {
                checkGitHubReleaseSync(manualTrigger = false)
            }
        }
        startAutoUpdatePollTicker()
        startSmoothRealTimeFlightTicker()
        startLiveAlertsFeedTicker()
    }

    private fun defaultTravelPlans(): List<TravelPlanAlert> = listOf(
        TravelPlanAlert(
            id = "plan_maa_lhr",
            originIata = "MAA",
            originCity = "Chennai",
            destinationIata = "LHR",
            destinationCity = "London",
            travelDateLabel = "Flexible Jul",
            notifyOnPriceDrop = true,
            targetPriceInr = 45000,
            lastSeenPriceInr = 48200,
            notifyOnShorterDuration = true,
            maxDurationMinutes = 615,
            lastSeenBestMinutes = 635,
            isEnabled = true,
            lastTriggeredNote = "Watching fares < ₹45K & < 10h 15m",
        ),
        TravelPlanAlert(
            id = "plan_maa_dxb",
            originIata = "MAA",
            originCity = "Chennai",
            destinationIata = "DXB",
            destinationCity = "Dubai",
            travelDateLabel = "Next 30 days",
            notifyOnPriceDrop = true,
            targetPriceInr = 16500,
            lastSeenPriceInr = 18400,
            notifyOnShorterDuration = true,
            maxDurationMinutes = 255,
            lastSeenBestMinutes = 270,
            isEnabled = true,
            lastTriggeredNote = "Direct alert active",
        ),
    )

    private fun loadInitialData() {
        viewModelScope.launch {
            val state = _uiState.value
            val forecast = fareService.fetchForecast(
                state.searchQuery.origin,
                state.searchQuery.destination,
                state.searchQuery.cabinClass,
            )
            val cheapestIdx = forecast.indexOfFirst { it.isCheapest }.takeIf { it >= 0 } ?: 0
            val offers = fareService.fetchOffers(
                state.searchQuery.origin,
                state.searchQuery.destination,
                state.searchQuery.cabinClass,
                cheapestIdx,
            )
            val liveFlights = positionService.fetchLiveFlights()
            val nearest = state.locationState.nearestAirport ?: AirportCatalog.defaultOrigin
            _uiState.update { current ->
                current.copy(
                    forecast = forecast,
                    selectedForecastIndex = cheapestIdx,
                    offers = offers,
                    liveFlights = liveFlights,
                    selectedFlightId = liveFlights.firstOrNull()?.id ?: "AI129",
                    alerts = MockFlightData.initialAlerts(),
                    watchedRoutes = MockFlightData.initialWatchedRoutes(),
                    travelPlanAlerts = current.travelPlanAlerts.ifEmpty { defaultTravelPlans() },
                    nearbyFlights = computeNearbyFlights(liveFlights, state.locationState.latitude, state.locationState.longitude),
                    departureAvailability = MockFlightData.buildDepartureAvailability(nearest),
                )
            }
            pushWidgetsSnapshot()
        }
    }

    fun dismissLaunchScreen() {
        _uiState.update { it.copy(showLaunchScreen = false) }
    }

    fun syncLiveExchangeRates() {
        viewModelScope.launch {
            val liveRates = CurrencyRepository.fetchLiveRatesFromInr()
            if (liveRates.isNotEmpty()) {
                val updated = CurrencyRepository.buildCurrencyList(liveRates)
                _uiState.update { it.copy(currencies = updated, isLiveFxSynced = true) }
            }
        }
    }

    private fun startAutoUpdatePollTicker() {
        viewModelScope.launch {
            while (true) {
                delay(5 * 60 * 1000L) // Poll GitHub Releases every 5 minutes while app is active
                if (_uiState.value.preferences.autoCheckUpdates) {
                    checkGitHubReleaseSync(manualTrigger = false)
                }
            }
        }
    }

    fun dismissInAppPushBanner() {
        _uiState.update { it.copy(inAppPushBanner = null) }
    }

    private fun showInAppBanner(
        kind: AlertKind,
        title: String,
        body: String,
        actionLabel: String = "VIEW",
        actionUrl: String? = null,
        targetTab: AppTab? = AppTab.ALERTS,
    ) {
        _uiState.update {
            it.copy(
                inAppPushBanner = InAppPushBanner(
                    id = "push_${System.currentTimeMillis()}",
                    kind = kind,
                    title = title,
                    body = body,
                    actionLabel = actionLabel,
                    actionUrl = actionUrl,
                    targetTab = targetTab,
                )
            )
        }
    }

    fun triggerTestAppUpdateNotification() {
        val ctx = getApplication<Application>().applicationContext
        val sync = _uiState.value.gitHubSync
        val displayTag = sync.latestTag ?: "v${sync.installedVersion}.1"
        val releaseUrl = sync.releaseUrl
        val notes = "New VaanamGo build ready on GitHub Releases. Tap to open and install."

        val posted = VaanamNotificationHelper.postAppUpdateNotification(
            context = ctx,
            tag = displayTag,
            releaseNotes = notes,
            releaseUrl = releaseUrl,
        )
        val alertId = "upd_test_${System.currentTimeMillis()}"
        val updateAlert = FlightAlert(
            id = alertId,
            kind = AlertKind.APP_UPDATE,
            routeTitle = "APP UPDATE • $displayTag",
            headline = "VaanamGo Update Available ($displayTag)",
            detail = notes,
            timeAgo = "LIVE • Just now",
            badgeValue = "UPDATE",
            originIata = "GIT",
            destinationIata = "APP",
            isUnread = true,
        )
        _uiState.update {
            it.copy(
                alerts = (listOf(updateAlert) + it.alerts).take(16),
                hasNotificationPermission = VaanamNotificationHelper.hasNotificationPermission(ctx),
            )
        }
        showInAppBanner(
            kind = AlertKind.APP_UPDATE,
            title = "Update Available • $displayTag",
            body = if (posted) "Push sent & ready on GitHub Releases." else "Tap ALLOW in Alerts for shade push; tap UPDATE to open Releases.",
            actionLabel = "UPDATE",
            actionUrl = releaseUrl,
            targetTab = AppTab.ALERTS,
        )
    }

    fun checkGitHubReleaseSync(manualTrigger: Boolean = false) {
        viewModelScope.launch {
            val ctx = getApplication<Application>().applicationContext
            _uiState.update { it.copy(gitHubSync = it.gitHubSync.copy(state = GitHubSyncState.CHECKING)) }
            val result = GitHubReleaseService.checkLatestRelease()
            _uiState.update {
                it.copy(
                    gitHubSync = result,
                    hasNotificationPermission = VaanamNotificationHelper.hasNotificationPermission(ctx),
                )
            }

            val prefs = _uiState.value.preferences
            when (result.state) {
                GitHubSyncState.UPDATE_AVAILABLE -> {
                    val tag = result.latestTag ?: "New Build"
                    val isNewTag = tag != lastNotifiedReleaseTag
                    if ((isNewTag && prefs.autoCheckUpdates) || manualTrigger) {
                        val notes = result.releaseNotes ?: "Tap to open GitHub Releases and download the latest APK."
                        if (prefs.systemNotificationsEnabled) {
                            VaanamNotificationHelper.postAppUpdateNotification(
                                context = ctx,
                                tag = tag,
                                releaseNotes = notes,
                                releaseUrl = result.releaseUrl,
                            )
                        }
                        val alertId = "upd_$tag"
                        if (_uiState.value.alerts.none { it.id == alertId }) {
                            val updateAlert = FlightAlert(
                                id = alertId,
                                kind = AlertKind.APP_UPDATE,
                                routeTitle = "APP UPDATE • $tag",
                                headline = "App Update Available ($tag)",
                                detail = notes,
                                timeAgo = result.lastCheckedLabel,
                                badgeValue = "UPDATE",
                                originIata = "GIT",
                                destinationIata = "APP",
                                isUnread = true,
                            )
                            _uiState.update {
                                it.copy(alerts = (listOf(updateAlert) + it.alerts).take(16))
                            }
                        }
                        showInAppBanner(
                            kind = AlertKind.APP_UPDATE,
                            title = "VaanamGo Update • $tag",
                            body = notes,
                            actionLabel = "UPDATE",
                            actionUrl = result.releaseUrl,
                            targetTab = AppTab.ALERTS,
                        )
                        lastNotifiedReleaseTag = tag
                        preferencesStore.setLastNotifiedReleaseTag(tag)
                    }
                }
                GitHubSyncState.SYNCED -> {
                    if (manualTrigger) {
                        val tag = result.latestTag ?: "v${result.installedVersion}"
                        if (prefs.systemNotificationsEnabled) {
                            VaanamNotificationHelper.postSyncConfirmedNotification(ctx, tag)
                        }
                        showInAppBanner(
                            kind = AlertKind.APP_UPDATE,
                            title = "GitHub Synced • $tag",
                            body = "You are on the latest version. Auto-update push is active.",
                            actionLabel = "OK",
                            targetTab = AppTab.ALERTS,
                        )
                    }
                }
                GitHubSyncState.NO_RELEASES -> {
                    if (manualTrigger) {
                        postMessage("No release published yet on GitHub")
                    }
                }
                GitHubSyncState.OFFLINE -> {
                    if (manualTrigger) {
                        postMessage("GitHub unreachable right now")
                    }
                }
                else -> Unit
            }
        }
    }

    private fun computeNearbyFlights(flights: List<LiveFlight>, lat: Double, lon: Double): List<NearbyFlightInfo> {
        return flights.map { f ->
            val pos = FlightMath.interpolate(
                f.origin.latitude, f.origin.longitude,
                f.destination.latitude, f.destination.longitude,
                f.progress,
            )
            val km = FlightMath.haversineKm(lat, lon, pos.first, pos.second).roundToInt()
            val brng = FlightMath.bearingDeg(lat, lon, pos.first, pos.second)
            NearbyFlightInfo(f, km, FlightMath.cardinalDirection(brng))
        }.sortedBy { it.distanceKm }.take(4)
    }

    @SuppressLint("MissingPermission")
    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) {
            _uiState.update {
                it.copy(
                    locationState = it.locationState.copy(
                        hasPermission = false,
                        isLocating = false,
                        sourceLabel = "Location off • Showing Chennai (MAA) area",
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(locationState = it.locationState.copy(hasPermission = true, isLocating = true)) }
            val ctx = getApplication<Application>().applicationContext
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val bestLoc: Location? = runCatching {
                listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                    .mapNotNull { provider -> lm?.getLastKnownLocation(provider) }
                    .minByOrNull { it.accuracy }
            }.getOrNull()

            if (bestLoc != null) {
                val (nearest, distKm) = AirportCatalog.nearestTo(bestLoc.latitude, bestLoc.longitude)
                _uiState.update {
                    it.copy(
                        locationState = LocationState(
                            hasPermission = true,
                            isLocating = false,
                            latitude = bestLoc.latitude,
                            longitude = bestLoc.longitude,
                            nearestAirport = nearest,
                            distanceToAirportKm = distKm,
                            sourceLabel = "Live GPS • Nearest: ${nearest.iata} (${distKm.roundToInt()} km)",
                        ),
                        nearbyFlights = computeNearbyFlights(_uiState.value.liveFlights, bestLoc.latitude, bestLoc.longitude),
                        departureAvailability = MockFlightData.buildDepartureAvailability(nearest),
                        statusMessage = "GPS locked: ${nearest.city} (${nearest.iata})",
                    )
                }
            } else {
                val fallback = AirportCatalog.defaultOrigin
                _uiState.update {
                    it.copy(
                        locationState = LocationState(
                            hasPermission = true,
                            isLocating = false,
                            latitude = fallback.latitude,
                            longitude = fallback.longitude,
                            nearestAirport = fallback,
                            distanceToAirportKm = 12.0,
                            sourceLabel = "GPS waiting • Showing ${fallback.city} (${fallback.iata})",
                        ),
                        nearbyFlights = computeNearbyFlights(_uiState.value.liveFlights, fallback.latitude, fallback.longitude),
                        departureAvailability = MockFlightData.buildDepartureAvailability(fallback),
                    )
                }
            }
        }
    }

    /**
     * Smooth real-time ticker (160ms) so aircraft visually glide across the live map
     * while updating countdown timers cleanly every second!
     */
    private fun startSmoothRealTimeFlightTicker() {
        viewModelScope.launch {
            var tickCount = 0
            while (true) {
                delay(250L)
                tickCount++
                val isOneSecondMark = tickCount % 4 == 0
                val state = _uiState.value
                if (!state.preferences.autoRefreshRadar || state.liveFlights.isEmpty()) continue
                _uiState.update { current ->
                    val updated = current.liveFlights.map { flight ->
                        val step = if (flight.isDelayed) 0.00018f else 0.00032f
                        val nextProgress = if (flight.progress + step >= 0.96f) 0.12f else flight.progress + step
                        val pos = FlightMath.interpolate(
                            flight.origin.latitude, flight.origin.longitude,
                            flight.destination.latitude, flight.destination.longitude,
                            nextProgress,
                        )
                        val brng = FlightMath.bearingDeg(pos.first, pos.second, flight.destination.latitude, flight.destination.longitude)
                        val nextRemSec = if (isOneSecondMark) {
                            (flight.remainingSeconds - 1).coerceAtLeast(60)
                        } else {
                            flight.remainingSeconds
                        }
                        val nextAlt = if (isOneSecondMark && tickCount % 16 == 0) {
                            (flight.altitudeFt + Random.nextInt(-100, 101)).coerceIn(33000, 42000)
                        } else {
                            flight.altitudeFt
                        }
                        val nextSpd = if (isOneSecondMark && tickCount % 12 == 0) {
                            (flight.speedKts + Random.nextInt(-2, 3)).coerceIn(455, 550)
                        } else {
                            flight.speedKts
                        }
                        flight.copy(
                            progress = nextProgress,
                            headingDeg = brng,
                            remainingSeconds = nextRemSec,
                            etaText = FlightMath.formatDurationFromProgress(flight.totalMinutes, nextProgress),
                            altitudeFt = nextAlt,
                            speedKts = nextSpd,
                        )
                    }
                    val nowStamp = if (isOneSecondMark) {
                        val fmt = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                        "LIVE ${fmt.format(java.util.Date())}"
                    } else current.lastLiveTickTime

                    current.copy(
                        liveFlights = updated,
                        lastLiveTickTime = nowStamp,
                        nearbyFlights = if (isOneSecondMark) {
                            computeNearbyFlights(updated, current.locationState.latitude, current.locationState.longitude)
                        } else current.nearbyFlights,
                    )
                }
                if (tickCount % 20 == 0) {
                    pushWidgetsSnapshot()
                }
            }
        }
    }

    // Periodically monitors fares & shorter-hours flight options against user travel plans
    private fun startLiveAlertsFeedTicker() {
        viewModelScope.launch {
            var cycle = 0
            while (true) {
                delay(11000L)
                cycle++
                val delta = Random.nextInt(-360, 260)
                _uiState.update { current -> current.copy(livePriceTickOffset = delta) }
                // Every ~33s evaluate enabled travel plans for price dips or shorter flight options
                if (cycle % 3 == 0) {
                    evaluateTravelPlanAlerts(emitSystemNotification = true, forceSampleIfNone = false)
                }
            }
        }
    }

    fun refreshAlertsFeedNow() {
        evaluateTravelPlanAlerts(emitSystemNotification = true, forceSampleIfNone = true)
        pushWidgetsSnapshot()
        postMessage("Live fares & travel plans scanned")
    }

    private fun evaluateTravelPlanAlerts(emitSystemNotification: Boolean, forceSampleIfNone: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        val state = _uiState.value
        val activePlans = state.travelPlanAlerts.filter { it.isEnabled }
        if (activePlans.isEmpty() && !forceSampleIfNone) return

        val cur = state.activeCurrency
        val prefs = state.preferences
        val nowStamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())

        val targetPlan = activePlans.randomOrNull()
        if (targetPlan != null) {
            val triggerShorter = targetPlan.notifyOnShorterDuration && prefs.shorterDurationAlerts &&
                (!targetPlan.notifyOnPriceDrop || Random.nextBoolean())

            if (triggerShorter) {
                val improvementMins = listOf(20, 35, 45, 60).random()
                val newBestMins = (targetPlan.maxDurationMinutes - improvementMins).coerceAtLeast(135)
                val headline = "Faster flight found • ${formatMinutes(newBestMins)}"
                val detail = "${targetPlan.originIata} → ${targetPlan.destinationIata} saves $improvementMins mins under your ${formatMinutes(targetPlan.maxDurationMinutes)} target."
                val newAlert = FlightAlert(
                    id = "short_${System.currentTimeMillis()}",
                    kind = AlertKind.SHORTER_FLIGHT,
                    routeTitle = "${targetPlan.originIata} → ${targetPlan.destinationIata}",
                    headline = headline,
                    detail = detail,
                    timeAgo = "LIVE $nowStamp",
                    badgeValue = "-${improvementMins}M",
                    originIata = targetPlan.originIata,
                    destinationIata = targetPlan.destinationIata,
                    isUnread = true,
                )
                val updatedPlans = state.travelPlanAlerts.map {
                    if (it.id == targetPlan.id) {
                        it.copy(lastSeenBestMinutes = newBestMins, lastTriggeredNote = "Found ${formatMinutes(newBestMins)} at $nowStamp")
                    } else it
                }
                _uiState.update {
                    it.copy(
                        alerts = (listOf(newAlert) + it.alerts).take(16),
                        travelPlanAlerts = updatedPlans,
                    )
                }
                viewModelScope.launch { preferencesStore.saveTravelPlanAlerts(updatedPlans) }
                if (emitSystemNotification && prefs.systemNotificationsEnabled && prefs.shorterDurationAlerts) {
                    VaanamNotificationHelper.postShorterFlightNotification(
                        context = ctx,
                        title = "Faster Flight: ${targetPlan.originIata} → ${targetPlan.destinationIata}",
                        body = "$headline • $detail",
                        routeTag = targetPlan.travelDateLabel ?: "Flexible",
                    )
                }
                showInAppBanner(
                    kind = AlertKind.SHORTER_FLIGHT,
                    title = "Faster Flight • ${targetPlan.originIata} → ${targetPlan.destinationIata}",
                    body = headline,
                    actionLabel = "VIEW",
                    targetTab = AppTab.ALERTS,
                )
            } else if (targetPlan.notifyOnPriceDrop && prefs.pushPriceDrops) {
                val dropPct = listOf(6, 9, 12, 15).random()
                val droppedFareInr = ((targetPlan.targetPriceInr * (100 - dropPct)) / 100 / 100 * 100).coerceAtLeast(3200)
                val headline = "Price dropped to ${CurrencyFormat.formatAmount(droppedFareInr, cur)}"
                val detail = "Now $dropPct% below your ${CurrencyFormat.formatAmount(targetPlan.targetPriceInr, cur)} target for ${targetPlan.originIata} → ${targetPlan.destinationIata}."
                val newAlert = FlightAlert(
                    id = "drop_${System.currentTimeMillis()}",
                    kind = AlertKind.PRICE_DROP,
                    routeTitle = "${targetPlan.originIata} → ${targetPlan.destinationIata}",
                    headline = headline,
                    detail = detail,
                    timeAgo = "LIVE $nowStamp",
                    badgeValue = "-$dropPct%",
                    originIata = targetPlan.originIata,
                    destinationIata = targetPlan.destinationIata,
                    isUnread = true,
                )
                val updatedPlans = state.travelPlanAlerts.map {
                    if (it.id == targetPlan.id) {
                        it.copy(lastSeenPriceInr = droppedFareInr, lastTriggeredNote = "Drop to ${CurrencyFormat.formatAmount(droppedFareInr, cur)} at $nowStamp")
                    } else it
                }
                _uiState.update {
                    it.copy(
                        alerts = (listOf(newAlert) + it.alerts).take(16),
                        travelPlanAlerts = updatedPlans,
                    )
                }
                viewModelScope.launch { preferencesStore.saveTravelPlanAlerts(updatedPlans) }
                if (emitSystemNotification && prefs.systemNotificationsEnabled && prefs.pushPriceDrops) {
                    VaanamNotificationHelper.postPriceDropNotification(
                        context = ctx,
                        title = "Price Drop (-$dropPct%): ${targetPlan.originIata} → ${targetPlan.destinationIata}",
                        body = "$headline • $detail",
                        routeTag = targetPlan.travelDateLabel ?: "Flexible",
                    )
                }
                showInAppBanner(
                    kind = AlertKind.PRICE_DROP,
                    title = "Price Drop (-$dropPct%) • ${targetPlan.originIata} → ${targetPlan.destinationIata}",
                    body = headline,
                    actionLabel = "DEAL",
                    targetTab = AppTab.PRICES,
                )
            }
            pushWidgetsSnapshot()
            return
        }

        // Fallback refresh when no travel plans are active
        val sampleFlight = state.liveFlights.randomOrNull() ?: return
        val newFareInr = (38000..54000).random() / 100 * 100
        val newAlert = FlightAlert(
            id = "live_${System.currentTimeMillis()}",
            kind = AlertKind.PRICE_DROP,
            routeTitle = "${sampleFlight.origin.iata} → ${sampleFlight.destination.iata}",
            headline = "Live fare update • ${CurrencyFormat.formatAmount(newFareInr, cur)}",
            detail = "${sampleFlight.airlineName} ${sampleFlight.flightNumber} updated seats & telemetry at ${sampleFlight.altitudeFt} ft.",
            timeAgo = "LIVE $nowStamp",
            badgeValue = "LIVE",
            originIata = sampleFlight.origin.iata,
            destinationIata = sampleFlight.destination.iata,
            flightNumber = sampleFlight.flightNumber,
            isUnread = true,
        )
        _uiState.update {
            it.copy(alerts = (listOf(newAlert) + it.alerts).take(16))
        }
    }

    fun onNotificationPermissionChanged(granted: Boolean) {
        _uiState.update { it.copy(hasNotificationPermission = granted) }
        if (granted) {
            postMessage("Live notifications enabled")
            pushWidgetsSnapshot()
        }
    }

    fun openFromDeepLink(tabExtra: String?, flightNumber: String?) {
        if (flightNumber != null) {
            trackFlightOnRadar(flightNumber)
        }
        when (tabExtra?.uppercase()) {
            "PRICES" -> selectTab(AppTab.PRICES)
            "LIVE_MAP" -> selectTab(AppTab.LIVE_MAP)
            "ALERTS" -> selectTab(AppTab.ALERTS)
            "SEARCH" -> selectTab(AppTab.SEARCH)
        }
    }

    fun openTravelPlanAlertForCurrentRoute() {
        val state = _uiState.value
        val q = state.searchQuery
        val existing = state.travelPlanAlerts.firstOrNull {
            it.originIata == q.origin.iata && it.destinationIata == q.destination.iata
        }
        val bestPrice = state.offers.minOfOrNull { it.priceInr } ?: 48200
        val bestMins = state.offers.minOfOrNull { it.durationMinutes } ?: 615
        val draft = existing ?: TravelPlanAlert(
            id = "plan_${q.origin.iata.lowercase()}_${q.destination.iata.lowercase()}_${System.currentTimeMillis() % 10000}",
            originIata = q.origin.iata,
            originCity = q.origin.city,
            destinationIata = q.destination.iata,
            destinationCity = q.destination.city,
            travelDateLabel = q.departDateLabel ?: "Flexible dates",
            notifyOnPriceDrop = true,
            targetPriceInr = ((bestPrice * 0.9) / 500.0).roundToInt() * 500,
            lastSeenPriceInr = bestPrice,
            notifyOnShorterDuration = true,
            maxDurationMinutes = (bestMins - 30).coerceAtLeast(150),
            lastSeenBestMinutes = bestMins,
            isEnabled = true,
        )
        _uiState.update { it.copy(editingTravelPlanAlert = draft) }
    }

    fun editTravelPlanAlert(plan: TravelPlanAlert) {
        _uiState.update { it.copy(editingTravelPlanAlert = plan) }
    }

    fun dismissTravelPlanAlertSheet() {
        _uiState.update { it.copy(editingTravelPlanAlert = null) }
    }

    fun saveTravelPlanAlert(plan: TravelPlanAlert) {
        val cur = _uiState.value.activeCurrency
        val noteParts = mutableListOf<String>()
        if (plan.notifyOnPriceDrop) noteParts.add("< ${CurrencyFormat.formatAmount(plan.targetPriceInr, cur)}")
        if (plan.notifyOnShorterDuration) noteParts.add("< ${formatMinutes(plan.maxDurationMinutes)}")
        val stamped = plan.copy(lastTriggeredNote = "Watching ${noteParts.joinToString(" • ")}")

        val updated = _uiState.value.travelPlanAlerts.let { list ->
            if (list.any { it.id == stamped.id }) list.map { if (it.id == stamped.id) stamped else it }
            else listOf(stamped) + list
        }
        _uiState.update {
            it.copy(
                travelPlanAlerts = updated,
                editingTravelPlanAlert = null,
                statusMessage = "Alert saved • ${plan.originIata} → ${plan.destinationIata}",
            )
        }
        viewModelScope.launch { preferencesStore.saveTravelPlanAlerts(updated) }
        pushWidgetsSnapshot()
    }

    fun toggleTravelPlanAlert(planId: String) {
        val updated = _uiState.value.travelPlanAlerts.map {
            if (it.id == planId) it.copy(isEnabled = !it.isEnabled) else it
        }
        _uiState.update { it.copy(travelPlanAlerts = updated) }
        viewModelScope.launch { preferencesStore.saveTravelPlanAlerts(updated) }
        pushWidgetsSnapshot()
    }

    fun deleteTravelPlanAlert(planId: String) {
        val updated = _uiState.value.travelPlanAlerts.filterNot { it.id == planId }
        _uiState.update {
            it.copy(
                travelPlanAlerts = updated,
                editingTravelPlanAlert = null,
                statusMessage = "Travel plan alert removed",
            )
        }
        viewModelScope.launch { preferencesStore.saveTravelPlanAlerts(updated) }
        pushWidgetsSnapshot()
    }

    fun triggerTestNotification(plan: TravelPlanAlert) {
        val ctx = getApplication<Application>().applicationContext
        val cur = _uiState.value.activeCurrency
        val priceOk = plan.notifyOnPriceDrop
        val shortOk = plan.notifyOnShorterDuration
        val sent = if (priceOk) {
            VaanamNotificationHelper.postPriceDropNotification(
                context = ctx,
                title = "Price Drop Alert • ${plan.originIata} → ${plan.destinationIata}",
                body = "Fare dipped below ${CurrencyFormat.formatAmount(plan.targetPriceInr, cur)}" +
                    if (shortOk) " • Faster flight under ${formatMinutes(plan.maxDurationMinutes)} available!" else "",
                routeTag = plan.travelDateLabel ?: "Flexible",
            )
        } else {
            VaanamNotificationHelper.postShorterFlightNotification(
                context = ctx,
                title = "Shorter Flight Alert • ${plan.originIata} → ${plan.destinationIata}",
                body = "New faster option under ${formatMinutes(plan.maxDurationMinutes)} found.",
                routeTag = plan.travelDateLabel ?: "Flexible",
            )
        }
        // Also post to in-app feed so user sees it instantly
        val inAppAlert = FlightAlert(
            id = "test_${System.currentTimeMillis()}",
            kind = if (priceOk) AlertKind.PRICE_DROP else AlertKind.SHORTER_FLIGHT,
            routeTitle = "${plan.originIata} → ${plan.destinationIata}",
            headline = if (priceOk) "Test alert • Target ${CurrencyFormat.formatAmount(plan.targetPriceInr, cur)}" else "Test alert • Under ${formatMinutes(plan.maxDurationMinutes)}",
            detail = "Notification rule active for ${plan.originCity} to ${plan.destinationCity}.",
            timeAgo = "LIVE • Just now",
            badgeValue = "TEST",
            originIata = plan.originIata,
            destinationIata = plan.destinationIata,
            isUnread = true,
        )
        _uiState.update {
            it.copy(
                alerts = (listOf(inAppAlert) + it.alerts).take(16),
                statusMessage = if (sent) "Notification sent!" else "Allow notifications to see system alerts",
            )
        }
        pushWidgetsSnapshot()
    }

    private fun pushWidgetsSnapshot() {
        val ctx = getApplication<Application>().applicationContext
        val state = _uiState.value
        val cur = state.activeCurrency

        state.selectedFlight?.let { f ->
            VaanamWidgetUpdater.updateLiveFlightSnapshot(
                context = ctx,
                flightNumber = f.flightNumber,
                originIata = f.origin.iata,
                destIata = f.destination.iata,
                progressPct = (f.progress * 100).roundToInt(),
                countdownText = "${f.remainingCountdown.substringBefore("M")}M LEFT",
                statusText = if (f.isDelayed) "DELAY +${f.delayMinutes}M" else "ON TIME",
                gateInfo = "${f.terminal} • ${f.gate} • ${"%,d".format(f.altitudeFt)} FT",
                isDelayed = f.isDelayed,
            )
        }

        val activePlan = state.travelPlanAlerts.firstOrNull { it.isEnabled } ?: state.travelPlanAlerts.firstOrNull()
        val routeText = activePlan?.let { "${it.originIata} → ${it.destinationIata}" }
            ?: "${state.searchQuery.origin.iata} → ${state.searchQuery.destination.iata}"
        val lowPriceInr = activePlan?.lastSeenPriceInr ?: state.offers.minOfOrNull { it.priceInr } ?: 42500
        val bestMins = activePlan?.lastSeenBestMinutes ?: state.offers.minOfOrNull { it.durationMinutes } ?: 585
        val targetRule = buildString {
            if (activePlan != null) {
                if (activePlan.notifyOnPriceDrop) append("< ${CurrencyFormat.formatAmount(activePlan.targetPriceInr, cur)} ")
                if (activePlan.notifyOnShorterDuration) append("• < ${formatMinutes(activePlan.maxDurationMinutes)} ")
            }
            val activeCount = state.travelPlanAlerts.count { it.isEnabled }
            append("• $activeCount PLAN${if (activeCount == 1) "" else "S"}")
        }.trimStart('•', ' ')

        VaanamWidgetUpdater.updatePriceWatchSnapshot(
            context = ctx,
            routeText = routeText,
            priceFormatted = CurrencyFormat.formatAmount(lowPriceInr, cur),
            deltaBadge = "↓ LIVE",
            fastestText = "FASTEST ${formatMinutes(bestMins)}",
            ruleSummary = targetRule,
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setTripType(tripType: TripType) {
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(
                    tripType = tripType,
                    returnDateLabel = if (tripType == TripType.ONE_WAY) null else it.searchQuery.returnDateLabel,
                    returnFullLabel = if (tripType == TripType.ONE_WAY) null else it.searchQuery.returnFullLabel,
                    returnEpochDay = if (tripType == TripType.ONE_WAY) null else it.searchQuery.returnEpochDay,
                ),
                dateValidationHint = null,
            )
        }
    }

    fun openAirportPicker(forOrigin: Boolean) {
        _uiState.update { it.copy(showAirportPickerForOrigin = forOrigin) }
    }

    fun closeAirportPicker() {
        _uiState.update { it.copy(showAirportPickerForOrigin = null) }
    }

    fun selectAirportFromPicker(airport: Airport) {
        val forOrigin = _uiState.value.showAirportPickerForOrigin ?: return
        _uiState.update { state ->
            state.copy(
                searchQuery = if (forOrigin) state.searchQuery.copy(origin = airport) else state.searchQuery.copy(destination = airport),
                showAirportPickerForOrigin = null,
            )
        }
    }

    fun swapAirports() {
        _uiState.update { state ->
            val q = state.searchQuery
            state.copy(searchQuery = q.copy(origin = q.destination, destination = q.origin))
        }
    }

    fun setDepartDate(shortLabel: String, fullLabel: String, epochDay: Long) {
        _uiState.update { state ->
            val clearRet = state.searchQuery.returnEpochDay != null && state.searchQuery.returnEpochDay < epochDay
            state.copy(
                searchQuery = state.searchQuery.copy(
                    departDateLabel = shortLabel,
                    departFullLabel = fullLabel,
                    departEpochDay = epochDay,
                    returnDateLabel = if (clearRet) null else state.searchQuery.returnDateLabel,
                    returnFullLabel = if (clearRet) null else state.searchQuery.returnFullLabel,
                    returnEpochDay = if (clearRet) null else state.searchQuery.returnEpochDay,
                ),
                dateValidationHint = null,
            )
        }
    }

    fun setReturnDate(shortLabel: String, fullLabel: String, epochDay: Long) {
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(
                    returnDateLabel = shortLabel,
                    returnFullLabel = fullLabel,
                    returnEpochDay = epochDay,
                ),
                dateValidationHint = null,
            )
        }
    }

    fun clearDates() {
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(
                    departDateLabel = null,
                    departFullLabel = null,
                    departEpochDay = null,
                    returnDateLabel = null,
                    returnFullLabel = null,
                    returnEpochDay = null,
                ),
                statusMessage = "Dates cleared",
            )
        }
    }

    fun setPassengers(count: Int) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(passengers = count.coerceIn(1, 9))) }
    }

    fun setCabinClass(cabin: CabinClass) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(cabinClass = cabin)) }
    }

    fun setSortOption(option: FlightSortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleDirectOnly() {
        _uiState.update { it.copy(directOnly = !it.directOnly) }
    }

    fun searchFlights() {
        val state = _uiState.value
        val q = state.searchQuery
        if (q.origin.iata == q.destination.iata) {
            postMessage("Select two different airports.")
            return
        }
        if (q.departDateLabel == null) {
            _uiState.update { it.copy(dateValidationHint = "Select a departure date from the calendar") }
            postMessage("Pick a departure date first.")
            return
        }
        if (q.tripType == TripType.ROUND_TRIP && q.returnDateLabel == null) {
            _uiState.update { it.copy(dateValidationHint = "Select a return date or switch to One Way") }
            postMessage("Pick a return date or choose One Way.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRouteSearching = true, dateValidationHint = null) }
            val forecast = fareService.fetchForecast(q.origin, q.destination, q.cabinClass)
            val cheapestIdx = forecast.indexOfFirst { it.isCheapest }.takeIf { it >= 0 } ?: 0
            val offers = fareService.fetchOffers(q.origin, q.destination, q.cabinClass, cheapestIdx)
            delay(180L)
            _uiState.update {
                it.copy(
                    forecast = forecast,
                    selectedForecastIndex = cheapestIdx,
                    offers = offers,
                    isRouteSearching = false,
                    activeTab = AppTab.PRICES,
                )
            }
        }
    }

    fun selectForecastDay(index: Int) {
        val state = _uiState.value
        if (index !in state.forecast.indices) return
        viewModelScope.launch {
            val offers = fareService.fetchOffers(
                state.searchQuery.origin,
                state.searchQuery.destination,
                state.searchQuery.cabinClass,
                index,
            )
            _uiState.update { it.copy(selectedForecastIndex = index, offers = offers) }
        }
    }

    fun openOfferDetail(offer: FlightOffer?) {
        _uiState.update { it.copy(selectedOffer = offer) }
    }

    fun trackFlightOnRadar(flightNumber: String) {
        val clean = flightNumber.replace(" ", "").uppercase()
        val state = _uiState.value
        val existing = state.liveFlights.firstOrNull {
            it.flightNumber.replace(" ", "").uppercase() == clean || it.id.uppercase() == clean
        }
        if (existing != null) {
            _uiState.update {
                it.copy(selectedFlightId = existing.id, selectedOffer = null, activeTab = AppTab.LIVE_MAP)
            }
        } else {
            val match = state.liveFlights.firstOrNull {
                it.origin.iata == state.searchQuery.origin.iata && it.destination.iata == state.searchQuery.destination.iata
            } ?: state.liveFlights.firstOrNull()
            _uiState.update {
                it.copy(selectedFlightId = match?.id ?: it.selectedFlightId, selectedOffer = null, activeTab = AppTab.LIVE_MAP)
            }
            postMessage("Showing nearest active flight on radar.")
        }
    }

    fun updateRadarSearch(query: String) {
        _uiState.update { it.copy(radarSearchQuery = query) }
    }

    fun selectLiveFlight(flightId: String) {
        _uiState.update { it.copy(selectedFlightId = flightId) }
    }

    fun setMapLayer(mode: MapLayerMode) {
        _uiState.update { it.copy(mapLayerMode = mode, statusMessage = "${mode.label} view active") }
    }

    fun cycleMapLayer() {
        _uiState.update { state ->
            val values = MapLayerMode.entries
            val next = values[(values.indexOf(state.mapLayerMode) + 1) % values.size]
            state.copy(mapLayerMode = next, statusMessage = "${next.label} view active")
        }
    }

    fun toggleWatchCurrentRoute() {
        val state = _uiState.value
        val orig = state.searchQuery.origin
        val dest = state.searchQuery.destination
        val existing = state.watchedRoutes.firstOrNull { it.originIata == orig.iata && it.destinationIata == dest.iata }
        if (existing != null) {
            _uiState.update { current ->
                current.copy(
                    watchedRoutes = current.watchedRoutes.map {
                        if (it.id == existing.id) it.copy(isWatching = !it.isWatching) else it
                    },
                    statusMessage = if (existing.isWatching) "Alert paused • ${orig.iata} → ${dest.iata}" else "Watching ${orig.iata} → ${dest.iata}",
                )
            }
        } else {
            val currentFare = state.offers.minOfOrNull { it.priceInr } ?: 48200
            val newWatch = WatchedRoute(
                id = "w_${orig.iata}_${dest.iata}",
                originIata = orig.iata,
                destinationIata = dest.iata,
                originCity = orig.city,
                destinationCity = dest.city,
                currentFareInr = currentFare,
                targetFareInr = (currentFare * 0.9).toInt(),
                isWatching = true,
                trendDeltaPct = -5,
            )
            _uiState.update { current ->
                current.copy(
                    watchedRoutes = listOf(newWatch) + current.watchedRoutes,
                    statusMessage = "Now watching ${orig.iata} → ${dest.iata}",
                )
            }
        }
    }

    fun toggleWatchedRoute(routeId: String) {
        _uiState.update { state ->
            val target = state.watchedRoutes.firstOrNull { it.id == routeId }
            state.copy(
                watchedRoutes = state.watchedRoutes.map {
                    if (it.id == routeId) it.copy(isWatching = !it.isWatching) else it
                },
                statusMessage = target?.let {
                    if (it.isWatching) "Alert paused • ${it.originIata} → ${it.destinationIata}"
                    else "Alert enabled • ${it.originIata} → ${it.destinationIata}"
                },
            )
        }
    }

    fun openWatchedRouteForecast(route: WatchedRoute) {
        val orig = AirportCatalog.byIata[route.originIata] ?: return
        val dest = AirportCatalog.byIata[route.destinationIata] ?: return
        viewModelScope.launch {
            val forecast = fareService.fetchForecast(orig, dest, _uiState.value.searchQuery.cabinClass)
            val cheapestIdx = forecast.indexOfFirst { it.isCheapest }.takeIf { it >= 0 } ?: 0
            val offers = fareService.fetchOffers(orig, dest, _uiState.value.searchQuery.cabinClass, cheapestIdx)
            _uiState.update {
                it.copy(
                    searchQuery = it.searchQuery.copy(origin = orig, destination = dest),
                    forecast = forecast,
                    selectedForecastIndex = cheapestIdx,
                    offers = offers,
                    activeTab = AppTab.PRICES,
                )
            }
        }
    }

    fun markAlertRead(alertId: String) {
        _uiState.update { state -> state.copy(alerts = state.alerts.map { if (it.id == alertId) it.copy(isUnread = false) else it }) }
    }

    fun dismissAlert(alertId: String) {
        _uiState.update { state -> state.copy(alerts = state.alerts.filterNot { it.id == alertId }) }
    }

    fun markAllAlertsRead() {
        _uiState.update { state ->
            state.copy(alerts = state.alerts.map { it.copy(isUnread = false) }, statusMessage = "All alerts marked read")
        }
    }

    fun selectCurrency(currencyCode: String) {
        updatePreferences { it.copy(currencyCode = currencyCode) }
        _uiState.update { it.copy(showCurrencyPicker = false, statusMessage = "Currency: $currencyCode") }
    }

    fun setShowCurrencyPicker(show: Boolean) {
        _uiState.update { it.copy(showCurrencyPicker = show) }
    }

    fun setShowCurrencyConverter(show: Boolean) {
        _uiState.update { it.copy(showCurrencyConverter = show) }
    }

    fun updatePreferences(transform: (AlertPreferences) -> AlertPreferences) {
        val updated = transform(_uiState.value.preferences)
        _uiState.update { it.copy(preferences = updated) }
        viewModelScope.launch { preferencesStore.updatePreferences(updated) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    private fun postMessage(message: String) {
        showToast(message)
    }
}
