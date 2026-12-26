package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object VaanamNotificationHelper {
    const val CHANNEL_PRICE_ALERTS = "vaanam_price_alerts"
    const val CHANNEL_LIVE_FLIGHT = "vaanam_live_flight"
    const val CHANNEL_APP_UPDATES = "vaanam_app_updates"
    const val EXTRA_OPEN_TAB = "vaanam_open_tab"
    const val EXTRA_FLIGHT_NUMBER = "vaanam_flight_number"

    private const val LIVE_ACTIVITY_NOTIFICATION_ID = 9001
    private const val APP_UPDATE_NOTIFICATION_ID = 9002
    private const val SYNC_STATUS_NOTIFICATION_ID = 9003

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val priceChannel = NotificationChannel(
            CHANNEL_PRICE_ALERTS,
            "Price Drops & Faster Routes",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Instant alerts when fares drop or shorter-hours flights open for your travel plans."
            enableVibration(true)
            setShowBadge(true)
        }

        val liveChannel = NotificationChannel(
            CHANNEL_LIVE_FLIGHT,
            "Live Flight Status",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Live flight countdown, gate changes, delays, and telemetry updates."
            setShowBadge(false)
        }

        val updatesChannel = NotificationChannel(
            CHANNEL_APP_UPDATES,
            "App Updates & GitHub Sync",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifies automatically when a new VaanamGo release is published on GitHub."
            enableVibration(true)
            setShowBadge(true)
        }

        nm.createNotificationChannel(priceChannel)
        nm.createNotificationChannel(liveChannel)
        nm.createNotificationChannel(updatesChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun postPriceDropNotification(
        context: Context,
        title: String,
        body: String,
        routeTag: String,
        notificationId: Int = (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, "PRICES")
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PRICE_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_plane)
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(routeTag)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(0xFF32D74B.toInt())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }

    fun postShorterFlightNotification(
        context: Context,
        title: String,
        body: String,
        routeTag: String,
        flightNumber: String? = null,
        notificationId: Int = (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, "ALERTS")
            if (flightNumber != null) putExtra(EXTRA_FLIGHT_NUMBER, flightNumber)
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PRICE_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_plane)
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(routeTag)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(0xFFFFD60A.toInt())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }

    fun postLiveActivityNotification(
        context: Context,
        flightNumber: String,
        routeText: String,
        countdown: String,
        statusDetail: String,
        progressPct: Int,
        isDelayed: Boolean,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, "LIVE_MAP")
            putExtra(EXTRA_FLIGHT_NUMBER, flightNumber)
        }
        val pi = PendingIntent.getActivity(
            context,
            LIVE_ACTIVITY_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_LIVE_FLIGHT)
            .setSmallIcon(R.drawable.ic_stat_plane)
            .setContentTitle("$flightNumber • $routeText")
            .setContentText("$countdown • $statusDetail")
            .setColor(if (isDelayed) 0xFFFF6961.toInt() else 0xFFFFFFFF.toInt())
            .setProgress(100, progressPct.coerceIn(0, 100), false)
            .setOngoing(false)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(LIVE_ACTIVITY_NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun postAppUpdateNotification(
        context: Context,
        tag: String,
        releaseNotes: String,
        releaseUrl: String,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val openInAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, "APP_UPDATE")
        }
        val pi = PendingIntent.getActivity(
            context,
            APP_UPDATE_NOTIFICATION_ID,
            openInAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_APP_UPDATES)
            .setSmallIcon(R.drawable.ic_stat_plane)
            .setContentTitle("VaanamGo Update Available • $tag")
            .setContentText("Tap to view release notes & download APK.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$tag is available on aki28nk/The-flighty-Vaanam.\n$releaseNotes"))
            .setColor(0xFF32D74B.toInt())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(APP_UPDATE_NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun postSyncConfirmedNotification(
        context: Context,
        tag: String,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, "ALERTS")
        }
        val pi = PendingIntent.getActivity(
            context,
            SYNC_STATUS_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_APP_UPDATES)
            .setSmallIcon(R.drawable.ic_stat_plane)
            .setContentTitle("GitHub Sync Complete")
            .setContentText("VaanamGo is up to date ($tag). Auto-update alerts active.")
            .setColor(0xFFFFFFFF.toInt())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(SYNC_STATUS_NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun cancelLiveActivityNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(LIVE_ACTIVITY_NOTIFICATION_ID)
    }
}
