package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HighlightEntity
import com.example.data.local.UserProgress
import com.example.data.local.VocabWordEntity
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HighlightColor
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.BlitzUiState

@Composable
fun VaultScreen(
    progress: UserProgress,
    vocabWords: List<VocabWordEntity>,
    highlights: List<HighlightEntity>,
    blitzState: BlitzUiState,
    onSpeakWord: (String, Boolean) -> Unit,
    onMarkWordMastery: (String, Int) -> Unit,
    onDeleteVocabWord: (String) -> Unit,
    onOpenArticleById: (String) -> Unit,
    onDeleteHighlight: (Long) -> Unit,
    onSubmitBlitzAnswer: (Int) -> Unit,
    onNextBlitzRound: () -> Unit,
    onResetBlitz: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var highlightColorFilter by remember { mutableStateOf<HighlightColor?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightObsidian),
        contentPadding = PaddingValues(bottom = 108.dp)
    ) {
        // Arena Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vocab_arena_1796195158184),
                    contentDescription = "LexiPulse Arena banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MidnightObsidian.copy(alpha = 0.45f),
                                    MidnightObsidian
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "词库 · 荧光笔记 · 极速闯关",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBadge("LV.${progress.level}", "${progress.xpPoints} XP", ElectricCyan)
                        StatBadge("生词本", "${vocabWords.size} 词", ElectricLime)
                        StatBadge("最高连击", "${progress.bestQuizStreak}x", SolarAmber)
                    }
                }
            }
        }

        // Sub-Tab Selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VaultTabButton(
                    label = "极速闯关",
                    icon = Icons.Filled.Bolt,
                    selected = selectedSubTab == 0,
                    accent = SolarAmber,
                    onClick = { selectedSubTab = 0 },
                    modifier = Modifier.weight(1f).testTag("vault_tab_blitz")
                )
                VaultTabButton(
                    label = "3D 闪卡",
                    icon = Icons.Filled.Style,
                    selected = selectedSubTab == 1,
                    accent = ElectricCyan,
                    onClick = { selectedSubTab = 1 },
                    modifier = Modifier.weight(1f).testTag("vault_tab_flashcards")
                )
                VaultTabButton(
                    label = "荧光高亮",
                    icon = Icons.Filled.BorderColor,
                    selected = selectedSubTab == 2,
                    accent = ElectricLime,
                    onClick = { selectedSubTab = 2 },
                    modifier = Modifier.weight(1f).testTag("vault_tab_highlights")
                )
            }
        }

        when (selectedSubTab) {
            // 0: Speed Vocab Blitz Game
            0 -> {
                item {
                    VocabBlitzArena(
                        state = blitzState,
                        onSpeakWord = { onSpeakWord(it, false) },
                        onSelectOption = onSubmitBlitzAnswer,
                        onNextRound = onNextBlitzRound,
                        onReset = onResetBlitz
                    )
                }
            }

            // 1: 3D Flip Flashcards + Saved Vocab List
            1 -> {
                if (vocabWords.isEmpty()) {
                    item {
                        EmptyVaultCard(
                            title = "生词本还是空的",
                            subtitle = "去「发现阅读」轻点任意英文单词，或使用系统划词「LexiPulse 查词翻译」一键收藏，就能在这里体验 3D 翻卡记忆！"
                        )
                    }
                } else {
                    item {
                        FlipFlashcardDeck(
                            words = vocabWords,
                            onSpeak = onSpeakWord,
                            onMarkMastery = onMarkWordMastery
                        )
                    }
                    item {
                        Text(
                            text = "全部收藏词汇 (${vocabWords.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    items(vocabWords, key = { it.word }) { item ->
                        VocabListRow(
                            item = item,
                            onSpeak = { onSpeakWord(item.word, false) },
                            onDelete = { onDeleteVocabWord(item.word) }
                        )
                    }
                }
            }

            // 2: Multi-Color Highlights Vault
            2 -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = highlightColorFilter == null,
                            onClick = { highlightColorFilter = null },
                            label = { Text("全部 (${highlights.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = MidnightObsidian,
                                containerColor = DeepSlate,
                                labelColor = SoftSteel
                            )
                        )
                        HighlightColor.entries.forEach { color ->
                            val count = highlights.count { it.colorKey.equals(color.key, ignoreCase = true) }
                            FilterChip(
                                selected = highlightColorFilter == color,
                                onClick = { highlightColorFilter = if (highlightColorFilter == color) null else color },
                                label = { Text("${color.labelZh} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color.swatch,
                                    selectedLabelColor = MidnightObsidian,
                                    containerColor = DeepSlate,
                                    labelColor = color.swatch
                                )
                            )
                        }
                    }
                }

                val filtered = if (highlightColorFilter == null) {
                    highlights
                } else {
                    highlights.filter { it.colorKey.equals(highlightColorFilter!!.key, ignoreCase = true) }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyVaultCard(
                            title = "暂无荧光高亮记录",
                            subtitle = "在阅读任意外刊或维基文章时，点击底部「荧光笔」选择暖金、电青、荧光绿或霓虹粉，轻点句子即可永久高亮保存！"
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { hl ->
                        val color = HighlightColor.fromKey(hl.colorKey)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenArticleById(hl.articleId) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepSlate),
                            border = BorderStroke(1.dp, color.swatch.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = hl.articleTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = color.swatch,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteHighlight(hl.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "删除高亮",
                                            tint = NeonCoral,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = color.darkBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = hl.highlightedText,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = EditorialSerifFamily),
                                        color = IceWhite,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                if (hl.note.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "笔记：${hl.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftSteel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DeepSlate.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SoftSteel)
            Text(value, style = MaterialTheme.typography.labelLarge, color = accent)
        }
    }
}

@Composable
private fun VaultTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else DeepSlate,
        border = BorderStroke(1.dp, if (selected) accent else GlassBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) accent else SoftSteel, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else IceWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VocabBlitzArena(
    state: BlitzUiState,
    onSpeakWord: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextRound: () -> Unit,
    onReset: () -> Unit
) {
    val q = state.currentQuestion ?: return
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate),
        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ROUND #${state.round} · 得分 ${state.score}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                    color = ElectricCyan
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.combo > 0) {
                        Surface(
                            shape = CircleShape,
                            color = SolarAmber.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, SolarAmber)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${state.combo} 连击!", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                            }
                        }
                    }
                    IconButton(onClick = onReset) {
                        Icon(Icons.Filled.Refresh, contentDescription = "重新开始", tint = SoftSteel, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Word Prompt Display
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = q.target.word,
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite,
                        textAlign = TextAlign.Center
                    )
                    if (q.target.phonetic.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = q.target.phonetic,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                            color = ElectricCyan
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onSpeakWord(q.target.word) },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "听发音", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("听有道发音", color = ElectricCyan)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            q.options.forEachIndexed { idx, opt ->
                val isSelected = state.selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bg = when {
                    state.selectedOption == null -> ElevatedSlate
                    isCorrect -> ElectricLime.copy(alpha = 0.22f)
                    isSelected && !isCorrect -> NeonCoral.copy(alpha = 0.22f)
                    else -> ElevatedSlate.copy(alpha = 0.6f)
                }
                val border = when {
                    state.selectedOption == null -> GlassBorder
                    isCorrect -> ElectricLime
                    isSelected && !isCorrect -> NeonCoral
                    else -> GlassBorder
                }
                Surface(
                    onClick = { onSelectOption(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("blitz_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${('A' + idx)}.",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFamily),
                            color = ElectricCyan
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = IceWhite,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.selectedOption != null && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "正确", tint = ElectricLime, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            if (state.selectedOption != null) {
                Spacer(Modifier.height(10.dp))
                if (q.target.example.isNotBlank()) {
                    Text(
                        text = "例句：${q.target.example}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = EditorialSerifFamily),
                        color = SoftSteel
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Button(
                    onClick = onNextRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("blitz_next_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarAmber,
                        contentColor = MidnightObsidian
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("下一题继续连击 →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FlipFlashcardDeck(
    words: List<VocabWordEntity>,
    onSpeak: (String, Boolean) -> Unit,
    onMarkMastery: (String, Int) -> Unit
) {
    var currentIndex by remember(words.size) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, words.lastIndex)
    val word = words[safeIndex]
    var flipped by remember(word.word) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "flashcard_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(
            text = "点击卡片翻转记忆 (${safeIndex + 1} / ${words.size})",
            style = MaterialTheme.typography.labelMedium,
            color = SoftSteel,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { flipped = !flipped }
                .testTag("flashcard_3d_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlate),
            border = BorderStroke(
                1.5.dp,
                if (rotation <= 90f) ElectricCyan.copy(alpha = 0.65f) else SolarAmber.copy(alpha = 0.65f)
            )
        ) {
            if (rotation <= 90f) {
                // Front side
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = word.word,
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite
                    )
                    if (word.phonetic.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = word.phonetic,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                            color = ElectricCyan
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { onSpeak(word.word, false) },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "发音", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("发音", color = ElectricCyan)
                    }
                }
            } else {
                // Back side (un-mirror text)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = word.translation,
                        style = MaterialTheme.typography.titleLarge,
                        color = SolarAmber,
                        textAlign = TextAlign.Center
                    )
                    if (word.englishDef.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = word.englishDef,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (word.exampleSentence.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "\"${word.exampleSentence}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = EditorialSerifFamily),
                            color = SoftSteel,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onMarkMastery(word.word, (word.masteryLevel - 1).coerceAtLeast(0))
                    currentIndex = (safeIndex + 1) % words.size
                    flipped = false
                },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, NeonCoral)
            ) {
                Text("再记一次", color = NeonCoral)
            }
            Button(
                onClick = {
                    onMarkMastery(word.word, (word.masteryLevel + 1).coerceAtMost(3))
                    currentIndex = (safeIndex + 1) % words.size
                    flipped = false
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricLime,
                    contentColor = MidnightObsidian
                )
            ) {
                Text("认识 +15XP", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun VocabListRow(
    item: VocabWordEntity,
    onSpeak: () -> Unit,
    onDelete: () -> Unit
) {
    val masteryLabel = when (item.masteryLevel) {
        0 -> "新词"
        1 -> "初记"
        2 -> "熟悉"
        else -> "已掌握"
    }
    val masteryColor = when (item.masteryLevel) {
        0 -> SoftSteel
        1 -> SolarAmber
        2 -> ElectricCyan
        else -> ElectricLime
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = item.word,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite
                    )
                    Surface(
                        shape = CircleShape,
                        color = masteryColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = masteryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = masteryColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftSteel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onSpeak) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "发音", tint = ElectricCyan)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "删除单词", tint = NeonCoral.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun EmptyVaultCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = IceWhite)
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSteel,
                textAlign = TextAlign.Center
            )
        }
    }
}
