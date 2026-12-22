package com.legend.mc

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

internal object UpdateChecker {
    private const val WORK_NAME = "mc_legend_update_check"
    private const val CHANNEL_ID = "mc_legend_updates"
    private const val NOTIFICATION_ID = 2001
    private const val PREFS_NAME = "mc_legend_settings"
    private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_update_version"

    private const val RELEASE_API =
        "https://api.github.com/repos/zetrxz73-dotcom/MC-Legend-App/releases/latest"

    fun schedule(context: Context) {
        if (!UpdateSettings.areNotificationsEnabled(context)) {
            cancel(context)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<UpdateWorker>(
            12, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    internal fun check(context: Context): Boolean {
        if (!UpdateSettings.areNotificationsEnabled(context)) return false

        val connection = URL(RELEASE_API).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "MC-LEGEND-Android")

        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException(
                    "GitHub API returned ${connection.responseCode}"
                )
            }

            val response = connection.inputStream.bufferedReader().use {
                it.readText()
            }
            val release = JSONObject(response)

            if (release.optBoolean("draft", false) ||
                release.optBoolean("prerelease", false)
            ) return false

            val tag = release.optString("tag_name")
            val downloadUrl = release.optJSONArray("assets")
                ?.let { assets ->
                    (0 until assets.length())
                        .map { assets.getJSONObject(it) }
                        .firstOrNull {
                            it.optString("name") == "app-release.apk"
                        }
                        ?.optString("browser_download_url")
                }
                .orEmpty()

            if (tag.isBlank() || downloadUrl.isBlank()) return false

            val remoteVersion = tag.removePrefix("v")
            val localVersion = context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName.orEmpty()

            if (compareVersions(remoteVersion, localVersion) <= 0) {
                return false
            }

            val preferences = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            if (preferences.getString(KEY_LAST_NOTIFIED_VERSION, "") ==
                remoteVersion
            ) {
                return false
            }

            val shown = showNotification(context, remoteVersion, downloadUrl)

            if (shown) {
                preferences.edit()
                    .putString(KEY_LAST_NOTIFIED_VERSION, remoteVersion)
                    .apply()
            }

            return shown
        } finally {
            connection.disconnect()
        }
    }

    private fun compareVersions(first: String, second: String): Int {
        val a = first.split(".").map { it.toIntOrNull() ?: 0 }
        val b = second.split(".").map { it.toIntOrNull() ?: 0 }

        for (i in 0 until maxOf(a.size, b.size)) {
            val left = a.getOrElse(i) { 0 }
            val right = b.getOrElse(i) { 0 }
            if (left != right) return left.compareTo(right)
        }
        return 0
    }

    private fun showNotification(
        context: Context,
        version: String,
        downloadUrl: String
    ): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "تحديثات MC LEGEND",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "إشعارات توفر إصدارات جديدة من التطبيق"
                }
            )
        }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))
        val pendingIntent = PendingIntent.getActivity(
            context,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("تحديث جديد متوفر")
            .setContentText("يتوفر إصدار MC LEGEND $version")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("يتوفر إصدار MC LEGEND $version. اضغط لتنزيل ملف التحديث.")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(NOTIFICATION_ID, notification)

        return true
    }
}

internal class UpdateWorker(
    context: Context,
    parameters: WorkerParameters
) : Worker(context, parameters) {

    override fun doWork(): Result {
        if (!UpdateSettings.areNotificationsEnabled(applicationContext)) {
            return Result.success()
        }

        return try {
            UpdateChecker.check(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
