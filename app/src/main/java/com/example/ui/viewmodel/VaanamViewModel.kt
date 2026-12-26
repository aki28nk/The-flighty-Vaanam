package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.AirportGeocodingService
import com.example.data.api.ApiConfig
import com.example.data.api.DefaultFareForecastService
import com.example.data.api.DefaultFlightPositionService
import com.example.data.api.FareForecastService
import com.example.data.api.FlightPositionService
import com.example.data.api.GitHubReleaseService
import com.example.data.api.LocalAirportGeocodingService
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
import com.example.data.model.GitHubSyncState
import com.example.data.model.GitHubSyncStatus
import com.example.data.model.LiveFlight
import com.example.data.model.LocationState
import com.example.data.model.MapLayerMode
import com.example.data.model.NearbyFlightInfo
import com.example.data.model.SearchQuery
import com.example.data.model.TripType
import com.example.data.model.WatchedRoute
import com.example.data.repository.AirportCatalog
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.MockFlightData
import com.example.data.repository.PreferencesStore
import com.example.util.CurrencyFormat
import com.example.util.FlightMath
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Immutable
data class VaanamUiState(
    val activeTab: AppTab = AppTab.SEARCH,
    val searchQuery: SearchQuery = SearchQuery(
        origin = AirportCatalog.defaultOrigin,
        destination = AirportCatalog.defaultDestination,
    ),
    val forecast: List<FarePoint> = emptyList(),
    val selectedForecastIndex: Int = 6,
    val offers: List<FlightOffer> = emptyList(),
    val selectedOffer: FlightOffer? = null,
    val livePriceTickOffset: Int = 0,
    val currencies: List<CurrencyOption> = CurrencyRepository.buildCurrencyList(),
    val isLiveFxSynced: Boolean = false,
    val liveFlights: List<LiveFlight> = emptyList(),
    val selectedFlightId: String = "AI129",
    val radarSearchQuery: String = "",
    val mapLayerMode: MapLayerMode = MapLayerMode.STANDARD,
    val alerts: List<FlightAlert> = emptyList(),
    val watchedRoutes: List<WatchedRoute> = emptyList(),
    val preferences: AlertPreferences = AlertPreferences(),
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
    val showAirportPickerForOrigin: Boolean? = null, // true=origin, false=dest, null=closed
    val statusMessage: String? = null,
    val isRouteSearching: Boolean = false,
    val dateValidationHint: String? = null,
) {
    val activeCurrency: CurrencyOption
        get() = currencies.firstOrNull { it.code == preferences.currencyCode }
            ?: currencies.firstOrNull { it.code == "INR" }
            ?: CurrencyOption("INR", "Indian Rupee", "₹", 1.0)

    val usdRateFromInr: Double
        get() = currencies.firstOrNull { it.code == "USD" }?.rateFromInr ?: 0.01195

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
    private val geocodingService: AirportGeocodingService = LocalAirportGeocodingService()
    private val preferencesStore = PreferencesStore(application.applicationContext)

    private val _uiState = MutableStateFlow(VaanamUiState())
    val uiState: StateFlow<VaanamUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        loadInitialData()
        syncLiveExchangeRates()
        checkGitHubReleaseSync()
        startLiveTelemetryTicker()
        startLiveFarePulseTicker()
    }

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
            val nearby = computeNearbyFlights(liveFlights, state.locationState.latitude, state.locationState.longitude)
            val availability = MockFlightData.buildDepartureAvailability(nearest)
            _uiState.update {
                it.copy(
                    forecast = forecast,
                    selectedForecastIndex = cheapestIdx,
                    offers = offers,
                    liveFlights = liveFlights,
                    selectedFlightId = liveFlights.firstOrNull()?.id ?: "AI129",
                    alerts = MockFlightData.initialAlerts(),
                    watchedRoutes = MockFlightData.initialWatchedRoutes(),
                    nearbyFlights = nearby,
                    departureAvailability = availability,
                )
            }
        }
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

    fun checkGitHubReleaseSync() {
        viewModelScope.launch {
            _uiState.update { it.copy(gitHubSync = it.gitHubSync.copy(state = GitHubSyncState.CHECKING)) }
            val result = GitHubReleaseService.checkLatestRelease()
            _uiState.update { it.copy(gitHubSync = result) }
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
                val nearby = computeNearbyFlights(_uiState.value.liveFlights, bestLoc.latitude, bestLoc.longitude)
                val availability = MockFlightData.buildDepartureAvailability(nearest)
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
                        nearbyFlights = nearby,
                        departureAvailability = availability,
                        statusMessage = "Location locked: ${nearest.city} (${nearest.iata})",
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

    private fun startLiveTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                delay(2200L)
                val state = _uiState.value
                if (!state.preferences.autoRefreshRadar || state.liveFlights.isEmpty()) continue
                _uiState.update { current ->
                    val updated = current.liveFlights.map { flight ->
                        val step = if (flight.isDelayed) 0.0012f else 0.0021f
                        val nextProgress = if (flight.progress + step >= 0.94f) 0.14f else flight.progress + step
                        val pos = FlightMath.interpolate(
                            flight.origin.latitude, flight.origin.longitude,
                            flight.destination.latitude, flight.destination.longitude,
                            nextProgress,
                        )
                        val brng = FlightMath.bearingDeg(pos.first, pos.second, flight.destination.latitude, flight.destination.longitude)
                        val totalMins = when (flight.id) {
                            "AI129" -> 615
                            "BA036" -> 620
                            "LH759" -> 510
                            "QF002" -> 470
                            "JL005" -> 760
                            "VS003" -> 475
                            "TK717" -> 420
                            "SQ527" -> 255
                            else -> 240
                        }
                        flight.copy(
                            progress = nextProgress,
                            headingDeg = brng,
                            etaText = FlightMath.formatDurationFromProgress(totalMins, nextProgress),
                            remainingCountdown = FlightMath.formatCountdownUpper(totalMins, nextProgress),
                        )
                    }
                    current.copy(
                        liveFlights = updated,
                        nearbyFlights = computeNearbyFlights(
                            updated,
                            current.locationState.latitude,
                            current.locationState.longitude,
                        ),
                    )
                }
            }
        }
    }

    // Subtle live fare pulse so displayed prices reflect active market monitoring
    private fun startLiveFarePulseTicker() {
        viewModelScope.launch {
            while (true) {
                delay(7000L)
                _uiState.update { current ->
                    val delta = Random.nextInt(-250, 260)
                    current.copy(livePriceTickOffset = delta)
                }
            }
        }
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
                searchQuery = if (forOrigin) {
                    state.searchQuery.copy(origin = airport)
                } else {
                    state.searchQuery.copy(destination = airport)
                },
                showAirportPickerForOrigin = null,
            )
        }
    }

    fun swapAirports() {
        _uiState.update { state ->
            val q = state.searchQuery
            state.copy(
                searchQuery = q.copy(origin = q.destination, destination = q.origin),
            )
        }
    }

    fun setDepartDate(shortLabel: String, fullLabel: String) {
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(departDateLabel = shortLabel, departFullLabel = fullLabel),
                dateValidationHint = null,
            )
        }
    }

    fun setReturnDate(shortLabel: String, fullLabel: String) {
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(returnDateLabel = shortLabel, returnFullLabel = fullLabel),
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
                    returnDateLabel = null,
                    returnFullLabel = null,
                ),
                statusMessage = "Dates cleared for manual selection",
            )
        }
    }

    fun setPassengers(count: Int) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(passengers = count.coerceIn(1, 9))) }
    }

    fun setCabinClass(cabin: CabinClass) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(cabinClass = cabin)) }
    }

    fun searchFlights() {
        val state = _uiState.value
        val q = state.searchQuery
        if (q.origin.iata == q.destination.iata) {
            postMessage("Select two different airports.")
            return
        }
        if (q.departDateLabel == null) {
            _uiState.update { it.copy(dateValidationHint = "Select a departure date first") }
            postMessage("Pick a departure date to search fares.")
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
                it.copy(
                    selectedFlightId = match?.id ?: it.selectedFlightId,
                    selectedOffer = null,
                    activeTab = AppTab.LIVE_MAP,
                )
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

    fun cycleMapLayer() {
        _uiState.update { state ->
            val values = MapLayerMode.entries
            val next = values[(values.indexOf(state.mapLayerMode) + 1) % values.size]
            state.copy(mapLayerMode = next, statusMessage = "Map layer: ${next.label}")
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
            val currentFare = state.offers.minOfOrNull { it.priceInr } ?: state.forecast.minOfOrNull { it.priceInr } ?: 48200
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
            val newAlert = FlightAlert(
                id = "al_${System.currentTimeMillis()}",
                kind = AlertKind.LOWEST_FARE,
                routeTitle = "${orig.iata} → ${dest.iata}",
                headline = "Price watch enabled • ${CurrencyFormat.formatAmount(currentFare, state.activeCurrency)}",
                detail = "Monitoring ${orig.city} to ${dest.city} for drops below target.",
                timeAgo = "Just now",
                badgeValue = "ON",
                originIata = orig.iata,
                destinationIata = dest.iata,
                isUnread = true,
            )
            _uiState.update { current ->
                current.copy(
                    watchedRoutes = listOf(newWatch) + current.watchedRoutes,
                    alerts = listOf(newAlert) + current.alerts,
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
        _uiState.update { state ->
            state.copy(alerts = state.alerts.map { if (it.id == alertId) it.copy(isUnread = false) else it })
        }
    }

    fun dismissAlert(alertId: String) {
        _uiState.update { state ->
            state.copy(alerts = state.alerts.filterNot { it.id == alertId })
        }
    }

    fun markAllAlertsRead() {
        _uiState.update { state ->
            state.copy(
                alerts = state.alerts.map { it.copy(isUnread = false) },
                statusMessage = "All alerts marked read",
            )
        }
    }

    fun selectCurrency(currencyCode: String) {
        updatePreferences { it.copy(currencyCode = currencyCode) }
        _uiState.update {
            it.copy(
                showCurrencyPicker = false,
                statusMessage = "Currency switched to $currencyCode",
            )
        }
    }

    fun setShowCurrencyPicker(show: Boolean) {
        _uiState.update { it.copy(showCurrencyPicker = show) }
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

    private fun postMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }
}
