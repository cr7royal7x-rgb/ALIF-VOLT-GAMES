package com.example.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

sealed class ApkVerificationResult {
    data class Valid(
        val packageName: String,
        val versionCode: Long,
        val versionName: String,
        val sha256: String
    ) : ApkVerificationResult()

    data class Invalid(
        val code: String,
        val userMessageBn: String
    ) : ApkVerificationResult()
}

data class SecurityStatus(
    val isHttpsEnforced: Boolean,
    val signatureDigestShort: String,
    val isOfficialPackage: Boolean
)

/**
 * Shared runtime security & APK integrity guard for both Royal Ludo and Royal Chess.
 * Prevents tampered/malicious APK installs, insecure downloads, and confusing
 * Android "App not installed" errors by validating every update before launching
 * the PackageInstaller.
 */
object SecurityShield {

    private val TRUSTED_UPDATE_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com",
        "cr7royal7x-rgb.github.io"
    )

    private val ZIP_MAGIC = byteArrayOf(0x50, 0x4B, 0x03, 0x04)
    private val SHA256_HEX_REGEX = Regex("^[a-fA-F0-9]{64}$")
    private val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")

    fun isTrustedHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
            val host = uri.host?.lowercase(Locale.US) ?: return false
            if (scheme != "https") return false
            if (uri.userInfo != null) return false
            host in TRUSTED_UPDATE_HOSTS
        } catch (_: Exception) {
            false
        }
    }

    fun isValidSha256Hex(value: String): Boolean = SHA256_HEX_REGEX.matches(value.trim())

    fun sanitizeRoomCode(raw: String): String =
        raw.uppercase(Locale.US).filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)

    fun isValidRoomCode(raw: String): Boolean = ROOM_CODE_REGEX.matches(raw)

    fun sanitizeDisplayName(raw: String): String =
        raw.replace(Regex("[\\u0000-\\u001F\\u007F<>\"'`]"), "")
            .trim()
            .take(28)
            .ifEmpty { "Royal Player" }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun sha256ConstantTimeEquals(a: String, b: String): Boolean {
        val x = a.trim().lowercase(Locale.US).toByteArray(Charsets.UTF_8)
        val y = b.trim().lowercase(Locale.US).toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(x, y)
    }

    fun hasValidApkZipHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 100_000L) return false
        return try {
            val header = ByteArray(4)
            val read = FileInputStream(file).use { it.read(header) }
            read == 4 && header.contentEquals(ZIP_MAGIC)
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    fun getSignerSha256Set(info: PackageInfo): Set<String> {
        val digest = MessageDigest.getInstance("SHA-256")
        val rawCerts = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            info.signatures
        } ?: return emptySet()

        return rawCerts.map { sig ->
            digest.reset()
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    @Suppress("DEPRECATION")
    fun getInstalledPackageInfo(context: Context): PackageInfo? {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(flags.toLong())
                )
            } else {
                pm.getPackageInfo(context.packageName, flags)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(context: Context, apkPath: String): PackageInfo? {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkPath,
                    PackageManager.PackageInfoFlags.of(flags.toLong())
                )
            } else {
                pm.getPackageArchiveInfo(apkPath, flags)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    fun versionCodeOf(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }
    }

    fun inspectDeviceSecurity(context: Context): SecurityStatus {
        val installed = getInstalledPackageInfo(context)
        val signers = installed?.let { getSignerSha256Set(it) }.orEmpty()
        val shortDigest = signers.firstOrNull()?.take(8)?.uppercase(Locale.US) ?: "LOCAL"
        return SecurityStatus(
            isHttpsEnforced = true,
            signatureDigestShort = shortDigest,
            isOfficialPackage = context.packageName == "com.aistudio.royalchess.kvrxqm"
        )
    }

    /**
     * Full pre-install security & compatibility audit to guarantee clean upgrades
     * (prevents malicious/corrupt APKs and catches version/signature mismatches
     * before Android shows a cryptic "App not installed" screen).
     */
    fun verifyUpdateApk(
        context: Context,
        apkFile: File,
        expectedSha256: String = ""
    ): ApkVerificationResult {
        if (!hasValidApkZipHeader(apkFile)) {
            return ApkVerificationResult.Invalid(
                code = "CORRUPT_OR_NOT_APK",
                userMessageBn = "ডাউনলোড করা ফাইলটি সম্পূর্ণ বা আসল APK নয় (ভাইরাস সুরক্ষায় বাতিল করা হয়েছে)। দয়া করে আবার Update চাপুন।"
            )
        }

        val actualSha = try {
            computeSha256(apkFile)
        } catch (_: Exception) {
            return ApkVerificationResult.Invalid(
                code = "HASH_FAILED",
                userMessageBn = "ফাইল সিকিউরিটি চেক করা যায়নি। আবার চেষ্টা করুন।"
            )
        }

        val expected = expectedSha256.trim()
        if (expected.isNotEmpty()) {
            if (!isValidSha256Hex(expected) || !sha256ConstantTimeEquals(actualSha, expected)) {
                return ApkVerificationResult.Invalid(
                    code = "SHA256_MISMATCH",
                    userMessageBn = "সিকিউরিটি সতর্কতা: ফাইলটির SHA-256 হ্যাশ মেলেনি! নিরাপত্তার জন্য ইনস্টল বাতিল করা হয়েছে।"
                )
            }
        }

        val archiveInfo = getArchivePackageInfo(context, apkFile.absolutePath)
            ?: return ApkVerificationResult.Invalid(
                code = "INVALID_ARCHIVE",
                userMessageBn = "APK ফাইলটি নষ্ট বা ইনকমপ্লিট। আবার ডাউনলোড করুন যাতে App not installed না দেখায়।"
            )

        if (archiveInfo.packageName != context.packageName) {
            return ApkVerificationResult.Invalid(
                code = "PACKAGE_MISMATCH",
                userMessageBn = "সিকিউরিটি সতর্কতা: এটি ভিন্ন অ্যাপের APK ফাইল! নিরাপত্তার জন্য ইনস্টল ব্লক করা হয়েছে।"
            )
        }

        val installedInfo = getInstalledPackageInfo(context)
        val installedCode = installedInfo?.let { versionCodeOf(it) } ?: 0L
        val archiveCode = versionCodeOf(archiveInfo)
        if (archiveCode <= installedCode) {
            return ApkVerificationResult.Invalid(
                code = "VERSION_NOT_NEWER",
                userMessageBn = "আপনার ফোনে ইতিমধ্যেই সমান বা নতুন ভার্সন ইনস্টল করা আছে (v${installedInfo?.versionName ?: "?"})। পুরনো ফাইল ইনস্টল করলে App not installed দেখায়।"
            )
        }

        val installedSigners = installedInfo?.let { getSignerSha256Set(it) }.orEmpty()
        val archiveSigners = getSignerSha256Set(archiveInfo)
        if (installedSigners.isNotEmpty() && archiveSigners.isNotEmpty() &&
            installedSigners.intersect(archiveSigners).isEmpty()
        ) {
            return ApkVerificationResult.Invalid(
                code = "SIGNATURE_MISMATCH",
                userMessageBn = "নতুন APK-এর ডিজিটাল সিগনেচার আগের অ্যাপের সাথে মেলেনি — সরাসরি আপডেট করলে Android \"App not installed\" দেখাবে। নিশ্চিত করুন আপনি একই অফিসিয়াল সাইন করা বিল্ড ব্যবহার করছেন।"
            )
        }

        return ApkVerificationResult.Valid(
            packageName = archiveInfo.packageName,
            versionCode = archiveCode,
            versionName = archiveInfo.versionName ?: archiveCode.toString(),
            sha256 = actualSha
        )
    }
}
