package com.github.shaeusler15.surprisly

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional update hint: asks the GitHub Releases API for the latest
 * version. No tracking, no account — one anonymous GET, and any failure
 * (offline, rate limit, …) simply means "no hint".
 */
object UpdateCheck {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/shaeusler15/surprisly/releases/latest"

    const val RELEASES_PAGE_URL =
        "https://github.com/shaeusler15/surprisly/releases/latest"

    private const val PREFS = "surprisly-update-check"
    private const val KEY_DISMISSED = "dismissed-version"

    fun currentVersion(context: Context): String =
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "0.0.0"

    /** Latest release version like "0.8.0", or null when unknown. */
    fun fetchLatestVersion(): String? = runCatching {
        val connection = URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "Surprisly-Android")
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body).optString("tag_name").removePrefix("v")
                .takeIf { it.isNotBlank() }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    fun isDismissed(context: Context, version: String): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DISMISSED, null) == version

    fun dismiss(context: Context, version: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DISMISSED, version)
            .apply()
    }
}

/** True when [latest] is a higher version than [current] ("0.8.0" > "0.7.1"). */
fun isNewerVersion(latest: String, current: String): Boolean {
    fun parts(version: String): List<Int> =
        version.removePrefix("v").split(".")
            .map { it.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 }

    val latestParts = parts(latest)
    val currentParts = parts(current)
    for (index in 0 until maxOf(latestParts.size, currentParts.size)) {
        val l = latestParts.getOrElse(index) { 0 }
        val c = currentParts.getOrElse(index) { 0 }
        if (l != c) return l > c
    }
    return false
}
