package com.example.update

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val websiteUrl: String,
    val notes: String,
    val isForced: Boolean
)

object AppUpdateChecker {
    private const val VERSION_URL =
        "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/version.json"
    const val DEFAULT_WEBSITE_URL =
        "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/"

    /**
     * Silently checks the hosted version.json on GitHub Pages.
     * Returns [AppUpdateInfo] when a newer versionCode is published.
     * Sets [AppUpdateInfo.isForced] = true when forceUpdate is enabled or
     * BuildConfig.VERSION_CODE is below minSupportedVersionCode.
     */
    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(VERSION_URL)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", 0)
            val minSupported = json.optInt("minSupportedVersionCode", 0)
            val forceFlag = json.optBoolean("forceUpdate", false)
            val remoteName = json.optString("versionName", "$remoteCode")
            val apkUrl = json.optString("apkUrl", "").trim()
            val websiteUrl = json.optString("websiteUrl", DEFAULT_WEBSITE_URL).trim()
                .ifEmpty { DEFAULT_WEBSITE_URL }
            val notes = json.optString(
                "notes",
                "A newer version of Royal Chess is available. Please update to continue playing."
            )

            val needsUpdate = remoteCode > BuildConfig.VERSION_CODE
            val forced = forceFlag || BuildConfig.VERSION_CODE < minSupported

            if (needsUpdate && (apkUrl.startsWith("https://") || websiteUrl.startsWith("https://"))) {
                AppUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    websiteUrl = websiteUrl,
                    notes = notes,
                    isForced = forced
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
