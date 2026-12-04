package com.example.data.repository

import android.content.Context
import com.example.data.local.HighlightEntity
import com.example.data.local.LexiDao
import com.example.data.local.LexiDatabase
import com.example.data.local.SavedArticleEntity
import com.example.data.local.UserPrefsStore
import com.example.data.local.UserProgress
import com.example.data.local.VocabWordEntity
import com.example.data.remote.AiQuizQuestion
import com.example.data.remote.CoachMessage
import com.example.data.remote.DeepSeekService
import com.example.data.remote.ResourceCategory
import com.example.data.remote.TranslationResult
import com.example.data.remote.TranslationService
import com.example.data.remote.WebArticle
import com.example.data.remote.WebResourceService
import kotlinx.coroutines.flow.Flow
import kotlin.math.max

data class QuizBankItem(
    val word: String,
    val phonetic: String,
    val translation: String,
    val example: String
)

class LexiRepository(
    private val dao: LexiDao,
    private val prefs: UserPrefsStore,
    private val webService: WebResourceService = WebResourceService(),
    private val translationService: TranslationService = TranslationService(),
    private val deepSeekService: DeepSeekService = DeepSeekService()
) {
    val vocabWords: Flow<List<VocabWordEntity>> = dao.observeVocabWords()
    val allHighlights: Flow<List<HighlightEntity>> = dao.observeAllHighlights()
    val savedArticles: Flow<List<SavedArticleEntity>> = dao.observeSavedArticles()
    val userProgress: Flow<UserProgress> = prefs.progressFlow

    fun isDeepSeekConfigured(): Boolean = deepSeekService.isConfigured()

    fun observeHighlightsForArticle(articleId: String): Flow<List<HighlightEntity>> =
        dao.observeHighlightsForArticle(articleId)

    suspend fun fetchFeed(category: ResourceCategory): Result<List<WebArticle>> =
        runCatching { webService.fetchFeed(category) }

    suspend fun searchWeb(query: String, category: ResourceCategory): Result<List<WebArticle>> =
        runCatching { webService.searchWeb(query, category) }

    suspend fun openArticle(article: WebArticle): Result<WebArticle> = runCatching {
        val cached = dao.getArticleById(article.id)
        val hydrated = if (cached != null && cached.content.length > 350) {
            article.copy(content = cached.content, readingTimeMin = cached.readingTimeMin)
        } else {
            webService.loadFullArticleContent(article)
        }
        dao.upsertArticle(
            SavedArticleEntity(
                id = hydrated.id,
                title = hydrated.title,
                summary = hydrated.summary,
                content = hydrated.content,
                sourceName = hydrated.sourceName,
                sourceUrl = hydrated.sourceUrl,
                imageUrl = hydrated.imageUrl,
                category = hydrated.category.name,
                readingTimeMin = hydrated.readingTimeMin,
                isBookmarked = cached?.isBookmarked ?: false,
                lastReadAt = System.currentTimeMillis()
            )
        )
        prefs.recordLearningAction(xpDelta = 15, countAsDailyAction = true)
        hydrated
    }

    suspend fun openSavedArticleById(articleId: String): WebArticle? {
        val entity = dao.getArticleById(articleId) ?: return null
        val cat = ResourceCategory.entries.firstOrNull { it.name == entity.category } ?: ResourceCategory.NEWS
        return WebArticle(
            id = entity.id,
            title = entity.title,
            summary = entity.summary,
            content = entity.content,
            sourceName = entity.sourceName,
            sourceUrl = entity.sourceUrl,
            imageUrl = entity.imageUrl,
            category = cat,
            readingTimeMin = entity.readingTimeMin
        )
    }

    suspend fun importCustomUrl(url: String): Result<WebArticle> {
        val result = webService.importCustomUrl(url)
        return result.mapCatching { article ->
            openArticle(article).getOrThrow()
        }
    }

    suspend fun importPastedText(title: String, rawText: String): WebArticle {
        val cleanText = rawText.trim()
        val finalTitle = title.trim().ifBlank {
            cleanText.lineSequence().firstOrNull { it.isNotBlank() }?.take(48) ?: "Custom Reading"
        }
        val words = cleanText.split(Regex("\\s+")).count { it.isNotBlank() }
        val article = WebArticle(
            id = "custom_${System.currentTimeMillis()}",
            title = finalTitle,
            summary = cleanText.take(180).replace("\n", " "),
            content = cleanText,
            sourceName = "Custom Import",
            sourceUrl = "",
            category = ResourceCategory.NEWS,
            readingTimeMin = max(1, words / 180)
        )
        dao.upsertArticle(
            SavedArticleEntity(
                id = article.id,
                title = article.title,
                summary = article.summary,
                content = article.content,
                sourceName = article.sourceName,
                sourceUrl = "",
                category = article.category.name,
                readingTimeMin = article.readingTimeMin,
                isBookmarked = true,
                lastReadAt = System.currentTimeMillis()
            )
        )
        prefs.recordLearningAction(xpDelta = 15, countAsDailyAction = true)
        return article
    }

    suspend fun toggleBookmark(article: WebArticle, bookmarked: Boolean) {
        val existing = dao.getArticleById(article.id)
        if (existing != null) {
            dao.setArticleBookmarked(article.id, bookmarked)
        } else {
            dao.upsertArticle(
                SavedArticleEntity(
                    id = article.id,
                    title = article.title,
                    summary = article.summary,
                    content = article.content,
                    sourceName = article.sourceName,
                    sourceUrl = article.sourceUrl,
                    imageUrl = article.imageUrl,
                    category = article.category.name,
                    readingTimeMin = article.readingTimeMin,
                    isBookmarked = bookmarked,
                    lastReadAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun lookupTranslation(query: String, enToZh: Boolean = true): Result<TranslationResult> =
        translationService.lookup(query, enToZh)

    suspend fun saveVocabWord(
        word: String,
        phonetic: String,
        translation: String,
        englishDef: String = "",
        exampleSentence: String = "",
        sourceTitle: String = ""
    ) {
        val normalized = word.trim()
        if (normalized.isBlank()) return
        val existing = dao.getVocabWord(normalized)
        dao.upsertVocabWord(
            VocabWordEntity(
                word = normalized,
                phonetic = phonetic.ifBlank { existing?.phonetic.orEmpty() },
                translation = translation.ifBlank { existing?.translation.orEmpty() },
                englishDef = englishDef.ifBlank { existing?.englishDef.orEmpty() },
                exampleSentence = exampleSentence.ifBlank { existing?.exampleSentence.orEmpty() },
                sourceTitle = sourceTitle.ifBlank { existing?.sourceTitle.orEmpty() },
                masteryLevel = existing?.masteryLevel ?: 0,
                reviewCount = existing?.reviewCount ?: 0,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
        )
        prefs.recordLearningAction(xpDelta = 10, countAsDailyAction = true)
    }

    suspend fun updateWordMastery(word: String, newLevel: Int) {
        dao.updateWordMastery(word, newLevel.coerceIn(0, 3))
        prefs.recordLearningAction(xpDelta = 15, countAsDailyAction = true)
    }

    suspend fun deleteVocabWord(word: String) {
        dao.deleteVocabWord(word)
    }

    suspend fun addHighlight(
        article: WebArticle,
        text: String,
        colorKey: String,
        note: String = ""
    ) {
        val clean = text.trim()
        if (clean.isBlank()) return
        dao.insertHighlight(
            HighlightEntity(
                articleId = article.id,
                articleTitle = article.title,
                articleUrl = article.sourceUrl,
                highlightedText = clean,
                note = note.trim(),
                colorKey = colorKey
            )
        )
        prefs.recordLearningAction(xpDelta = 12, countAsDailyAction = true)
    }

    suspend fun updateHighlight(id: Long, note: String, colorKey: String) {
        dao.updateHighlight(id, note.trim(), colorKey)
    }

    suspend fun deleteHighlight(id: Long) {
        dao.deleteHighlight(id)
    }

    suspend fun analyzeWithDeepSeek(text: String): Result<String> {
        val res = deepSeekService.analyzeSentence(text)
        if (res.isSuccess) {
            prefs.recordLearningAction(xpDelta = 10, countAsDailyAction = false)
        }
        return res
    }

    suspend fun chatWithDeepSeek(
        scenarioTitle: String,
        scenarioInstruction: String,
        history: List<CoachMessage>
    ): Result<String> {
        val res = deepSeekService.chatWithCoach(scenarioTitle, scenarioInstruction, history)
        if (res.isSuccess) {
            prefs.recordLearningAction(xpDelta = 12, countAsDailyAction = true)
        }
        return res
    }

    suspend fun generateArticleQuiz(title: String, content: String): Result<List<AiQuizQuestion>> =
        deepSeekService.generateReadingQuiz(title, content)

    suspend fun rewardXp(xp: Int, countAction: Boolean = true) {
        prefs.recordLearningAction(xpDelta = xp, countAsDailyAction = countAction)
    }

    suspend fun recordQuizBestStreak(streak: Int) {
        prefs.updateBestQuizStreak(streak)
    }

    suspend fun setReaderFontSize(sizeSp: Int) = prefs.setReaderFontSize(sizeSp)

    suspend fun setReaderPaperMode(enabled: Boolean) = prefs.setReaderPaperMode(enabled)

    fun starterQuizDeck(): List<QuizBankItem> = listOf(
        QuizBankItem("ubiquitous", "/juːˈbɪk.wɪ.təs/", "无处不在的；普遍存在的", "Smartphones have become ubiquitous in modern daily life."),
        QuizBankItem("resilient", "/rɪˈzɪl.jənt/", "有韧性的；能迅速恢复的", "Local ecosystems proved remarkably resilient after the storm."),
        QuizBankItem("ephemeral", "/ɪˈfem.ər.əl/", "短暂的；转瞬即逝的", "Social media trends are often ephemeral."),
        QuizBankItem("catalyst", "/ˈkæt.əl.ɪst/", "催化剂；促成变化的因素", "The breakthrough acted as a catalyst for rapid innovation."),
        QuizBankItem("pragmatic", "/præɡˈmæt.ɪk/", "务实的；讲究实际的", "We need a pragmatic approach to solve this bottleneck."),
        QuizBankItem("eloquent", "/ˈel.ə.kwənt/", "雄辩的；富有表现力的", "She delivered an eloquent speech on climate action."),
        QuizBankItem("serendipity", "/ˌser.ənˈdɪp.ə.ti/", "意外发现珍奇事物的运气；机缘巧合", "Finding that rare bookstore was pure serendipity."),
        QuizBankItem("meticulous", "/məˈtɪk.jə.ləs/", "一丝不苟的；极其细致的", "The engineer kept meticulous notes during every experiment."),
        QuizBankItem("nuance", "/ˈnjuː.ɑːns/", "细微差别；微妙之处", "Good translators capture every cultural nuance."),
        QuizBankItem("paradigm", "/ˈpær.ə.daɪm/", "范式；典范；思维模式", "Generative AI has introduced a new computing paradigm."),
        QuizBankItem("lucid", "/ˈluː.sɪd/", "清晰易懂的；头脑清醒的", "His essay offered a lucid explanation of quantum mechanics."),
        QuizBankItem("momentum", "/məˈmen.təm/", "势头；动力；冲力", "Daily reading builds unstoppable language momentum."),
        QuizBankItem("ambiguous", "/æmˈbɪɡ.ju.əs/", "模棱两可的；含糊不清的", "The contract contained several ambiguous clauses."),
        QuizBankItem("synthesize", "/ˈsɪn.θə.saɪz/", "综合；合成；提炼", "Great learners synthesize ideas across multiple disciplines."),
        QuizBankItem("versatile", "/ˈvɜː.sə.taɪl/", "多才多艺的；多用途的", "Python is a remarkably versatile programming language."),
        QuizBankItem("compelling", "/kəmˈpel.ɪŋ/", "引人入胜的；令人信服的", "The documentary presented a compelling vision of the future.")
    )

    companion object {
        @Volatile
        private var INSTANCE: LexiRepository? = null

        fun getInstance(context: Context): LexiRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LexiRepository(
                    dao = LexiDatabase.getInstance(context).lexiDao(),
                    prefs = UserPrefsStore(context.applicationContext)
                ).also { INSTANCE = it }
            }
        }
    }
}
