package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.HighlightEntity
import com.example.data.local.UserProgress
import com.example.data.remote.AiQuizQuestion
import com.example.data.remote.TranslationResult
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
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperDivider
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperSecondaryInk
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.ReaderInteractionMode
import com.example.ui.viewmodel.ReaderUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(
    state: ReaderUiState,
    progress: UserProgress,
    isSpeaking: Boolean,
    savedVocabWords: Set<String>,
    onBack: () -> Unit,
    onSetMode: (ReaderInteractionMode) -> Unit,
    onSelectHighlightColor: (HighlightColor) -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onTogglePaperMode: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onSpeakWord: (String, Boolean) -> Unit,
    onWordTapped: (String, String) -> Unit,
    onDismissWordPopup: () -> Unit,
    onHighlightWordFromPopup: (String) -> Unit,
    onSaveVocabWord: (TranslationResult, String) -> Unit,
    onDismissHighlightEditor: () -> Unit,
    onUpdateHighlight: (Long, String, HighlightColor) -> Unit,
    onDeleteHighlight: (Long) -> Unit,
    onAnalyzeWithDeepSeek: (String) -> Unit,
    onGenerateArticleQuiz: () -> Unit,
    onDismissArticleQuiz: () -> Unit,
    onRewardQuiz: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val article = state.article ?: return
    val isPaper = progress.readerPaperMode
    val bgColor = if (isPaper) PaperCream else MidnightObsidian
    val barBgColor = if (isPaper) PaperSurface else DeepSlate
    val primaryInk = if (isPaper) PaperInk else IceWhite
    val secondaryInk = if (isPaper) PaperSecondaryInk else SoftSteel
    val dividerColor = if (isPaper) PaperDivider else GlassBorder

    val paragraphs = remember(article.content, article.summary) {
        val raw = article.content.ifBlank { article.summary }
        raw.split(Regex("\n+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Editorial Reader Bar
            Surface(
                color = barBgColor,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回发现页",
                            tint = primaryInk
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = article.sourceName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPaper) Color(0xFF0E7490) else ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = article.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    TextButton(onClick = { onAdjustFontSize(-2) }) {
                        Text("A-", color = secondaryInk, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { onAdjustFontSize(2) }) {
                        Text("A+", color = primaryInk, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onTogglePaperMode,
                        modifier = Modifier.testTag("reader_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isPaper) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = if (isPaper) "切换暗夜模式" else "切换护眼纸张模式",
                            tint = if (isPaper) PaperInk else SolarAmber
                        )
                    }
                }
            }

            // Interaction hint ribbon
            Surface(
                color = if (state.mode == ReaderInteractionMode.HIGHLIGHT) {
                    state.activeHighlightColor.swatch.copy(alpha = if (isPaper) 0.22f else 0.14f)
                } else {
                    if (isPaper) Color(0xFFE0F2FE) else ElectricCyan.copy(alpha = 0.1f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.mode == ReaderInteractionMode.HIGHLIGHT) {
                            "荧光笔模式（${state.activeHighlightColor.labelZh}）：点击任意句子即可高亮或编辑笔记"
                        } else {
                            "点词模式：轻触文中任意英文单词，秒开有道词典与真人发音"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.highlights.isNotEmpty()) {
                        Text(
                            text = "${state.highlights.size} 处高亮",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPaper) Color(0xFFB45309) else SolarAmber
                        )
                    }
                }
            }

            // Scrollable Editorial Text Body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = 128.dp
                )
            ) {
                item {
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 36.sp
                        ),
                        color = primaryInk
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = article.sourceName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPaper) Color(0xFF0E7490) else ElectricCyan
                        )
                        Text("·", color = secondaryInk)
                        Text(
                            text = "约 ${article.readingTimeMin} 分钟",
                            style = MaterialTheme.typography.labelMedium,
                            color = secondaryInk
                        )
                    }
                    if (article.imageUrl.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        AsyncImage(
                            model = article.imageUrl,
                            contentDescription = article.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = dividerColor)
                    Spacer(Modifier.height(18.dp))
                }

                if (state.isLoadingFullText) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = ElectricCyan
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "正在从原站提取完整英文正文…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryInk
                            )
                        }
                    }
                }

                itemsIndexed(paragraphs) { index, paragraph ->
                    InteractiveHighlightedParagraph(
                        text = paragraph,
                        highlights = state.highlights,
                        isPaperMode = isPaper,
                        fontSizeSp = progress.readerFontSizeSp,
                        textColor = primaryInk,
                        onTapWordAndSentence = onWordTapped,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp)
                            .testTag("reader_paragraph_$index")
                    )
                }

                // Saved Highlights summary at end of article
                if (state.highlights.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = dividerColor)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "本文高亮与笔记 (${state.highlights.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryInk
                        )
                        Spacer(Modifier.height(10.dp))
                        state.highlights.forEach { hl ->
                            val hlColor = HighlightColor.fromKey(hl.colorKey)
                            Surface(
                                onClick = {
                                    onWordTapped(hl.highlightedText, hl.highlightedText)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = barBgColor,
                                border = BorderStroke(1.dp, hlColor.swatch.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                            ) {
                                Row(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(42.dp)
                                            .clip(CircleShape)
                                            .background(hlColor.swatch)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hl.highlightedText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = primaryInk,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (hl.note.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "笔记：${hl.note}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = secondaryInk
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteHighlight(hl.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "删除高亮",
                                            tint = NeonCoral,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Bottom Glassmorphic Reader Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = state.mode == ReaderInteractionMode.HIGHLIGHT) {
                Surface(
                    shape = CircleShape,
                    color = DeepSlate.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HighlightColor.entries.forEach { color ->
                            val isSelected = state.activeHighlightColor == color
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 32.dp else 26.dp)
                                    .clip(CircleShape)
                                    .background(color.swatch)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) IceWhite else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectHighlightColor(color) }
                                    .testTag("highlight_color_${color.key.lowercase()}")
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DeepSlate.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, GlassBorder),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReaderToolbarChip(
                        icon = Icons.Filled.TouchApp,
                        label = "点词",
                        selected = state.mode == ReaderInteractionMode.TAP_WORD,
                        accent = ElectricCyan,
                        onClick = { onSetMode(ReaderInteractionMode.TAP_WORD) },
                        testTag = "mode_tap_word"
                    )
                    ReaderToolbarChip(
                        icon = Icons.Filled.BorderColor,
                        label = "荧光笔",
                        selected = state.mode == ReaderInteractionMode.HIGHLIGHT,
                        accent = state.activeHighlightColor.swatch,
                        onClick = { onSetMode(ReaderInteractionMode.HIGHLIGHT) },
                        testTag = "mode_highlighter"
                    )
                    ReaderToolbarChip(
                        icon = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        label = if (isSpeaking) "停止" else "朗读",
                        selected = isSpeaking,
                        accent = ElectricLime,
                        onClick = onToggleReadAloud,
                        testTag = "reader_tts_button"
                    )
                    ReaderToolbarChip(
                        icon = Icons.Filled.Quiz,
                        label = "AI测验",
                        selected = state.quizLoading || state.quizQuestions != null,
                        accent = SolarAmber,
                        onClick = onGenerateArticleQuiz,
                        testTag = "reader_ai_quiz_button"
                    )
                }
            }
        }
    }

    // Word Lookup Modal Sheet
    if (state.selectedWord != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissWordPopup,
            sheetState = sheetState,
            containerColor = DeepSlate,
            contentColor = IceWhite
        ) {
            WordLookupSheetContent(
                word = state.selectedWord,
                isLoading = state.wordLookupLoading,
                result = state.wordLookupResult,
                error = state.wordLookupError,
                isAlreadySaved = savedVocabWords.any { it.equals(state.selectedWord, ignoreCase = true) },
                deepSeekLoading = state.deepSeekLoading,
                deepSeekAnalysis = state.deepSeekAnalysis,
                deepSeekError = state.deepSeekError,
                onSpeakUs = { onSpeakWord(state.selectedWord, false) },
                onSpeakUk = { onSpeakWord(state.selectedWord, true) },
                onSaveWord = { res -> onSaveVocabWord(res, article.title) },
                onHighlightWord = { onHighlightWordFromPopup(state.selectedWord) },
                onAskDeepSeek = { onAnalyzeWithDeepSeek(state.selectedWord) }
            )
        }
    }

    // Highlight Editor & Sentence Inspector Modal Sheet
    if (state.activeHighlightForEdit != null) {
        val hl = state.activeHighlightForEdit
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var noteDraft by remember(hl.id) { mutableStateOf(hl.note) }
        var colorDraft by remember(hl.id) { mutableStateOf(HighlightColor.fromKey(hl.colorKey)) }

        ModalBottomSheet(
            onDismissRequest = onDismissHighlightEditor,
            sheetState = sheetState,
            containerColor = DeepSlate,
            contentColor = IceWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "荧光高亮精析与笔记",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceWhite
                    )
                    IconButton(onClick = { onDeleteHighlight(hl.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "删除高亮", tint = NeonCoral)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colorDraft.darkBg,
                    border = BorderStroke(1.dp, colorDraft.swatch.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = hl.highlightedText,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                if (state.sentenceTranslationLoading) {
                    Text("正在使用免费翻译引擎翻译句子…", style = MaterialTheme.typography.bodySmall, color = SoftSteel)
                } else if (!state.sentenceTranslation.isNullOrBlank()) {
                    Text(
                        text = "译文：${state.sentenceTranslation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricCyan
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("高亮色：", style = MaterialTheme.typography.labelMedium, color = SoftSteel)
                    HighlightColor.entries.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c.swatch)
                                .border(
                                    width = if (colorDraft == c) 2.5.dp else 0.dp,
                                    color = IceWhite,
                                    shape = CircleShape
                                )
                                .clickable { colorDraft = c }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("添加学习笔记 / 心得") },
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAnalyzeWithDeepSeek(hl.highlightedText) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, ElectricCyan)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("DeepSeek 精析", color = ElectricCyan)
                    }
                    Button(
                        onClick = { onUpdateHighlight(hl.id, noteDraft, colorDraft) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricLime,
                            contentColor = MidnightObsidian
                        )
                    ) {
                        Text("保存笔记", fontWeight = FontWeight.Bold)
                    }
                }

                if (state.deepSeekLoading) {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("DeepSeek 正在拆解长难句结构…", style = MaterialTheme.typography.bodySmall, color = SoftSteel)
                    }
                } else if (!state.deepSeekAnalysis.isNullOrBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedSlate,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.deepSeekAnalysis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else if (!state.deepSeekError.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(state.deepSeekError, style = MaterialTheme.typography.bodySmall, color = SolarAmber)
                }
            }
        }
    }

    // DeepSeek Reading Comprehension Quiz Modal
    if (state.quizLoading || state.quizQuestions != null || state.quizError != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissArticleQuiz,
            sheetState = sheetState,
            containerColor = DeepSlate,
            contentColor = IceWhite
        ) {
            ArticleQuizSheetContent(
                isLoading = state.quizLoading,
                questions = state.quizQuestions,
                error = state.quizError,
                onComplete = { correct ->
                    onRewardQuiz(correct)
                    onDismissArticleQuiz()
                },
                onClose = onDismissArticleQuiz
            )
        }
    }
}

@Composable
private fun InteractiveHighlightedParagraph(
    text: String,
    highlights: List<HighlightEntity>,
    isPaperMode: Boolean,
    fontSizeSp: Int,
    textColor: Color,
    onTapWordAndSentence: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text, highlights, isPaperMode) {
        buildAnnotatedString {
            append(text)
            highlights.forEach { hl ->
                val target = hl.highlightedText.trim()
                if (target.length >= 2) {
                    val hlColor = HighlightColor.fromKey(hl.colorKey)
                    val bg = if (isPaperMode) hlColor.paperBg else hlColor.darkBg
                    var startIndex = text.indexOf(target, startIndex = 0, ignoreCase = true)
                    while (startIndex >= 0) {
                        val endIndex = (startIndex + target.length).coerceAtMost(text.length)
                        addStyle(
                            style = SpanStyle(
                                background = bg,
                                fontWeight = FontWeight.Medium
                            ),
                            start = startIndex,
                            end = endIndex
                        )
                        startIndex = text.indexOf(target, startIndex = endIndex, ignoreCase = true)
                    }
                }
            }
        }
    }

    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = EditorialSerifFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.62f).sp
        ),
        color = textColor,
        onTextLayout = { layoutResult = it },
        modifier = modifier.pointerInput(text, onTapWordAndSentence) {
            detectTapGestures { offset ->
                val layout = layoutResult ?: return@detectTapGestures
                val charIdx = layout.getOffsetForPosition(offset).coerceIn(0, (text.length - 1).coerceAtLeast(0))
                val word = extractWordAt(text, charIdx)
                val sentence = extractSentenceAt(text, charIdx)
                if (word.isNotBlank()) {
                    onTapWordAndSentence(word, sentence)
                }
            }
        }
    )
}

private fun extractWordAt(text: String, index: Int): String {
    if (text.isEmpty() || index !in text.indices) return ""
    var start = index
    var end = index
    while (start > 0 && (text[start - 1].isLetter() || text[start - 1] == '\'' || text[start - 1] == '-')) {
        start--
    }
    while (end < text.length && (text[end].isLetter() || text[end] == '\'' || text[end] == '-')) {
        end++
    }
    return text.substring(start, end)
}

private fun extractSentenceAt(text: String, index: Int): String {
    if (text.isEmpty()) return ""
    val boundaries = setOf('.', '!', '?', ';', '\n')
    var start = index.coerceIn(0, text.lastIndex)
    while (start > 0 && text[start - 1] !in boundaries) {
        start--
    }
    var end = index.coerceIn(0, text.lastIndex)
    while (end < text.length && text[end] !in boundaries) {
        end++
    }
    if (end < text.length && text[end] in boundaries) end++
    return text.substring(start, end).trim()
}

@Composable
private fun ReaderToolbarChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.7f)) else null,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else SoftSteel,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else IceWhite
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordLookupSheetContent(
    word: String,
    isLoading: Boolean,
    result: TranslationResult?,
    error: String?,
    isAlreadySaved: Boolean,
    deepSeekLoading: Boolean,
    deepSeekAnalysis: String?,
    deepSeekError: String?,
    onSpeakUs: () -> Unit,
    onSpeakUk: () -> Unit,
    onSaveWord: (TranslationResult) -> Unit,
    onHighlightWord: () -> Unit,
    onAskDeepSeek: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = EditorialSerifFamily),
                    color = IceWhite
                )
                if (!result?.phonetic.isNullOrBlank()) {
                    Text(
                        text = result!!.phonetic,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                        color = ElectricCyan
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onSpeakUs,
                    shape = CircleShape,
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "美音", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("美", style = MaterialTheme.typography.labelSmall, color = IceWhite)
                    }
                }
                Surface(
                    onClick = onSpeakUk,
                    shape = CircleShape,
                    color = ElevatedSlate,
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "英音", tint = SolarAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("英", style = MaterialTheme.typography.labelSmall, color = IceWhite)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isLoading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricCyan)
                Spacer(Modifier.width(10.dp))
                Text("正在查询网易有道与英英词典…", style = MaterialTheme.typography.bodyMedium, color = SoftSteel)
            }
        } else if (error != null) {
            Text(error, color = NeonCoral, style = MaterialTheme.typography.bodyMedium)
        } else if (result != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = result.sourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricLime
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = result.primaryTranslation,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSaveWord(result) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("popup_save_vocab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAlreadySaved) ElectricLime else ElectricCyan,
                        contentColor = MidnightObsidian
                    )
                ) {
                    Icon(
                        imageVector = if (isAlreadySaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(if (isAlreadySaved) "已收藏" else "加生词本", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onHighlightWord,
                    border = BorderStroke(1.dp, SolarAmber)
                ) {
                    Icon(Icons.Filled.BorderColor, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("高亮", color = SolarAmber)
                }
                OutlinedButton(
                    onClick = onAskDeepSeek,
                    border = BorderStroke(1.dp, ElectricCyan)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("AI", color = ElectricCyan)
                }
            }

            // FreeDict English definitions & examples
            if (result.englishMeanings.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                result.englishMeanings.take(2).forEach { meaning ->
                    Text(
                        text = meaning.partOfSpeech,
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarAmber
                    )
                    meaning.definitions.take(2).forEach { def ->
                        Text(
                            text = "• $def",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite.copy(alpha = 0.9f),
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    meaning.examples.firstOrNull()?.let { ex ->
                        Text(
                            text = "\"$ex\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = EditorialSerifFamily),
                            color = SoftSteel,
                            modifier = Modifier.padding(top = 3.dp, bottom = 6.dp)
                        )
                    }
                }
            }

            if (result.youdaoSuggestions.size > 1) {
                Spacer(Modifier.height(10.dp))
                Text("有道相关词组", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.youdaoSuggestions.drop(1).take(4).forEach { sug ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = "${sug.entry}: ${sug.explain}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftSteel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        if (deepSeekLoading) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElectricCyan)
                Spacer(Modifier.width(8.dp))
                Text("DeepSeek 正在深度剖析词汇用法…", style = MaterialTheme.typography.bodySmall, color = SoftSteel)
            }
        } else if (!deepSeekAnalysis.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = deepSeekAnalysis,
                    style = MaterialTheme.typography.bodySmall,
                    color = IceWhite,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else if (!deepSeekError.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(deepSeekError, style = MaterialTheme.typography.bodySmall, color = SolarAmber)
        }
    }
}

@Composable
private fun ArticleQuizSheetContent(
    isLoading: Boolean,
    questions: List<AiQuizQuestion>?,
    error: String?,
    onComplete: (Int) -> Unit,
    onClose: () -> Unit
) {
    val selectedAnswers = remember(questions) { mutableStateMapOf<Int, Int>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "DeepSeek 外刊阅读理解测验",
            style = MaterialTheme.typography.headlineSmall,
            color = IceWhite
        )
        Spacer(Modifier.height(12.dp))

        when {
            isLoading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = SolarAmber)
                    Spacer(Modifier.width(12.dp))
                    Text("DeepSeek 正在根据本文实时出题…", color = SoftSteel)
                }
            }
            error != null -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSlate),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = error,
                        color = IceWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Text("知道了")
                }
            }
            questions != null -> {
                questions.forEachIndexed { qIdx, q ->
                    val chosen = selectedAnswers[qIdx]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ElevatedSlate),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Q${qIdx + 1}. ${q.question}",
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite
                            )
                            Spacer(Modifier.height(8.dp))
                            q.options.forEachIndexed { optIdx, optText ->
                                val isPicked = chosen == optIdx
                                val isCorrect = optIdx == q.correctIndex
                                val bg = when {
                                    chosen == null -> DeepSlate
                                    isCorrect -> ElectricLime.copy(alpha = 0.22f)
                                    isPicked && !isCorrect -> NeonCoral.copy(alpha = 0.22f)
                                    else -> DeepSlate
                                }
                                val border = when {
                                    chosen == null -> GlassBorder
                                    isCorrect -> ElectricLime
                                    isPicked && !isCorrect -> NeonCoral
                                    else -> GlassBorder
                                }
                                Surface(
                                    onClick = { if (chosen == null) selectedAnswers[qIdx] = optIdx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = optText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = IceWhite,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (chosen != null && isCorrect) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "正确", tint = ElectricLime, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (chosen != null && q.explanation.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "解析：${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }
                }
                val allAnswered = selectedAnswers.size == questions.size
                val correctCount = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                Button(
                    onClick = { onComplete(correctCount) },
                    enabled = allAnswered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricLime,
                        contentColor = MidnightObsidian
                    )
                ) {
                    Text(
                        text = if (allAnswered) "领取测验 XP（答对 $correctCount/${questions.size}）" else "请完成全部题目",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
