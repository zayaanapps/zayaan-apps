package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ShortText
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import coil.compose.AsyncImage
import com.example.data.AdminRecord
import com.example.data.AndroidPackageController
import com.example.data.ApkArchiveVerificationInfo
import com.example.data.AppCollection
import com.example.data.AppReport
import com.example.data.AppReview
import com.example.data.AppVersionRecord
import com.example.data.AuditLogRecord
import com.example.data.DeveloperSubmission
import com.example.data.GitHubApkAsset
import com.example.data.STORE_CATEGORIES
import com.example.data.StoreApp
import com.example.data.StoreCategory
import com.example.data.StoreNotification
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    adminAppsState: UiState<List<StoreApp>>,
    categoriesState: UiState<List<StoreCategory>>,
    allReviews: List<AppReview> = emptyList(),
    notifications: List<StoreNotification> = emptyList(),
    collections: List<AppCollection> = emptyList(),
    submissions: List<DeveloperSubmission> = emptyList(),
    reports: List<AppReport> = emptyList(),
    versionHistory: List<AppVersionRecord> = emptyList(),
    adminRecords: List<AdminRecord> = emptyList(),
    auditLogs: List<AuditLogRecord> = emptyList(),
    cachedApkVerifications: List<ApkArchiveVerificationInfo> = emptyList(),
    currentUserId: String = "",
    currentUserEmail: String?,
    isTrustedAdmin: Boolean = true,
    onSaveApp: (StoreApp, Boolean) -> Unit,
    onTogglePublished: (StoreApp) -> Unit,
    onToggleFeatured: (StoreApp) -> Unit,
    onToggleEditorsChoice: (StoreApp) -> Unit = {},
    onToggleEssential: (StoreApp) -> Unit = {},
    onDeleteApp: (StoreApp) -> Unit,
    onAddCategory: (String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onReplyToReview: (AppReview, String) -> Unit = { _, _ -> },
    onClearReviewFlag: (AppReview) -> Unit = {},
    onDeleteReview: (AppReview) -> Unit = {},
    onBroadcastNotification: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteNotification: (String) -> Unit = {},
    onSaveCollection: (String, String, String, List<String>, Boolean, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteCollection: (String) -> Unit = {},
    onSubmitDeveloperApp: (DeveloperSubmission) -> Unit = {},
    onReviewDeveloperSubmission: (DeveloperSubmission, String, String) -> Unit = { _, _, _ -> },
    onDeleteDeveloperSubmission: (String) -> Unit = {},
    onSubmitReport: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onUpdateReportStatus: (AppReport, String) -> Unit = { _, _ -> },
    onDeleteReport: (String) -> Unit = {},
    onAddVersionRecord: (String, String, Long, String, String, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteVersionRecord: (String) -> Unit = {},
    onGrantAdminRole: (String, String) -> Unit = { _, _ -> },
    onRevokeAdminRole: (String) -> Unit = {},
    onSeedOfficialCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingApp by remember { mutableStateOf<StoreApp?>(null) }
    var isPublishingNewApp by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showModerationDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showCollectionsDialog by remember { mutableStateOf(false) }
    var showSubmissionsDialog by remember { mutableStateOf(false) }
    var showVersionsDialog by remember { mutableStateOf(false) }
    var showReportsDialog by remember { mutableStateOf(false) }
    var showUsersRolesDialog by remember { mutableStateOf(false) }
    var showAnalyticsAuditDialog by remember { mutableStateOf(false) }

    val apps = (adminAppsState as? UiState.Success)?.data ?: emptyList()
    val totalDownloads = apps.sumOf { it.downloadCount }
    val totalPageViews = apps.sumOf { it.pageViews }
    val publishedCount = apps.count { it.published }
    val featuredCount = apps.count { it.featured }
    val pendingSubmissionsCount = submissions.count { it.status == "PENDING" }
    val openReportsCount = reports.count { it.status == "OPEN" }

    val cs = MaterialTheme.colorScheme
    val isDark = cs.background.luminance() < 0.5f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Minimal Admin Header & Essential Actions Only
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.16f)),
                colors = CardDefaults.cardColors(containerColor = cs.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${apps.size} apps · $publishedCount live · $totalDownloads DLs",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { isPublishingNewApp = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_add_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish", fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }

                    // Essential working admin tools only
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminActionPillButton(
                            label = "Categories",
                            icon = Icons.Default.Category,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_manage_categories_button"),
                            onClick = { showCategoryDialog = true }
                        )
                        AdminActionPillButton(
                            label = "Alerts",
                            icon = Icons.Default.Notifications,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_broadcast_notification_button"),
                            onClick = { showNotificationDialog = true }
                        )
                        AdminActionPillButton(
                            label = "Updates",
                            icon = Icons.Default.Restore,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_sync_catalog_button"),
                            onClick = onSeedOfficialCatalog
                        )
                    }
                }
            }
        }

        // 2. Managed Apps Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Apps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${apps.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant
                )
            }
        }

        items(
            items = apps,
            key = { "admin_${it.appId.ifBlank { it.docId }}" }
        ) { app ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.16f)),
                colors = CardDefaults.cardColors(containerColor = cs.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppEmblemAvatar(app = app, sizeDp = 46)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = if (app.published) cs.primaryContainer else cs.errorContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (app.published) "Live" else "Draft",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (app.published) cs.onPrimaryContainer else cs.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "v${app.versionName} · ${app.apkFileSize} · ${app.downloadCount} DLs",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(color = cs.outline.copy(alpha = 0.12f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AdminTogglePill(
                                label = if (app.published) "Live" else "Draft",
                                selected = app.published,
                                icon = if (app.published) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                modifier = Modifier.testTag("admin_toggle_publish_${app.appId}"),
                                onClick = { onTogglePublished(app) }
                            )
                            AdminTogglePill(
                                label = "Featured",
                                selected = app.featured,
                                icon = if (app.featured) Icons.Default.Star else Icons.Default.StarBorder,
                                modifier = Modifier.testTag("admin_toggle_featured_${app.appId}"),
                                onClick = { onToggleFeatured(app) }
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { editingApp = app },
                                modifier = Modifier.testTag("admin_edit_app_${app.appId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit App",
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteApp(app) },
                                modifier = Modifier.testTag("admin_delete_app_${app.appId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete App",
                                    tint = cs.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isPublishingNewApp) {
        PublishNewAppScreen(
            onDismiss = { isPublishingNewApp = false },
            onSave = { newApp ->
                onSaveApp(newApp, false)
                isPublishingNewApp = false
            }
        )
    }

    if (editingApp != null) {
        AppEditorDialog(
            initialApp = editingApp!!,
            isNew = false,
            onDismiss = { editingApp = null },
            onSave = { updatedApp ->
                onSaveApp(updatedApp, true)
                editingApp = null
            }
        )
    }

    if (showCategoryDialog) {
        val cats = (categoriesState as? UiState.Success)?.data ?: emptyList()
        CategoryManagerDialog(
            categories = cats,
            onDismiss = { showCategoryDialog = false },
            onAddCategory = onAddCategory,
            onDeleteCategory = onDeleteCategory
        )
    }

    if (showModerationDialog) {
        ReviewModerationDialog(
            reviews = allReviews,
            onDismiss = { showModerationDialog = false },
            onReply = onReplyToReview,
            onClearFlag = onClearReviewFlag,
            onDelete = onDeleteReview
        )
    }

    if (showNotificationDialog) {
        NotificationBroadcastDialog(
            notifications = notifications,
            apps = apps,
            onDismiss = { showNotificationDialog = false },
            onBroadcast = onBroadcastNotification,
            onDelete = onDeleteNotification
        )
    }

    if (showCollectionsDialog) {
        CollectionsAndBannersManagerDialog(
            collections = collections,
            apps = apps,
            onDismiss = { showCollectionsDialog = false },
            onSaveCollection = onSaveCollection,
            onDeleteCollection = onDeleteCollection
        )
    }

    if (showSubmissionsDialog) {
        DeveloperPortalAndSubmissionsDialog(
            submissions = submissions,
            isTrustedAdmin = isTrustedAdmin,
            currentUserEmail = currentUserEmail,
            onDismiss = { showSubmissionsDialog = false },
            onSubmitNewApp = onSubmitDeveloperApp,
            onReviewSubmission = onReviewDeveloperSubmission,
            onDeleteSubmission = onDeleteDeveloperSubmission
        )
    }

    if (showVersionsDialog) {
        VersionHistoryAndChecksumDialog(
            apps = apps,
            versionHistory = versionHistory,
            cachedApkVerifications = cachedApkVerifications,
            onDismiss = { showVersionsDialog = false },
            onAddVersionRecord = onAddVersionRecord,
            onPromoteVersionToCatalog = { app, ver ->
                onSaveApp(
                    app.copy(
                        versionName = ver.versionName,
                        versionCode = ver.versionCode,
                        apkDownloadUrl = ver.apkDownloadUrl,
                        apkFileSize = ver.apkFileSize,
                        sha256Checksum = ver.sha256Checksum,
                        releaseNotes = ver.changelog
                    ),
                    true
                )
            },
            onDeleteVersionRecord = onDeleteVersionRecord
        )
    }

    if (showReportsDialog) {
        ReportsAndSecurityModerationDialog(
            reports = reports,
            apps = apps,
            isTrustedAdmin = isTrustedAdmin,
            onDismiss = { showReportsDialog = false },
            onSubmitReport = onSubmitReport,
            onUpdateReportStatus = onUpdateReportStatus,
            onDeleteReport = onDeleteReport
        )
    }

    if (showUsersRolesDialog) {
        UsersDevelopersAndRolesDialog(
            apps = apps,
            adminRecords = adminRecords,
            currentUserId = currentUserId,
            currentUserEmail = currentUserEmail,
            isTrustedAdmin = isTrustedAdmin,
            onDismiss = { showUsersRolesDialog = false },
            onGrantAdminRole = onGrantAdminRole,
            onRevokeAdminRole = onRevokeAdminRole
        )
    }

    if (showAnalyticsAuditDialog) {
        AuditLogsAndAnalyticsDialog(
            apps = apps,
            reviews = allReviews,
            auditLogs = auditLogs,
            onDismiss = { showAnalyticsAuditDialog = false }
        )
    }
}

@Composable
private fun AppEmblemAvatar(app: StoreApp, sizeDp: Int) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .size(sizeDp.dp)
            .border(1.dp, cs.outline.copy(alpha = 0.26f), RoundedCornerShape(11.dp)),
        shape = RoundedCornerShape(11.dp),
        color = cs.primaryContainer
    ) {
        if (app.iconUrl.isNotBlank() || app.packageName == "com.zayaanapps.store") {
            val emblemModel: Any = if (app.packageName == "com.zayaanapps.store") {
                com.example.R.drawable.zayaan_logo_badge
            } else {
                app.iconUrl
            }
            coil.compose.AsyncImage(
                model = emblemModel,
                contentDescription = "${app.appName} icon",
                placeholder = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.zayaan_logo_badge),
                error = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.zayaan_logo_badge),
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.take(2).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AdminCompactMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 9.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun AdminActionPillButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.16f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminTogglePill(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (selected) cs.primaryContainer else cs.surface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) cs.primary.copy(alpha = 0.4f) else cs.outline.copy(alpha = 0.22f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppEditorDialog(
    initialApp: StoreApp,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (StoreApp) -> Unit
) {
    var appId by remember { mutableStateOf(initialApp.appId) }
    var appName by remember { mutableStateOf(initialApp.appName) }
    var packageName by remember { mutableStateOf(initialApp.packageName) }
    var appIdManuallyEdited by remember { mutableStateOf(!isNew && initialApp.appId.isNotBlank()) }
    var packageManuallyEdited by remember { mutableStateOf(!isNew && initialApp.packageName.isNotBlank()) }
    var category by remember { mutableStateOf(initialApp.category) }
    var developerName by remember { mutableStateOf(initialApp.developerName) }
    var shortDescription by remember { mutableStateOf(initialApp.shortDescription) }
    var versionName by remember { mutableStateOf(initialApp.versionName) }
    var versionCodeText by remember { mutableStateOf(initialApp.versionCode.toString()) }
    var apkFileSize by remember { mutableStateOf(initialApp.apkFileSize) }
    var apkDownloadUrl by remember { mutableStateOf(initialApp.apkDownloadUrl) }
    var sha256Checksum by remember { mutableStateOf(initialApp.sha256Checksum) }
    var iconUrl by remember { mutableStateOf(initialApp.iconUrl) }
    var screenshotsText by remember { mutableStateOf(initialApp.screenshots.joinToString(", ")) }
    var description by remember { mutableStateOf(initialApp.description) }
    var releaseNotes by remember { mutableStateOf(initialApp.releaseNotes) }
    var supportEmail by remember { mutableStateOf(initialApp.supportEmail) }
    var githubRepoUrl by remember { mutableStateOf(initialApp.githubRepoUrl) }
    var privacyPolicyUrl by remember { mutableStateOf(initialApp.privacyPolicyUrl) }
    var featured by remember { mutableStateOf(initialApp.featured) }
    var editorsChoice by remember { mutableStateOf(initialApp.editorsChoice) }
    var essential by remember { mutableStateOf(initialApp.essential) }
    var published by remember { mutableStateOf(initialApp.published) }
    var offlineCapable by remember { mutableStateOf(initialApp.offlineCapable) }
    var showOptionalDetails by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val packageController = remember(context) { AndroidPackageController(context) }
    var isFetching by remember { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isNew) "Publish New Android App" else "Update '${initialApp.appName}'",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isNew) {
                        "Just enter the essentials below — extra metadata uses smart defaults."
                    } else {
                        "Update release details or expand optional metadata."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    color = cs.primaryContainer.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, cs.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Smart GitHub Auto-Detect",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )
                        }
                        OutlinedTextField(
                            value = githubRepoUrl,
                            onValueChange = { githubRepoUrl = it },
                            label = { Text("GitHub Repo or Release URL *") },
                            placeholder = { Text("https://github.com/owner/repo") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp), tint = cs.primary)
                            },
                            trailingIcon = {
                                Button(
                                    onClick = {
                                        val url = githubRepoUrl.trim()
                                        if (url.isBlank()) {
                                            validationError = "Please enter a GitHub repo or release URL first."
                                        } else {
                                            isFetching = true
                                            validationError = null
                                            scope.launch {
                                                val resolved = packageController.resolveLatestGitHubReleaseAsset(url)
                                                isFetching = false
                                                if (resolved != null) {
                                                    if (appName.isBlank() || isNew) {
                                                        val inferredName = resolved.repoName.ifBlank {
                                                            resolved.repo.replace("-", " ").split(" ").joinToString(" ") { it.replaceFirstChar { ch -> ch.uppercase() } }
                                                        }
                                                        appName = inferredName
                                                        if (!appIdManuallyEdited) {
                                                            appId = resolved.repo.lowercase()
                                                        }
                                                        if (!packageManuallyEdited && resolved.packageName.isNotBlank()) {
                                                            packageName = resolved.packageName
                                                        }
                                                    }
                                                    versionName = resolved.tagName
                                                    versionCodeText = resolved.versionCode.toString()
                                                    apkDownloadUrl = resolved.browserDownloadUrl
                                                    if (resolved.fileSizeFormatted.isNotBlank()) {
                                                        apkFileSize = resolved.fileSizeFormatted
                                                    }
                                                    if (resolved.sha256Checksum.isNotBlank()) {
                                                        sha256Checksum = resolved.sha256Checksum
                                                    }
                                                    if (resolved.iconUrl.isNotBlank()) {
                                                        iconUrl = resolved.iconUrl
                                                    }
                                                    if (resolved.releaseNotes.isNotBlank()) {
                                                        releaseNotes = resolved.releaseNotes
                                                    }
                                                    if (!githubRepoUrl.contains("github.com/")) {
                                                        githubRepoUrl = "https://github.com/${resolved.owner}/${resolved.repo}"
                                                    }
                                                    validationError = "Extracted v${resolved.tagName} from ${resolved.owner}/${resolved.repo} successfully!"
                                                } else {
                                                    validationError = "Failed to resolve release from $url. Ensure repository has a public release with an .apk asset."
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isFetching,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    if (isFetching) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = cs.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Fetch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Paste your public GitHub repo or release link to auto-fill version, size, SHA-256 & release notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        if (validationError != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = if (validationError!!.contains("successfully", ignoreCase = true)) cs.primaryContainer else cs.errorContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = validationError!!,
                                    color = if (validationError!!.contains("successfully", ignoreCase = true)) cs.onPrimaryContainer else cs.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = appName,
                    onValueChange = { next ->
                        appName = next
                        validationError = null
                        if (isNew) {
                            val slug = next.lowercase()
                                .replace(Regex("[^a-z0-9]+"), "-")
                                .trim('-')
                            if (!appIdManuallyEdited) {
                                appId = slug
                            }
                            if (!packageManuallyEdited) {
                                val pkgSuffix = slug.replace("-", "")
                                packageName = if (pkgSuffix.isNotEmpty()) {
                                    "com.zayaanapps.$pkgSuffix"
                                } else {
                                    ""
                                }
                            }
                        }
                    },
                    label = { Text("App Name *") },
                    placeholder = { Text("e.g. Zayaan Notes") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Apps, contentDescription = null, tint = cs.primary) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_app_name_input")
                )

                OutlinedTextField(
                    value = packageName,
                    onValueChange = {
                        packageName = it
                        packageManuallyEdited = true
                    },
                    label = { Text("Android Package Name *") },
                    placeholder = { Text("com.zayaanapps.myapp") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = cs.primary) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(STORE_CATEGORIES) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it },
                        label = { Text("Version") },
                        placeholder = { Text("1.0.0.1") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.NewReleases, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = apkFileSize,
                        onValueChange = { apkFileSize = it },
                        label = { Text("APK Size") },
                        placeholder = { Text("12.0 MB") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Storage, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = apkDownloadUrl,
                    onValueChange = {
                        apkDownloadUrl = it
                        validationError = null
                    },
                    label = { Text("APK Download URL *") },
                    placeholder = { Text("https://github.com/.../releases/download/v1.0/app.apk") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = cs.primary) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description (optional)") },
                    placeholder = { Text("What does this app do?") },
                    minLines = 2,
                    maxLines = 4,
                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = cs.primary) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = cs.surfaceVariant.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { published = !published }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Publish Live in Store",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (published) "Visible to all users immediately" else "Saved as hidden draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = published,
                            onCheckedChange = { published = it }
                        )
                    }
                }

                // Collapsible Optional Details & Badges Section
                Surface(
                    color = cs.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.26f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showOptionalDetails = !showOptionalDetails }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "More Details & Badges (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.primary
                                )
                                Text(
                                    text = "Release notes, icon URL, screenshots, SHA-256 & featured flags",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (showOptionalDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showOptionalDetails) "Collapse optional details" else "Expand optional details",
                                tint = cs.primary
                            )
                        }

                        AnimatedVisibility(visible = showOptionalDetails) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(color = cs.outline.copy(alpha = 0.18f))

                                OutlinedTextField(
                                    value = releaseNotes,
                                    onValueChange = { releaseNotes = it },
                                    label = { Text("What's New / Release Notes") },
                                    minLines = 2,
                                    leadingIcon = { Icon(Icons.Default.Note, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = appId,
                                        onValueChange = {
                                            if (isNew) {
                                                appId = it
                                                appIdManuallyEdited = true
                                            }
                                        },
                                        enabled = isNew,
                                        label = { Text("App ID (slug)") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = versionCodeText,
                                        onValueChange = { versionCodeText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Version Code") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = developerName,
                                    onValueChange = { developerName = it },
                                    label = { Text("Developer / Studio") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = shortDescription,
                                    onValueChange = { shortDescription = it },
                                    label = { Text("Short Tagline (auto from description if blank)") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.ShortText, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = iconUrl,
                                    onValueChange = { iconUrl = it },
                                    label = { Text("App Icon Image URL") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = screenshotsText,
                                    onValueChange = { screenshotsText = it },
                                    label = { Text("Screenshot URLs (comma-separated)") },
                                    leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = sha256Checksum,
                                    onValueChange = { sha256Checksum = it.trim() },
                                    label = { Text("APK SHA-256 Checksum") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Security, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = supportEmail,
                                        onValueChange = { supportEmail = it },
                                        label = { Text("Support Email") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = githubRepoUrl,
                                        onValueChange = { githubRepoUrl = it },
                                        label = { Text("GitHub Repo URL") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = privacyPolicyUrl,
                                    onValueChange = { privacyPolicyUrl = it },
                                    label = { Text("Privacy Policy URL") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = cs.primary) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "Storefront Badges",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilterChip(
                                        selected = featured,
                                        onClick = { featured = !featured },
                                        label = { Text("Featured") }
                                    )
                                    FilterChip(
                                        selected = editorsChoice,
                                        onClick = { editorsChoice = !editorsChoice },
                                        label = { Text("Editor's Choice") }
                                    )
                                    FilterChip(
                                        selected = essential,
                                        onClick = { essential = !essential },
                                        label = { Text("Essential") }
                                    )
                                    FilterChip(
                                        selected = offlineCapable,
                                        onClick = { offlineCapable = !offlineCapable },
                                        label = { Text("Offline Ready") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = appName.trim()
                    if (cleanName.isBlank()) {
                        validationError = "Please enter an App Name."
                        return@Button
                    }
                    val cleanUrl = apkDownloadUrl.trim()
                    if (cleanUrl.isBlank()) {
                        validationError = "Please paste the APK Download URL."
                        return@Button
                    }
                    val sanitizedSlug = appId
                        .ifBlank { cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-") }
                        .replace(Regex("[^a-zA-Z0-9_\\-]"), "-")
                        .trim('-')
                        .ifBlank { "zayaan-app-${System.currentTimeMillis()}" }
                    val cleanVersion = versionName.trim().ifBlank { "1.0.0.1" }
                    val parsedCode = versionCodeText.toLongOrNull()?.coerceAtLeast(1L)
                        ?: cleanVersion.split('.').lastOrNull()?.toLongOrNull()?.coerceAtLeast(1L)
                        ?: 1L
                    val cleanDesc = description.trim()
                        .ifBlank { "$cleanName — Official Android release published on Zayaan Apps." }
                    val cleanShort = shortDescription.trim()
                        .ifBlank { cleanDesc.lineSequence().firstOrNull().orEmpty().take(180) }
                    val cleanPkg = packageName.trim()
                        .ifBlank { "com.zayaanapps.${sanitizedSlug.replace("-", "")}" }
                    val parsedScreenshots = screenshotsText.split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .take(10)
                    onSave(
                        initialApp.copy(
                            appId = sanitizedSlug,
                            appName = cleanName,
                            packageName = cleanPkg,
                            category = category,
                            developerName = developerName.trim(),
                            shortDescription = cleanShort,
                            versionName = cleanVersion,
                            versionCode = parsedCode,
                            apkFileSize = apkFileSize.trim(),
                            apkDownloadUrl = cleanUrl,
                            sha256Checksum = sha256Checksum.trim(),
                            iconUrl = iconUrl.trim(),
                            screenshots = parsedScreenshots,
                            description = cleanDesc,
                            releaseNotes = releaseNotes.trim().ifBlank {
                                if (isNew) "Initial release v$cleanVersion." else "Updated release v$cleanVersion."
                            },
                            supportEmail = supportEmail.trim().ifBlank { "zayaanapps@gmail.com" },
                            githubRepoUrl = githubRepoUrl.trim(),
                            privacyPolicyUrl = privacyPolicyUrl.trim(),
                            featured = featured,
                            editorsChoice = editorsChoice,
                            essential = essential,
                            offlineCapable = offlineCapable,
                            published = published
                        )
                    )
                },
                modifier = Modifier.testTag("editor_save_button")
            ) {
                Text(if (isNew) "Publish App" else "Save Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CategoryManagerDialog(
    categories: List<StoreCategory>,
    onDismiss: () -> Unit,
    onAddCategory: (String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newCatName by remember { mutableStateOf("") }
    var newCatDesc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Store Categories") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newCatDesc,
                    onValueChange = { newCatDesc = it },
                    label = { Text("Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (newCatName.isNotBlank()) {
                            onAddCategory(newCatName, newCatDesc, categories.size.toLong())
                            newCatName = ""
                            newCatDesc = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Category")
                }

                Spacer(modifier = Modifier.height(8.dp))

                categories.forEach { cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                cat.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteCategory(cat.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Category",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun ReviewModerationDialog(
    reviews: List<AppReview>,
    onDismiss: () -> Unit,
    onReply: (AppReview, String) -> Unit,
    onClearFlag: (AppReview) -> Unit,
    onDelete: (AppReview) -> Unit
) {
    var replyingReviewId by remember { mutableStateOf<String?>(null) }
    var replyText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Community Review Moderation (${reviews.size})") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (reviews.isEmpty()) {
                    Text(
                        text = "No community reviews have been submitted yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    reviews.forEach { rev ->
                        Surface(
                            color = if (rev.flagged) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${rev.appName} • ${rev.userName} (${rev.rating}★)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = rev.comment,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (rev.developerReply.isNotBlank()) {
                                    Text(
                                        text = "Developer Reply: ${rev.developerReply}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (replyingReviewId == rev.id) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = replyText,
                                        onValueChange = { replyText = it },
                                        label = { Text("Official Developer Reply") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onReply(rev, replyText)
                                            replyingReviewId = null
                                            replyText = ""
                                        }
                                    ) {
                                        Text("Post Reply")
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(
                                        onClick = {
                                            replyingReviewId = rev.id
                                            replyText = rev.developerReply
                                        }
                                    ) {
                                        Text("Reply")
                                    }
                                    if (rev.flagged) {
                                        TextButton(onClick = { onClearFlag(rev) }) {
                                            Text("Approve / Unflag")
                                        }
                                    }
                                    TextButton(onClick = { onDelete(rev) }) {
                                        Text("Delete", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun NotificationBroadcastDialog(
    notifications: List<StoreNotification>,
    apps: List<StoreApp>,
    onDismiss: () -> Unit,
    onBroadcast: (String, String, String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("NEW_RELEASE") }
    var targetAppId by remember { mutableStateOf(apps.firstOrNull()?.appId ?: "") }
    val notifCategories = listOf("NEW_RELEASE", "APP_UPDATE", "FEATURED", "ANNOUNCEMENT", "SECURITY")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Release & Store Notifications") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline (e.g. Zayaan AI v2.4 Released)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Announcement Details") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(notifCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = targetAppId,
                    onValueChange = { targetAppId = it },
                    label = { Text("Target App ID (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onBroadcast(title, body, category, targetAppId)
                            title = ""
                            body = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Broadcast Notification")
                }

                Spacer(modifier = Modifier.height(6.dp))
                notifications.forEach { n ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${n.category}: ${n.title}", style = MaterialTheme.typography.labelLarge)
                            Text(n.body, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDelete(n.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete notification",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PublishNewAppScreen(
    onDismiss: () -> Unit,
    onSave: (StoreApp) -> Unit
) {
    var appId by remember { mutableStateOf("") }
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    var appIdManuallyEdited by remember { mutableStateOf(false) }
    var packageManuallyEdited by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("Tools") }
    var developerName by remember { mutableStateOf("") }
    var shortDescription by remember { mutableStateOf("") }
    var versionName by remember { mutableStateOf("") }
    var versionCodeText by remember { mutableStateOf("") }
    var apkFileSize by remember { mutableStateOf("") }
    var apkDownloadUrl by remember { mutableStateOf("") }
    var sha256Checksum by remember { mutableStateOf("") }
    var iconUrl by remember { mutableStateOf("") }
    var ownerAvatarSuggestion by remember { mutableStateOf("") }
    var screenshotsText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var releaseNotes by remember { mutableStateOf("") }
    var supportEmail by remember { mutableStateOf("zayaanapps@gmail.com") }
    var githubRepoUrl by remember { mutableStateOf("") }
    var privacyPolicyUrl by remember { mutableStateOf("") }
    var featured by remember { mutableStateOf(false) }
    var editorsChoice by remember { mutableStateOf(false) }
    var essential by remember { mutableStateOf(false) }
    var published by remember { mutableStateOf(true) }
    var offlineCapable by remember { mutableStateOf(false) }
    var showOptionalDetails by remember { mutableStateOf(false) }

    var availableApkAssets by remember { mutableStateOf<List<GitHubApkAsset>>(emptyList()) }
    var selectedApkAssetName by remember { mutableStateOf("") }
    var packageSourceLabel by remember { mutableStateOf("") }
    var apkBinaryVerified by remember { mutableStateOf(false) }
    var fetchJob by remember { mutableStateOf<Job?>(null) }
    var isFetching by remember { mutableStateOf(false) }
    var isVerifyingApk by remember { mutableStateOf(false) }
    var verifyProgress by remember { mutableStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val packageController = remember(context) { AndroidPackageController(context) }
    val cs = MaterialTheme.colorScheme

    suspend fun verifyApkBinaryInternal(targetUrl: String) {
        val url = targetUrl.trim()
        if (url.isBlank()) {
            statusIsError = true
            statusMessage = "Enter or fetch an APK download URL first."
            return
        }
        isVerifyingApk = true
        verifyProgress = 0
        try {
            val result = packageController.inspectRemoteApkUrl(url) { pct ->
                verifyProgress = pct
            }
            result.onSuccess { info ->
                if (info.packageName.isNotBlank()) {
                    packageName = info.packageName
                    packageSourceLabel = "Verified from APK binary"
                }
                if (info.appLabel.isNotBlank()) {
                    appName = info.appLabel
                    if (!appIdManuallyEdited) {
                        appId = info.appLabel.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                    }
                }
                if (info.versionName.isNotBlank()) {
                    versionName = info.versionName
                }
                if (info.versionCode > 0L) {
                    versionCodeText = info.versionCode.toString()
                }
                if (info.sizeFormatted.isNotBlank()) {
                    apkFileSize = info.sizeFormatted
                }
                if (info.sha256.isNotBlank()) {
                    sha256Checksum = info.sha256
                }
                apkBinaryVerified = true
                statusIsError = false
                statusMessage = "Verified from APK: ${info.packageName} · v${info.versionName} (${info.versionCode}) · ${info.sizeFormatted}"
            }.onFailure { err ->
                apkBinaryVerified = false
                statusIsError = true
                statusMessage = "APK verify failed: ${err.message ?: "Unable to read APK"}"
            }
        } finally {
            isVerifyingApk = false
        }
    }

    val runApkBinaryVerification: () -> Unit = {
        fetchJob?.cancel()
        statusIsError = false
        statusMessage = null
        fetchJob = scope.launch {
            verifyApkBinaryInternal(apkDownloadUrl)
        }
    }

    val runGitHubFetch: () -> Unit = {
        val url = githubRepoUrl.trim()
        if (url.isBlank()) {
            statusIsError = true
            statusMessage = "Paste a public GitHub repo URL first."
        } else {
            fetchJob?.cancel()
            // Reset stale flags so re-fetching or switching repos always updates every field
            packageManuallyEdited = false
            appIdManuallyEdited = false
            apkBinaryVerified = false
            packageSourceLabel = ""
            isFetching = true
            statusIsError = false
            statusMessage = null
            fetchJob = scope.launch {
                val resolved = try {
                    packageController.resolveLatestGitHubReleaseAsset(url)
                } finally {
                    isFetching = false
                }
                if (resolved != null) {
                    githubRepoUrl = "https://github.com/${resolved.owner}/${resolved.repo}"
                    availableApkAssets = resolved.apkAssets
                    selectedApkAssetName = resolved.assetName
                    ownerAvatarSuggestion = resolved.ownerAvatarUrl

                    appName = resolved.repoName
                    appId = resolved.repo.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                    developerName = resolved.owner
                    if (resolved.suggestedCategory in STORE_CATEGORIES) {
                        category = resolved.suggestedCategory
                    }
                    packageName = resolved.packageName
                    packageSourceLabel = if (resolved.packageName.isNotBlank()) {
                        resolved.packageNameSource
                    } else {
                        "Checking APK binary..."
                    }
                    versionName = resolved.tagName
                    versionCodeText = resolved.versionCode.toString()
                    apkDownloadUrl = resolved.browserDownloadUrl
                    apkFileSize = resolved.fileSizeFormatted
                    sha256Checksum = resolved.sha256Checksum
                    iconUrl = resolved.iconUrl
                    if (resolved.repoDescription.isNotBlank()) {
                        shortDescription = resolved.repoDescription
                        description = resolved.repoDescription
                    }
                    if (resolved.releaseNotes.isNotBlank()) {
                        releaseNotes = resolved.releaseNotes
                    }
                    if (resolved.homepageUrl.isNotBlank()) {
                        privacyPolicyUrl = resolved.homepageUrl
                    }

                    statusIsError = false
                    statusMessage = "Repo fetched. Reading exact APK details..."

                    // Phase 2: Automatically inspect the actual APK binary for 100% real
                    // app name, package name, versionName, versionCode, exact size & SHA-256!
                    if (resolved.browserDownloadUrl.isNotBlank()) {
                        verifyApkBinaryInternal(resolved.browserDownloadUrl)
                    }
                } else {
                    availableApkAssets = emptyList()
                    statusIsError = true
                    statusMessage = "Could not find a public release with an .apk file for that repository."
                }
            }
        }
    }

    val handlePublish: () -> Unit = {
        val name = appName.trim()
        val pkg = packageName.trim()
        val dlUrl = apkDownloadUrl.trim()
        when {
            name.isBlank() || pkg.isBlank() || dlUrl.isBlank() -> {
                statusIsError = true
                statusMessage = "App Name, Package Name, and APK Download URL are required."
            }
            !pkg.contains(".") -> {
                statusIsError = true
                statusMessage = "Package name must be valid (e.g. com.example.myapp)."
            }
            else -> {
                val finalAppId = appId.trim().ifBlank {
                    name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                }.ifBlank { "app-${System.currentTimeMillis()}" }
                val vCode = versionCodeText.toLongOrNull()?.coerceAtLeast(1L) ?: 1L
                val newApp = StoreApp(
                    docId = finalAppId,
                    appId = finalAppId,
                    appName = name,
                    packageName = pkg,
                    category = category,
                    developerName = developerName.trim(),
                    shortDescription = shortDescription.trim().ifBlank { description.trim().take(120) },
                    versionName = versionName.trim().ifBlank { "1.0.0" },
                    versionCode = vCode,
                    apkFileSize = apkFileSize.trim(),
                    apkDownloadUrl = dlUrl,
                    sha256Checksum = sha256Checksum.trim(),
                    iconUrl = iconUrl.trim(),
                    screenshots = screenshotsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                    description = description.trim().ifBlank { shortDescription.trim() },
                    releaseNotes = releaseNotes.trim(),
                    supportEmail = supportEmail.trim().ifBlank { "zayaanapps@gmail.com" },
                    githubRepoUrl = githubRepoUrl.trim(),
                    privacyPolicyUrl = privacyPolicyUrl.trim(),
                    featured = featured,
                    editorsChoice = editorsChoice,
                    essential = essential,
                    published = published,
                    offlineCapable = offlineCapable
                )
                onSave(newApp)
            }
        }
    }

    androidx.activity.compose.BackHandler(onBack = onDismiss)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Minimal Top Header
            Surface(
                color = cs.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("publish_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = cs.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Publish App",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Import from GitHub & verify APK",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Step 1: GitHub Import & Direct APK Verification
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "GitHub Import",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )

                            OutlinedTextField(
                                value = githubRepoUrl,
                                onValueChange = { githubRepoUrl = it },
                                label = { Text("GitHub Repo URL") },
                                placeholder = { Text("https://github.com/owner/repo") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = cs.primary
                                    )
                                },
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (githubRepoUrl.isNotEmpty()) {
                                            IconButton(onClick = { githubRepoUrl = "" }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Clear URL",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                                                    if (clip.isNotBlank()) githubRepoUrl = clip
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentPaste,
                                                    contentDescription = "Paste URL",
                                                    tint = cs.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("publish_github_url_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = runGitHubFetch,
                                    enabled = !isFetching && !isVerifyingApk,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("publish_fetch_github_button")
                                ) {
                                    if (isFetching) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = cs.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Fetch Repo", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (apkDownloadUrl.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = runApkBinaryVerification,
                                        enabled = !isFetching && !isVerifyingApk,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("publish_verify_apk_button")
                                    ) {
                                        if (isVerifyingApk) {
                                            Text("$verifyProgress%", fontWeight = FontWeight.SemiBold)
                                        } else {
                                            Icon(
                                                imageVector = if (apkBinaryVerified) Icons.Default.Verified else Icons.Default.Security,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (apkBinaryVerified) "Verified" else "Verify APK",
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            if (isVerifyingApk) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { (verifyProgress / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                    TextButton(
                                        onClick = {
                                            fetchJob?.cancel()
                                            isVerifyingApk = false
                                            statusIsError = false
                                            statusMessage = "APK check cancelled. You can tap Verify APK anytime."
                                        }
                                    ) {
                                        Text("Skip", fontSize = 12.sp)
                                    }
                                }
                            }

                            if (availableApkAssets.size > 1) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Select APK asset (${availableApkAssets.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.onSurfaceVariant
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(availableApkAssets, key = { it.downloadUrl }) { asset ->
                                            val label = if (asset.sizeFormatted.isNotBlank()) {
                                                "${asset.name} (${asset.sizeFormatted})"
                                            } else {
                                                asset.name
                                            }
                                            FilterChip(
                                                selected = selectedApkAssetName == asset.name,
                                                onClick = {
                                                    selectedApkAssetName = asset.name
                                                    apkDownloadUrl = asset.downloadUrl
                                                    apkFileSize = asset.sizeFormatted
                                                    if (asset.sha256Digest.isNotBlank()) {
                                                        sha256Checksum = asset.sha256Digest
                                                    }
                                                    apkBinaryVerified = false
                                                    fetchJob?.cancel()
                                                    fetchJob = scope.launch {
                                                        verifyApkBinaryInternal(asset.downloadUrl)
                                                    }
                                                },
                                                label = { Text(label, fontSize = 11.5.sp, maxLines = 1) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (statusMessage != null) {
                                Surface(
                                    color = if (statusIsError) cs.errorContainer else cs.primaryContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (statusIsError) Icons.Default.Close else Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (statusIsError) cs.onErrorContainer else cs.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = statusMessage!!,
                                            color = if (statusIsError) cs.onErrorContainer else cs.onPrimaryContainer,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 2: Essential App Details
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "App Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )

                            // Icon preview + URL
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    if (iconUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = iconUrl,
                                            contentDescription = "App icon preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = "No icon",
                                                tint = cs.onSurfaceVariant,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = iconUrl,
                                    onValueChange = { iconUrl = it },
                                    label = { Text("Icon URL") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (iconUrl.isBlank() && ownerAvatarSuggestion.isNotBlank()) {
                                AssistChip(
                                    onClick = { iconUrl = ownerAvatarSuggestion },
                                    label = { Text("Use repo avatar", fontSize = 12.sp) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }

                            OutlinedTextField(
                                value = appName,
                                onValueChange = { next ->
                                    appName = next
                                    if (!appIdManuallyEdited) {
                                        appId = next.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                                    }
                                },
                                label = { Text("App Name *") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Apps, contentDescription = null, tint = cs.primary) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("publish_app_name_input")
                            )

                            OutlinedTextField(
                                value = packageName,
                                onValueChange = {
                                    packageName = it.trim()
                                    packageManuallyEdited = true
                                    packageSourceLabel = ""
                                    apkBinaryVerified = false
                                },
                                label = { Text("Package Name *") },
                                placeholder = { Text("com.example.myapp") },
                                supportingText = if (packageSourceLabel.isNotBlank()) {
                                    {
                                        Text(
                                            text = packageSourceLabel,
                                            color = if (apkBinaryVerified) cs.primary else cs.onSurfaceVariant
                                        )
                                    }
                                } else null,
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = cs.primary) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("publish_package_name_input")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = versionName,
                                    onValueChange = { versionName = it },
                                    label = { Text("Version") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.NewReleases, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp)) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = apkFileSize,
                                    onValueChange = { apkFileSize = it },
                                    label = { Text("APK Size") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Storage, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp)) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = apkDownloadUrl,
                                onValueChange = {
                                    apkDownloadUrl = it
                                    apkBinaryVerified = false
                                },
                                label = { Text("APK Download URL *") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = cs.primary) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("publish_apk_url_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Category",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(STORE_CATEGORIES) { cat ->
                                        FilterChip(
                                            selected = category == cat,
                                            onClick = { category = cat },
                                            label = { Text(cat, fontSize = 11.5.sp) }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                minLines = 2,
                                maxLines = 4,
                                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = cs.primary) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { published = !published }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Publish Live",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (published) "Visible in store immediately" else "Save as hidden draft",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                Switch(checked = published, onCheckedChange = { published = it })
                            }
                        }
                    }
                }

                // Step 3: Optional Details (collapsed by default)
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showOptionalDetails = !showOptionalDetails }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "More Details (Optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface
                                )
                                Icon(
                                    imageVector = if (showOptionalDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (showOptionalDetails) "Collapse" else "Expand",
                                    tint = cs.onSurfaceVariant
                                )
                            }

                            AnimatedVisibility(visible = showOptionalDetails) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(color = cs.outline.copy(alpha = 0.14f))

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = appId,
                                            onValueChange = {
                                                appId = it
                                                appIdManuallyEdited = true
                                            },
                                            label = { Text("App ID") },
                                            singleLine = true,
                                            leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = versionCodeText,
                                            onValueChange = { versionCodeText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Version Code") },
                                            singleLine = true,
                                            leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = developerName,
                                        onValueChange = { developerName = it },
                                        label = { Text("Developer") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = sha256Checksum,
                                        onValueChange = { sha256Checksum = it.trim() },
                                        label = { Text("SHA-256 Checksum") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Security, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = releaseNotes,
                                        onValueChange = { releaseNotes = it },
                                        label = { Text("Release Notes") },
                                        minLines = 2,
                                        leadingIcon = { Icon(Icons.Default.Note, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = screenshotsText,
                                        onValueChange = { screenshotsText = it },
                                        label = { Text("Screenshot URLs (comma-separated)") },
                                        leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = supportEmail,
                                        onValueChange = { supportEmail = it },
                                        label = { Text("Support Email") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = privacyPolicyUrl,
                                        onValueChange = { privacyPolicyUrl = it },
                                        label = { Text("Privacy Policy / Website URL") },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FilterChip(
                                            selected = featured,
                                            onClick = { featured = !featured },
                                            label = { Text("Featured") }
                                        )
                                        FilterChip(
                                            selected = editorsChoice,
                                            onClick = { editorsChoice = !editorsChoice },
                                            label = { Text("Editor's Choice") }
                                        )
                                        FilterChip(
                                            selected = essential,
                                            onClick = { essential = !essential },
                                            label = { Text("Essential") }
                                        )
                                        FilterChip(
                                            selected = offlineCapable,
                                            onClick = { offlineCapable = !offlineCapable },
                                            label = { Text("Offline Ready") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Action Bar
            Surface(
                color = cs.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_publish_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = handlePublish,
                        enabled = !isFetching && !isVerifyingApk,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("confirm_publish_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish App", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
