package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SavedArticleEntity
import com.example.data.local.UserProgress
import com.example.data.remote.ResourceCategory
import com.example.data.remote.WebArticle
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.DiscoverUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    state: DiscoverUiState,
    progress: UserProgress,
    savedArticles: List<SavedArticleEntity>,
    vocabCount: Int,
    highlightCount: Int,
    onSelectCategory: (ResourceCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenArticle: (WebArticle) -> Unit,
    onOpenSavedArticle: (String) -> Unit,
    onToggleBookmark: (WebArticle) -> Unit,
    onImportUrl: (String, () -> Unit) -> Unit,
    onImportPastedText: (String, String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var showImportSheet by remember { mutableStateOf(false) }
    val quickTopics = remember { listOf("AI", "Space", "Psychology", "Climate", "Philosophy", "Sherlock") }
    val bookmarkedIds = remember(savedArticles) {
        savedArticles.filter { it.isBookmarked }.map { it.id }.toSet()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightObsidian),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        // Editorial Hero Header with Generated Art & XP Progress
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_discover_1796195157635),
                    contentDescription = "LexiPulse editorial banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MidnightObsidian.copy(alpha = 0.94f),
                                    MidnightObsidian.copy(alpha = 0.72f),
                                    MidnightObsidian.copy(alpha = 0.28f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MidnightObsidian)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ElectricCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bolt,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "LV.${progress.level} · ${progress.xpPoints} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SolarAmber.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = SolarAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${progress.streakDays}天连学",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SolarAmber
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showImportSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("import_web_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = "导入网页或文本",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "导入阅读",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IceWhite
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "LexiPulse",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = IceWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "全网实时外刊 · 荧光高亮 · 有道词典 · DeepSeek 精析",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftSteel
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress.levelProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = ElectricCyan,
                                trackColor = ElevatedSlate
                            )
                            Text(
                                text = "生词 $vocabCount · 高亮 $highlightCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime
                            )
                        }
                    }
                }
            }
        }

        // System-wide PROCESS_TEXT capability banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = DeepCyanContainer.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.system_lookup_tip),
                        style = MaterialTheme.typography.bodySmall,
                        color = IceWhite.copy(alpha = 0.9f),
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Live Web Search Bar
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_web_hint),
                            color = SoftSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "搜索",
                            tint = ElectricCyan
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        onQueryChange("")
                                        onSearchSubmit("")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "清空搜索",
                                        tint = SoftSteel
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSearchSubmit(state.searchQuery)
                                },
                                modifier = Modifier.testTag("discover_search_submit")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = "全网搜索",
                                    tint = SolarAmber
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = DeepSlate,
                        unfocusedContainerColor = DeepSlate,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite,
                        cursorColor = ElectricCyan
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearchSubmit(state.searchQuery)
                        }
                    )
                )

                Spacer(Modifier.height(10.dp))

                // Quick topic pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickTopics.forEach { topic ->
                        Surface(
                            onClick = {
                                focusManager.clearFocus()
                                onSearchSubmit(topic)
                            },
                            shape = CircleShape,
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = "# $topic",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftSteel,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Source Category Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResourceCategory.entries.forEach { cat ->
                    val selected = state.selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = {
                            Text(
                                text = cat.labelZh,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = MidnightObsidian,
                            containerColor = DeepSlate,
                            labelColor = SoftSteel
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = ElectricCyan
                        ),
                        modifier = Modifier.testTag("category_${cat.name.lowercase()}")
                    )
                }
            }
        }

        // Recent / Bookmarked Horizontal Shelf
        if (savedArticles.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "继续阅读 & 收藏",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                        Text(
                            text = "${savedArticles.size} 篇",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(savedArticles.take(8), key = { it.id }) { saved ->
                            Surface(
                                onClick = { onOpenSavedArticle(saved.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = ElevatedSlate,
                                border = BorderStroke(
                                    1.dp,
                                    if (saved.isBookmarked) SolarAmber.copy(alpha = 0.5f) else GlassBorder
                                ),
                                modifier = Modifier.width(210.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = saved.sourceName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (saved.isBookmarked) {
                                            Icon(
                                                imageVector = Icons.Filled.Bookmark,
                                                contentDescription = "已收藏",
                                                tint = SolarAmber,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = saved.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = EditorialSerifFamily
                                        ),
                                        color = IceWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "约 ${saved.readingTimeMin} 分钟阅读",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftSteel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Feed Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.searchQuery.isBlank()) "全网实时英文精选" else "搜索结果 · ${state.searchQuery}",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite
                )
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("discover_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新文章",
                        tint = ElectricCyan
                    )
                }
            }
        }

        // Loading / Error / Articles
        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ElectricCyan)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "正在从全网抓取新鲜英文学习资源…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftSteel
                        )
                    }
                }
            }
        } else if (state.errorMessage != null && state.articles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, NeonCoral.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = MidnightObsidian
                            )
                        ) {
                            Text("重新加载")
                        }
                    }
                }
            }
        } else {
            items(state.articles, key = { it.id }) { article ->
                ArticleFeedCard(
                    article = article,
                    isBookmarked = article.id in bookmarkedIds,
                    onClick = { onOpenArticle(article) },
                    onToggleBookmark = { onToggleBookmark(article) }
                )
            }
        }
    }

    if (showImportSheet) {
        ImportReadingBottomSheet(
            isImporting = state.isImportingUrl,
            importError = state.importError,
            onDismiss = { showImportSheet = false },
            onImportUrl = { url ->
                onImportUrl(url) { showImportSheet = false }
            },
            onImportText = { title, text ->
                showImportSheet = false
                onImportPastedText(title, text)
            }
        )
    }
}

@Composable
private fun ArticleFeedCard(
    article: WebArticle,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val badgeColor = when (article.category) {
        ResourceCategory.NEWS -> ElectricCyan
        ResourceCategory.WIKI -> ElectricLime
        ResourceCategory.CLASSICS -> SolarAmber
        ResourceCategory.TECH -> NeonCoral
        ResourceCategory.ALL -> ElectricCyan
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("article_card_${article.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column {
            if (article.imageUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                ) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DeepSlate)
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MidnightObsidian.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${article.category.badge} · ${article.sourceName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                if (article.imageUrl.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = article.category.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = article.sourceName,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftSteel
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = EditorialSerifFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftSteel,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${article.readingTimeMin} min read · 点击点词高亮阅读",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = ElectricCyan
                        )
                    }

                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isBookmarked) "取消收藏" else "收藏文章",
                            tint = if (isBookmarked) SolarAmber else SoftSteel
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportReadingBottomSheet(
    isImporting: Boolean,
    importError: String?,
    onDismiss: () -> Unit,
    onImportUrl: (String) -> Unit,
    onImportText: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var urlInput by remember { mutableStateOf("") }
    var customTitle by remember { mutableStateOf("") }
    var customBody by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepSlate,
        contentColor = IceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.import_url_title),
                style = MaterialTheme.typography.headlineSmall,
                color = IceWhite
            )
            Spacer(Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ElevatedSlate,
                contentColor = ElectricCyan
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("网页链接 URL") },
                    icon = { Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("粘贴英文正文") },
                    icon = { Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_url_field"),
                    label = { Text("输入任意英文外刊/博客/百科 HTTPS 链接") },
                    placeholder = { Text("https://en.wikipedia.org/wiki/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                AnimatedVisibility(visible = importError != null) {
                    Text(
                        text = importError.orEmpty(),
                        color = NeonCoral,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onImportUrl(urlInput) },
                    enabled = urlInput.isNotBlank() && !isImporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_import_url_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = MidnightObsidian
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isImporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MidnightObsidian
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("正在抓取并排版正文…")
                    } else {
                        Text("抓取正文并进入高亮阅读器", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("标题（可选）") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customBody,
                    onValueChange = { customBody = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .testTag("import_text_body_field"),
                    label = { Text("粘贴任意英文段落、演讲稿或考试真题") },
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onImportText(customTitle, customBody) },
                    enabled = customBody.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_import_text_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarAmber,
                        contentColor = MidnightObsidian
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("立即开始点词高亮阅读", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
