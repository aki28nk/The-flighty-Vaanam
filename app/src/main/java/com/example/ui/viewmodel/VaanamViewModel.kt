package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.AirportGeocodingService
import com.example.data.api.ApiConfig
import com.example.data.api.DefaultFareForecastService
import com.example.data.api.DefaultFlightPositionService
import com.example.data.api.FareForecastService
import com.example.data.api.FlightPositionService
import com.example.data.api.LocalAirportGeocodingService
import com.example.data.model.Airport
import com.example.data.model.AlertKind
import com.example.data.model.AlertPreferences
import com.example.data.model.AppTab
import com.example.data.model.CabinClass
import com.example.data.model.CurrencyUnit
import com.example.data.model.DataSourceStatus
import com.example.data.model.FarePoint
import com.example.data.model.FlightAlert
import com.example.data.model.FlightOffer
import com.example.data.model.LiveFlight
import com.example.data.model.MapLayerMode
import com.example.data.model.SearchQuery
import com.example.data.model.TripType
import com.example.data.model.WatchedRoute
import com.example.data.repository.AirportCatalog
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

@Immutable
data class VaanamUiState(
    val activeTab: AppTab = AppTab.SEARCH,
    val searchQuery: SearchQuery = SearchQuery(
        origin = AirportCatalog.defaultOrigin,
        destination = AirportCatalog.defaultDestination,
    ),
    val originSuggestions: List<Airport> = emptyList(),
    val destinationSuggestions: List<Airport> = emptyList(),
    val isOriginFocused: Boolean = false,
    val isDestinationFocused: Boolean = false,
    val forecast: List<FarePoint> = emptyList(),
    val selectedForecastIndex: Int = 6,
    val offers: List<FlightOffer> = emptyList(),
    val selectedOffer: FlightOffer? = null,
    val liveFlights: List<LiveFlight> = emptyList(),
    val selectedFlightId: String = "AI129",
    val radarSearchQuery: String = "",
    val mapLayerMode: MapLayerMode = MapLayerMode.STANDARD,
    val alerts: List<FlightAlert> = emptyList(),
    val watchedRoutes: List<WatchedRoute> = emptyList(),
    val preferences: AlertPreferences = AlertPreferences(),
    val dataSourceStatus: DataSourceStatus = ApiConfig.currentStatus(),
    val showSettingsSheet: Boolean = false,
    val statusMessage: String? = null,
    val isRouteSearching: Boolean = false,
) {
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
                    f.destination.city.lowercase().contains(q)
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
        startLiveTelemetryTicker()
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
            _uiState.update {
                it.copy(
                    forecast = forecast,
                    selectedForecastIndex = cheapestIdx,
                    offers = offers,
                    liveFlights = liveFlights,
                    selectedFlightId = liveFlights.firstOrNull()?.id ?: "AI129",
                    alerts = MockFlightData.initialAlerts(),
                    watchedRoutes = MockFlightData.initialWatchedRoutes(),
                )
            }
        }
    }

    private fun startLiveTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                delay(2500L)
                val state = _uiState.value
                if (!state.preferences.autoRefreshRadar || state.liveFlights.isEmpty()) continue
                _uiState.update { current ->
                    val updated = current.liveFlights.map { flight ->
                        val step = if (flight.isDelayed) 0.0007f else 0.0012f
                        val nextProgress = if (flight.progress + step >= 0.94f) 0.16f else flight.progress + step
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
                    current.copy(liveFlights = updated)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(activeTab = tab, isOriginFocused = false, isDestinationFocused = false)
        }
    }

    fun setTripType(tripType: TripType) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(tripType = tripType)) }
    }

    fun onOriginInputChange(text: String) {
        val resolved = geocodingService.resolveNearestAirport(text)
        val suggestions = geocodingService.searchAirports(text, 5)
        _uiState.update { state ->
            state.copy(
                searchQuery = state.searchQuery.copy(
                    originInput = text,
                    origin = resolved ?: state.searchQuery.origin,
                ),
                originSuggestions = suggestions,
                isOriginFocused = true,
                isDestinationFocused = false,
            )
        }
    }

    fun onDestinationInputChange(text: String) {
        val resolved = geocodingService.resolveNearestAirport(text)
        val suggestions = geocodingService.searchAirports(text, 5)
        _uiState.update { state ->
            state.copy(
                searchQuery = state.searchQuery.copy(
                    destinationInput = text,
                    destination = resolved ?: state.searchQuery.destination,
                ),
                destinationSuggestions = suggestions,
                isDestinationFocused = true,
                isOriginFocused = false,
            )
        }
    }

    fun setOriginFocused(focused: Boolean) {
        _uiState.update {
            it.copy(
                isOriginFocused = focused,
                isDestinationFocused = if (focused) false else it.isDestinationFocused,
                originSuggestions = if (focused) geocodingService.searchAirports(it.searchQuery.originInput, 5) else emptyList(),
            )
        }
    }

    fun setDestinationFocused(focused: Boolean) {
        _uiState.update {
            it.copy(
                isDestinationFocused = focused,
                isOriginFocused = if (focused) false else it.isOriginFocused,
                destinationSuggestions = if (focused) geocodingService.searchAirports(it.searchQuery.destinationInput, 5) else emptyList(),
            )
        }
    }

    fun clearAirportFocus() {
        _uiState.update { it.copy(isOriginFocused = false, isDestinationFocused = false) }
    }

    fun selectOriginAirport(airport: Airport) {
        _uiState.update { state ->
            state.copy(
                searchQuery = state.searchQuery.copy(
                    origin = airport,
                    originInput = "${airport.city}, ${airport.country}",
                ),
                isOriginFocused = false,
                originSuggestions = emptyList(),
            )
        }
    }

    fun selectDestinationAirport(airport: Airport) {
        _uiState.update { state ->
            state.copy(
                searchQuery = state.searchQuery.copy(
                    destination = airport,
                    destinationInput = "${airport.city}, ${airport.country}",
                ),
                isDestinationFocused = false,
                destinationSuggestions = emptyList(),
            )
        }
    }

    fun swapAirports() {
        _uiState.update { state ->
            val q = state.searchQuery
            state.copy(
                searchQuery = q.copy(
                    origin = q.destination,
                    destination = q.origin,
                    originInput = q.destinationInput,
                    destinationInput = q.originInput,
                ),
                isOriginFocused = false,
                isDestinationFocused = false,
            )
        }
    }

    fun setDepartDate(shortLabel: String, fullLabel: String) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(departDateLabel = shortLabel, departFullLabel = fullLabel)) }
    }

    fun setReturnDate(shortLabel: String, fullLabel: String) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(returnDateLabel = shortLabel, returnFullLabel = fullLabel)) }
    }

    fun setPassengers(count: Int) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(passengers = count.coerceIn(1, 9))) }
    }

    fun setCabinClass(cabin: CabinClass) {
        _uiState.update { it.copy(searchQuery = it.searchQuery.copy(cabinClass = cabin)) }
    }

    fun searchFlights() {
        val state = _uiState.value
        if (state.searchQuery.origin.iata == state.searchQuery.destination.iata) {
            postMessage("Choose two different airports to search fares.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRouteSearching = true, isOriginFocused = false, isDestinationFocused = false) }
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
                    statusMessage = if (existing.isWatching) "Price alert paused for ${orig.iata} → ${dest.iata}" else "Watching ${orig.iata} → ${dest.iata}",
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
                headline = "Price watch enabled • ${CurrencyFormat.format(currentFare, state.preferences.currency)}",
                detail = "We will notify you when ${orig.city} to ${dest.city} drops below your target fare.",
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
        _uiState.update {
            it.copy(
                searchQuery = it.searchQuery.copy(
                    origin = orig,
                    destination = dest,
                    originInput = "${orig.city}, ${orig.country}",
                    destinationInput = "${dest.city}, ${dest.country}",
                )
            )
        }
        searchFlights()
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

    fun updatePreferences(transform: (AlertPreferences) -> AlertPreferences) {
        val updated = transform(_uiState.value.preferences)
        _uiState.update { it.copy(preferences = updated) }
        viewModelScope.launch { preferencesStore.updatePreferences(updated) }
    }

    fun toggleCurrency() {
        updatePreferences { prefs ->
            prefs.copy(currency = if (prefs.currency == CurrencyUnit.INR) CurrencyUnit.USD else CurrencyUnit.INR)
        }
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
