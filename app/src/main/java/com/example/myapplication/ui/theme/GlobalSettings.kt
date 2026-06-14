package com.example.myapplication.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object GlobalSettings {
    private var prefs: SharedPreferences? = null

    var notificationsEnabled by mutableStateOf(true)
    var autoScanEnabled by mutableStateOf(true)

    fun init(context: Context) {
        prefs = context.getSharedPreferences("botanoscan_settings", Context.MODE_PRIVATE)
        notificationsEnabled = prefs?.getBoolean("notifications_enabled", true) ?: true
        autoScanEnabled = prefs?.getBoolean("auto_scan_enabled", true) ?: true
    }

    fun saveNotifications(enabled: Boolean) {
        notificationsEnabled = enabled
        prefs?.edit()?.putBoolean("notifications_enabled", enabled)?.apply()
    }

    fun saveAutoScan(enabled: Boolean) {
        autoScanEnabled = enabled
        prefs?.edit()?.putBoolean("auto_scan_enabled", enabled)?.apply()
    }
}
