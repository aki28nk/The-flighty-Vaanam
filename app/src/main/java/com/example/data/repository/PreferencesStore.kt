package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AlertPreferences
import com.example.data.model.ExpenseCategory
import com.example.data.model.TravelPlanAlert
import com.example.data.model.TripExpense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.vaanamDataStore: DataStore<Preferences> by preferencesDataStore(name = "vaanamgo_prefs")

class PreferencesStore(private val context: Context) {
    private object Keys {
        val PUSH_PRICE_DROPS = booleanPreferencesKey("push_price_drops")
        val SHORTER_DURATION_ALERTS = booleanPreferencesKey("shorter_duration_alerts")
        val DELAY_WARNINGS = booleanPreferencesKey("delay_warnings")
        val LIVE_ACTIVITY = booleanPreferencesKey("live_activity")
        val AUTO_REFRESH_RADAR = booleanPreferencesKey("auto_refresh_radar")
        val SYSTEM_NOTIFICATIONS = booleanPreferencesKey("system_notifications")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val LAST_NOTIFIED_RELEASE_TAG = stringPreferencesKey("last_notified_release_tag")
        val TRAVEL_PLAN_ALERTS = stringPreferencesKey("travel_plan_alerts_json")
        val TRIP_EXPENSES = stringPreferencesKey("trip_expenses_json")
        val TRIP_NOTE_TEXT = stringPreferencesKey("trip_note_text")
        val TRIP_BUDGET_INR = doublePreferencesKey("trip_budget_inr")
    }

    val preferencesFlow: Flow<AlertPreferences> = context.vaanamDataStore.data.map { prefs ->
        AlertPreferences(
            pushPriceDrops = prefs[Keys.PUSH_PRICE_DROPS] ?: true,
            shorterDurationAlerts = prefs[Keys.SHORTER_DURATION_ALERTS] ?: true,
            delayWarnings = prefs[Keys.DELAY_WARNINGS] ?: true,
            liveActivityTracking = prefs[Keys.LIVE_ACTIVITY] ?: true,
            autoRefreshRadar = prefs[Keys.AUTO_REFRESH_RADAR] ?: true,
            systemNotificationsEnabled = prefs[Keys.SYSTEM_NOTIFICATIONS] ?: true,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "INR",
        )
    }

    val lastNotifiedReleaseTagFlow: Flow<String?> = context.vaanamDataStore.data.map { prefs ->
        prefs[Keys.LAST_NOTIFIED_RELEASE_TAG]
    }

    val travelPlanAlertsFlow: Flow<List<TravelPlanAlert>?> = context.vaanamDataStore.data.map { prefs ->
        val raw = prefs[Keys.TRAVEL_PLAN_ALERTS] ?: return@map null
        runCatching { decodePlans(raw) }.getOrNull()
    }

    val tripExpensesFlow: Flow<List<TripExpense>> = context.vaanamDataStore.data.map { prefs ->
        val raw = prefs[Keys.TRIP_EXPENSES] ?: return@map emptyList()
        runCatching { decodeExpenses(raw) }.getOrDefault(emptyList())
    }

    val tripNoteTextFlow: Flow<String> = context.vaanamDataStore.data.map { prefs ->
        prefs[Keys.TRIP_NOTE_TEXT].orEmpty()
    }

    val tripBudgetInrFlow: Flow<Double> = context.vaanamDataStore.data.map { prefs ->
        prefs[Keys.TRIP_BUDGET_INR] ?: 0.0
    }

    suspend fun setLastNotifiedReleaseTag(tag: String) {
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.LAST_NOTIFIED_RELEASE_TAG] = tag
        }
    }

    suspend fun updatePreferences(updated: AlertPreferences) {
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.PUSH_PRICE_DROPS] = updated.pushPriceDrops
            prefs[Keys.SHORTER_DURATION_ALERTS] = updated.shorterDurationAlerts
            prefs[Keys.DELAY_WARNINGS] = updated.delayWarnings
            prefs[Keys.LIVE_ACTIVITY] = updated.liveActivityTracking
            prefs[Keys.AUTO_REFRESH_RADAR] = updated.autoRefreshRadar
            prefs[Keys.SYSTEM_NOTIFICATIONS] = updated.systemNotificationsEnabled
            prefs[Keys.AUTO_CHECK_UPDATES] = updated.autoCheckUpdates
            prefs[Keys.CURRENCY_CODE] = updated.currencyCode
        }
    }

    suspend fun saveTravelPlanAlerts(plans: List<TravelPlanAlert>) {
        val encoded = encodePlans(plans)
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.TRAVEL_PLAN_ALERTS] = encoded
        }
    }

    suspend fun saveTripExpenses(expenses: List<TripExpense>) {
        val encoded = encodeExpenses(expenses)
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.TRIP_EXPENSES] = encoded
        }
    }

    suspend fun saveTripNoteText(text: String) {
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.TRIP_NOTE_TEXT] = text
        }
    }

    suspend fun saveTripBudgetInr(budgetInr: Double) {
        context.vaanamDataStore.edit { prefs ->
            prefs[Keys.TRIP_BUDGET_INR] = budgetInr.coerceAtLeast(0.0)
        }
    }

    private fun encodeExpenses(items: List<TripExpense>): String {
        val arr = JSONArray()
        items.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("amountInr", e.amountInr)
                    put("category", e.category.name)
                    put("createdAtLabel", e.createdAtLabel)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeExpenses(raw: String): List<TripExpense> {
        val arr = JSONArray(raw)
        val out = mutableListOf<TripExpense>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val catName = obj.optString("category", ExpenseCategory.OTHER.name)
            val category = runCatching { ExpenseCategory.valueOf(catName) }.getOrDefault(ExpenseCategory.OTHER)
            out.add(
                TripExpense(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    amountInr = obj.optDouble("amountInr", 0.0),
                    category = category,
                    createdAtLabel = obj.optString("createdAtLabel", "Today"),
                )
            )
        }
        return out
    }

    private fun encodePlans(plans: List<TravelPlanAlert>): String {
        val array = JSONArray()
        plans.forEach { p ->
            array.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("originIata", p.originIata)
                    put("originCity", p.originCity)
                    put("destinationIata", p.destinationIata)
                    put("destinationCity", p.destinationCity)
                    put("travelDateLabel", p.travelDateLabel ?: JSONObject.NULL)
                    put("notifyOnPriceDrop", p.notifyOnPriceDrop)
                    put("targetPriceInr", p.targetPriceInr)
                    put("lastSeenPriceInr", p.lastSeenPriceInr)
                    put("notifyOnShorterDuration", p.notifyOnShorterDuration)
                    put("maxDurationMinutes", p.maxDurationMinutes)
                    put("lastSeenBestMinutes", p.lastSeenBestMinutes)
                    put("isEnabled", p.isEnabled)
                    put("lastTriggeredNote", p.lastTriggeredNote ?: JSONObject.NULL)
                }
            )
        }
        return array.toString()
    }

    private fun decodePlans(raw: String): List<TravelPlanAlert> {
        val array = JSONArray(raw)
        val result = mutableListOf<TravelPlanAlert>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                TravelPlanAlert(
                    id = obj.getString("id"),
                    originIata = obj.getString("originIata"),
                    originCity = obj.getString("originCity"),
                    destinationIata = obj.getString("destinationIata"),
                    destinationCity = obj.getString("destinationCity"),
                    travelDateLabel = if (obj.isNull("travelDateLabel")) null else obj.getString("travelDateLabel"),
                    notifyOnPriceDrop = obj.optBoolean("notifyOnPriceDrop", true),
                    targetPriceInr = obj.optInt("targetPriceInr", 44000),
                    lastSeenPriceInr = obj.optInt("lastSeenPriceInr", 48200),
                    notifyOnShorterDuration = obj.optBoolean("notifyOnShorterDuration", true),
                    maxDurationMinutes = obj.optInt("maxDurationMinutes", 600),
                    lastSeenBestMinutes = obj.optInt("lastSeenBestMinutes", 615),
                    isEnabled = obj.optBoolean("isEnabled", true),
                    lastTriggeredNote = if (obj.isNull("lastTriggeredNote")) null else obj.getString("lastTriggeredNote"),
                )
            )
        }
        return result
    }
}
