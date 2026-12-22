package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import com.google.firebase.Timestamp
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class AndroidPackageController(private val context: Context) {

    private val appContext = context.applicationContext
    val applicationContext: Context
        get() = appContext
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val cancelledDownloads = ConcurrentHashMap<String, Boolean>()

    companion object {
        private const val UPDATE_CHANNEL_ID = "zayaan_app_updates"
        private const val PREFS_NAME = "zayaan_store_local_cache"
        private const val KEY_PENDING_REVIEWS_JSON = "pending_reviews_json"
        private const val KEY_APP_THEME_MODE = "app_theme_mode"
        private const val KEY_PENDING_INSTALL_APKS = "pending_install_apks_json"
    }

    init {
        createUpdateNotificationChannel()
    }

    private fun createUpdateNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                UPDATE_CHANNEL_ID,
                "Zayaan App Updates & Downloads",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for available updates, new releases, and completed APK downloads."
            }
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun cancelDownload(appId: String) {
        cancelledDownloads[appId] = true
    }

    /**
     * Checks if notification permission is granted (required on Android 13+).
     */
    fun isNotificationPermissionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Checks if the user has granted Android's "Install Unknown Apps" permission for Zayaan Apps.
     */
    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                appContext.packageManager.canRequestPackageInstalls()
            } catch (_: Exception) {
                true
            }
        } else {
            true
        }
    }

    /**
     * Opens the official Android system settings screen to allow installing unknown apps from Zayaan Apps.
     */
    fun buildManageUnknownAppSourcesIntent(activityContext: Context): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${activityContext.packageName}")
            )
        } else {
            null
        }
    }

    fun openManageUnknownAppSourcesSettings(activityContext: Context): Result<Unit> {
        return try {
            val intent = buildManageUnknownAppSourcesIntent(activityContext)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activityContext.startActivity(intent)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Computes the real SHA-256 hex digest of a downloaded APK file for pre-installation verification.
     */
    fun computeFileSha256(file: File): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            FileInputStream(file).use { fis ->
                var read: Int
                while (fis.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            ""
        }
    }

    private fun computeBytesSha256(bytes: ByteArray): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(bytes)
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Extracts the SHA-256 fingerprint of a PackageInfo's signing certificate.
     */
    private fun extractSigningCertificateSha256(packageInfo: PackageInfo?): String {
        if (packageInfo == null) return ""
        return try {
            val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = packageInfo.signingInfo
                val sigs = if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) {
                        signingInfo.apkContentsSigners
                    } else {
                        signingInfo.signingCertificateHistory
                    }
                } else null
                sigs?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                packageInfo.signatures?.firstOrNull()?.toByteArray()
            }
            if (certBytes != null) computeBytesSha256(certBytes) else ""
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Inspects an APK file on disk using PackageManager.getPackageArchiveInfo to extract its
     * package name, versionName, versionCode, SHA-256 file digest, signing certificate SHA-256,
     * and checks whether its signing certificate matches the currently installed package on device.
     */
    fun inspectApkArchiveInfo(file: File): ApkArchiveVerificationInfo {
        val pm = appContext.packageManager
        val fileSha = if (file.exists()) computeFileSha256(file) else ""
        val archiveInfo: PackageInfo? = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    file.absolutePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, PackageManager.GET_SIGNATURES)
            }
        } catch (_: Exception) {
            null
        }

        val pkgName = archiveInfo?.packageName ?: ""
        val verName = archiveInfo?.versionName ?: ""
        val verCode = if (archiveInfo != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                archiveInfo.versionCode.toLong()
            }
        } else 0L
        val archiveCertSha = extractSigningCertificateSha256(archiveInfo)

        var installedOnDevice = false
        var signatureMatches = true
        if (pkgName.isNotBlank()) {
            try {
                val installedInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        pkgName,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
                }
                installedOnDevice = true
                val installedCertSha = extractSigningCertificateSha256(installedInfo)
                if (archiveCertSha.isNotBlank() && installedCertSha.isNotBlank()) {
                    signatureMatches = archiveCertSha.equals(installedCertSha, ignoreCase = true)
                }
            } catch (_: Exception) {
                installedOnDevice = false
            }
        }

        return ApkArchiveVerificationInfo(
            filePath = file.absolutePath,
            fileName = file.name,
            fileSizeBytes = if (file.exists()) file.length() else 0L,
            packageName = pkgName,
            versionName = verName,
            versionCode = verCode,
            sha256Checksum = fileSha,
            signingCertSha256 = archiveCertSha,
            isInstalledOnDevice = installedOnDevice,
            signatureMatchesInstalled = signatureMatches
        )
    }

    private fun apkStorageDirectories(): List<File> = listOfNotNull(
        File(appContext.cacheDir, "apks"),
        File(appContext.filesDir, "apks"),
        appContext.externalCacheDir?.let { File(it, "apks") }
    )

    /**
     * Lists all locally downloaded APK files stored in the cache/internal APK directories.
     */
    fun listDownloadedApkFiles(): List<File> {
        return apkStorageDirectories()
            .filter { it.exists() }
            .flatMap { dir ->
                dir.listFiles { f -> f.isFile && f.name.endsWith(".apk", ignoreCase = true) }?.toList().orEmpty()
            }
            .sortedByDescending { it.lastModified() }
    }

    fun deleteDownloadedApkFile(apkFilePath: String): Boolean {
        return try {
            val file = File(apkFilePath)
            val partFile = File("$apkFilePath.part")
            val partDeleted = if (partFile.exists()) partFile.delete() else false
            val fileDeleted = if (file.exists()) file.delete() else false
            removePendingInstallByPath(apkFilePath)
            fileDeleted || partDeleted
        } catch (_: Exception) {
            false
        }
    }

    private fun recordPendingApkInstall(
        packageName: String,
        appId: String,
        versionCode: Long,
        apkFilePath: String
    ) {
        if (packageName.isBlank() && appId.isBlank()) return
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PENDING_INSTALL_APKS, "{}") ?: "{}"
            val root = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
            val key = packageName.ifBlank { appId }
            val entry = JSONObject().apply {
                put("packageName", packageName)
                put("appId", appId)
                put("versionCode", versionCode)
                put("apkFilePath", apkFilePath)
                put("recordedAt", System.currentTimeMillis())
            }
            root.put(key, entry)
            prefs.edit().putString(KEY_PENDING_INSTALL_APKS, root.toString()).apply()
        } catch (_: Exception) {
        }
    }

    private fun removePendingInstallByPath(apkFilePath: String) {
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PENDING_INSTALL_APKS, null) ?: return
            val root = runCatching { JSONObject(raw) }.getOrElse { return }
            val keysToRemove = mutableListOf<String>()
            val iter = root.keys()
            while (iter.hasNext()) {
                val key = iter.next()
                val obj = root.optJSONObject(key)
                if (obj == null || obj.optString("apkFilePath") == apkFilePath) {
                    keysToRemove.add(key)
                }
            }
            if (keysToRemove.isNotEmpty()) {
                keysToRemove.forEach { root.remove(it) }
                prefs.edit().putString(KEY_PENDING_INSTALL_APKS, root.toString()).apply()
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Automatically deletes downloaded APK packages from local storage as soon as the corresponding
     * package & version (or newer) is installed on the device. Returns package names cleaned up.
     */
    fun cleanupInstalledApkPackages(): List<String> {
        val cleanedPackages = mutableListOf<String>()

        // 1. Inspect every .apk file currently sitting in APK directories
        for (file in listDownloadedApkFiles()) {
            val archiveInfo = inspectApkArchiveInfo(file)
            if (archiveInfo.packageName.isNotBlank()) {
                val installed = getInstalledStatus(archiveInfo.packageName, archiveInfo.versionCode)
                val targetCode = archiveInfo.versionCode
                if (installed.isInstalled && (targetCode <= 0L || installed.installedVersionCode >= targetCode)) {
                    if (deleteDownloadedApkFile(file.absolutePath)) {
                        cleanedPackages.add(archiveInfo.packageName)
                    }
                }
            }
        }

        // 2. Check tracked pending installs (survives process restart after store self-update)
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PENDING_INSTALL_APKS, null)
            if (!raw.isNullOrBlank()) {
                val root = JSONObject(raw)
                val keysToRemove = mutableListOf<String>()
                val iter = root.keys()
                while (iter.hasNext()) {
                    val key = iter.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val pkg = obj.optString("packageName", "")
                    val verCode = obj.optLong("versionCode", 0L)
                    val path = obj.optString("apkFilePath", "")
                    val file = if (path.isNotBlank()) File(path) else null
                    if (pkg.isNotBlank()) {
                        val installed = getInstalledStatus(pkg, verCode)
                        if (installed.isInstalled && (verCode <= 0L || installed.installedVersionCode >= verCode)) {
                            if (path.isNotBlank() && deleteDownloadedApkFile(path)) {
                                cleanedPackages.add(pkg)
                            }
                            keysToRemove.add(key)
                        } else if (file == null || !file.exists()) {
                            keysToRemove.add(key)
                        }
                    } else if (file == null || !file.exists()) {
                        keysToRemove.add(key)
                    }
                }
                if (keysToRemove.isNotEmpty()) {
                    keysToRemove.forEach { root.remove(it) }
                    prefs.edit().putString(KEY_PENDING_INSTALL_APKS, root.toString()).apply()
                }
            }
        } catch (_: Exception) {
        }

        return cleanedPackages.distinct()
    }

    /**
     * Deletes downloaded APK files belonging to a specific installed/updated package immediately
     * when Android broadcasts ACTION_PACKAGE_ADDED or ACTION_PACKAGE_REPLACED.
     */
    fun deleteApksForInstalledPackage(packageName: String, catalogApps: List<StoreApp> = emptyList()): List<String> {
        if (packageName.isBlank()) return emptyList()
        val deletedPaths = mutableListOf<String>()
        val installed = getInstalledStatus(packageName, 0L)
        if (!installed.isInstalled) return emptyList()

        val matchingAppIds = catalogApps
            .filter { it.packageName.equals(packageName, ignoreCase = true) }
            .map { it.appId.ifBlank { it.docId }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_") }
            .filter { it.isNotBlank() }
            .toSet()

        for (file in listDownloadedApkFiles()) {
            val archiveInfo = inspectApkArchiveInfo(file)
            val matchesPkg = archiveInfo.packageName.equals(packageName, ignoreCase = true) &&
                (archiveInfo.versionCode <= 0L || installed.installedVersionCode >= archiveInfo.versionCode)
            val matchesPrefix = matchingAppIds.any { file.name.startsWith("$it-v") }
            if (matchesPkg || matchesPrefix) {
                if (deleteDownloadedApkFile(file.absolutePath)) {
                    deletedPaths.add(file.absolutePath)
                }
            }
        }

        // Also clean any tracked pending install entry for this package
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PENDING_INSTALL_APKS, null)
            if (!raw.isNullOrBlank()) {
                val root = JSONObject(raw)
                val obj = root.optJSONObject(packageName)
                if (obj != null) {
                    val path = obj.optString("apkFilePath", "")
                    if (path.isNotBlank() && deleteDownloadedApkFile(path)) {
                        deletedPaths.add(path)
                    }
                    root.remove(packageName)
                    prefs.edit().putString(KEY_PENDING_INSTALL_APKS, root.toString()).apply()
                }
            }
        } catch (_: Exception) {
        }

        return deletedPaths.distinct()
    }

    fun postStoreAnnouncementNotification(notification: StoreNotification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val androidNotification = NotificationCompat.Builder(appContext, UPDATE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(notification.title)
            .setContentText(notification.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        manager.notify(notification.id.hashCode(), androidNotification)
    }

    /**
     * Inspects the Android device's PackageManager for the given packageName and compares
     * its installed versionCode against the store catalog's latest versionCode.
     */
    fun getInstalledStatus(
        packageName: String,
        storeVersionCode: Long,
        storeVersionName: String = "",
        releaseNotes: String = ""
    ): InstalledAppStatus {
        if (packageName.isBlank()) {
            return InstalledAppStatus(packageName = "", installed = false)
        }
        return try {
            val pm = appContext.packageManager
            val packageInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            val installedCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            val installedName = packageInfo.versionName ?: ""

            val effective = resolveEffectiveStoreVersion(
                versionName = storeVersionName,
                versionCode = storeVersionCode,
                releaseNotes = releaseNotes
            )
            val remoteCode = effective.versionCode
            val remoteName = effective.versionName
            val rawTagIsSemantic = storeVersionName.isBlank() || isSemanticVersionString(storeVersionName)

            val hasUpdate = when {
                // If stored version was a non-semantic rolling tag (e.g. "app-latest") and we
                // couldn't verify a real build number > installedCode, don't falsely claim an update.
                !rawTagIsSemantic && remoteCode <= 0L && !isSemanticVersionString(remoteName) -> false
                remoteCode > 0L -> {
                    if (remoteCode == installedCode) {
                        false
                    } else if (!rawTagIsSemantic && isSemanticVersionString(remoteName) && isSemanticVersionString(installedName) &&
                        compareSemanticVersions(remoteName, installedName) == 0
                    ) {
                        false
                    } else {
                        remoteCode > installedCode
                    }
                }
                isSemanticVersionString(remoteName) && isSemanticVersionString(installedName) -> {
                    compareSemanticVersions(remoteName, installedName) > 0
                }
                else -> false
            }

            InstalledAppStatus(
                packageName = packageName,
                installed = true,
                installedVersionName = installedName,
                installedVersionCode = installedCode,
                updateAvailable = hasUpdate
            )
        } catch (_: PackageManager.NameNotFoundException) {
            InstalledAppStatus(
                packageName = packageName,
                installed = false,
                installedVersionName = null,
                installedVersionCode = 0L,
                updateAvailable = false
            )
        } catch (_: Exception) {
            InstalledAppStatus(
                packageName = packageName,
                installed = false
            )
        }
    }

    fun inspectPackage(
        packageName: String,
        remoteVersionCode: Long,
        remoteVersionName: String = "",
        releaseNotes: String = ""
    ): InstalledAppStatus = getInstalledStatus(
        packageName = packageName,
        storeVersionCode = remoteVersionCode,
        storeVersionName = remoteVersionName,
        releaseNotes = releaseNotes
    )

    fun scanCatalogStatus(apps: List<StoreApp>): Map<String, InstalledAppStatus> {
        val result = mutableMapOf<String, InstalledAppStatus>()
        for (app in apps) {
            if (app.packageName.isNotBlank()) {
                result[app.packageName] = getInstalledStatus(
                    packageName = app.packageName,
                    storeVersionCode = app.versionCode,
                    storeVersionName = app.versionName,
                    releaseNotes = app.releaseNotes
                )
            }
        }
        return result
    }

    fun inspectCatalogPackages(apps: List<StoreApp>): Map<String, InstalledAppStatus> =
        scanCatalogStatus(apps)

    fun postUpdateNotification(app: StoreApp) {
        notifyAvailableUpdates(listOf(app))
    }

    fun notifyAvailableUpdates(updatableApps: List<StoreApp>) {
        if (updatableApps.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val title = if (updatableApps.size == 1) {
            "Update available for ${updatableApps.first().appName}"
        } else {
            "${updatableApps.size} app updates available in Zayaan Apps"
        }
        val body = updatableApps.joinToString(", ") { "${it.appName} (v${it.versionName})" }

        val notification = NotificationCompat.Builder(appContext, UPDATE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        manager.notify(1001, notification)
    }

    fun downloadApkWithProgress(
        app: StoreApp,
        allowResume: Boolean = true,
        forceRedownload: Boolean = false
    ): Flow<DownloadState> = downloadApk(app, allowResume, forceRedownload)

    /**
     * Downloads an APK file from GitHub Releases with HTTP Range resume support,
     * cancellation support, duplicate detection, and SHA-256 checksum verification.
     */
    fun downloadApk(
        app: StoreApp,
        allowResume: Boolean = true,
        forceRedownload: Boolean = false
    ): Flow<DownloadState> = flow {
        val appId = app.appId.ifBlank { app.docId }
        cancelledDownloads[appId] = false

        val url = app.apkDownloadUrl.trim()
        if (url.isBlank() || (!url.startsWith("https://") && !url.startsWith("http://"))) {
            emit(DownloadState.Failed(appId, "Invalid APK download URL: must start with https://"))
            return@flow
        }

        val apkDir = File(appContext.cacheDir, "apks").apply {
            if (!exists()) mkdirs()
        }
        val safeAppPrefix = appId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val safeFileName = "$safeAppPrefix-v${app.versionCode}.apk"
        val targetFile = File(apkDir, safeFileName)
        val partFile = File(apkDir, "$safeFileName.part")

        // Delete any older cached APK files for this same app before downloading a new build
        apkDir.listFiles { f ->
            f.isFile && f.name.startsWith("$safeAppPrefix-v") && f.name != safeFileName && f.name != "$safeFileName.part"
        }?.forEach { staleFile ->
            staleFile.delete()
        }

        val shouldBypassCache = forceRedownload || url.contains("/releases/latest/", ignoreCase = true)
        if (shouldBypassCache) {
            if (targetFile.exists()) targetFile.delete()
            if (partFile.exists()) partFile.delete()
        }

        // Duplicate download detection: if verified APK already exists on disk, skip re-downloading
        if (!shouldBypassCache && targetFile.exists() && targetFile.length() > 1024L) {
            val archiveVer = inspectApkArchiveInfo(targetFile)
            val expectedSha = app.sha256Checksum.trim().lowercase()
            val verified = expectedSha.isEmpty() || expectedSha == archiveVer.sha256Checksum.lowercase()
            emit(
                DownloadState.ReadyToInstall(
                    appId = appId,
                    apkFilePath = targetFile.absolutePath,
                    versionName = archiveVer.versionName.ifBlank { app.versionName },
                    versionCode = archiveVer.versionCode.takeIf { it > 0L } ?: app.versionCode,
                    computedSha256 = archiveVer.sha256Checksum,
                    checksumVerified = verified,
                    signingCertSha256 = archiveVer.signingCertSha256,
                    signatureMatchesInstalled = archiveVer.signatureMatchesInstalled
                )
            )
            return@flow
        }

        val existingBytes = if (allowResume && partFile.exists()) partFile.length() else 0L
        emit(DownloadState.Downloading(appId, 0, existingBytes, 0L))

        try {
            var resolvedDownloadUrl = url
            // If URL is a GitHub repository root or /releases/latest page without a direct .apk filename, resolve via GitHub Releases API first
            if (url.contains("github.com/", ignoreCase = true) && !url.endsWith(".apk", ignoreCase = true)) {
                val resolvedAsset = resolveLatestGitHubReleaseAsset(url)
                    ?: resolveLatestGitHubReleaseAsset(app.githubRepoUrl)
                if (resolvedAsset != null) {
                    resolvedDownloadUrl = resolvedAsset.browserDownloadUrl
                }
            }

            fun buildDownloadRequest(targetUrl: String, rangeStart: Long): Request {
                val builder = Request.Builder()
                    .url(targetUrl)
                    .header("User-Agent", "ZayaanAppsStore-Android/1.0.0.2")
                    .header("Cache-Control", "no-cache")
                if (rangeStart > 0L) {
                    builder.header("Range", "bytes=$rangeStart-")
                }
                return builder.build()
            }

            var initialCall = httpClient.newCall(buildDownloadRequest(resolvedDownloadUrl, existingBytes)).execute()

            // Automatic GitHub Releases Asset Discovery Fallback if the hardcoded filename returned 404
            if (!initialCall.isSuccessful && initialCall.code != 206 &&
                (resolvedDownloadUrl.contains("github.com/", ignoreCase = true) || app.githubRepoUrl.contains("github.com/", ignoreCase = true))
            ) {
                initialCall.close()
                val discovered = resolveLatestGitHubReleaseAsset(resolvedDownloadUrl)
                    ?: app.githubRepoUrl.takeIf { it.isNotBlank() }?.let { resolveLatestGitHubReleaseAsset(it) }
                if (discovered != null && discovered.browserDownloadUrl != resolvedDownloadUrl) {
                    resolvedDownloadUrl = discovered.browserDownloadUrl
                    initialCall = httpClient.newCall(buildDownloadRequest(resolvedDownloadUrl, existingBytes)).execute()
                }
            }

            initialCall.use { response ->
                if (!response.isSuccessful && response.code != 206) {
                    emit(
                        DownloadState.Failed(
                            appId,
                            "GitHub Release returned HTTP ${response.code}. Tap 'Fetch Latest Release APK' or 'Download via Browser' to open GitHub Releases."
                        )
                    )
                    return@flow
                }

                val body = response.body
                if (body == null) {
                    emit(DownloadState.Failed(appId, "Empty response body from release server."))
                    return@flow
                }

                val isPartialContent = response.code == 206
                val contentLength = body.contentLength()
                val totalBytes = if (isPartialContent && contentLength > 0) {
                    existingBytes + contentLength
                } else {
                    contentLength
                }
                var downloadedBytes = if (isPartialContent) existingBytes else 0L
                val buffer = ByteArray(8 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(partFile, isPartialContent).use { output ->
                        var bytesRead: Int
                        var lastEmittedPercent = -1
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            currentCoroutineContext().ensureActive()
                            if (cancelledDownloads[appId] == true) {
                                output.flush()
                                emit(
                                    DownloadState.Paused(
                                        appId = appId,
                                        progressPercent = lastEmittedPercent.coerceAtLeast(0),
                                        downloadedBytes = downloadedBytes,
                                        totalBytes = totalBytes
                                    )
                                )
                                return@flow
                            }
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead
                            val percent = if (totalBytes > 0) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                50
                            }
                            if (percent != lastEmittedPercent) {
                                lastEmittedPercent = percent
                                emit(DownloadState.Downloading(appId, percent, downloadedBytes, totalBytes))
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (targetFile.exists()) targetFile.delete()
            partFile.renameTo(targetFile)

            val archiveVer = inspectApkArchiveInfo(targetFile)
            val expectedSha = app.sha256Checksum.trim().lowercase()
            val verified = expectedSha.isEmpty() || expectedSha == archiveVer.sha256Checksum.lowercase()

            emit(
                DownloadState.ReadyToInstall(
                    appId = appId,
                    apkFilePath = targetFile.absolutePath,
                    versionName = archiveVer.versionName.ifBlank { app.versionName },
                    versionCode = archiveVer.versionCode.takeIf { it > 0L } ?: app.versionCode,
                    computedSha256 = archiveVer.sha256Checksum,
                    checksumVerified = verified,
                    signingCertSha256 = archiveVer.signingCertSha256,
                    signatureMatchesInstalled = archiveVer.signatureMatchesInstalled
                )
            )
        } catch (e: Exception) {
            emit(
                DownloadState.Failed(
                    appId,
                    e.localizedMessage ?: "Network interruption while downloading APK from GitHub Releases."
                )
            )
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Builds the system APK installation Intent and records the APK as pending install so it is
     * automatically deleted immediately after installation completes.
     */
    fun buildApkInstallIntent(
        activityContext: Context,
        apkFilePath: String,
        appId: String = "",
        forActivityResult: Boolean = false
    ): Result<Intent> {
        return try {
            val file = File(apkFilePath)
            if (!file.exists()) {
                return Result.failure(IllegalStateException("Downloaded APK file not found at $apkFilePath"))
            }
            val archiveInfo = inspectApkArchiveInfo(file)
            recordPendingApkInstall(
                packageName = archiveInfo.packageName,
                appId = appId,
                versionCode = archiveInfo.versionCode,
                apkFilePath = file.absolutePath
            )
            val apkUri: Uri = FileProvider.getUriForFile(
                activityContext,
                "${activityContext.packageName}.fileprovider",
                file
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (!forActivityResult) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            Result.success(installIntent)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launches the standard Android system package installer confirmation dialog for a downloaded APK file.
     * Respects Android security restrictions and user confirmation requirements.
     */
    fun launchApkInstaller(activityContext: Context, apkFilePath: String, appId: String = ""): Result<Unit> {
        return buildApkInstallIntent(activityContext, apkFilePath, appId, forActivityResult = false).mapCatching { installIntent ->
            activityContext.startActivity(installIntent)
        }
    }

    fun openInstalledApp(activityContext: Context, packageName: String): Result<Unit> {
        val targetPkg = packageName.trim()
        if (targetPkg.isBlank()) {
            return Result.failure(IllegalArgumentException("Package name cannot be blank"))
        }
        return try {
            val pm = activityContext.packageManager
            val launchIntent = pm.getLaunchIntentForPackage(targetPkg)
                ?: pm.getLeanbackLaunchIntentForPackage(targetPkg)
                ?: run {
                    val mainQuery = Intent(Intent.ACTION_MAIN).apply {
                        setPackage(targetPkg)
                    }
                    val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.queryIntentActivities(mainQuery, PackageManager.ResolveInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.queryIntentActivities(mainQuery, 0)
                    }
                    val targetActivity = resolved.firstOrNull { it.activityInfo?.exported != false }?.activityInfo
                        ?: resolved.firstOrNull()?.activityInfo
                    if (targetActivity != null) {
                        Intent(Intent.ACTION_MAIN).apply {
                            setClassName(targetActivity.packageName, targetActivity.name)
                            addCategory(Intent.CATEGORY_LAUNCHER)
                        }
                    } else {
                        null
                    }
                }
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                activityContext.startActivity(launchIntent)
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("No launch activity found for $targetPkg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun uninstallPackage(activityContext: Context, packageName: String): Result<Unit> {
        return try {
            val uninstallIntent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(uninstallIntent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openDownloadUrlInBrowser(activityContext: Context, url: String): Result<Unit> {
        return try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(browserIntent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareApplicationLink(activityContext: Context, app: StoreApp): Result<Unit> {
        return try {
            val shareText = buildString {
                append("Check out ${app.appName} (v${app.versionName}) by ${app.developerName} on Zayaan Apps!\n")
                append("Web Store: https://zayaanapps.github.io/zayaan-apps/\n")
                append("Direct APK: ${app.apkDownloadUrl}")
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "${app.appName} on Zayaan Apps")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            val chooser = Intent.createChooser(sendIntent, "Share ${app.appName}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractSha256FromReleaseBody(rawBody: String): String {
        val match = Regex("""SHA-?256[^0-9a-fA-F]*([0-9a-fA-F]{64})""", RegexOption.IGNORE_CASE).find(rawBody)
        return match?.groupValues?.getOrNull(1)?.lowercase() ?: ""
    }

    /**
     * Filters out technical build metadata blocks (`Package Name`, `Version Code`, `SHA-256`,
     * `<details>...</details>`, etc.) so "What's New" always highlights actual updates, fixes, and changes.
     */
    private fun cleanGitHubReleaseNotes(rawBody: String, tagName: String): String {
        val withoutDetails = rawBody.replace(
            Regex("""<details>[\s\S]*?</details>""", RegexOption.IGNORE_CASE),
            ""
        )
        val metadataLinePrefixes = listOf(
            "### zayaan apps official store release",
            "package name:",
            "architecture:",
            "version name:",
            "version code:",
            "commit:",
            "apk sha-256 checksum:",
            "responsive web portal:",
            "direct apk assets:"
        )
        val keptLines = mutableListOf<String>()
        var compareLinkLine = ""

        for (rawLine in withoutDetails.lines()) {
            val trimmed = rawLine.trim()
            val normalizedForCheck = trimmed
                .removePrefix("- ")
                .removePrefix("* ")
                .replace("**", "")
                .replace("`", "")
                .trim()
                .lowercase()
            if (normalizedForCheck.startsWith("full changelog:") || trimmed.contains("/compare/", ignoreCase = true)) {
                compareLinkLine = trimmed
                continue
            }
            val isMetadataBoilerplate = metadataLinePrefixes.any { prefix ->
                normalizedForCheck.startsWith(prefix)
            }
            if (!isMetadataBoilerplate) {
                keptLines.add(rawLine)
            }
        }

        val cleanedContent = keptLines.joinToString("\n").trim()
        return buildString {
            if (cleanedContent.isNotBlank()) {
                append(cleanedContent)
            } else {
                append("### Latest Updates, Fixes & Changes (v$tagName)\n")
                append("- Latest GitHub Release update synced to v$tagName.\n")
                append("- Performance, stability, and UI improvements across Zayaan Apps.")
            }
            if (compareLinkLine.isNotBlank()) {
                append("\n\n")
                append(compareLinkLine)
            }
        }.trim()
    }

    fun formatExactFileSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes.toDouble() / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 10.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.2f MB", mb)
            else -> String.format(java.util.Locale.US, "%.0f KB", kb)
        }
    }

    private fun stripCodeComments(input: String): String {
        val noBlock = input.replace(Regex("""/\*[\s\S]*?\*/"""), "")
        return noBlock.lines().joinToString("\n") { line ->
            val idx = line.indexOf("//")
            if (idx >= 0 && !line.contains("://")) line.substring(0, idx) else line
        }
    }

    private fun stripXmlComments(input: String): String {
        return input.replace(Regex("""<!--[\s\S]*?-->"""), "")
    }

    private fun fetchRawText(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "ZayaanAppsStore-Android/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchRepoTreePaths(
        owner: String,
        repo: String,
        defaultBranch: String
    ): Pair<String, List<String>> {
        val branches = listOf(defaultBranch, "main", "master").distinct()
        for (branch in branches) {
            val treeStr = fetchGitHubJson("https://api.github.com/repos/$owner/$repo/git/trees/$branch?recursive=1")
                ?: continue
            try {
                val tree = JSONObject(treeStr).optJSONArray("tree") ?: continue
                val paths = mutableListOf<String>()
                for (i in 0 until tree.length()) {
                    val item = tree.optJSONObject(i) ?: continue
                    if (item.optString("type") == "blob") {
                        val p = item.optString("path", "")
                        if (p.isNotBlank()) paths.add(p)
                    }
                }
                if (paths.isNotEmpty()) return branch to paths
            } catch (_: Exception) {
                // try next branch
            }
        }
        return defaultBranch to emptyList()
    }

    private data class RepoBuildMetadata(
        val appName: String = "",
        val packageName: String = "",
        val packageSource: String = "",
        val versionName: String = "",
        val versionCode: Long = 0L
    )

    private fun resolveRepoBuildMetadata(
        owner: String,
        repo: String,
        branch: String,
        treePaths: List<String>
    ): RepoBuildMetadata {
        val appIdRegex = Regex("""\bapplicationId\s*(?:=|\s)\s*["']([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)["']""")
        val namespaceRegex = Regex("""\bnamespace\s*(?:=|\s)\s*["']([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)["']""")
        val manifestPkgRegex = Regex("""\bpackage\s*=\s*["']([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)["']""")
        val versionNameRegex = Regex("""\bversionName\s*(?:=|\s)\s*["']([^"'\s]+)["']""")
        val versionCodeRegex = Regex("""\bversionCode\s*(?:=|\s)\s*(\d+)""")
        val xmlAppNameRegex = Regex("""<string\s+[^>]*name\s*=\s*["']app_name["'][^>]*>([^<]+)</string>""")
        val manifestLabelRegex = Regex("""android:label\s*=\s*["']([^"'@][^"']*)["']""")

        var foundAppName = ""
        var foundPkg = ""
        var foundPkgSource = ""
        var fallbackPkg = ""
        var fallbackPkgSource = ""
        var foundVersionName = ""
        var foundVersionCode = 0L

        fun rawUrl(path: String): String {
            val encoded = path.split("/").joinToString("/") { Uri.encode(it) }
            return "https://raw.githubusercontent.com/$owner/$repo/$branch/$encoded"
        }

        // 1. Inspect Gradle build files from tree (prioritize app modules, ignore tests/build outputs)
        val gradleCandidates = treePaths.filter { p ->
            val l = p.lowercase()
            (l.endsWith("/build.gradle.kts") || l.endsWith("/build.gradle") ||
                l == "build.gradle.kts" || l == "build.gradle") &&
                !l.contains("/build/") && !l.contains("/androidtest/") && !l.contains("/test/")
        }.sortedBy { p ->
            val l = p.lowercase()
            when {
                l == "app/build.gradle.kts" || l == "app/build.gradle" -> 0
                l == "android/app/build.gradle.kts" || l == "android/app/build.gradle" -> 1
                l.endsWith("androidapp/build.gradle.kts") || l.endsWith("androidapp/build.gradle") -> 2
                l.endsWith("composeapp/build.gradle.kts") || l.endsWith("composeapp/build.gradle") -> 3
                l.contains("/app/") -> 4
                else -> 10
            }
        }.ifEmpty {
            listOf(
                "app/build.gradle.kts",
                "app/build.gradle",
                "android/app/build.gradle.kts",
                "android/app/build.gradle"
            )
        }.take(6)

        for (path in gradleCandidates) {
            val raw = fetchRawText(rawUrl(path)) ?: continue
            val clean = stripCodeComments(raw)
            if (foundPkg.isBlank()) {
                val m = appIdRegex.find(clean)
                if (m != null) {
                    val candidate = m.groupValues[1].trim()
                    if (candidate.contains(".") && !candidate.startsWith("$")) {
                        foundPkg = candidate
                        foundPkgSource = path
                    }
                }
            }
            if (fallbackPkg.isBlank()) {
                val ns = namespaceRegex.find(clean)?.groupValues?.getOrNull(1)?.trim() ?: ""
                if (ns.contains(".") && ns != "com.example" && !ns.startsWith("com.example.")) {
                    fallbackPkg = ns
                    fallbackPkgSource = "$path (namespace)"
                }
            }
            if (foundVersionName.isBlank()) {
                val vn = versionNameRegex.find(clean)?.groupValues?.getOrNull(1)?.trim() ?: ""
                if (vn.isNotBlank() && !vn.contains("$") && !vn.startsWith("flutter.")) {
                    foundVersionName = vn
                }
            }
            if (foundVersionCode == 0L) {
                val vc = versionCodeRegex.find(clean)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
                if (vc > 0L) foundVersionCode = vc
            }
            if (foundPkg.isNotBlank() && foundVersionName.isNotBlank() && foundVersionCode > 0L) break
        }

        // 2. Flutter pubspec.yaml for version & name
        val pubspecPath = treePaths.firstOrNull { it.equals("pubspec.yaml", ignoreCase = true) }
        if (pubspecPath != null) {
            val raw = fetchRawText(rawUrl(pubspecPath))
            if (raw != null) {
                val verMatch = Regex("""(?m)^version:\s*([0-9][0-9A-Za-z._-]*)(?:\+(\d+))?""").find(raw)
                if (verMatch != null) {
                    if (foundVersionName.isBlank()) foundVersionName = verMatch.groupValues[1].trim()
                    if (foundVersionCode == 0L) {
                        foundVersionCode = verMatch.groupValues.getOrNull(2)?.toLongOrNull() ?: 0L
                    }
                }
            }
        }

        // 3. strings.xml for exact Android app_name (skip localized values-xx/)
        val stringsCandidates = treePaths.filter { p ->
            val l = p.lowercase()
            l.endsWith("/res/values/strings.xml") && !l.contains("/build/") && !l.contains("/test/")
        }.sortedBy { p ->
            val l = p.lowercase()
            when {
                l.startsWith("app/") -> 0
                l.startsWith("android/app/") -> 1
                else -> 5
            }
        }.ifEmpty {
            listOf("app/src/main/res/values/strings.xml", "android/app/src/main/res/values/strings.xml")
        }.take(4)

        for (path in stringsCandidates) {
            val raw = fetchRawText(rawUrl(path)) ?: continue
            val clean = stripXmlComments(raw)
            val m = xmlAppNameRegex.find(clean)
            if (m != null) {
                val value = m.groupValues[1]
                    .replace("&amp;", "&")
                    .replace("\\'", "'")
                    .trim()
                if (value.isNotBlank() &&
                    !value.equals("My Application", ignoreCase = true) &&
                    !value.equals("app", ignoreCase = true)
                ) {
                    foundAppName = value
                    break
                }
            }
        }

        // 4. AndroidManifest.xml fallback for app label & package=
        val manifestCandidates = treePaths.filter { p ->
            val l = p.lowercase()
            l.endsWith("androidmanifest.xml") &&
                l.contains("/main/") &&
                !l.contains("/build/") &&
                !l.contains("/test/")
        }.take(3)

        for (path in manifestCandidates) {
            val raw = fetchRawText(rawUrl(path)) ?: continue
            val clean = stripXmlComments(raw)
            if (foundAppName.isBlank()) {
                val lm = manifestLabelRegex.find(clean)
                val labelVal = lm?.groupValues?.getOrNull(1)?.trim() ?: ""
                if (labelVal.isNotBlank() && !labelVal.equals("My Application", ignoreCase = true)) {
                    foundAppName = labelVal
                }
            }
            if (foundPkg.isBlank() && fallbackPkg.isBlank()) {
                val pm = manifestPkgRegex.find(clean)
                val pkgVal = pm?.groupValues?.getOrNull(1)?.trim() ?: ""
                if (pkgVal.contains(".") && pkgVal != "com.example" && !pkgVal.startsWith("com.example.")) {
                    fallbackPkg = pkgVal
                    fallbackPkgSource = "$path (manifest)"
                }
            }
        }

        // 5. metadata.json fallback for AI Studio Android apps
        if (foundAppName.isBlank()) {
            val metaPath = treePaths.firstOrNull { it.equals("metadata.json", ignoreCase = true) }
            if (metaPath != null) {
                val raw = fetchRawText(rawUrl(metaPath))
                if (raw != null) {
                    try {
                        val name = JSONObject(raw).optString("name", "").trim()
                        if (name.isNotBlank() &&
                            !name.equals("Untitled", ignoreCase = true) &&
                            !name.equals("New App", ignoreCase = true)
                        ) {
                            foundAppName = name
                        }
                    } catch (_: Exception) {
                        // ignore
                    }
                }
            }
        }

        return RepoBuildMetadata(
            appName = foundAppName,
            packageName = foundPkg.ifBlank { fallbackPkg },
            packageSource = if (foundPkg.isNotBlank()) foundPkgSource else fallbackPkgSource,
            versionName = foundVersionName,
            versionCode = foundVersionCode
        )
    }

    private fun parseGitHubOwnerAndRepo(rawInput: String): Pair<String, String>? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null
        val urlRegex = Regex("""github\.com/([^/\s?#]+)/([^/\s?#]+)""", RegexOption.IGNORE_CASE)
        val match = urlRegex.find(trimmed)
        if (match != null) {
            val owner = match.groupValues[1].trim()
            val repo = match.groupValues[2].removeSuffix(".git").trim()
            if (owner.isNotBlank() && repo.isNotBlank()) return owner to repo
        }
        val shorthandRegex = Regex("""^([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)$""")
        val shortMatch = shorthandRegex.find(trimmed)
        if (shortMatch != null) {
            val owner = shortMatch.groupValues[1].trim()
            val repo = shortMatch.groupValues[2].removeSuffix(".git").trim()
            if (owner.isNotBlank() && repo.isNotBlank()) return owner to repo
        }
        return null
    }

    private fun fetchGitHubJson(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "ZayaanAppsStore-Android/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchRemoteContentLength(url: String): Long {
        return try {
            val req = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "ZayaanAppsStore-Android/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    resp.header("Content-Length")?.toLongOrNull() ?: 0L
                } else 0L
            }
        } catch (_: Exception) {
            0L
        }
    }

    private fun extractApkAssetsFromRelease(releaseJson: JSONObject): List<GitHubApkAsset> {
        val assets = releaseJson.optJSONArray("assets") ?: return emptyList()
        val list = mutableListOf<GitHubApkAsset>()
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            val browserUrl = asset.optString("browser_download_url", "").trim()
            if (browserUrl.isBlank()) continue
            if (name.endsWith(".apk", ignoreCase = true) ||
                browserUrl.substringBefore("?").endsWith(".apk", ignoreCase = true)
            ) {
                val sizeBytes = asset.optLong("size", 0L)
                val rawDigest = asset.optString("digest", "").trim()
                val shaDigest = if (rawDigest.startsWith("sha256:", ignoreCase = true)) {
                    rawDigest.substringAfter(":").trim().lowercase()
                } else ""
                list.add(
                    GitHubApkAsset(
                        name = name.ifBlank { browserUrl.substringAfterLast("/") },
                        downloadUrl = browserUrl,
                        sizeBytes = sizeBytes,
                        sizeFormatted = formatExactFileSize(sizeBytes),
                        sha256Digest = if (shaDigest.length == 64) shaDigest else ""
                    )
                )
            }
        }
        return list.sortedByDescending { scoreApkAsset(it.name) }
    }

    private fun scoreApkAsset(name: String): Int {
        val lower = name.lowercase()
        var score = 0
        if (lower.contains("universal")) score += 40
        if (lower.contains("release")) score += 25
        if (lower.contains("arm64-v8a") || lower.contains("arm64")) score += 15
        if (lower.contains("signed") && !lower.contains("unsigned")) score += 10
        if (lower.contains("armeabi")) score += 5
        if (lower.contains("debug")) score -= 60
        if (lower.contains("unsigned")) score -= 50
        if (lower.contains("androidtest") || lower.contains("test")) score -= 50
        if (lower.contains("x86")) score -= 10
        return score
    }

    private fun inferCategoryFromRepo(topics: List<String>, description: String, repoName: String): String {
        val haystack = (topics + listOf(description, repoName)).joinToString(" ").lowercase()
        return when {
            listOf("game", "gaming", "arcade", "puzzle", "rpg", "unity").any { haystack.contains(it) } -> "Games"
            listOf("ai", "llm", "gemini", "gpt", "chatbot", "machine-learning", "ml").any { haystack.contains(it) } -> "AI Apps"
            listOf("education", "learning", "study", "quiz", "course", "dictionary", "quran").any { haystack.contains(it) } -> "Education"
            listOf("music", "video", "player", "movie", "stream", "podcast", "media", "radio").any { haystack.contains(it) } -> "Entertainment"
            listOf("productivity", "todo", "task", "note", "calendar", "journal", "habit", "planner").any { haystack.contains(it) } -> "Productivity"
            listOf("business", "finance", "invoice", "pos", "expense", "budget", "shop", "ecommerce").any { haystack.contains(it) } -> "Business"
            listOf("chat", "messaging", "social", "community", "forum", "messenger").any { haystack.contains(it) } -> "Social & Communication"
            listOf("utility", "utilities", "calculator", "converter", "scanner", "flashlight", "clock").any { haystack.contains(it) } -> "Utilities"
            else -> "Tools"
        }
    }

    private fun computeVersionCodeFromTag(tagName: String): Long {
        if (!isSemanticVersionString(tagName)) return 0L
        val clean = tagName.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore("+")
        val parts = clean.split('.')
        val lastSegment = parts.lastOrNull()?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
        val major = parts.getOrNull(0)?.filter { it.isDigit() }?.toLongOrNull() ?: return 0L
        val minor = parts.getOrNull(1)?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
        return if (lastSegment > 100L) {
            lastSegment
        } else {
            val patch = parts.getOrNull(2)?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
            (major * 10000L) + (minor * 100L) + patch
        }.coerceAtLeast(1L)
    }

    private fun humanizeRepoName(repo: String): String {
        return repo.replace(Regex("[-_]+"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { ch -> ch.uppercase() }
            }
    }

    /**
     * Resolves accurate repository info, latest/tagged release `.apk` assets, exact file size,
     * SHA-256 (from GitHub asset digest or release notes), real `app_name` / `applicationId` /
     * `versionName` / `versionCode` (via one Git Tree scan across Gradle, Manifest, strings.xml,
     * pubspec.yaml, metadata.json), and app icon URL from any public GitHub repo or release URL.
     */
    suspend fun resolveLatestGitHubReleaseAsset(repoOrReleaseUrl: String): ResolvedGitHubReleaseAsset? = withContext(Dispatchers.IO) {
        try {
            val (owner, repo) = parseGitHubOwnerAndRepo(repoOrReleaseUrl) ?: return@withContext null

            // 1. Query repo metadata first for default_branch, description, topics, homepage, avatar
            var defaultBranch = "main"
            var repoDescription = ""
            var homepageUrl = ""
            var ownerAvatarUrl = ""
            val topics = mutableListOf<String>()
            val repoJsonStr = fetchGitHubJson("https://api.github.com/repos/$owner/$repo")
            if (repoJsonStr != null) {
                val repoJson = JSONObject(repoJsonStr)
                defaultBranch = repoJson.optString("default_branch", "main").ifBlank { "main" }
                repoDescription = repoJson.optString("description", "").takeIf { it != "null" }?.trim() ?: ""
                homepageUrl = repoJson.optString("homepage", "").takeIf { it != "null" }?.trim() ?: ""
                ownerAvatarUrl = repoJson.optJSONObject("owner")?.optString("avatar_url", "")?.trim() ?: ""
                val topicsArr = repoJson.optJSONArray("topics")
                if (topicsArr != null) {
                    for (i in 0 until topicsArr.length()) {
                        val t = topicsArr.optString(i, "").trim()
                        if (t.isNotBlank()) topics.add(t)
                    }
                }
            }

            // 2. Check if user pasted a specific release tag URL
            val tagMatch = Regex("""/releases/tag/([^/?#]+)""", RegexOption.IGNORE_CASE).find(repoOrReleaseUrl)
            var releaseJson: JSONObject? = null
            var apkAssets: List<GitHubApkAsset> = emptyList()

            if (tagMatch != null) {
                val requestedTag = tagMatch.groupValues[1].trim()
                val tagJsonStr = fetchGitHubJson("https://api.github.com/repos/$owner/$repo/releases/tags/$requestedTag")
                if (tagJsonStr != null) {
                    val candidate = JSONObject(tagJsonStr)
                    val found = extractApkAssetsFromRelease(candidate)
                    if (found.isNotEmpty()) {
                        releaseJson = candidate
                        apkAssets = found
                    }
                }
            }

            // 3. Otherwise try /releases/latest first
            if (releaseJson == null) {
                val latestJsonStr = fetchGitHubJson("https://api.github.com/repos/$owner/$repo/releases/latest")
                if (latestJsonStr != null) {
                    val candidate = JSONObject(latestJsonStr)
                    val found = extractApkAssetsFromRelease(candidate)
                    if (found.isNotEmpty()) {
                        releaseJson = candidate
                        apkAssets = found
                    }
                }
            }

            // 4. Fallback to /releases?per_page=10 (supports pre-releases or repos without a 'latest' tag)
            if (releaseJson == null) {
                val releasesArrStr = fetchGitHubJson("https://api.github.com/repos/$owner/$repo/releases?per_page=10")
                if (releasesArrStr != null) {
                    val arr = JSONArray(releasesArrStr)
                    for (i in 0 until arr.length()) {
                        val candidate = arr.optJSONObject(i) ?: continue
                        val found = extractApkAssetsFromRelease(candidate)
                        if (found.isNotEmpty()) {
                            releaseJson = candidate
                            apkAssets = found
                            break
                        }
                    }
                }
            }

            val finalRelease = releaseJson ?: return@withContext null
            val primaryAsset = apkAssets.firstOrNull() ?: return@withContext null

            val rawTag = finalRelease.optString("tag_name", "").removePrefix("v").removePrefix("V").trim()
            val releaseTitle = finalRelease.optString("name", "").trim()
            val htmlUrl = finalRelease.optString("html_url", "https://github.com/$owner/$repo/releases/latest")
            val rawBody = finalRelease.optString("body", "")
            val releaseTextMeta = extractVersionInfoFromText(rawBody, releaseTitle, primaryAsset.name)
            val tagLooksLikeVersion = isSemanticVersionString(rawTag)

            // Single Git Tree fetch used for Gradle/Manifest/strings.xml AND icon discovery
            val (resolvedBranch, treePaths) = fetchRepoTreePaths(owner, repo, defaultBranch)
            val buildMeta = resolveRepoBuildMetadata(owner, repo, resolvedBranch, treePaths)
            val exactIcon = resolveExactAppIconUrlFromTree(owner, repo, resolvedBranch, treePaths) ?: ""
            val suggestedCategory = inferCategoryFromRepo(topics, repoDescription, repo)

            val finalVersionName = when {
                tagLooksLikeVersion -> rawTag
                releaseTextMeta.versionName.isNotBlank() -> releaseTextMeta.versionName
                buildMeta.versionName.isNotBlank() -> buildMeta.versionName
                rawTag.isNotBlank() -> rawTag
                else -> ""
            }
            val finalVersionCode = when {
                releaseTextMeta.versionCode > 0L -> releaseTextMeta.versionCode
                buildMeta.versionCode > 0L -> buildMeta.versionCode
                isSemanticVersionString(finalVersionName) -> computeVersionCodeFromTag(finalVersionName)
                else -> 0L
            }
            val releaseNotes = cleanGitHubReleaseNotes(rawBody, finalVersionName.ifBlank { rawTag })

            // Prefer GitHub's verified asset SHA-256 digest if present, otherwise parse release body
            val parsedSha256 = primaryAsset.sha256Digest.ifBlank {
                extractSha256FromReleaseBody(rawBody)
            }

            // Real file size from GitHub asset or HEAD Content-Length (never fake a placeholder size!)
            val exactBytes = if (primaryAsset.sizeBytes > 0L) {
                primaryAsset.sizeBytes
            } else {
                fetchRemoteContentLength(primaryAsset.downloadUrl)
            }
            val formattedSize = formatExactFileSize(exactBytes)
            val finalAppName = buildMeta.appName.ifBlank { humanizeRepoName(repo) }

            ResolvedGitHubReleaseAsset(
                owner = owner,
                repo = repo,
                tagName = finalVersionName,
                versionCode = finalVersionCode,
                assetName = primaryAsset.name,
                browserDownloadUrl = primaryAsset.downloadUrl,
                fileSizeFormatted = formattedSize,
                releaseNotes = releaseNotes,
                releaseHtmlUrl = htmlUrl,
                sha256Checksum = parsedSha256,
                packageName = buildMeta.packageName,
                iconUrl = exactIcon,
                sizeBytes = exactBytes,
                apkAssets = apkAssets,
                repoName = finalAppName,
                repoDescription = repoDescription,
                homepageUrl = homepageUrl,
                defaultBranch = resolvedBranch,
                suggestedCategory = suggestedCategory,
                ownerAvatarUrl = ownerAvatarUrl,
                packageNameSource = buildMeta.packageSource
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Locates the highest-resolution real launcher/app icon PNG/JPG/WebP from the already-fetched
     * GitHub file tree, falling back to a short HEAD probe of standard paths if the tree is empty.
     */
    private fun resolveExactAppIconUrlFromTree(
        owner: String,
        repo: String,
        branch: String,
        treePaths: List<String>
    ): String? {
        val imageExts = listOf(".png", ".webp", ".jpg", ".jpeg")

        fun scoreIconPath(path: String): Int {
            val lower = path.lowercase()
            if (imageExts.none { lower.endsWith(it) }) return -1
            if (lower.contains("screenshot") || lower.contains("banner") || lower.contains("feature_graphic")) return -1
            var score = 0
            if (lower.contains("fastlane") && lower.contains("icon")) score += 120
            if (lower.contains("mipmap-xxxhdpi") && lower.contains("ic_launcher")) score += 110
            if (lower.contains("mipmap-xxhdpi") && lower.contains("ic_launcher")) score += 100
            if (lower.contains("mipmap-xhdpi") && lower.contains("ic_launcher")) score += 90
            if (lower.contains("mipmap-hdpi") && lower.contains("ic_launcher")) score += 75
            if (lower.contains("ic_launcher_round")) score -= 3
            if (lower.contains("ic_launcher_foreground") || lower.contains("launcher_icon")) score += 85
            if (lower.contains("playstore") || lower.contains("play_store")) score += 115
            if (lower.endsWith("app_icon.png") || lower.endsWith("icon.png")) score += 95
            if (lower.contains("zayaan_logo")) score += 105
            if (lower.contains("logo") && (lower.contains("drawable") || lower.contains("assets") || !lower.contains("/"))) score += 70
            if (lower.contains("icon") && (lower.contains("drawable") || lower.contains("assets") || lower.contains("images") || !lower.contains("/"))) score += 65
            if (lower.contains("foreground")) score += 5
            if (lower.contains("monochrome") || lower.contains("notification") || lower.contains("background")) score -= 40
            if (lower.endsWith(".png")) score += 5
            if (lower.endsWith(".webp")) score += 3
            return score
        }

        if (treePaths.isNotEmpty()) {
            var bestPath = ""
            var bestScore = 0
            for (path in treePaths) {
                val score = scoreIconPath(path)
                if (score > bestScore) {
                    bestScore = score
                    bestPath = path
                }
            }
            if (bestPath.isNotBlank()) {
                val encodedPath = bestPath.split("/").joinToString("/") { Uri.encode(it) }
                return "https://raw.githubusercontent.com/$owner/$repo/$branch/$encodedPath"
            }
        }

        val fallbackPaths = listOf(
            "fastlane/metadata/android/en-US/images/icon.png",
            "app/src/main/ic_launcher-playstore.png",
            "app/src/main/res/mipmap-xxxhdpi/ic_launcher.png",
            "app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp",
            "app/src/main/res/drawable/zayaan_logo_badge.jpg",
            "app/src/main/res/drawable/ic_launcher.png",
            "app/src/main/res/drawable/app_icon.png",
            "assets/icon.png",
            "assets/logo.png",
            "icon.png",
            "logo.png"
        )
        for (path in fallbackPaths) {
            try {
                val contentUrl = "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
                val req = Request.Builder().url(contentUrl).head().build()
                httpClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) return contentUrl
                }
            } catch (_: Exception) {
                // continue
            }
        }
        return null
    }

    /**
     * Downloads an APK temporarily to cache, verifies its EXACT byte size, SHA-256 checksum,
     * and inspects it with Android's `PackageManager.getPackageArchiveInfo` to extract the
     * 100% real packageName, app label, versionName, versionCode, and minSdkVersion.
     * Supports coroutine cancellation and deletes the temp file automatically when finished.
     */
    suspend fun inspectRemoteApkUrl(
        apkUrl: String,
        onProgress: (Int) -> Unit = {}
    ): Result<InspectedApkDetails> = withContext(Dispatchers.IO) {
        val tempFile = File(appContext.cacheDir, "inspect_${System.currentTimeMillis()}.apk")
        try {
            val req = Request.Builder()
                .url(apkUrl.trim())
                .header("User-Agent", "ZayaanAppsStore-Android/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("HTTP ${resp.code} while downloading APK")
                    )
                }
                val body = resp.body ?: return@withContext Result.failure(
                    IllegalStateException("Empty response body")
                )
                val totalBytes = body.contentLength()
                val digest = MessageDigest.getInstance("SHA-256")
                var bytesCopied = 0L
                var lastReported = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            bytesCopied += read
                            if (totalBytes > 0L) {
                                val pct = ((bytesCopied * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastReported) {
                                    lastReported = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }

                val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
                val actualSize = tempFile.length()
                val pm = appContext.packageManager
                val archiveInfo: PackageInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageArchiveInfo(
                        tempFile.absolutePath,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageArchiveInfo(tempFile.absolutePath, 0)
                }

                if (archiveInfo == null || archiveInfo.packageName.isNullOrBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("Downloaded file is not a valid Android APK")
                    )
                }

                val appInfo = archiveInfo.applicationInfo
                var appLabel = ""
                var minSdk = 0
                if (appInfo != null) {
                    appInfo.sourceDir = tempFile.absolutePath
                    appInfo.publicSourceDir = tempFile.absolutePath
                    val nonLocalized = appInfo.nonLocalizedLabel?.toString()?.trim().orEmpty()
                    val fromRes = if (appInfo.labelRes != 0) {
                        try {
                            pm.getResourcesForApplication(appInfo).getString(appInfo.labelRes).trim()
                        } catch (_: Exception) {
                            ""
                        }
                    } else ""
                    val fromPm = try {
                        pm.getApplicationLabel(appInfo)?.toString()?.trim().orEmpty()
                    } catch (_: Exception) {
                        ""
                    }
                    val picked = sequenceOf(nonLocalized, fromRes, fromPm)
                        .firstOrNull {
                            it.isNotBlank() &&
                                !it.startsWith("@") &&
                                !it.equals(archiveInfo.packageName, ignoreCase = true)
                        }.orEmpty()
                    appLabel = picked
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        minSdk = appInfo.minSdkVersion
                    }
                }

                val verCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    archiveInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    archiveInfo.versionCode.toLong()
                }

                Result.success(
                    InspectedApkDetails(
                        packageName = archiveInfo.packageName,
                        appLabel = appLabel,
                        versionName = archiveInfo.versionName ?: "",
                        versionCode = verCode,
                        sizeBytes = actualSize,
                        sizeFormatted = formatExactFileSize(actualSize),
                        sha256 = sha256,
                        minSdkVersion = minSdk
                    )
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    /**
     * Queries https://api.github.com/repos/zayaanapps/zayaan-apps/releases/latest
     * to check if a newer 1.0.0.X release tag of Zayaan Apps Store itself was built on GitHub Actions.
     */
    suspend fun fetchLatestGitHubStoreRelease(): StoreApp? = withContext(Dispatchers.IO) {
        val resolved = resolveLatestGitHubReleaseAsset("https://github.com/zayaanapps/zayaan-apps")
            ?: return@withContext null
        StoreApp(
            appId = "zayaan-apps-store",
            appName = "Zayaan Apps Store",
            packageName = "com.zayaanapps.store",
            category = "Tools",
            developerName = "Zayaan Apps Official",
            description = "The official Zayaan Apps Android App Store & Web Distribution client. Discover, download, verify, and update official Zayaan Android applications directly from GitHub Releases with real-time version tracking.",
            shortDescription = "Official Zayaan Apps Android marketplace & GitHub Releases distribution client.",
            versionName = resolved.tagName,
            versionCode = resolved.versionCode,
            apkDownloadUrl = resolved.browserDownloadUrl,
            apkFileSize = resolved.fileSizeFormatted,
            releaseNotes = resolved.releaseNotes,
            sha256Checksum = resolved.sha256Checksum,
            githubRepoUrl = "https://github.com/${resolved.owner}/${resolved.repo}",
            featured = true,
            editorsChoice = true,
            essential = true,
            published = true
        )
    }

    fun saveLocalReviewsBackup(reviews: List<AppReview>) {
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val arr = JSONArray()
            reviews.forEach { review ->
                val obj = JSONObject().apply {
                    put("id", review.id)
                    put("appId", review.appId)
                    put("appName", review.appName)
                    put("userId", review.userId)
                    put("userName", review.userName)
                    put("rating", review.rating)
                    put("comment", review.comment)
                    put("verifiedInstall", review.verifiedInstall)
                    put("helpfulCount", review.helpfulCount)
                    put("developerReply", review.developerReply)
                    put("flagged", review.flagged)
                    put("createdAtMillis", review.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                    put("updatedAtMillis", review.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
                }
                arr.put(obj)
            }
            prefs.edit().putString(KEY_PENDING_REVIEWS_JSON, arr.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun loadLocalReviewsBackup(): List<AppReview> {
        return try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PENDING_REVIEWS_JSON, null) ?: return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val appId = obj.optString("appId", "")
                    if (id.isBlank() || appId.isBlank()) continue
                    val createdMillis = obj.optLong("createdAtMillis", 0L)
                    val updatedMillis = obj.optLong("updatedAtMillis", 0L)
                    add(
                        AppReview(
                            id = id,
                            appId = appId,
                            appName = obj.optString("appName", appId),
                            userId = obj.optString("userId", "guest-preview"),
                            userName = obj.optString("userName", "Zayaan User"),
                            rating = obj.optLong("rating", 5L).coerceIn(1L, 5L),
                            comment = obj.optString("comment", ""),
                            verifiedInstall = obj.optBoolean("verifiedInstall", false),
                            helpfulCount = obj.optLong("helpfulCount", 0L).coerceAtLeast(0L),
                            developerReply = obj.optString("developerReply", ""),
                            flagged = obj.optBoolean("flagged", false),
                            createdAt = if (createdMillis > 0L) Timestamp(Date(createdMillis)) else null,
                            updatedAt = if (updatedMillis > 0L) Timestamp(Date(updatedMillis)) else null
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearLocalReviewsBackup() {
        try {
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_PENDING_REVIEWS_JSON)
                .apply()
        } catch (_: Exception) {
        }
    }

    fun getSavedThemeMode(): AppThemeMode {
        return try {
            val raw = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_APP_THEME_MODE, AppThemeMode.SYSTEM.name)
            AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
        } catch (_: Exception) {
            AppThemeMode.SYSTEM
        }
    }

    fun saveThemeMode(mode: AppThemeMode) {
        try {
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_APP_THEME_MODE, mode.name)
                .apply()
        } catch (_: Exception) {
        }
    }
}
