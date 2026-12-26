package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.ui.VaanamApp
import com.example.ui.theme.VaanamTheme
import com.example.util.VaanamNotificationHelper

class MainActivity : ComponentActivity() {
    private val pendingTabExtra = mutableStateOf<String?>(null)
    private val pendingFlightExtra = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VaanamNotificationHelper.ensureChannels(this)
        consumeDeepLink(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            VaanamTheme {
                VaanamApp(
                    initialOpenTab = pendingTabExtra.value,
                    initialFlightNumber = pendingFlightExtra.value,
                    onDeepLinkConsumed = {
                        pendingTabExtra.value = null
                        pendingFlightExtra.value = null
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeDeepLink(intent)
    }

    private fun consumeDeepLink(intent: Intent?) {
        val tab = intent?.getStringExtra(VaanamNotificationHelper.EXTRA_OPEN_TAB)
        val flight = intent?.getStringExtra(VaanamNotificationHelper.EXTRA_FLIGHT_NUMBER)
        if (tab != null) pendingTabExtra.value = tab
        if (flight != null) pendingFlightExtra.value = flight
    }
}
