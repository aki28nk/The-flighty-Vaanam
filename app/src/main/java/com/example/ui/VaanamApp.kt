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
import com.example.ui.components.FlightOfferDetailSheet
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.LiveMapScreen
import com.example.ui.screens.PricesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.VaanamViewModel
import kotlinx.coroutines.delay

@Composable
fun VaanamApp(
    viewModel: VaanamViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Ensure system Back returns cleanly from secondary tabs to Search
    if (state.activeTab != AppTab.SEARCH) {
        BackHandler {
            viewModel.selectTab(AppTab.SEARCH)
        }
    }

    // Auto-dismiss ephemeral toast pill
    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2400L)
            viewModel.consumeStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Screen switcher with crisp iOS-style horizontal spring transitions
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
                    initialOffsetX = { fullWidth -> if (forward) fullWidth / 6 else -fullWidth / 6 },
                ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                    .togetherWith(
                        slideOutHorizontally(
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                            targetOffsetX = { fullWidth -> if (forward) -fullWidth / 8 else fullWidth / 8 },
                        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                    )
            },
            label = "vaanam_tab_transition",
        ) { tab ->
            when (tab) {
                AppTab.SEARCH -> SearchScreen(
                    state = state,
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                    onTripTypeChange = viewModel::setTripType,
                    onOriginChange = viewModel::onOriginInputChange,
                    onDestinationChange = viewModel::onDestinationInputChange,
                    onOriginFocused = viewModel::setOriginFocused,
                    onDestinationFocused = viewModel::setDestinationFocused,
                    onSelectOrigin = viewModel::selectOriginAirport,
                    onSelectDestination = viewModel::selectDestinationAirport,
                    onSwapAirports = viewModel::swapAirports,
                    onDepartDateChange = viewModel::setDepartDate,
                    onReturnDateChange = viewModel::setReturnDate,
                    onPassengersChange = viewModel::setPassengers,
                    onCabinChange = viewModel::setCabinClass,
                    onSearchFlights = viewModel::searchFlights,
                )

                AppTab.PRICES -> PricesScreen(
                    state = state,
                    onSelectForecastDay = viewModel::selectForecastDay,
                    onOfferClick = viewModel::openOfferDetail,
                    onToggleCurrency = viewModel::toggleCurrency,
                    onToggleWatchRoute = viewModel::toggleWatchCurrentRoute,
                    onEditSearch = { viewModel.selectTab(AppTab.SEARCH) },
                )

                AppTab.LIVE_MAP -> LiveMapScreen(
                    state = state,
                    onSearchChange = viewModel::updateRadarSearch,
                    onSelectFlight = viewModel::selectLiveFlight,
                    onCycleLayer = viewModel::cycleMapLayer,
                    onOpenAlertsForFlight = { viewModel.selectTab(AppTab.ALERTS) },
                )

                AppTab.ALERTS -> AlertsScreen(
                    state = state,
                    onTrackLiveFlight = viewModel::trackFlightOnRadar,
                    onMarkAlertRead = viewModel::markAlertRead,
                    onDismissAlert = viewModel::dismissAlert,
                    onMarkAllRead = viewModel::markAllAlertsRead,
                    onToggleWatchedRoute = viewModel::toggleWatchedRoute,
                    onOpenWatchedForecast = viewModel::openWatchedRouteForecast,
                    onUpdatePreferences = viewModel::updatePreferences,
                )
            }
        }

        // Ephemeral top status feedback pill
        AnimatedVisibility(
            visible = state.statusMessage != null,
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

        // Single Compact Floating Frosted-Glass Bottom Navigation Pill
        FloatingGlassNavBar(
            activeTab = state.activeTab,
            unreadAlertsCount = state.unreadAlertsCount,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 520.dp),
        )
    }

    // Settings Bottom Sheet
    if (state.showSettingsSheet) {
        SettingsBottomSheet(
            preferences = state.preferences,
            dataSourceStatus = state.dataSourceStatus,
            onUpdatePreferences = viewModel::updatePreferences,
            onDismiss = { viewModel.setShowSettingsSheet(false) },
        )
    }

    // Flight Offer Detail Bottom Sheet
    state.selectedOffer?.let { offer ->
        FlightOfferDetailSheet(
            offer = offer,
            currency = state.preferences.currency,
            onTrackLive = { viewModel.trackFlightOnRadar(offer.flightNumber) },
            onWatchRoute = viewModel::toggleWatchCurrentRoute,
            onDismiss = { viewModel.openOfferDetail(null) },
        )
    }
}
