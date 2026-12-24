package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.AppCollection
import com.example.data.DownloadState
import com.example.data.InstalledPackageStatus
import com.example.data.SortOption
import com.example.data.StoreApp
import com.example.data.StoreNotification
import com.example.data.formatDisplayVersion
import com.example.data.resolveEffectiveStoreVersion
import java.util.Locale

private val SIMPLE_SORT_OPTIONS = listOf(
    SortOption.RELEVANCE,
    SortOption.POPULARITY,
    SortOption.HIGHEST_RATED,
    SortOption.RECENTLY_UPDATED
)

@Composable
fun StoreHomeScreen(
    appsState: UiState<List<StoreApp>>,
    searchQuery: String,
    selectedCategory: String,
    selectedSubcategory: String = "All",
    selectedSortOption: SortOption = SortOption.RELEVANCE,
    searchHistory: List<String> = emptyList(),
    recentlyViewedAppIds: List<String> = emptyList(),
    favoriteAppIds: List<String> = emptyList(),
    bookmarkedAppIds: List<String> = emptyList(),
    downloadedAppIds: List<String> = emptyList(),
    notifications: List<StoreNotification> = emptyList(),
    customCollections: List<AppCollection> = emptyList(),
    installedStatuses: Map<String, InstalledPackageStatus>,
    downloadStates: Map<String, DownloadState> = emptyMap(),
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onCategorySelect: (String) -> Unit,
    onSubcategorySelect: (String) -> Unit = {},
    onSortOptionSelect: (SortOption) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onAppClick: (StoreApp) -> Unit,
    onQuickActionClick: ((StoreApp) -> Unit)? = null,
    onCancelDownload: (String) -> Unit = {},
    onNavigateToMyApps: () -> Unit = {},
    onSeedDefaultCatalog: () -> Unit
) {
    when (appsState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(strokeWidth = 2.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading apps...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Unable to load store catalog",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = appsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Success -> {
            val allApps = appsState.data
            var isSearchFocused by remember { mutableStateOf(false) }
            var showSortMenu by remember { mutableStateOf(false) }

            val availableCategories by remember(allApps, selectedCategory) {
                derivedStateOf {
                    val present = allApps
                        .map { it.category.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .sorted()
                    val combined = if (selectedCategory != "All" && selectedCategory !in present) {
                        listOf("All", selectedCategory) + present
                    } else {
                        listOf("All") + present
                    }
                    combined
                }
            }

            val instantSuggestions by remember(allApps, searchQuery) {
                derivedStateOf {
                    val q = searchQuery.trim().lowercase()
                    if (q.isEmpty()) {
                        emptyList()
                    } else {
                        allApps.map { it.appName }
                            .filter { it.lowercase().contains(q) && !it.equals(q, ignoreCase = true) }
                            .distinct()
                            .take(4)
                    }
                }
            }

            val filteredApps by remember(
                allApps,
                searchQuery,
                selectedCategory,
                selectedSubcategory,
                selectedSortOption
            ) {
                derivedStateOf {
                    val base = allApps.filter { app ->
                        val matchesCategory = selectedCategory == "All" ||
                            app.category.equals(selectedCategory, ignoreCase = true)

                        val matchesSubcategory = when (selectedSubcategory) {
                            "Editor's Choice", "Essential Apps" -> app.featured
                            "Under 15 MB" -> parseSizeMegabytes(app.apkFileSize) <= 15.0
                            "Latest v1.0.0.x" -> app.versionName.split(".").size >= 4
                            else -> true
                        }

                        val q = searchQuery.trim().lowercase()
                        val matchesQuery = q.isEmpty() ||
                            app.appName.lowercase().contains(q) ||
                            app.shortDescription.lowercase().contains(q) ||
                            app.description.lowercase().contains(q) ||
                            app.developerName.lowercase().contains(q) ||
                            app.category.lowercase().contains(q) ||
                            app.packageName.lowercase().contains(q) ||
                            isTypoTolerantMatch(app.appName.lowercase(), q)

                        matchesCategory && matchesSubcategory && matchesQuery
                    }

                    when (selectedSortOption) {
                        SortOption.RELEVANCE -> base.sortedWith(
                            compareByDescending<StoreApp> { it.featured }
                                .thenByDescending { it.downloadCount }
                        )
                        SortOption.POPULARITY -> base.sortedByDescending { it.downloadCount }
                        SortOption.HIGHEST_RATED -> base.sortedWith(
                            compareByDescending<StoreApp> { it.averageRating }
                                .thenByDescending { it.downloadCount }
                        )
                        SortOption.RECENTLY_UPDATED -> base.sortedWith(
                            compareByDescending<StoreApp> { it.updatedAtMillis }
                                .thenByDescending { it.versionCode }
                        )
                        SortOption.RECENTLY_ADDED -> base.sortedWith(
                            compareByDescending<StoreApp> { it.createdAtMillis }
                                .thenByDescending { it.versionCode }
                        )
                        SortOption.ALPHABETICAL -> base.sortedBy { it.appName.lowercase() }
                        SortOption.FILE_SIZE -> base.sortedBy { parseSizeMegabytes(it.apkFileSize) }
                    }
                }
            }

            val featuredApps = remember(allApps) {
                allApps.filter { it.featured }.take(5)
            }

            val updatableCount = remember(allApps, installedStatuses) {
                allApps.count { installedStatuses[it.packageName]?.updateAvailable == true }
            }

            val isDefaultDiscoveryView = searchQuery.isBlank() &&
                selectedCategory == "All" &&
                selectedSubcategory == "All" &&
                selectedSortOption == SortOption.RELEVANCE

            val liveStoreVersion = BuildConfig.VERSION_NAME

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("store_home_list"),
                contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Clean Ambient Header with Custom Verified Seal & Quick Updates Shortcut
                item {
                    StoreMinimalHeader(
                        totalAppsCount = allApps.size,
                        updatableCount = updatableCount,
                        storeVersionName = liveStoreVersion,
                        onUpdatesClick = onNavigateToMyApps
                    )
                }

                // 2. Simple Search Bar
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CleanStoreSearchBar(
                            searchQuery = searchQuery,
                            onSearchQueryChange = onSearchQueryChange,
                            onSearchSubmit = onSearchSubmit,
                            onFocusChange = { isSearchFocused = it }
                        )

                        if (instantSuggestions.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(instantSuggestions) { suggestion ->
                                    MinimalPillChip(
                                        label = suggestion,
                                        selected = false,
                                        leadingIcon = Icons.Default.Search,
                                        onClick = {
                                            onSearchQueryChange(suggestion)
                                            onSearchSubmit(suggestion)
                                        }
                                    )
                                }
                            }
                        } else if (isSearchFocused && searchQuery.isBlank() && searchHistory.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Recent",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = onClearSearchHistory,
                                    modifier = Modifier.testTag("clear_search_history_button")
                                ) {
                                    Text("Clear", fontSize = 12.sp)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(searchHistory.take(5)) { historyItem ->
                                    MinimalPillChip(
                                        label = historyItem,
                                        selected = false,
                                        leadingIcon = Icons.Default.History,
                                        onClick = { onSearchQueryChange(historyItem) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Single Category Filter Row (shown only when there are multiple categories)
                if (availableCategories.size > 2) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(availableCategories) { category ->
                                val isSelected = category.equals(selectedCategory, ignoreCase = true)
                                MinimalPillChip(
                                    label = category,
                                    selected = isSelected,
                                    leadingIcon = storeCategoryIcon(category),
                                    modifier = Modifier.testTag(
                                        "category_chip_${category.lowercase().replace(" ", "_")}"
                                    ),
                                    onClick = { onCategorySelect(category) }
                                )
                            }
                        }
                    }
                }

                // 4. Compact Latest Announcement (if any)
                val latestNotification = notifications.firstOrNull()
                if (isDefaultDiscoveryView && latestNotification != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val target = allApps.firstOrNull {
                                        (it.appId.ifBlank { it.docId }) == latestNotification.targetAppId
                                    }
                                    if (target != null) onAppClick(target)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = latestNotification.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = latestNotification.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Featured Carousel (only when catalog has enough apps to avoid duplication)
                if (isDefaultDiscoveryView && allApps.size > 3 && featuredApps.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Featured",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    featuredApps,
                                    key = { "feat_${it.appId.ifBlank { it.docId }}" }
                                ) { app ->
                                    FeaturedAppSpotlightCard(
                                        app = app,
                                        installedStatus = installedStatuses[app.packageName],
                                        onClick = { onAppClick(app) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Apps List Header with Single Sort Menu
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = storeCategoryIcon(selectedCategory),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (selectedCategory == "All") "Apps" else selectedCategory,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${filteredApps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isDefaultDiscoveryView) {
                                TextButton(
                                    onClick = onResetFilters,
                                    modifier = Modifier.testTag("reset_filters_button")
                                ) {
                                    Text("Reset", fontSize = 13.sp)
                                }
                            }

                            if (allApps.size > 1) {
                                Box {
                                    IconButton(
                                        onClick = { showSortMenu = true },
                                        modifier = Modifier.testTag("sort_menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Sort,
                                            contentDescription = "Sort apps",
                                            tint = if (selectedSortOption == SortOption.RELEVANCE) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        SIMPLE_SORT_OPTIONS.forEach { option ->
                                            val isSelected = option == selectedSortOption
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = option.label,
                                                        fontWeight = if (isSelected) {
                                                            FontWeight.SemiBold
                                                        } else {
                                                            FontWeight.Normal
                                                        }
                                                    )
                                                },
                                                trailingIcon = if (isSelected) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                } else null,
                                                onClick = {
                                                    onSortOptionSelect(option)
                                                    showSortMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Apps List or Empty State
                if (filteredApps.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val emptyPreviewPainter = if (LocalInspectionMode.current) {
                                    painterResource(id = R.drawable.img_empty_catalog_art_1798105449118)
                                } else {
                                    null
                                }
                                AsyncImage(
                                    model = R.drawable.img_empty_catalog_art_1798105449118,
                                    contentDescription = "Store catalog illustration",
                                    placeholder = emptyPreviewPainter,
                                    error = emptyPreviewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(176.dp)
                                        .height(112.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                                            RoundedCornerShape(14.dp)
                                        )
                                )
                                Text(
                                    text = if (isDefaultDiscoveryView) "No apps published yet" else "No matching apps",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (isDefaultDiscoveryView) {
                                        "Published apps will appear here automatically."
                                    } else {
                                        "Try a different search or clear filters."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!isDefaultDiscoveryView) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    OutlinedButton(onClick = onResetFilters) {
                                        Text("Reset")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredApps, key = { it.appId.ifBlank { it.docId } }) { app ->
                        val itemId = app.appId.ifBlank { app.docId }
                        StoreAppListRowCard(
                            app = app,
                            installedStatus = installedStatuses[app.packageName],
                            downloadState = downloadStates[itemId] ?: DownloadState.Idle,
                            onClick = { onAppClick(app) },
                            onQuickActionClick = onQuickActionClick?.let { handler -> { handler(app) } },
                            onCancelDownload = { onCancelDownload(itemId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreMinimalHeader(
    totalAppsCount: Int,
    updatableCount: Int,
    storeVersionName: String,
    onUpdatesClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(id = R.drawable.img_store_hero_banner_1795021164708)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.22f)),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_store_hero_banner_1795021164708,
                contentDescription = null,
                placeholder = bannerPreview,
                error = bannerPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                cs.surface.copy(alpha = 0.96f),
                                cs.surface.copy(alpha = 0.90f),
                                cs.surface.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.zayaan_logo_badge),
                        contentDescription = "Zayaan Apps Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                cs.outline.copy(alpha = 0.20f),
                                RoundedCornerShape(12.dp)
                            )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Zayaan Apps",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = cs.onSurface,
                                maxLines = 1
                            )
                            ZayaanVerifiedSeal(size = 16.dp, badgeDescription = "Verified Store")
                        }
                        Text(
                            text = if (totalAppsCount == 1) "1 verified app" else "$totalAppsCount verified apps",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (updatableCount > 0) {
                        Surface(
                            color = cs.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onUpdatesClick)
                                .testTag("header_updates_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = "View updates",
                                    tint = cs.onPrimaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "$updatableCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Surface(
                        color = cs.surface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = "v$storeVersionName",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanStoreSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        color = if (isFocused) cs.surface else cs.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isFocused) cs.primary.copy(alpha = 0.7f) else cs.outline.copy(alpha = 0.14f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search apps",
                tint = if (isFocused) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search apps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = cs.onSurface
                    ),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            isFocused = it.isFocused
                            onFocusChange(it.isFocused)
                        }
                        .testTag("store_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear search",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalPillChip(
    label: String,
    selected: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (selected) cs.primaryContainer else cs.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) cs.primary.copy(alpha = 0.4f) else cs.outline.copy(alpha = 0.22f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun FeaturedAppSpotlightCard(
    app: StoreApp,
    installedStatus: InstalledPackageStatus?,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("featured_card_${app.appId.ifBlank { app.docId }}"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.16f)),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconTile(app = app, sizeDp = 50, cornerDp = 13)
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (app.featured) {
                            ZayaanVerifiedSeal(size = 14.dp, badgeDescription = "Featured")
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = storeCategoryIcon(app.category),
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = app.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Text(
                text = app.shortDescription.ifBlank { app.description },
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cardVer = remember(app.versionName, app.versionCode, app.releaseNotes) {
                    formatDisplayVersion(resolveEffectiveStoreVersion(app.versionName, app.versionCode, app.releaseNotes).versionName)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NewReleases,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = cardVer,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (app.apkFileSize.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SdStorage,
                                contentDescription = null,
                                tint = cs.secondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = app.apkFileSize,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
                PackageInstallStatusBadge(installedStatus = installedStatus)
            }
        }
    }
}

@Composable
fun StoreAppListRowCard(
    app: StoreApp,
    installedStatus: InstalledPackageStatus?,
    downloadState: DownloadState = DownloadState.Idle,
    onClick: () -> Unit,
    onQuickActionClick: (() -> Unit)? = null,
    onCancelDownload: () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("app_row_card_${app.appId.ifBlank { app.docId }}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.16f)),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconTile(app = app, sizeDp = 56, cornerDp = 14)
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (app.featured) {
                        ZayaanVerifiedSeal(size = 14.dp, badgeDescription = "Featured")
                    }
                }
                Text(
                    text = app.developerName.ifBlank { app.category },
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val rowVer = remember(app.versionName, app.versionCode, app.releaseNotes) {
                        formatDisplayVersion(resolveEffectiveStoreVersion(app.versionName, app.versionCode, app.releaseNotes).versionName)
                    }
                    Icon(
                        imageVector = Icons.Default.NewReleases,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = rowVer,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    if (app.apkFileSize.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.SdStorage,
                            contentDescription = null,
                            tint = cs.secondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = app.apkFileSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (app.reviewCount > 0) {
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = cs.tertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", app.averageRating),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (onQuickActionClick != null) {
                QuickAppActionPill(
                    installedStatus = installedStatus,
                    downloadState = downloadState,
                    appId = app.appId.ifBlank { app.docId },
                    onActionClick = onQuickActionClick,
                    onCancelClick = onCancelDownload
                )
            } else {
                PackageInstallStatusBadge(installedStatus = installedStatus)
            }
        }
    }
}

@Composable
private fun QuickAppActionPill(
    installedStatus: InstalledPackageStatus?,
    downloadState: DownloadState,
    appId: String,
    onActionClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    when (downloadState) {
        is DownloadState.Downloading -> {
            Surface(
                color = cs.primaryContainer.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCancelClick)
                    .testTag("quick_cancel_download_$appId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { (downloadState.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.size(13.dp),
                        strokeWidth = 2.dp,
                        color = cs.onPrimaryContainer
                    )
                    Text(
                        text = "${downloadState.progressPercent}%",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel download",
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        is DownloadState.Paused -> {
            Surface(
                color = cs.tertiaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .testTag("quick_action_resume_$appId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = "Resume download",
                        tint = cs.onTertiaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Resume",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onTertiaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        is DownloadState.Failed -> {
            Surface(
                color = cs.errorContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .testTag("quick_action_retry_$appId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry download",
                        tint = cs.onErrorContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Retry",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onErrorContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        is DownloadState.ReadyToInstall -> {
            Surface(
                color = cs.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .testTag("quick_action_install_$appId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.InstallMobile,
                        contentDescription = "Install APK",
                        tint = cs.onSecondaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Install",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSecondaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        else -> {
            val (bg, fg, icon, label, desc) = when {
                installedStatus == null || !installedStatus.isInstalled -> QuickActionSpec(
                    cs.primaryContainer.copy(alpha = 0.85f),
                    cs.onPrimaryContainer,
                    Icons.Default.CloudDownload,
                    "Get",
                    "Download app"
                )
                installedStatus.updateAvailable -> QuickActionSpec(
                    cs.tertiaryContainer,
                    cs.onTertiaryContainer,
                    Icons.Default.SystemUpdate,
                    "Update",
                    "Update app"
                )
                else -> QuickActionSpec(
                    cs.secondaryContainer,
                    cs.onSecondaryContainer,
                    Icons.AutoMirrored.Filled.OpenInNew,
                    "Open",
                    "Open app"
                )
            }
            Surface(
                color = bg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .testTag("quick_action_${label.lowercase()}_$appId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = desc,
                        tint = fg,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

private data class QuickActionSpec(
    val background: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val description: String
)

@Composable
private fun AppIconTile(
    app: StoreApp,
    sizeDp: Int,
    cornerDp: Int
) {
    val iconModel: Any = if (app.packageName == "com.zayaanapps.store") {
        R.drawable.zayaan_logo_badge
    } else {
        app.iconUrl
    }
    AsyncImage(
        model = iconModel,
        contentDescription = "${app.appName} icon",
        placeholder = painterResource(id = R.drawable.zayaan_logo_badge),
        error = painterResource(id = R.drawable.zayaan_logo_badge),
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(cornerDp.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                shape = RoundedCornerShape(cornerDp.dp)
            )
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun PackageInstallStatusBadge(installedStatus: InstalledPackageStatus?) {
    val cs = MaterialTheme.colorScheme
    when {
        installedStatus == null || !installedStatus.isInstalled -> {
            Surface(
                color = cs.primaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = "Get APK",
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Get",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        installedStatus.updateAvailable -> {
            Surface(
                color = cs.tertiaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "Update available",
                        tint = cs.onTertiaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Update",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onTertiaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        else -> {
            Surface(
                color = cs.secondaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    InstalledCheckBadge(
                        size = 14.dp,
                        accentColor = cs.onSecondaryContainer,
                        badgeDescription = "Installed"
                    )
                    Text(
                        text = "Installed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSecondaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

private fun parseSizeMegabytes(sizeText: String): Double {
    val match = Regex("([0-9]+(?:\\.[0-9]+)?)").find(sizeText)
    return match?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 15.0
}

private fun storeCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector =
    when (category.lowercase()) {
        "all" -> Icons.Default.Apps
        "tools" -> Icons.Default.Build
        "ai apps" -> Icons.Default.AutoAwesome
        "productivity" -> Icons.Default.WorkOutline
        "games" -> Icons.Default.SportsEsports
        else -> Icons.Default.Category
    }

private fun isTypoTolerantMatch(target: String, query: String): Boolean {
    if (query.length < 4) return false
    val words = target.split(" ", "-", "_")
    return words.any { word ->
        if (kotlin.math.abs(word.length - query.length) > 1) return@any false
        var mismatches = 0
        val minLen = minOf(word.length, query.length)
        for (i in 0 until minLen) {
            if (word[i] != query[i]) mismatches++
            if (mismatches > 1) return@any false
        }
        true
    }
}
