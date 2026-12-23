package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

sealed class ApkDownloadState {
    data object Idle : ApkDownloadState()
    data class Downloading(val percent: Int, val downloadedMb: Float, val totalMb: Float) : ApkDownloadState()
    data class ReadyToInstall(val file: File) : ApkDownloadState()
    data class NeedsInstallPermission(val file: File) : ApkDownloadState()
    data class Error(val message: String) : ApkDownloadState()
}

object InAppApkUpdater {
    const val DEFAULT_APK_URL =
        "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/v1.0-latest/Royal-Chess.apk"

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, downloadedMb: Float, totalMb: Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val targetUrl = apkUrl.trim().ifEmpty { DEFAULT_APK_URL }
        if (!targetUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Invalid download link"))
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val outFile = File(updatesDir, "Royal-Chess-update.apk")
        val tmpFile = File(updatesDir, "Royal-Chess-update.apk.part")
        if (tmpFile.exists()) tmpFile.delete()

        var conn: HttpURLConnection? = null
        try {
            // Follow redirects manually across GitHub Release -> CDN hops
            var currentUrl = targetUrl
            var redirects = 0
            while (redirects < 6) {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 30000
                    setRequestProperty("Accept", "application/vnd.android.package-archive,application/octet-stream,*/*")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = conn.responseCode
                if (code in 301..308) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) throw Exception("Redirect missing location")
                    currentUrl = loc
                    redirects++
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    throw Exception("Server returned HTTP $code")
                }
                break
            }

            val activeConn = conn ?: throw Exception("Connection failed")
            val totalBytes = activeConn.contentLengthLong.coerceAtLeast(0L)
            val totalMb = if (totalBytes > 0L) totalBytes / (1024f * 1024f) else 0f

            activeConn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReportPercent = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val pct = if (totalBytes > 0L) ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100) else 0
                        if (pct != lastReportPercent || totalBytes <= 0L) {
                            lastReportPercent = pct
                            val dlMb = downloaded / (1024f * 1024f)
                            withContext(Dispatchers.Main) {
                                onProgress(pct, dlMb, totalMb)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (tmpFile.length() < 100_000L) {
                tmpFile.delete()
                throw Exception("Downloaded file is incomplete")
            }

            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }

            withContext(Dispatchers.Main) {
                val mb = outFile.length() / (1024f * 1024f)
                onProgress(100, mb, mb)
            }
            Result.success(outFile)
        } catch (e: Exception) {
            tmpFile.delete()
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    fun canInstallUnknownApps(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if device restricts settings shortcut
            }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
