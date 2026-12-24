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
    val apkSha256: String,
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
     * Securely checks the hosted version.json on GitHub Pages (HTTPS allowlist enforced).
     * Returns [AppUpdateInfo] when a newer versionCode is published.
     * Sets [AppUpdateInfo.isForced] = true when forceUpdate is enabled or
     * BuildConfig.VERSION_CODE is below minSupportedVersionCode.
     */
    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val freshUrl = "$VERSION_URL?t=${System.currentTimeMillis()}"
            if (!SecurityShield.isTrustedHttpsUrl(freshUrl)) return@withContext null

            val url = URL(freshUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 5000
                readTimeout = 5000
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
            val body = conn.inputStream.bufferedReader().use { reader ->
                val raw = reader.readText()
                if (raw.length > 32_768) return@withContext null
                raw
            }
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", 0)
            val minSupported = json.optInt("minSupportedVersionCode", 0)
            val forceFlag = json.optBoolean("forceUpdate", false)
            val remoteName = json.optString("versionName", "$remoteCode").take(24)
            val rawApkUrl = json.optString("apkUrl", "").trim()
            val safeApkUrl = if (SecurityShield.isTrustedHttpsUrl(rawApkUrl)) rawApkUrl else ""
            val rawSha = json.optString("apkSha256", "").trim()
            val safeSha = if (SecurityShield.isValidSha256Hex(rawSha)) rawSha.lowercase() else ""
            val rawWebsite = json.optString("websiteUrl", DEFAULT_WEBSITE_URL).trim()
            val websiteUrl = if (SecurityShield.isTrustedHttpsUrl(rawWebsite)) rawWebsite else DEFAULT_WEBSITE_URL
            val rawAndroidSlot = json.optString("androidSlotUrl", DEFAULT_ANDROID_SLOT_URL).trim()
            val androidSlotUrl = if (SecurityShield.isTrustedHttpsUrl(rawAndroidSlot)) rawAndroidSlot else DEFAULT_ANDROID_SLOT_URL
            val notes = json.optString(
                "notes",
                "নতুন আপডেট এসেছে! খেলতে চালিয়ে যেতে নিচের Update বাটনে চাপুন।"
            ).take(400)

            val needsUpdate = remoteCode > BuildConfig.VERSION_CODE
            val forced = forceFlag || BuildConfig.VERSION_CODE < minSupported

            if (needsUpdate && (safeApkUrl.isNotEmpty() || androidSlotUrl.isNotEmpty())) {
                AppUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = safeApkUrl,
                    apkSha256 = safeSha,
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
