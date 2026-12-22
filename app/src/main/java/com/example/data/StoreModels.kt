package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

val STORE_CATEGORIES = listOf(
    "Games",
    "Tools",
    "AI Apps",
    "Entertainment",
    "Productivity",
    "Education",
    "Utilities",
    "Business",
    "Social & Communication",
    "Other"
)

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    POPULARITY("Most Popular"),
    HIGHEST_RATED("Highest Rated"),
    RECENTLY_UPDATED("Recently Updated"),
    RECENTLY_ADDED("Recently Added"),
    ALPHABETICAL("Alphabetical (A-Z)"),
    FILE_SIZE("Smallest Size")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Keep
@IgnoreExtraProperties
data class StoreApp(
    @DocumentId val docId: String = "",
    val appId: String = "",
    val appName: String = "",
    val packageName: String = "",
    val category: String = "Tools",
    val developerName: String = "",
    val description: String = "",
    val shortDescription: String = "",
    val iconUrl: String = "",
    val screenshots: List<String> = emptyList(),
    val versionName: String = "",
    val versionCode: Long = 1L,
    val apkDownloadUrl: String = "",
    val apkFileSize: String = "",
    val releaseNotes: String = "",
    val featured: Boolean = false,
    val editorsChoice: Boolean = false,
    val essential: Boolean = false,
    val published: Boolean = true,
    val downloadCount: Long = 0L,
    val ratingSum: Long = 0L,
    val reviewCount: Long = 0L,
    val sha256Checksum: String = "",
    val minAndroidSdk: Long = 24L,
    val targetAndroidSdk: Long = 36L,
    val architecture: String = "",
    val permissionsList: List<String> = emptyList(),
    val privacyPolicyUrl: String = "",
    val websiteUrl: String = "",
    val supportEmail: String = "zayaanapps@gmail.com",
    val githubRepoUrl: String = "",
    val promoVideoUrl: String = "",
    val offlineCapable: Boolean = true,
    val pageViews: Long = 0L,
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val averageRating: Double
        get() = if (reviewCount > 0L) (ratingSum.toDouble() / reviewCount.toDouble()).coerceIn(0.0, 5.0) else 0.0
}

@Keep
@IgnoreExtraProperties
data class StoreCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val displayOrder: Long = 0L,
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val docId: String
        get() = id
}

private val ADMIN_EXACT_EMAILS = setOf(
    "zayaanapps@gmail.com",
    "themadkafi@gmail.com",
    "ckoud0@mail.com",
    "abdullahilkuafi@gmail.com"
)

fun isAdminEmail(email: String?): Boolean {
    val normalized = email?.trim()?.lowercase()?.takeIf { it.contains("@") } ?: return false
    if (normalized in ADMIN_EXACT_EMAILS) return true
    val localPart = normalized.substringBefore("@")
    val domainPart = normalized.substringAfter("@")
    return localPart == "zayaanapps" && domainPart.isNotBlank() && !domainPart.contains("@")
}

@Keep
@IgnoreExtraProperties
data class UserPreference(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val darkMode: Boolean = true,
    val themeMode: String = "SYSTEM",
    val notifyUpdates: Boolean = true,
    val bookmarkedAppIds: List<String> = emptyList(),
    val favoriteAppIds: List<String> = emptyList(),
    val recentlyViewedAppIds: List<String> = emptyList(),
    val downloadedAppIds: List<String> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserInstalledAppRecord(
    @DocumentId val id: String = "",
    val appId: String = "",
    val appName: String = "",
    val packageName: String = "",
    val installed: Boolean = false,
    val installedVersionName: String = "",
    val installedVersionCode: Long = 0L,
    val remoteVersionName: String = "",
    val remoteVersionCode: Long = 0L,
    val updateAvailable: Boolean = false,
    val deviceModel: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeviceDownloadCommand(
    @DocumentId val id: String = "",
    val commandId: String = "",
    val appId: String = "",
    val appName: String = "",
    val packageName: String = "",
    val action: String = "DOWNLOAD",
    val status: String = "PENDING",
    val sourcePlatform: String = "WEB",
    val requestedVersionCode: Long = 0L,
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppReview(
    @DocumentId val id: String = "",
    val appId: String = "",
    val appName: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val verifiedInstall: Boolean = false,
    val helpfulCount: Long = 0L,
    val developerReply: String = "",
    val flagged: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppCollection(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val appIds: List<String> = emptyList(),
    val authorUid: String = "",
    @get:PropertyName("isPublic") @PropertyName("isPublic")
    val isPublic: Boolean = true,
    val featured: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeveloperSubmission(
    @DocumentId val id: String = "",
    val appId: String = "",
    val appName: String = "",
    val packageName: String = "",
    val category: String = "Tools",
    val developerName: String = "",
    val description: String = "",
    val versionName: String = "",
    val versionCode: Long = 1L,
    val apkDownloadUrl: String = "",
    val apkFileSize: String = "",
    val sha256Checksum: String = "",
    val releaseNotes: String = "",
    val privacyPolicyUrl: String = "",
    val supportEmail: String = "zayaanapps@gmail.com",
    val status: String = "PENDING",
    val reviewNote: String = "",
    val submitterUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "ANNOUNCEMENT",
    val targetAppId: String = "",
    val published: Boolean = true,
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppReport(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val targetType: String = "APP",
    val reason: String = "",
    val details: String = "",
    val reporterUid: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppVersionRecord(
    @DocumentId val id: String = "",
    val appId: String = "",
    val versionName: String = "",
    val versionCode: Long = 1L,
    val apkDownloadUrl: String = "",
    val apkFileSize: String = "",
    val sha256Checksum: String = "",
    val changelog: String = "",
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "admin",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogRecord(
    @DocumentId val id: String = "",
    val action: String = "",
    val targetType: String = "APP",
    val targetId: String = "",
    val summary: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class DeveloperProfileSummary(
    val developerName: String,
    val supportEmail: String,
    val websiteUrl: String,
    val githubRepoUrl: String,
    val privacyPolicyUrl: String,
    val apps: List<StoreApp>,
    val totalDownloads: Long,
    val totalReviews: Long,
    val averageRating: Double
)

data class ApkArchiveVerificationInfo(
    val filePath: String,
    val fileName: String,
    val fileSizeBytes: Long,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val sha256Checksum: String,
    val signingCertSha256: String,
    val isInstalledOnDevice: Boolean,
    val signatureMatchesInstalled: Boolean
)

data class GitHubApkAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long = 0L,
    val sizeFormatted: String = "",
    val sha256Digest: String = ""
)

data class InspectedApkDetails(
    val packageName: String,
    val appLabel: String,
    val versionName: String,
    val versionCode: Long,
    val sizeBytes: Long,
    val sizeFormatted: String,
    val sha256: String,
    val minSdkVersion: Int = 0
)

data class ResolvedGitHubReleaseAsset(
    val owner: String,
    val repo: String,
    val tagName: String,
    val versionCode: Long,
    val assetName: String,
    val browserDownloadUrl: String,
    val fileSizeFormatted: String,
    val releaseNotes: String,
    val releaseHtmlUrl: String,
    val sha256Checksum: String = "",
    val packageName: String = "",
    val iconUrl: String = "",
    val sizeBytes: Long = 0L,
    val apkAssets: List<GitHubApkAsset> = emptyList(),
    val repoName: String = "",
    val repoDescription: String = "",
    val homepageUrl: String = "",
    val defaultBranch: String = "main",
    val suggestedCategory: String = "",
    val ownerAvatarUrl: String = "",
    val packageNameSource: String = ""
)

data class InstalledAppStatus(
    val packageName: String,
    val installed: Boolean,
    val installedVersionName: String? = null,
    val installedVersionCode: Long = 0L,
    val updateAvailable: Boolean = false
) {
    val isInstalled: Boolean
        get() = installed
}

typealias InstalledPackageStatus = InstalledAppStatus

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(
        val appId: String,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : DownloadState
    data class Paused(
        val appId: String,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : DownloadState
    data class ReadyToInstall(
        val appId: String,
        val apkFilePath: String,
        val versionName: String = "",
        val versionCode: Long = 0L,
        val computedSha256: String = "",
        val checksumVerified: Boolean = true,
        val signingCertSha256: String = "",
        val signatureMatchesInstalled: Boolean = true
    ) : DownloadState
    data class Failed(val appId: String, val message: String) : DownloadState {
        val errorMessage: String
            get() = message
    }
}

private val SEMANTIC_VERSION_PREFIX_REGEX = Regex("""^\d+(?:\.\d+)+""")

data class ExtractedVersionInfo(
    val versionName: String = "",
    val versionCode: Long = 0L
)

fun isSemanticVersionString(version: String): Boolean {
    val clean = version.trim().removePrefix("v").removePrefix("V")
    return SEMANTIC_VERSION_PREFIX_REGEX.containsMatchIn(clean)
}

fun formatDisplayVersion(version: String): String {
    val clean = version.trim()
    if (clean.isBlank()) return "—"
    val stripped = clean.removePrefix("v").removePrefix("V")
    return if (isSemanticVersionString(stripped)) "v$stripped" else clean
}

fun compareSemanticVersions(a: String, b: String): Int {
    val cleanA = a.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore("+")
    val cleanB = b.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore("+")
    if (!isSemanticVersionString(cleanA) || !isSemanticVersionString(cleanB)) return 0
    val partsA = cleanA.split('.').mapNotNull { it.filter(Char::isDigit).toLongOrNull() }
    val partsB = cleanB.split('.').mapNotNull { it.filter(Char::isDigit).toLongOrNull() }
    val maxLen = maxOf(partsA.size, partsB.size)
    for (i in 0 until maxLen) {
        val pa = partsA.getOrElse(i) { 0L }
        val pb = partsB.getOrElse(i) { 0L }
        if (pa != pb) return pa.compareTo(pb)
    }
    return 0
}

fun extractVersionInfoFromText(vararg sources: String): ExtractedVersionInfo {
    var foundName = ""
    var foundCode = 0L
    val versionLineRegex = Regex(
        """(?i)\bversion\s*[:=\-]?\s*v?(\d+(?:\.\d+)+)(?:\s*\(\s*(?:build|code|ver)?\s*[:#]?\s*(\d+)\s*\))?"""
    )
    val buildRegex = Regex(
        """(?i)(?:\(\s*(?:build|code|version\s*code)\s*[:#]?\s*(\d+)\s*\)|\bbuild\s*[:=#]\s*(\d+)|\bversion\s*code\s*[:=#]?\s*(\d+)|\bbuild\s+(\d+))"""
    )
    val anySemverRegex = Regex("""(?i)(?:^|[\s_\-/])v?(\d+\.\d+(?:\.\d+)*)(?:[\s_\-/)]|$)""")

    for (src in sources) {
        if (src.isBlank()) continue
        if (foundName.isBlank()) {
            val match = versionLineRegex.find(src)
            if (match != null) {
                foundName = match.groupValues[1].trim()
                val inlineCode = match.groupValues.getOrNull(2)?.toLongOrNull() ?: 0L
                if (inlineCode > 0L && foundCode == 0L) {
                    foundCode = inlineCode
                }
            }
        }
        if (foundCode == 0L) {
            val bMatch = buildRegex.find(src)
            if (bMatch != null) {
                foundCode = bMatch.groupValues.drop(1).firstNotNullOfOrNull { it.toLongOrNull() } ?: 0L
            }
        }
        if (foundName.isBlank()) {
            val sMatch = anySemverRegex.find(src)
            if (sMatch != null) {
                foundName = sMatch.groupValues[1].trim()
            }
        }
        if (foundName.isNotBlank() && foundCode > 0L) break
    }
    return ExtractedVersionInfo(versionName = foundName, versionCode = foundCode)
}

fun resolveEffectiveStoreVersion(
    versionName: String,
    versionCode: Long,
    releaseNotes: String = ""
): ExtractedVersionInfo {
    val cleanTag = versionName.trim().removePrefix("v").removePrefix("V")
    if (isSemanticVersionString(cleanTag)) {
        val textMeta = extractVersionInfoFromText(releaseNotes)
        val effectiveCode = when {
            versionCode > 0L -> versionCode
            textMeta.versionCode > 0L -> textMeta.versionCode
            else -> 0L
        }
        return ExtractedVersionInfo(versionName = cleanTag, versionCode = effectiveCode)
    }
    val textMeta = extractVersionInfoFromText(releaseNotes)
    if (textMeta.versionName.isNotBlank() || textMeta.versionCode > 0L) {
        return ExtractedVersionInfo(
            versionName = textMeta.versionName.ifBlank { cleanTag },
            versionCode = textMeta.versionCode
        )
    }
    val safeCode = if (versionCode == 10000L || versionCode <= 0L) 0L else versionCode
    return ExtractedVersionInfo(versionName = versionName.trim(), versionCode = safeCode)
}
