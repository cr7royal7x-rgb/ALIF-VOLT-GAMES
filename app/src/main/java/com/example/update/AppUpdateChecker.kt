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
    val androidSlotUrl: String,
    val notes: String,
    val isForced: Boolean
)

object AppUpdateChecker {
    private const val VERSION_URL =
        "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/version.json"
    const val DEFAULT_WEBSITE_URL =
        "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/"
    const val DEFAULT_ANDROID_SLOT_URL =
        "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/#games"

    /**
     * Silently checks the hosted version.json on GitHub Pages.
     * Returns [AppUpdateInfo] when a newer versionCode is published.
     * Sets [AppUpdateInfo.isForced] = true when forceUpdate is enabled or
     * BuildConfig.VERSION_CODE is below minSupportedVersionCode.
     */
    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val freshUrl = "$VERSION_URL?t=${System.currentTimeMillis()}"
            val url = URL(freshUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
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
            val rawAndroidSlot = json.optString("androidSlotUrl", DEFAULT_ANDROID_SLOT_URL).trim()
            val androidSlotUrl = rawAndroidSlot.ifEmpty { DEFAULT_ANDROID_SLOT_URL }
            val notes = json.optString(
                "notes",
                "নতুন আপডেট এসেছে! খেলতে চালিয়ে যেতে নিচের Update বাটনে চাপুন।"
            )

            val needsUpdate = remoteCode > BuildConfig.VERSION_CODE
            val forced = forceFlag || BuildConfig.VERSION_CODE < minSupported

            if (needsUpdate && (androidSlotUrl.startsWith("https://") || apkUrl.startsWith("https://"))) {
                AppUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    websiteUrl = websiteUrl,
                    androidSlotUrl = androidSlotUrl,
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
