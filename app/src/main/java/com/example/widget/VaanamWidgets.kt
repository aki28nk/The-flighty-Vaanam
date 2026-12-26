package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.util.VaanamNotificationHelper

object VaanamWidgetUpdater {
    private const val PREFS_NAME = "vaanam_widget_snapshot"

    private const val KEY_FLIGHT_NUMBER = "flight_number"
    private const val KEY_ORIGIN = "origin"
    private const val KEY_DEST = "dest"
    private const val KEY_PROGRESS = "progress"
    private const val KEY_COUNTDOWN = "countdown"
    private const val KEY_STATUS = "status"
    private const val KEY_GATE_INFO = "gate_info"
    private const val KEY_IS_DELAYED = "is_delayed"

    private const val KEY_WATCH_ROUTE = "watch_route"
    private const val KEY_WATCH_PRICE = "watch_price"
    private const val KEY_WATCH_DELTA = "watch_delta"
    private const val KEY_WATCH_FASTEST = "watch_fastest"
    private const val KEY_WATCH_RULE = "watch_rule"

    fun updateLiveFlightSnapshot(
        context: Context,
        flightNumber: String,
        originIata: String,
        destIata: String,
        progressPct: Int,
        countdownText: String,
        statusText: String,
        gateInfo: String,
        isDelayed: Boolean,
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_FLIGHT_NUMBER, flightNumber)
            .putString(KEY_ORIGIN, originIata)
            .putString(KEY_DEST, destIata)
            .putInt(KEY_PROGRESS, progressPct.coerceIn(0, 100))
            .putString(KEY_COUNTDOWN, countdownText)
            .putString(KEY_STATUS, statusText)
            .putString(KEY_GATE_INFO, gateInfo)
            .putBoolean(KEY_IS_DELAYED, isDelayed)
            .apply()

        pushLiveWidget(context)
    }

    fun updatePriceWatchSnapshot(
        context: Context,
        routeText: String,
        priceFormatted: String,
        deltaBadge: String,
        fastestText: String,
        ruleSummary: String,
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_WATCH_ROUTE, routeText)
            .putString(KEY_WATCH_PRICE, priceFormatted)
            .putString(KEY_WATCH_DELTA, deltaBadge)
            .putString(KEY_WATCH_FASTEST, fastestText)
            .putString(KEY_WATCH_RULE, ruleSummary)
            .apply()

        pushPriceWatchWidget(context)
    }

    fun pushLiveWidget(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, VaanamLiveWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val flightNo = prefs.getString(KEY_FLIGHT_NUMBER, "AI 129") ?: "AI 129"
        val origin = prefs.getString(KEY_ORIGIN, "MAA") ?: "MAA"
        val dest = prefs.getString(KEY_DEST, "LHR") ?: "LHR"
        val progress = prefs.getInt(KEY_PROGRESS, 58)
        val countdown = prefs.getString(KEY_COUNTDOWN, "3H 12M LEFT") ?: "3H 12M LEFT"
        val status = prefs.getString(KEY_STATUS, "ON TIME") ?: "ON TIME"
        val gateInfo = prefs.getString(KEY_GATE_INFO, "T4 • G14 • 36,000 FT") ?: "T4 • G14"

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(VaanamNotificationHelper.EXTRA_OPEN_TAB, "LIVE_MAP")
            putExtra(VaanamNotificationHelper.EXTRA_FLIGHT_NUMBER, flightNo)
        }
        val pi = PendingIntent.getActivity(
            context,
            701,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        ids.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_live_flight).apply {
                setTextViewText(R.id.widget_live_header, "LIVE • $flightNo")
                setTextViewText(R.id.widget_live_origin, origin)
                setTextViewText(R.id.widget_live_dest, dest)
                setProgressBar(R.id.widget_live_progress, 100, progress, false)
                setTextViewText(R.id.widget_live_countdown, countdown)
                setTextViewText(R.id.widget_live_status, status)
                setTextViewText(R.id.widget_live_gate, gateInfo)
                setOnClickPendingIntent(R.id.widget_live_root, pi)
            }
            manager.updateAppWidget(appWidgetId, views)
        }
    }

    fun pushPriceWatchWidget(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, VaanamPriceWatchWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val route = prefs.getString(KEY_WATCH_ROUTE, "MAA → LHR") ?: "MAA → LHR"
        val price = prefs.getString(KEY_WATCH_PRICE, "₹42,500") ?: "₹42,500"
        val delta = prefs.getString(KEY_WATCH_DELTA, "↓ -12%") ?: "↓ -12%"
        val fastest = prefs.getString(KEY_WATCH_FASTEST, "FASTEST 9h 45m") ?: "FASTEST 9h 45m"
        val rule = prefs.getString(KEY_WATCH_RULE, "TARGET < ₹44K • < 10h 00m") ?: "ALERTS ACTIVE"

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(VaanamNotificationHelper.EXTRA_OPEN_TAB, "ALERTS")
        }
        val pi = PendingIntent.getActivity(
            context,
            702,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        ids.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_price_watch).apply {
                setTextViewText(R.id.widget_price_title, "PRICE WATCH • $route")
                setTextViewText(R.id.widget_price_amount, price)
                setTextViewText(R.id.widget_price_delta, delta)
                setTextViewText(R.id.widget_price_fastest, fastest)
                setTextViewText(R.id.widget_price_rule, rule)
                setOnClickPendingIntent(R.id.widget_price_root, pi)
            }
            manager.updateAppWidget(appWidgetId, views)
        }
    }

    fun requestPinLiveWidget(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(context, VaanamLiveWidgetProvider::class.java)
        return manager.requestPinAppWidget(provider, null, null)
    }

    fun requestPinPriceWidget(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(context, VaanamPriceWatchWidgetProvider::class.java)
        return manager.requestPinAppWidget(provider, null, null)
    }
}

class VaanamLiveWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        VaanamWidgetUpdater.pushLiveWidget(context)
    }
}

class VaanamPriceWatchWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        VaanamWidgetUpdater.pushPriceWatchWidget(context)
    }
}
