package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AlertPreferences
import com.example.data.model.CurrencyUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vaanamDataStore: DataStore<Preferences> by preferencesDataStore(name = "vaanam_prefs")

class PreferencesStore(private val context: Context) {
    private object Keys {
        val PUSH_PRICE_DROPS = booleanPreferencesKey("push_price_drops")
        val DELAY_WARNINGS = booleanPreferencesKey("delay_warnings")
        val LIVE_ACTIVITY = booleanPreferencesKey("live_activity")
        val AUTO_REFRESH_RADAR = booleanPreferencesKey("auto_refresh_radar")
        val CURRENCY = stringPreferencesKey("currency")
    }

    val preferencesFlow: Flow<AlertPreferences> = context.vaanamDataStore.data.map { prefs ->
        val currencyCode = prefs[Keys.CURRENCY] ?: CurrencyUnit.INR.code
        AlertPreferences(
            pushPriceDrops = prefs[Keys.PUSH_PRICE_DROPS] ?: true,
            delayWarnings = prefs[Keys.DELAY_WARNINGS] ?: true,
            liveActivityTracking = prefs[Keys.LIVE_ACTIVITY] ?: true,
            autoRefreshRadar = prefs[Keys.AUTO_REFRESH_RADAR] ?: true,
            currency = CurrencyUnit.entries.firstOrNull { it.code == currencyCode } ?: CurrencyUnit.INR,
        )
    }

    suspend fun updatePreferences(updated: AlertPreferences) {
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.PUSH_PRICE_DROPS] = updated.pushPriceDrops
            prefs[Keys.DELAY_WARNINGS] = updated.delayWarnings
            prefs[Keys.LIVE_ACTIVITY] = updated.liveActivityTracking
            prefs[Keys.AUTO_REFRESH_RADAR] = updated.autoRefreshRadar
            prefs[Keys.CURRENCY] = updated.currency.code
        }
    }
}
