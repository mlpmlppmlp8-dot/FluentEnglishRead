package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PronunciationPlayer
import com.example.data.local.HighlightEntity
import com.example.data.local.SavedArticleEntity
import com.example.data.local.UserProgress
import com.example.data.local.VocabWordEntity
import com.example.data.remote.AiQuizQuestion
import com.example.data.remote.CoachMessage
import com.example.data.remote.ResourceCategory
import com.example.data.remote.TranslationResult
import com.example.data.remote.WebArticle
import com.example.data.repository.LexiRepository
import com.example.data.repository.QuizBankItem
import com.example.ui.theme.HighlightColor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val titleZh: String) {
    DISCOVER("发现阅读"),
    TRANSLATE("有道翻译"),
    COACH("AI 教练"),
    VAULT("词库闯关")
}

enum class ReaderInteractionMode {
    TAP_WORD,
    HIGHLIGHT
}

data class CoachScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val instruction: String,
    val opener: String,
    val quickReplies: List<String>
)

data class DiscoverUiState(
    val selectedCategory: ResourceCategory = ResourceCategory.ALL,
    val searchQuery: String = "",
    val articles: List<WebArticle> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isImportingUrl: Boolean = false,
    val importError: String? = null
)

data class ReaderUiState(
    val article: WebArticle? = null,
    val isLoadingFullText: Boolean = false,
    val mode: ReaderInteractionMode = ReaderInteractionMode.TAP_WORD,
    val activeHighlightColor: HighlightColor = HighlightColor.AMBER,
    val highlights: List<HighlightEntity> = emptyList(),
    val selectedWord: String? = null,
    val wordLookupLoading: Boolean = false,
    val wordLookupResult: TranslationResult? = null,
    val wordLookupError: String? = null,
    val activeHighlightForEdit: HighlightEntity? = null,
    val sentenceTranslation: String? = null,
    val sentenceTranslationLoading: Boolean = false,
    val deepSeekAnalysis: String? = null,
    val deepSeekLoading: Boolean = false,
    val deepSeekError: String? = null,
    val quizQuestions: List<AiQuizQuestion>? = null,
    val quizLoading: Boolean = false,
    val quizError: String? = null
)

data class TranslateUiState(
    val inputText: String = "",
    val enToZh: Boolean = true,
    val isLoading: Boolean = false,
    val result: TranslationResult? = null,
    val errorMessage: String? = null,
    val deepSeekLoading: Boolean = false,
    val deepSeekAnalysis: String? = null,
    val deepSeekError: String? = null
)

data class CoachUiState(
    val selectedScenario: CoachScenario,
    val messages: List<CoachMessage>,
    val inputDraft: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val isDeepSeekConfigured: Boolean = false
)

data class VocabBlitzQuestion(
    val target: QuizBankItem,
    val options: List<String>,
    val correctIndex: Int
)

data class BlitzUiState(
    val currentQuestion: VocabBlitzQuestion? = null,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val combo: Int = 0,
    val round: Int = 1,
    val totalCorrect: Int = 0
)

class LexiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LexiRepository.getInstance(application)
    val player = PronunciationPlayer(application)

    val scenarios: List<CoachScenario> = listOf(
        CoachScenario(
            id = "daily",
            title = "咖啡馆闲聊",
            subtitle = "轻松生活口语",
            instruction = "You are a friendly barista and regular at a cozy London coffee shop chatting about morning routines and books.",
            opener = "Hey there! Welcome in. The rain is pouring outside today—what's your go-to drink to wake up your brain?",
            quickReplies = listOf(
                "I usually grab an iced oat latte to stay sharp.",
                "Could you recommend something less bitter?",
                "I'm actually trying to cut down on caffeine lately."
            )
        ),
        CoachScenario(
            id = "interview",
            title = "外企面试官",
            subtitle = "职场高阶表达",
            instruction = "You are a warm but sharp hiring manager at a global tech company conducting a behavioral interview.",
            opener = "Great to meet you! To kick things off, could you tell me about a tough challenge you recently solved and what you learned from it?",
            quickReplies = listOf(
                "Last quarter I redesigned a slow workflow and cut latency by half.",
                "I thrive when collaborating across different teams.",
                "Could we dive into the main goals for this role first?"
            )
        ),
        CoachScenario(
            id = "travel",
            title = "环球旅行家",
            subtitle = "机场/酒店/问路",
            instruction = "You are a helpful concierge at a boutique hotel in Tokyo helping an international traveler plan a hidden-gem day trip.",
            opener = "Welcome to the hotel! You arrived right on time. Are you in the mood for street food markets, quiet shrines, or modern art galleries today?",
            quickReplies = listOf(
                "I'd love to explore local street food off the beaten path.",
                "How do I get to the nearest subway station from here?",
                "Could you book a table for two around 7 PM?"
            )
        ),
        CoachScenario(
            id = "ielts",
            title = "雅思口语考官",
            subtitle = "Part 2 & 3 提分",
            instruction = "You are an encouraging IELTS Speaking examiner asking Part 3 follow-up questions about technology, education, and society, giving Band 7.5+ vocabulary upgrades.",
            opener = "Let's discuss technology and reading. Do you think digital reading apps have changed how deeply people understand complex ideas?",
            quickReplies = listOf(
                "Digital tools make looking up unfamiliar words effortless.",
                "Sometimes notifications distract us from deep reading.",
                "I think combining active highlighting with reading works best."
            )
        ),
        CoachScenario(
            id = "grammar",
            title = "句型润色诊所",
            subtitle = "地道母语改写",
            instruction = "You are a precision English writing editor. Take whatever sentence the user writes, polish it to sound natural and native, and explain why.",
            opener = "Send me any English sentence you've written—an email, a tweet, or a diary line—and I'll polish it into natural native English!",
            quickReplies = listOf(
                "I very like reading English news to improve my skill.",
                "Please let me know if you have any free time next week.",
                "This book gave me a very deep impression."
            )
        )
    )

    private val _selectedTab = MutableStateFlow(MainTab.DISCOVER)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _discoverState = MutableStateFlow(DiscoverUiState())
    val discoverState: StateFlow<DiscoverUiState> = _discoverState.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderUiState())
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _translateState = MutableStateFlow(TranslateUiState())
    val translateState: StateFlow<TranslateUiState> = _translateState.asStateFlow()

    private val _coachState = MutableStateFlow(
        CoachUiState(
            selectedScenario = scenarios.first(),
            messages = listOf(CoachMessage(isUser = false, content = scenarios.first().opener)),
            isDeepSeekConfigured = repository.isDeepSeekConfigured()
        )
    )
    val coachState: StateFlow<CoachUiState> = _coachState.asStateFlow()

    private val _blitzState = MutableStateFlow(BlitzUiState())
    val blitzState: StateFlow<BlitzUiState> = _blitzState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val vocabWords: StateFlow<List<VocabWordEntity>> = repository.vocabWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHighlights: StateFlow<List<HighlightEntity>> = repository.allHighlights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedArticles: StateFlow<List<SavedArticleEntity>> = repository.savedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProgress: StateFlow<UserProgress> = repository.userProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgress())

    private var highlightObserverJob: Job? = null

    init {
        loadFeed(ResourceCategory.ALL)
        prepareNextBlitzQuestion()
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // ==================== DISCOVER & WEB SEARCH ====================

    fun selectCategory(category: ResourceCategory) {
        _discoverState.update { it.copy(selectedCategory = category) }
        val q = _discoverState.value.searchQuery
        if (q.isBlank()) loadFeed(category) else searchWeb(q)
    }

    fun updateSearchQuery(query: String) {
        _discoverState.update { it.copy(searchQuery = query) }
    }

    fun loadFeed(category: ResourceCategory = _discoverState.value.selectedCategory) {
        viewModelScope.launch {
            _discoverState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.fetchFeed(category)
            result.fold(
                onSuccess = { list ->
                    _discoverState.update {
                        it.copy(
                            articles = list,
                            isLoading = false,
                            errorMessage = if (list.isEmpty()) "暂未获取到文章，请检查网络后点击刷新。" else null
                        )
                    }
                },
                onFailure = { e ->
                    _discoverState.update {
                        it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "加载全网资源失败，请重试。")
                    }
                }
            )
        }
    }

    fun searchWeb(query: String = _discoverState.value.searchQuery) {
        val trimmed = query.trim()
        _discoverState.update { it.copy(searchQuery = trimmed) }
        if (trimmed.isBlank()) {
            loadFeed(_discoverState.value.selectedCategory)
            return
        }
        viewModelScope.launch {
            _discoverState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.searchWeb(trimmed, _discoverState.value.selectedCategory)
            result.fold(
                onSuccess = { list ->
                    _discoverState.update {
                        it.copy(
                            articles = list,
                            isLoading = false,
                            errorMessage = if (list.isEmpty()) "未搜到关于 \"$trimmed\" 的英文文章，试试换个英文关键词如 AI / Space / History" else null
                        )
                    }
                },
                onFailure = { e ->
                    _discoverState.update {
                        it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "搜索失败，请检查网络。")
                    }
                }
            )
        }
    }

    fun importCustomUrl(url: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _discoverState.update { it.copy(isImportingUrl = true, importError = null) }
            repository.importCustomUrl(url).fold(
                onSuccess = { article ->
                    _discoverState.update { it.copy(isImportingUrl = false) }
                    openArticleInReader(article)
                    onSuccess()
                },
                onFailure = { e ->
                    _discoverState.update {
                        it.copy(isImportingUrl = false, importError = e.localizedMessage ?: "网页导入失败")
                    }
                }
            )
        }
    }

    fun importPastedEnglishText(title: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val article = repository.importPastedText(title, content)
            openArticleInReader(article)
        }
    }

    /** Handles Android system ACTION_SEND shared URL or English text from other apps. */
    fun handleSharedSystemText(sharedText: String) {
        val clean = sharedText.trim()
        if (clean.isBlank()) return
        val urlRegex = Regex("https?://\\S+", RegexOption.IGNORE_CASE)
        val matchedUrl = urlRegex.find(clean)?.value
        if (matchedUrl != null) {
            showToast("正在从系统分享导入网页文章…")
            importCustomUrl(matchedUrl)
        } else if (clean.length <= 120) {
            _selectedTab.value = MainTab.TRANSLATE
            updateTranslateInput(clean)
            performTranslation()
        } else {
            importPastedEnglishText("来自分享的英文阅读", clean)
        }
    }

    fun toggleBookmark(article: WebArticle) {
        viewModelScope.launch {
            val currentlySaved = savedArticles.value.any { it.id == article.id && it.isBookmarked }
            repository.toggleBookmark(article, !currentlySaved)
            showToast(if (!currentlySaved) "已加入阅读收藏" else "已取消收藏")
        }
    }

    // ==================== IMMERSIVE READER & HIGHLIGHTS ====================

    fun openArticleInReader(article: WebArticle) {
        player.stop()
        _readerState.value = ReaderUiState(
            article = article,
            isLoadingFullText = article.content.length < 300
        )
        observeArticleHighlights(article.id)

        viewModelScope.launch {
            repository.openArticle(article).fold(
                onSuccess = { hydrated ->
                    _readerState.update {
                        it.copy(article = hydrated, isLoadingFullText = false)
                    }
                },
                onFailure = {
                    _readerState.update { it.copy(isLoadingFullText = false) }
                }
            )
        }
    }

    fun openSavedArticleById(articleId: String) {
        viewModelScope.launch {
            val article = repository.openSavedArticleById(articleId)
            if (article != null) {
                openArticleInReader(article)
            } else {
                showToast("未找到该文章缓存")
            }
        }
    }

    fun closeReader() {
        player.stop()
        highlightObserverJob?.cancel()
        _readerState.value = ReaderUiState()
    }

    private fun observeArticleHighlights(articleId: String) {
        highlightObserverJob?.cancel()
        highlightObserverJob = viewModelScope.launch {
            repository.observeHighlightsForArticle(articleId).collect { list ->
                _readerState.update { it.copy(highlights = list) }
            }
        }
    }

    fun setReaderMode(mode: ReaderInteractionMode) {
        _readerState.update { it.copy(mode = mode) }
    }

    fun setActiveHighlightColor(color: HighlightColor) {
        _readerState.update { it.copy(activeHighlightColor = color) }
    }

    fun adjustReaderFontSize(delta: Int) {
        viewModelScope.launch {
            repository.setReaderFontSize(userProgress.value.readerFontSizeSp + delta)
        }
    }

    fun toggleReaderPaperMode() {
        viewModelScope.launch {
            repository.setReaderPaperMode(!userProgress.value.readerPaperMode)
        }
    }

    fun toggleReadAloudArticle() {
        val article = _readerState.value.article ?: return
        if (player.isSpeaking.value) {
            player.stop()
        } else {
            val text = "${article.title}. ${article.content.ifBlank { article.summary }}"
            player.speakTts(text)
        }
    }

    fun onWordTappedInReader(rawWord: String, surroundingSentence: String) {
        val cleaned = rawWord.replace(Regex("^[^A-Za-z]+|[^A-Za-z'-]+$"), "")
        if (cleaned.isBlank()) return
        val mode = _readerState.value.mode
        val article = _readerState.value.article ?: return

        if (mode == ReaderInteractionMode.HIGHLIGHT) {
            val targetText = surroundingSentence.trim().ifBlank { cleaned }
            val existing = _readerState.value.highlights.firstOrNull {
                it.highlightedText.equals(targetText, ignoreCase = true)
            }
            if (existing != null) {
                openHighlightEditor(existing)
            } else {
                viewModelScope.launch {
                    repository.addHighlight(
                        article = article,
                        text = targetText,
                        colorKey = _readerState.value.activeHighlightColor.key
                    )
                    showToast("已用${_readerState.value.activeHighlightColor.labelZh}荧光笔高亮 +12 XP")
                }
            }
            return
        }

        // TAP_WORD mode -> open instant Youdao + FreeDict lookup sheet
        _readerState.update {
            it.copy(
                selectedWord = cleaned,
                wordLookupLoading = true,
                wordLookupResult = null,
                wordLookupError = null,
                deepSeekAnalysis = null,
                deepSeekError = null
            )
        }
        player.speakWordYoudao(cleaned)
        viewModelScope.launch {
            repository.lookupTranslation(cleaned, enToZh = true).fold(
                onSuccess = { res ->
                    _readerState.update {
                        it.copy(wordLookupLoading = false, wordLookupResult = res)
                    }
                },
                onFailure = { e ->
                    _readerState.update {
                        it.copy(
                            wordLookupLoading = false,
                            wordLookupError = e.localizedMessage ?: "查词失败"
                        )
                    }
                }
            )
        }
    }

    fun dismissWordPopup() {
        _readerState.update {
            it.copy(
                selectedWord = null,
                wordLookupResult = null,
                wordLookupError = null,
                deepSeekAnalysis = null,
                deepSeekError = null
            )
        }
    }

    fun highlightWordFromPopup(word: String) {
        val article = _readerState.value.article ?: return
        viewModelScope.launch {
            repository.addHighlight(
                article = article,
                text = word,
                colorKey = _readerState.value.activeHighlightColor.key
            )
            showToast("已高亮单词 \"$word\" +12 XP")
        }
    }

    fun saveWordFromLookup(result: TranslationResult, sourceTitle: String = "") {
        viewModelScope.launch {
            val firstDef = result.englishMeanings.firstOrNull()?.definitions?.firstOrNull().orEmpty()
            val firstEx = result.englishMeanings.firstOrNull()?.examples?.firstOrNull().orEmpty()
            repository.saveVocabWord(
                word = result.query,
                phonetic = result.phonetic,
                translation = result.primaryTranslation,
                englishDef = firstDef,
                exampleSentence = firstEx,
                sourceTitle = sourceTitle
            )
            showToast("已收录 \"${result.query}\" 到生词本 +10 XP")
        }
    }

    fun openHighlightEditor(highlight: HighlightEntity) {
        _readerState.update {
            it.copy(
                activeHighlightForEdit = highlight,
                sentenceTranslation = null,
                sentenceTranslationLoading = true,
                deepSeekAnalysis = null,
                deepSeekError = null
            )
        }
        viewModelScope.launch {
            repository.lookupTranslation(highlight.highlightedText, enToZh = true).fold(
                onSuccess = { res ->
                    _readerState.update {
                        it.copy(
                            sentenceTranslation = res.primaryTranslation,
                            sentenceTranslationLoading = false
                        )
                    }
                },
                onFailure = {
                    _readerState.update { it.copy(sentenceTranslationLoading = false) }
                }
            )
        }
    }

    fun dismissHighlightEditor() {
        _readerState.update {
            it.copy(
                activeHighlightForEdit = null,
                sentenceTranslation = null,
                deepSeekAnalysis = null,
                deepSeekError = null
            )
        }
    }

    fun updateHighlightDetails(id: Long, note: String, color: HighlightColor) {
        viewModelScope.launch {
            repository.updateHighlight(id, note, color.key)
            dismissHighlightEditor()
            showToast("高亮笔记已更新")
        }
    }

    fun deleteHighlight(id: Long) {
        viewModelScope.launch {
            repository.deleteHighlight(id)
            if (_readerState.value.activeHighlightForEdit?.id == id) {
                dismissHighlightEditor()
            }
            showToast("已移除高亮")
        }
    }

    fun analyzeReaderTextWithDeepSeek(text: String) {
        viewModelScope.launch {
            _readerState.update { it.copy(deepSeekLoading = true, deepSeekError = null) }
            repository.analyzeWithDeepSeek(text).fold(
                onSuccess = { analysis ->
                    _readerState.update { it.copy(deepSeekLoading = false, deepSeekAnalysis = analysis) }
                },
                onFailure = { e ->
                    _readerState.update {
                        it.copy(deepSeekLoading = false, deepSeekError = e.localizedMessage ?: "DeepSeek 分析失败")
                    }
                }
            )
        }
    }

    fun generateQuizForCurrentArticle() {
        val article = _readerState.value.article ?: return
        viewModelScope.launch {
            _readerState.update { it.copy(quizLoading = true, quizError = null, quizQuestions = null) }
            repository.generateArticleQuiz(article.title, article.content.ifBlank { article.summary }).fold(
                onSuccess = { qs ->
                    _readerState.update { it.copy(quizLoading = false, quizQuestions = qs) }
                },
                onFailure = { e ->
                    _readerState.update {
                        it.copy(quizLoading = false, quizError = e.localizedMessage ?: "测验生成失败")
                    }
                }
            )
        }
    }

    fun dismissArticleQuiz() {
        _readerState.update { it.copy(quizQuestions = null, quizError = null, quizLoading = false) }
    }

    fun rewardQuizCompletion(correctCount: Int) {
        viewModelScope.launch {
            val xp = (correctCount * 15).coerceAtLeast(10)
            repository.rewardXp(xp, countAction = true)
            showToast("阅读测验完成！答对 $correctCount 题，获得 +$xp XP")
        }
    }

    // ==================== TRANSLATE TAB ====================

    fun updateTranslateInput(text: String) {
        _translateState.update { it.copy(inputText = text) }
    }

    fun swapTranslateDirection() {
        _translateState.update {
            it.copy(enToZh = !it.enToZh, result = null, deepSeekAnalysis = null, errorMessage = null)
        }
    }

    fun performTranslation(overrideQuery: String? = null) {
        val query = (overrideQuery ?: _translateState.value.inputText).trim()
        if (query.isBlank()) return
        if (overrideQuery != null) {
            _translateState.update { it.copy(inputText = overrideQuery) }
        }
        viewModelScope.launch {
            _translateState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    deepSeekAnalysis = null,
                    deepSeekError = null
                )
            }
            repository.lookupTranslation(query, _translateState.value.enToZh).fold(
                onSuccess = { res ->
                    _translateState.update { it.copy(isLoading = false, result = res) }
                },
                onFailure = { e ->
                    _translateState.update {
                        it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "翻译失败")
                    }
                }
            )
        }
    }

    fun analyzeTranslateWithDeepSeek() {
        val query = _translateState.value.inputText.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            _translateState.update { it.copy(deepSeekLoading = true, deepSeekError = null) }
            repository.analyzeWithDeepSeek(query).fold(
                onSuccess = { analysis ->
                    _translateState.update { it.copy(deepSeekLoading = false, deepSeekAnalysis = analysis) }
                },
                onFailure = { e ->
                    _translateState.update {
                        it.copy(deepSeekLoading = false, deepSeekError = e.localizedMessage ?: "DeepSeek 分析失败")
                    }
                }
            )
        }
    }

    // ==================== AI COACH TAB ====================

    fun selectCoachScenario(scenario: CoachScenario) {
        _coachState.value = CoachUiState(
            selectedScenario = scenario,
            messages = listOf(CoachMessage(isUser = false, content = scenario.opener)),
            isDeepSeekConfigured = repository.isDeepSeekConfigured()
        )
    }

    fun updateCoachDraft(text: String) {
        _coachState.update { it.copy(inputDraft = text) }
    }

    fun sendCoachMessage(overrideText: String? = null) {
        val text = (overrideText ?: _coachState.value.inputDraft).trim()
        if (text.isBlank() || _coachState.value.isSending) return
        val current = _coachState.value
        val updatedHistory = current.messages + CoachMessage(isUser = true, content = text)
        _coachState.update {
            it.copy(
                messages = updatedHistory,
                inputDraft = "",
                isSending = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            repository.chatWithDeepSeek(
                scenarioTitle = current.selectedScenario.title,
                scenarioInstruction = current.selectedScenario.instruction,
                history = updatedHistory
            ).fold(
                onSuccess = { reply ->
                    _coachState.update {
                        it.copy(
                            messages = it.messages + CoachMessage(isUser = false, content = reply),
                            isSending = false
                        )
                    }
                },
                onFailure = { e ->
                    _coachState.update {
                        it.copy(
                            isSending = false,
                            errorMessage = e.localizedMessage ?: "DeepSeek 教练暂时无法回复"
                        )
                    }
                }
            )
        }
    }

    // ==================== VAULT & VOCAB BLITZ GAME ====================

    fun markWordMastery(word: String, newLevel: Int) {
        viewModelScope.launch {
            repository.updateWordMastery(word, newLevel)
            showToast(if (newLevel >= 3) "太棒了！已彻底掌握 \"$word\" +15 XP" else "已更新复习进度 +15 XP")
        }
    }

    fun deleteVocabWord(word: String) {
        viewModelScope.launch {
            repository.deleteVocabWord(word)
            showToast("已从生词本移除 \"$word\"")
        }
    }

    fun prepareNextBlitzQuestion() {
        val savedItems = vocabWords.value.map {
            QuizBankItem(it.word, it.phonetic, it.translation, it.exampleSentence)
        }
        val pool = (savedItems + repository.starterQuizDeck()).distinctBy { it.word.lowercase() }
        if (pool.size < 4) return

        val target = pool.random()
        val distractors = pool
            .filter { !it.word.equals(target.word, ignoreCase = true) }
            .shuffled()
            .take(3)
            .map { it.translation }

        val allOptions = (distractors + target.translation).shuffled()
        val correctIndex = allOptions.indexOf(target.translation)

        _blitzState.update {
            it.copy(
                currentQuestion = VocabBlitzQuestion(target, allOptions, correctIndex),
                selectedOption = null
            )
        }
    }

    fun submitBlitzAnswer(optionIndex: Int) {
        val current = _blitzState.value
        val q = current.currentQuestion ?: return
        if (current.selectedOption != null) return

        val isCorrect = optionIndex == q.correctIndex
        val newCombo = if (isCorrect) current.combo + 1 else 0
        val earnedScore = if (isCorrect) 10 * (1 + newCombo / 3) else 0

        _blitzState.update {
            it.copy(
                selectedOption = optionIndex,
                score = it.score + earnedScore,
                combo = newCombo,
                totalCorrect = if (isCorrect) it.totalCorrect + 1 else it.totalCorrect
            )
        }

        if (isCorrect) {
            player.speakWordYoudao(q.target.word)
            viewModelScope.launch {
                repository.rewardXp(earnedScore, countAction = true)
                repository.recordQuizBestStreak(newCombo)
            }
        }
    }

    fun nextBlitzRound() {
        _blitzState.update { it.copy(round = it.round + 1) }
        prepareNextBlitzQuestion()
    }

    fun resetBlitzGame() {
        _blitzState.value = BlitzUiState()
        prepareNextBlitzQuestion()
    }

    override fun onCleared() {
        super.onCleared()
        player.shutdown()
    }
}
