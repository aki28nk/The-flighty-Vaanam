package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.model.TripToolsTab
import com.example.data.repository.AirportCatalog
import com.example.ui.components.AppUpdateSheet
import com.example.ui.components.CountryAirportPickerSheet
import com.example.ui.components.CurrencyConverterSheet
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.components.FlightOfferDetailSheet
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.InAppNotificationBanner
import com.example.ui.components.TravelPlanAlertSheet
import com.example.ui.components.WidgetsQuickSheet
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.LaunchScreen
import com.example.ui.screens.LiveMapScreen
import com.example.ui.screens.PricesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TripToolsScreen
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.VaanamViewModel
import kotlinx.coroutines.delay

@Composable
fun VaanamApp(
    initialOpenTab: String? = null,
    initialFlightNumber: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    viewModel: VaanamViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialOpenTab, initialFlightNumber) {
        if (initialOpenTab != null || initialFlightNumber != null) {
            viewModel.dismissLaunchScreen()
            viewModel.openFromDeepLink(initialOpenTab, initialFlightNumber)
            onDeepLinkConsumed()
        }
    }

    if (state.activeTab != AppTab.SEARCH && !state.showLaunchScreen) {
        BackHandler { viewModel.selectTab(AppTab.SEARCH) }
    }

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2400L)
            viewModel.consumeStatusMessage()
        }
    }

    LaunchedEffect(state.inAppPushBanner?.id) {
        if (state.inAppPushBanner != null) {
            delay(4800L)
            viewModel.dismissInAppPushBanner()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedContent(
            targetState = state.activeTab,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (state.activeTab == AppTab.LIVE_MAP) Modifier
                    else Modifier.widthIn(max = 680.dp)
                ),
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                (slideInHorizontally(
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetX = { fullWidth -> if (forward) fullWidth / 5 else -fullWidth / 5 },
                ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                    .togetherWith(
                        slideOutHorizontally(
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                            targetOffsetX = { fullWidth -> if (forward) -fullWidth / 8 else fullWidth / 8 },
                        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                    )
            },
            label = "vaanamgo_tab_transition",
        ) { tab ->
            when (tab) {
                AppTab.SEARCH -> SearchScreen(
                    state = state,
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                    onOpenWidgets = { viewModel.setShowWidgetsSheet(true) },
                    onOpenAppUpdateSheet = { viewModel.setShowAppUpdateSheet(true) },
                    onOneClickUpdate = { viewModel.setShowAppUpdateSheet(show = true, autoStart = true) },
                    onOpenTripTools = { viewModel.openTripTools(TripToolsTab.CALC) },
                    onOpenCurrencyConverter = { viewModel.setShowCurrencyConverter(true) },
                    onOpenAirportPicker = viewModel::openAirportPicker,
                    onTripTypeChange = viewModel::setTripType,
                    onSwapAirports = viewModel::swapAirports,
                    onDepartDateChange = viewModel::setDepartDate,
                    onReturnDateChange = viewModel::setReturnDate,
                    onClearDates = viewModel::clearDates,
                    onPassengersChange = viewModel::setPassengers,
                    onCabinChange = viewModel::setCabinClass,
                    onSearchFlights = viewModel::searchFlights,
                )

                AppTab.PRICES -> PricesScreen(
                    state = state,
                    onSelectForecastDay = viewModel::selectForecastDay,
                    onSortOptionChange = viewModel::setSortOption,
                    onToggleDirectOnly = viewModel::toggleDirectOnly,
                    onOfferClick = viewModel::openOfferDetail,
                    onOpenCurrencyConverter = { viewModel.setShowCurrencyConverter(true) },
                    onToggleWatchRoute = viewModel::toggleWatchCurrentRoute,
                    onConfigureTravelPlanAlert = viewModel::openTravelPlanAlertForCurrentRoute,
                    onEditSearch = { viewModel.selectTab(AppTab.SEARCH) },
                )

                AppTab.LIVE_MAP -> LiveMapScreen(
                    state = state,
                    onSearchChange = viewModel::updateRadarSearch,
                    onSelectFlight = viewModel::selectLiveFlight,
                    onRefreshFlights = viewModel::refreshLiveFlightsNow,
                    onSetMapLayer = viewModel::setMapLayer,
                    onCycleLayer = viewModel::cycleMapLayer,
                    onOpenAlertsForFlight = { viewModel.selectTab(AppTab.ALERTS) },
                )

                AppTab.ALERTS -> AlertsScreen(
                    state = state,
                    onMarkAlertRead = viewModel::markAlertRead,
                    onDismissAlert = viewModel::dismissAlert,
                    onMarkAllRead = viewModel::markAllAlertsRead,
                    onRefreshAlerts = viewModel::refreshAlertsFeedNow,
                    onAddTravelPlanAlert = viewModel::openTravelPlanAlertForCurrentRoute,
                    onEditTravelPlanAlert = viewModel::editTravelPlanAlert,
                    onToggleTravelPlanAlert = viewModel::toggleTravelPlanAlert,
                    onNotificationPermissionResult = viewModel::onNotificationPermissionChanged,
                    onOpenAppUpdateSheet = { viewModel.setShowAppUpdateSheet(true) },
                    onUpdatePreferences = viewModel::updatePreferences,
                    onStatusToast = viewModel::showToast,
                )
            }
        }

        // Heads-up In-App Push Notification Banner (App Updates, Price Drops, Faster Flights)
        AnimatedVisibility(
            visible = state.inAppPushBanner != null && !state.showLaunchScreen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .widthIn(max = 560.dp)
                .padding(top = 12.dp, start = 14.dp, end = 14.dp),
        ) {
            state.inAppPushBanner?.let { banner ->
                InAppNotificationBanner(
                    banner = banner,
                    onActionClick = {
                        viewModel.dismissInAppPushBanner()
                        val url = banner.actionUrl
                        if (banner.openUpdateSheet) {
                            viewModel.setShowAppUpdateSheet(true)
                        } else if (url != null) {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(url),
                                    )
                                )
                            }
                        } else if (banner.targetTab != null) {
                            viewModel.selectTab(banner.targetTab)
                        }
                    },
                    onDismiss = viewModel::dismissInAppPushBanner,
                )
            }
        }

        // Ephemeral top status feedback pill
        AnimatedVisibility(
            visible = state.statusMessage != null && state.inAppPushBanner == null && !state.showLaunchScreen,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp, start = 20.dp, end = 20.dp),
        ) {
            state.statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CrispWhite,
                    border = BorderStroke(1.dp, AmoledBlack),
                    shadowElevation = 8.dp,
                ) {
                    Text(
                        text = msg.uppercase(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = AmoledBlack,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }
            }
        }

        if (!state.showLaunchScreen && !state.showSettingsSheet && state.tripToolsTab == null) {
            FloatingGlassNavBar(
                activeTab = state.activeTab,
                unreadAlertsCount = state.unreadAlertsCount,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 520.dp),
            )
        }

        // Dedicated full-screen Settings Page
        AnimatedVisibility(
            visible = state.showSettingsSheet && !state.showLaunchScreen,
            enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(),
        ) {
            SettingsScreen(
                state = state,
                onBack = { viewModel.setShowSettingsSheet(false) },
                onOpenCurrencyPicker = {
                    viewModel.setShowCurrencyPicker(true)
                },
                onOpenTripTools = { tab ->
                    viewModel.openTripTools(tab)
                },
                onCheckGitHubSync = { viewModel.checkGitHubReleaseSync(manualTrigger = true) },
                onOpenAppUpdateSheet = { viewModel.setShowAppUpdateSheet(true) },
                onNotificationPermissionResult = viewModel::onNotificationPermissionChanged,
                onUpdatePreferences = viewModel::updatePreferences,
                onStatusToast = viewModel::showToast,
            )
        }

        // Dedicated full-screen Trip Tools Page (Convert / Calc / Notes & Budget)
        AnimatedVisibility(
            visible = state.tripToolsTab != null && !state.showLaunchScreen,
            enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut(),
        ) {
            val startTab = state.tripToolsTab ?: TripToolsTab.CONVERT
            TripToolsScreen(
                state = state,
                initialTab = startTab,
                onBack = viewModel::closeTripTools,
                onRefreshRates = viewModel::syncLiveExchangeRates,
                onApplyAppCurrency = viewModel::selectCurrency,
                onAddExpense = viewModel::addTripExpense,
                onDeleteExpense = viewModel::deleteTripExpense,
                onUpdateNote = viewModel::updateTripNote,
                onUpdateBudget = viewModel::updateTripBudget,
                onStatusToast = viewModel::showToast,
            )
        }

        // Minimalist AMOLED Launch Screen with motto & feature summary
        AnimatedVisibility(
            visible = state.showLaunchScreen,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)),
        ) {
            LaunchScreen(
                countriesCount = AirportCatalog.countries.size,
                currenciesCount = state.currencies.size,
                liveFlightsCount = state.liveFlights.size.coerceAtLeast(18),
                onContinue = viewModel::dismissLaunchScreen,
            )
        }
    }

    // Searchable Country -> Airport Bottom Sheet
    state.showAirportPickerForOrigin?.let { forOrigin ->
        CountryAirportPickerSheet(
            title = if (forOrigin) "DEPARTURE AIRPORT" else "ARRIVAL AIRPORT",
            selectedAirport = if (forOrigin) state.searchQuery.origin else state.searchQuery.destination,
            onSelectAirport = viewModel::selectAirportFromPicker,
            onDismiss = viewModel::closeAirportPicker,
        )
    }

    // Interactive All-World Currency Converter Sheet
    if (state.showCurrencyConverter) {
        CurrencyConverterSheet(
            currencies = state.currencies,
            initialFromCode = state.activeCurrency.code,
            isLiveFxSynced = state.isLiveFxSynced,
            onRefreshRates = viewModel::syncLiveExchangeRates,
            onApplyAppCurrency = { code ->
                viewModel.selectCurrency(code)
                viewModel.setShowCurrencyConverter(false)
            },
            onDismiss = { viewModel.setShowCurrencyConverter(false) },
        )
    }

    // Searchable All-Currencies Picker Sheet
    if (state.showCurrencyPicker) {
        CurrencyPickerSheet(
            currencies = state.currencies,
            selectedCode = state.activeCurrency.code,
            isLiveFxSynced = state.isLiveFxSynced,
            onSelect = viewModel::selectCurrency,
            onRefreshRates = viewModel::syncLiveExchangeRates,
            onDismiss = { viewModel.setShowCurrencyPicker(false) },
        )
    }

    // Travel Plan Alert Rule Sheet (Cheaper Price & Shorter Flight Hours)
    state.editingTravelPlanAlert?.let { draft ->
        val isExisting = state.travelPlanAlerts.any { it.id == draft.id }
        TravelPlanAlertSheet(
            draft = draft,
            currency = state.activeCurrency,
            onSave = viewModel::saveTravelPlanAlert,
            onTestNotification = viewModel::triggerTestNotification,
            onDelete = if (isExisting) viewModel::deleteTravelPlanAlert else null,
            onDismiss = viewModel::dismissTravelPlanAlertSheet,
        )
    }

    // Quick-Access Home Screen Widgets Sheet
    if (state.showWidgetsSheet) {
        WidgetsQuickSheet(
            state = state,
            onStatusToast = viewModel::showToast,
            onDismiss = { viewModel.setShowWidgetsSheet(false) },
        )
    }

    // In-App Update Details Sheet (aki28nk/The-flighty-Vaanam)
    if (state.showAppUpdateSheet) {
        AppUpdateSheet(
            gitHubSync = state.gitHubSync,
            autoStartUpdate = state.autoStartAppUpdate,
            onAutoStartConsumed = viewModel::consumeAutoStartAppUpdate,
            onCheckUpdates = { viewModel.checkGitHubReleaseSync(manualTrigger = true) },
            onDismiss = { viewModel.setShowAppUpdateSheet(false) },
        )
    }

    // Flight Offer Detail Bottom Sheet with Trusted Booking Handoff
    state.selectedOffer?.let { offer ->
        FlightOfferDetailSheet(
            offer = offer,
            searchQuery = state.searchQuery,
            currency = state.activeCurrency,
            forecast = state.forecast,
            allOffers = state.offers,
            livePriceInsights = state.livePriceInsights,
            isLiveFareData = state.isLiveFareData,
            onTrackLive = { viewModel.trackFlightOnRadar(offer.flightNumber) },
            onWatchRoute = viewModel::toggleWatchCurrentRoute,
            onAddToExpenses = { viewModel.addOfferToExpenses(offer) },
            onStatusToast = viewModel::showToast,
            onDismiss = { viewModel.openOfferDetail(null) },
        )
    }
}
