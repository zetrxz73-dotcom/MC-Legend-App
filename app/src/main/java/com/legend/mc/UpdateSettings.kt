package com.legend.mc

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

internal object UpdateSettings {
    private const val PREFS_NAME = "mc_legend_settings"
    private const val KEY_NOTIFICATIONS_ENABLED = "update_notifications_enabled"

    fun areNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)
            .apply()

        sync(context)
    }

    fun sync(context: Context) {
        val permissionGranted =
            Build.VERSION.SDK_INT < 33 ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

        if (areNotificationsEnabled(context) && permissionGranted) {
            UpdateChecker.schedule(context)
        } else {
            UpdateChecker.cancel(context)
        }
    }
}
