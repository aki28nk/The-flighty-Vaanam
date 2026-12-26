package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import com.example.data.model.SearchQuery
import com.example.util.BookingHandoffHelper
import com.example.util.rememberVaanamHaptics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Airport
import com.example.data.model.AlertPreferences
import com.example.data.model.CabinClass
import com.example.data.model.CountryGroup
import com.example.data.model.CurrencyOption
import com.example.data.model.DataSourceStatus
import com.example.data.model.FarePoint
import com.example.data.model.FlightOffer
import com.example.data.model.GitHubSyncState
import com.example.data.model.GitHubSyncStatus
import com.example.data.repository.AirportCatalog
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusDelay
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceMatte
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextTertiary
import com.example.util.CurrencyFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryAirportPickerSheet(
    title: String,
    selectedAirport: Airport,
    onSelectAirport: (Airport) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf<CountryGroup?>(null) }

    val matchingCountries = remember(searchText) {
        AirportCatalog.searchCountries(searchText)
    }
    val directAirportMatches = remember(searchText) {
        if (searchText.trim().length >= 2) AirportCatalog.search(searchText, 8) else emptyList()
    }
    val airportsInSelectedCountry = remember(selectedCountry, searchText) {
        val c = selectedCountry ?: return@remember emptyList()
        val all = AirportCatalog.airportsInCountry(c.isoCode)
        val q = searchText.trim().lowercase()
        if (q.isEmpty()) all
        else all.filter {
            it.city.lowercase().contains(q) ||
                it.iata.lowercase().contains(q) ||
                it.name.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header with back arrow when inside a country
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedCountry != null) {
                        IconButton(
                            onClick = {
                                selectedCountry = null
                                searchText = ""
                            },
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to countries",
                                tint = CrispWhite,
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = TextTertiary,
                        )
                        Text(
                            text = selectedCountry?.let { "${it.flagEmoji} ${it.name}" } ?: "Select Country & Airport",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                }
            }

            // Search box
            SearchFieldBox(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = if (selectedCountry == null) "Search country, city, or IATA..." else "Search airport in ${selectedCountry?.name}...",
                testTag = "airport_picker_search",
            )

            AnimatedContent(
                targetState = selectedCountry,
                transitionSpec = {
                    val forward = targetState != null
                    (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) {
                        if (forward) it / 4 else -it / 4
                    } + fadeIn()) togetherWith (slideOutHorizontally {
                        if (forward) -it / 4 else it / 4
                    } + fadeOut())
                },
                label = "country_airport_step",
            ) { country ->
                if (country == null) {
                    LazyColumn(
                        modifier = Modifier.height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Direct airport quick hits when searching by city/IATA
                        if (directAirportMatches.isNotEmpty()) {
                            item {
                                Text(
                                    text = "MATCHING AIRPORTS",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp,
                                    color = TextTertiary,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                                )
                            }
                            items(directAirportMatches, key = { "direct_${it.iata}" }) { airport ->
                                AirportRowCard(
                                    airport = airport,
                                    isSelected = airport.iata == selectedAirport.iata,
                                    onClick = { onSelectAirport(airport) },
                                )
                            }
                            item { Spacer(modifier = Modifier.height(6.dp)) }
                        }

                        val nonCommercialNote = AirportCatalog.nonCommercialWarning(searchText)
                        if (nonCommercialNote != null && matchingCountries.isEmpty() && directAirportMatches.isEmpty()) {
                            item {
                                TactileCard(
                                    backgroundColor = SurfaceElevated,
                                    borderColor = BorderStrong,
                                    cornerRadius = 14.dp,
                                ) {
                                    Text(
                                        text = nonCommercialNote,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = SilverSecondary,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "COUNTRIES (${matchingCountries.size})",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                color = TextTertiary,
                                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
                            )
                        }

                        items(matchingCountries, key = { it.isoCode }) { c ->
                            TactileCard(
                                backgroundColor = SurfaceElevated,
                                borderColor = BorderHairline,
                                cornerRadius = 14.dp,
                                onClick = {
                                    selectedCountry = c
                                    searchText = ""
                                },
                                modifier = Modifier.testTag("country_item_${c.isoCode}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(text = c.flagEmoji, fontSize = 22.sp)
                                        Column {
                                            Text(text = c.name, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                            Text(
                                                text = "${c.airportCount} ${if (c.airportCount == 1) "airport" else "airports"}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                color = SilverSecondary,
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = SilverSecondary,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(airportsInSelectedCountry, key = { it.iata }) { airport ->
                            AirportRowCard(
                                airport = airport,
                                isSelected = airport.iata == selectedAirport.iata,
                                onClick = { onSelectAirport(airport) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AirportRowCard(
    airport: Airport,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    TactileCard(
        backgroundColor = if (isSelected) CrispWhite else SurfaceElevated,
        borderColor = if (isSelected) CrispWhite else BorderHairline,
        cornerRadius = 14.dp,
        onClick = onClick,
        modifier = Modifier.testTag("airport_item_${airport.iata}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${airport.flagEmoji} ${airport.city}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) AmoledBlack else CrispWhite,
                )
                Text(
                    text = airport.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = if (isSelected) AmoledBlack.copy(alpha = 0.72f) else SilverSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IataTagPill(code = airport.iata, inverted = !isSelected)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    currencies: List<CurrencyOption>,
    selectedCode: String,
    isLiveFxSynced: Boolean,
    onSelect: (String) -> Unit,
    onRefreshRates: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(currencies, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) currencies
        else currencies.filter {
            it.code.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.symbol.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ALL CURRENCIES (${currencies.size})",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = TextTertiary,
                    )
                    Text(
                        text = if (isLiveFxSynced) "Live FX rates synced" else "Using offline FX rates",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isLiveFxSynced) StatusPositive else SilverSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRefreshRates) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Refresh FX rates", tint = CrispWhite)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                    }
                }
            }

            SearchFieldBox(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search USD, EUR, JPY, SGD, AED...",
                testTag = "currency_search_input",
            )

            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { it.code }) { opt ->
                    val isSelected = opt.code == selectedCode
                    TactileCard(
                        backgroundColor = if (isSelected) CrispWhite else SurfaceElevated,
                        borderColor = if (isSelected) CrispWhite else BorderHairline,
                        cornerRadius = 14.dp,
                        onClick = { onSelect(opt.code) },
                        modifier = Modifier.testTag("currency_option_${opt.code}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) AmoledBlack.copy(alpha = 0.1f) else SurfaceSubtle),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = opt.symbol.take(3),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) AmoledBlack else CrispWhite,
                                    )
                                }
                                Column {
                                    Text(
                                        text = opt.code,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) AmoledBlack else CrispWhite,
                                    )
                                    Text(
                                        text = opt.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = if (isSelected) AmoledBlack.copy(alpha = 0.72f) else SilverSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = "1 INR ≈ ${"%.3f".format(opt.rateFromInr)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TextTertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AmoledBlack,
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(text = placeholder, style = MaterialTheme.typography.bodyMedium, color = TextTertiary)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    cursorBrush = SolidColor(CrispWhite),
                    textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 14.sp, color = CrispWhite),
                    modifier = Modifier.fillMaxWidth().testTag(testTag),
                )
            }
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = SilverSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    activeCurrency: CurrencyOption,
    isLiveFxSynced: Boolean,
    gitHubSync: GitHubSyncStatus,
    dataSourceStatus: DataSourceStatus,
    onOpenCurrencyPicker: () -> Unit,
    onCheckGitHubSync: () -> Unit,
    onOpenAppUpdateSheet: () -> Unit,
    onDismiss: () -> Unit,
) {
    val syncDotColor = when (gitHubSync.state) {
        GitHubSyncState.SYNCED -> StatusPositive
        GitHubSyncState.UPDATE_AVAILABLE -> StatusWarning
        GitHubSyncState.OFFLINE -> StatusDelay
        else -> SilverSecondary
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VaanamGoLogo(size = 38.dp)
                    Column {
                        Text(
                            text = "VAANAMGO",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = TextTertiary,
                        )
                        Text(
                            text = "Settings & Sync",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrispWhite,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = SilverSecondary)
                }
            }

            // All-Currencies selector row
            TactileCard(
                backgroundColor = SurfaceElevated,
                cornerRadius = 16.dp,
                onClick = onOpenCurrencyPicker,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Currency Conversion", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isLiveFxSynced) "Live FX • Instant conversion" else "Offline FX table",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isLiveFxSynced) StatusPositive else SilverSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(text = "${activeCurrency.symbol} ${activeCurrency.code}", filledWhite = true)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SilverSecondary)
                    }
                }
            }

            // Dedicated App Update & GitHub Release Sync card
            TactileCard(
                backgroundColor = SurfaceElevated,
                borderColor = if (gitHubSync.state == GitHubSyncState.UPDATE_AVAILABLE) StatusPositive.copy(alpha = 0.65f) else BorderStrong,
                cornerRadius = 18.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(syncDotColor))
                            Text(
                                text = "APP UPDATE & SYNC",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                color = CrispWhite,
                            )
                        }
                        StatusPill(
                            text = when (gitHubSync.state) {
                                GitHubSyncState.UPDATE_AVAILABLE -> "UPDATE READY"
                                GitHubSyncState.SYNCED -> "UP TO DATE"
                                GitHubSyncState.CHECKING -> "CHECKING..."
                                GitHubSyncState.NO_RELEASES -> "NO RELEASE"
                                GitHubSyncState.OFFLINE -> "OFFLINE"
                                GitHubSyncState.IDLE -> "READY"
                            },
                            accentColor = syncDotColor,
                        )
                    }
                    Text(
                        text = "${gitHubSync.repoSlug} • Installed v${gitHubSync.installedVersion}" +
                            (gitHubSync.latestTag?.let { " → Latest $it" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = SilverSecondary,
                    )
                    Text(
                        text = "${gitHubSync.lastCheckedLabel}" + (gitHubSync.releaseNotes?.let { " • $it" } ?: ""),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = TextTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceMatte,
                            border = BorderStroke(1.dp, BorderStrong),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onCheckGitHubSync)
                                .testTag("settings_check_updates_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (gitHubSync.state == GitHubSyncState.CHECKING) "CHECKING..." else "CHECK UPDATES",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrispWhite,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenAppUpdateSheet)
                                .testTag("settings_download_update_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (gitHubSync.state == GitHubSyncState.UPDATE_AVAILABLE) "UPDATE APP" else "DETAILS",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmoledBlack,
                                )
                            }
                        }
                    }
                }
            }

            // Read-only data feed diagnostics
            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusDiagRow("Flight Pricing", if (com.example.data.api.ApiConfig.serpApiKey != null) "SerpApi (Google Flights)" else "Calibrated Fare Model")
                    StatusDiagRow(
                        "Live Flight Radar",
                        when {
                            com.example.data.api.ApiConfig.flightAwareKey != null -> "FlightAware AeroAPI"
                            com.example.data.api.ApiConfig.aeroDataBoxKey != null -> "AeroDataBox API"
                            else -> "Simulated Radar"
                        }
                    )
                    StatusDiagRow("Map Provider", if (dataSourceStatus.isMapsSdkConfigured) "Google Maps API" else "AMOLED Vector Map")
                    StatusDiagRow("FX Rates Feed", if (isLiveFxSynced) "open.er-api.com (Live)" else "Embedded FX Table")
                }
            }
        }
    }
}

@Composable
private fun StatusDiagRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
        Text(text = value, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = CrispWhite)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerSheet(
    title: String,
    choices: List<Pair<String, String>>,
    selectedShortLabel: String?,
    onSelect: (String, String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = SilverSecondary,
                )
                if (selectedShortLabel != null) {
                    Text(
                        text = "CLEAR",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SilverSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onClear()
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(choices) { (shortLabel, fullLabel) ->
                    val selected = shortLabel == selectedShortLabel
                    TactileCard(
                        backgroundColor = if (selected) CrispWhite else SurfaceElevated,
                        borderColor = if (selected) CrispWhite else BorderHairline,
                        cornerRadius = 14.dp,
                        onClick = {
                            onSelect(shortLabel, fullLabel)
                            onDismiss()
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = fullLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) AmoledBlack else CrispWhite,
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = AmoledBlack, modifier = Modifier.size(18.dp))
                            } else {
                                Text(text = shortLabel, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = TextTertiary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengersClassSheet(
    passengers: Int,
    cabinClass: CabinClass,
    onPassengersChange: (Int) -> Unit,
    onCabinChange: (CabinClass) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "PASSENGERS & CABIN",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = SilverSecondary,
            )
            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "Adults", style = MaterialTheme.typography.titleMedium)
                        Text(text = "12+ years", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(onClick = { onPassengersChange(passengers - 1) }, enabled = passengers > 1) {
                            Surface(
                                shape = CircleShape,
                                color = SurfaceSubtle,
                                border = BorderStroke(1.dp, BorderStrong),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease passengers", tint = if (passengers > 1) CrispWhite else TextTertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Text(text = passengers.toString(), fontFamily = DotMatrixFontFamily, fontSize = 24.sp, color = CrispWhite)
                        IconButton(onClick = { onPassengersChange(passengers + 1) }, enabled = passengers < 9) {
                            Surface(shape = CircleShape, color = CrispWhite, modifier = Modifier.size(34.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase passengers", tint = AmoledBlack, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CabinClass.entries.forEach { cabin ->
                    val selected = cabin == cabinClass
                    TactileCard(
                        modifier = Modifier.weight(1f),
                        backgroundColor = if (selected) CrispWhite else SurfaceElevated,
                        borderColor = if (selected) CrispWhite else BorderHairline,
                        cornerRadius = 14.dp,
                        onClick = { onCabinChange(cabin) },
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                            Text(text = cabin.label, style = MaterialTheme.typography.titleMedium, color = if (selected) AmoledBlack else CrispWhite)
                        }
                    }
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
            ) {
                Text("APPLY", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightOfferDetailSheet(
    offer: FlightOffer,
    searchQuery: SearchQuery,
    currency: CurrencyOption,
    forecast: List<FarePoint> = emptyList(),
    allOffers: List<FlightOffer> = emptyList(),
    livePriceInsights: com.example.data.model.PriceInsightsData? = null,
    isLiveFareData: Boolean = false,
    onTrackLive: () -> Unit,
    onWatchRoute: () -> Unit,
    onAddToExpenses: () -> Unit,
    onStatusToast: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptics = rememberVaanamHaptics()
    val partners = remember(offer, searchQuery) {
        BookingHandoffHelper.buildBookingPartners(offer, searchQuery)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMatte,
        contentColor = CrispWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "${offer.airlineName} • ${offer.flightNumber}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 1.1.sp,
                        color = SilverSecondary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormat.formatAmount(offer.priceInr, currency),
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 30.sp,
                        color = CrispWhite,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${searchQuery.tripType.label.uppercase()} • PER ADULT",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = SilverSecondary,
                        )
                        StatusPill(
                            text = if (isLiveFareData) "LIVE GOOGLE FLIGHTS" else "EST. • VERIFY LIVE",
                            accentColor = if (isLiveFareData) StatusPositive else StatusWarning,
                        )
                    }
                }
                AirlineLogoBadge(code = offer.airlineCode, size = 50.dp)
            }

            TactileCard(backgroundColor = SurfaceElevated, cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InlineRouteConnector(offer.originIata, offer.destinationIata, compact = true)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(offer.departTime, style = MaterialTheme.typography.titleLarge)
                            Text("Departure", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(offer.durationText, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = CrispWhite)
                            Text(offer.stopsText, style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = offer.arrivalTime + if (offer.nextDayOffset > 0) " +${offer.nextDayOffset}" else "",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text("Arrival", style = MaterialTheme.typography.bodyMedium, color = SilverSecondary)
                        }
                    }
                    MonochromeDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Aircraft: ${offer.aircraft}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SilverSecondary)
                        Text("${offer.seatsLeft} seats left", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = StatusPositive)
                    }
                }
            }

            offer.multiModalInfo?.let { mm ->
                MultiModalStatusBanner(
                    message = mm.bannerMessage,
                    modeSummary = mm.modeSummary,
                    accentMode = mm.primaryNonFlightMode,
                )
            }

            if (offer.legs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TRIP PLAN & STOPOVERS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = TextTertiary,
                        )
                        if (offer.stopPathLabel.isNotBlank()) {
                            Text(
                                text = offer.stopPathLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (offer.multiModalInfo != null || offer.legs.any { it.isExpeditionOrCharter }) StatusWarning else CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    TactileCard(backgroundColor = SurfaceElevated, borderColor = BorderHairline, cornerRadius = 16.dp) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            TripPlanTimeline(legs = offer.legs)
                        }
                    }
                }
            }

            offer.multiModalInfo?.let { mm ->
                TravelerNotesCard(
                    notes = mm.travelerNotes,
                    accentMode = mm.primaryNonFlightMode,
                )
            }

            // Prominent one-tap Google Flights live verification button
            val googlePartner = partners.firstOrNull { it.id == "google_flights" } ?: partners.firstOrNull()
            if (!isLiveFareData && googlePartner != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrispWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.confirm()
                            val ok = BookingHandoffHelper.openBookingUrl(context, googlePartner.url)
                            if (!ok) onStatusToast("No browser found to open Google Flights")
                        }
                        .testTag("verify_live_google_flights_button"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = AmoledBlack,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "VERIFY LIVE PRICE ON GOOGLE FLIGHTS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = AmoledBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Trusted Booking Platforms (pre-filled route, dates, pax & cabin)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "BOOK ON TRUSTED APP (PRE-FILLED)",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = TextTertiary,
                )
                TactileCard(backgroundColor = SurfaceElevated, borderColor = BorderHairline, cornerRadius = 16.dp) {
                    Column {
                        partners.forEachIndexed { idx, partner ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.confirm()
                                        val ok = BookingHandoffHelper.openBookingUrl(context, partner.url)
                                        if (!ok) onStatusToast("No browser/app found to open ${partner.name}")
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("book_partner_${partner.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = partner.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                        color = CrispWhite,
                                    )
                                    Text(
                                        text = partner.subtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = SilverSecondary,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open ${partner.name}",
                                    tint = CrispWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            if (idx < partners.lastIndex) {
                                MonochromeDivider(modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            }

            // Google Flights-style Price Range Bar (Lowest / Typical / Highest + Best Time / Too Expensive)
            AirlinePriceInsightBar(
                offer = offer,
                forecast = forecast,
                allOffers = allOffers,
                currency = currency,
                liveInsights = livePriceInsights,
            )

            // Copy summary & Add to Expenses utility row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.tick()
                            BookingHandoffHelper.copyFlightSummary(context, offer, searchQuery, currency)
                            onStatusToast("Flight summary copied")
                        }
                        .testTag("copy_flight_summary_button"),
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("COPY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.confirm()
                            onAddToExpenses()
                        }
                        .testTag("save_offer_to_expense_button"),
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ EXPENSE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrispWhite)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onWatchRoute()
                            onDismiss()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderStrong),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("WATCH ROUTE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = CrispWhite)
                    }
                }
                Button(
                    onClick = onTrackLive,
                    modifier = Modifier.weight(1.2f).height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = AmoledBlack),
                ) {
                    Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("TRACK LIVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }
    }
}
