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
    data object Verifying : ApkDownloadState()
    data class ReadyToInstall(val file: File, val shaShort: String = "") : ApkDownloadState()
    data class NeedsInstallPermission(val file: File, val shaShort: String = "") : ApkDownloadState()
    data class Error(val message: String, val isSecurityBlock: Boolean = false) : ApkDownloadState()
}

class ApkSecurityException(message: String) : Exception(message)

object InAppApkUpdater {
    const val DEFAULT_APK_URL =
        "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/v1.0-latest/Royal-Chess.apk"

    fun clearCachedUpdates(context: Context) {
        try {
            val updatesDir = File(context.cacheDir, "updates")
            if (updatesDir.exists()) {
                updatesDir.listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) {
            // Best-effort cleanup
        }
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        apkUrl: String,
        expectedSha256: String = "",
        onProgress: (percent: Int, downloadedMb: Float, totalMb: Float) -> Unit,
        onVerifying: () -> Unit = {}
    ): Result<Pair<File, String>> = withContext(Dispatchers.IO) {
        val targetUrl = apkUrl.trim().ifEmpty { DEFAULT_APK_URL }
        if (!SecurityShield.isTrustedHttpsUrl(targetUrl)) {
            return@withContext Result.failure(
                ApkSecurityException("সিকিউরিটি ব্লক: শুধুমাত্র অফিসিয়াল HTTPS লিংক থেকেই আপডেট ডাউনলোড করা যাবে।")
            )
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clear any stale/corrupt cached files first so Android never tries installing an old APK
        updatesDir.listFiles()?.forEach { it.delete() }

        val outFile = File(updatesDir, "Royal-Arena-verified-update.apk")
        val tmpFile = File(updatesDir, "Royal-Arena-update.apk.part")

        var conn: HttpURLConnection? = null
        try {
            // Follow redirects strictly across allowlisted HTTPS hosts only
            var currentUrl = targetUrl
            var redirects = 0
            while (redirects < 6) {
                if (!SecurityShield.isTrustedHttpsUrl(currentUrl)) {
                    throw ApkSecurityException("সিকিউরিটি ব্লক: অনিরাপদ রিডাইরেক্ট লিংক বাতিল করা হয়েছে।")
                }
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 35_000
                    useCaches = false
                    setRequestProperty("Accept", "application/vnd.android.package-archive,application/octet-stream")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = conn.responseCode
                if (code in 301..308) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) throw Exception("আপডেট সার্ভারের ঠিকানা পাওয়া যায়নি।")
                    val resolved = URL(URL(currentUrl), loc).toString()
                    currentUrl = resolved
                    redirects++
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    throw Exception("সার্ভার থেকে সঠিক সাড়া পাওয়া যায়নি (HTTP $code)। আবার চেষ্টা করুন।")
                }
                break
            }

            if (redirects >= 6) {
                throw Exception("অতিরিক্ত রিডাইরেক্টের কারণে ডাউনলোড বাতিল হয়েছে।")
            }

            val activeConn = conn ?: throw Exception("কানেকশন তৈরি করা যায়নি।")
            val contentType = (activeConn.contentType ?: "").lowercase()
            if (contentType.contains("text/html")) {
                throw ApkSecurityException("ডাউনলোড লিংকটি আসল APK ফাইল নয় (HTML পেজ পাওয়া গেছে)।")
            }

            val totalBytes = activeConn.contentLengthLong.coerceAtLeast(0L)
            val totalMb = if (totalBytes > 0L) totalBytes / (1024f * 1024f) else 0f
            val maxAllowedBytes = 250L * 1024L * 1024L // 250 MB safety cap

            if (totalBytes > maxAllowedBytes) {
                throw ApkSecurityException("ফাইলের সাইজ অস্বাভাবিক বড়, নিরাপত্তার জন্য বাতিল করা হয়েছে।")
            }

            activeConn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReportPercent = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        downloaded += read
                        if (downloaded > maxAllowedBytes) {
                            throw ApkSecurityException("ডাউনলোড লিমিট অতিক্রম করেছে, নিরাপত্তার জন্য বাতিল করা হয়েছে।")
                        }
                        output.write(buffer, 0, read)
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

            if (totalBytes > 0L && tmpFile.length() != totalBytes) {
                tmpFile.delete()
                throw Exception("ডাউনলোড সম্পূর্ণ হয়নি (${tmpFile.length()} / $totalBytes bytes)। আবার চেষ্টা করুন।")
            }

            withContext(Dispatchers.Main) { onVerifying() }

            // Strict pre-install security & compatibility audit
            when (val verify = SecurityShield.verifyUpdateApk(context, tmpFile, expectedSha256)) {
                is ApkVerificationResult.Invalid -> {
                    tmpFile.delete()
                    throw ApkSecurityException(verify.userMessageBn)
                }
                is ApkVerificationResult.Valid -> {
                    if (outFile.exists()) outFile.delete()
                    if (!tmpFile.renameTo(outFile)) {
                        tmpFile.copyTo(outFile, overwrite = true)
                        tmpFile.delete()
                    }
                    Result.success(outFile to verify.sha256.take(12).uppercase())
                }
            }
        } catch (e: Exception) {
            tmpFile.delete()
            outFile.delete()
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
        if (!apkFile.exists() || !SecurityShield.hasValidApkZipHeader(apkFile)) return false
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
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
