package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.math.max

enum class ResourceCategory(val labelZh: String, val badge: String) {
    ALL("综合精选", "ALL"),
    NEWS("外刊科技", "NEWS"),
    WIKI("维基百科", "WIKI"),
    CLASSICS("英文名著", "BOOK"),
    TECH("极客热议", "TECH")
}

data class WebArticle(
    val id: String,
    val title: String,
    val summary: String,
    val content: String = "",
    val sourceName: String,
    val sourceUrl: String,
    val imageUrl: String = "",
    val category: ResourceCategory,
    val readingTimeMin: Int = 3,
    val extraTextUrl: String = "",
    val wikiPageId: Int? = null
)

class WebResourceService {

    suspend fun fetchFeed(category: ResourceCategory): List<WebArticle> = withContext(Dispatchers.IO) {
        when (category) {
            ResourceCategory.ALL -> coroutineScope {
                val newsJob = async { runCatching { fetchSpaceNews(limit = 5) }.getOrDefault(emptyList()) }
                val wikiJob = async { runCatching { fetchWikiCurated() }.getOrDefault(emptyList()) }
                val classicsJob = async { runCatching { fetchGutenbergBooks(query = "", limit = 3) }.getOrDefault(emptyList()) }
                val techJob = async { runCatching { fetchHackerNews(query = "", limit = 3) }.getOrDefault(emptyList()) }
                interleave(newsJob.await(), wikiJob.await(), classicsJob.await(), techJob.await())
            }
            ResourceCategory.NEWS -> fetchSpaceNews(limit = 12)
            ResourceCategory.WIKI -> fetchWikiCurated()
            ResourceCategory.CLASSICS -> fetchGutenbergBooks(query = "", limit = 10)
            ResourceCategory.TECH -> fetchHackerNews(query = "", limit = 12)
        }
    }

    suspend fun searchWeb(query: String, category: ResourceCategory): List<WebArticle> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext fetchFeed(category)

        when (category) {
            ResourceCategory.ALL -> coroutineScope {
                val wikiJob = async { runCatching { searchWikipedia(clean, limit = 6) }.getOrDefault(emptyList()) }
                val newsJob = async { runCatching { fetchSpaceNews(query = clean, limit = 4) }.getOrDefault(emptyList()) }
                val techJob = async { runCatching { fetchHackerNews(query = clean, limit = 4) }.getOrDefault(emptyList()) }
                val booksJob = async { runCatching { fetchGutenbergBooks(query = clean, limit = 3) }.getOrDefault(emptyList()) }
                interleave(wikiJob.await(), newsJob.await(), techJob.await(), booksJob.await())
            }
            ResourceCategory.NEWS -> fetchSpaceNews(query = clean, limit = 12)
            ResourceCategory.WIKI -> searchWikipedia(clean, limit = 12)
            ResourceCategory.CLASSICS -> fetchGutenbergBooks(query = clean, limit = 10)
            ResourceCategory.TECH -> fetchHackerNews(query = clean, limit = 12)
        }
    }

    suspend fun loadFullArticleContent(article: WebArticle): WebArticle = withContext(Dispatchers.IO) {
        if (article.content.length > 400) return@withContext article

        val loadedText = when {
            article.wikiPageId != null -> fetchWikipediaExtractById(article.wikiPageId)
            article.category == ResourceCategory.WIKI -> fetchWikipediaExtractByTitle(article.title)
            article.extraTextUrl.isNotBlank() -> fetchGutenbergExcerpt(article.extraTextUrl)
            article.sourceUrl.isNotBlank() && NetworkModule.isSafePublicHttpUrl(article.sourceUrl) -> {
                extractReadableArticleFromUrl(article.sourceUrl).second
            }
            else -> ""
        }

        val finalBody = when {
            loadedText.length > 220 -> loadedText
            article.summary.isNotBlank() -> buildString {
                append(article.summary)
                append("\n\n")
                append("Original source: ")
                append(article.sourceUrl)
                append("\n\nTip: Tap any word above to open Youdao Dictionary, switch to Highlighter mode to mark key sentences, or tap AI Coach for a deep breakdown.")
            }
            else -> "Unable to load full text from this source. Try searching another topic on Wikipedia, Classics, or pasting English text directly."
        }

        val wordCount = finalBody.split(Regex("\\s+")).count { it.isNotBlank() }
        val readMin = max(1, wordCount / 180)
        article.copy(content = finalBody, readingTimeMin = readMin)
    }

    suspend fun importCustomUrl(rawUrl: String): Result<WebArticle> = withContext(Dispatchers.IO) {
        val normalized = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            rawUrl.trim()
        } else {
            "https://${rawUrl.trim()}"
        }
        if (!NetworkModule.isSafePublicHttpUrl(normalized)) {
            return@withContext Result.failure(IllegalArgumentException("请输入有效的公网 HTTP/HTTPS 英文网页链接"))
        }
        runCatching {
            val (title, body) = extractReadableArticleFromUrl(normalized)
            if (body.length < 80) {
                throw IllegalStateException("该网页未能提取到足够的英文正文（可能需要登录或由脚本动态渲染），建议复制正文后使用「粘贴文本阅读」。")
            }
            val cleanTitle = title.ifBlank { normalized.removePrefix("https://").removePrefix("http://").take(60) }
            val summary = body.take(180).replace("\n", " ") + "..."
            val wordCount = body.split(Regex("\\s+")).size
            WebArticle(
                id = "url_${normalized.hashCode()}",
                title = cleanTitle,
                summary = summary,
                content = body,
                sourceName = "Web Reader",
                sourceUrl = normalized,
                category = ResourceCategory.NEWS,
                readingTimeMin = max(1, wordCount / 180)
            )
        }
    }

    private fun fetchSpaceNews(query: String = "", limit: Int = 8): List<WebArticle> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = if (query.isBlank()) {
            "https://api.spaceflightnewsapi.net/v4/articles/?limit=$limit"
        } else {
            "https://api.spaceflightnewsapi.net/v4/articles/?limit=$limit&search=$encoded"
        }
        val body = executeGet(url) ?: return emptyList()
        val results = JSONObject(body).optJSONArray("results") ?: return emptyList()
        val list = mutableListOf<WebArticle>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val id = obj.optInt("id", i).toString()
            val title = obj.optString("title").trim()
            val summary = obj.optString("summary").trim()
            val site = obj.optString("news_site", "Science Daily").ifBlank { "Science News" }
            val link = obj.optString("url")
            val img = obj.optString("image_url")
            if (title.isNotBlank() && summary.isNotBlank()) {
                list.add(
                    WebArticle(
                        id = "sn_$id",
                        title = title,
                        summary = summary,
                        sourceName = site,
                        sourceUrl = link,
                        imageUrl = img,
                        category = ResourceCategory.NEWS,
                        readingTimeMin = 4
                    )
                )
            }
        }
        return list
    }

    private fun fetchWikiCurated(): List<WebArticle> {
        val topics = listOf(
            "Artificial intelligence",
            "Quantum computing",
            "Stoicism",
            "Neuroplasticity",
            "James Webb Space Telescope",
            "Bioluminescence",
            "Renaissance",
            "Deep sea"
        )
        val query = topics.shuffled().take(5).joinToString("|")
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&format=json&prop=extracts|pageimages&exintro=1&explaintext=1&pithumbsize=600&titles=$encoded"
        val body = executeGet(url) ?: return emptyList()
        val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
        val list = mutableListOf<WebArticle>()
        val keys = pages.keys()
        while (keys.hasNext()) {
            val page = pages.optJSONObject(keys.next()) ?: continue
            val pageId = page.optInt("pageid", -1)
            val title = page.optString("title").trim()
            val extract = page.optString("extract").trim()
            val thumb = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
            if (pageId > 0 && title.isNotBlank() && extract.length > 60) {
                list.add(
                    WebArticle(
                        id = "wiki_$pageId",
                        title = title,
                        summary = extract.take(220).trim(),
                        sourceName = "Wikipedia EN",
                        sourceUrl = "https://en.wikipedia.org/?curid=$pageId",
                        imageUrl = thumb,
                        category = ResourceCategory.WIKI,
                        readingTimeMin = 5,
                        wikiPageId = pageId
                    )
                )
            }
        }
        return list
    }

    private fun searchWikipedia(query: String, limit: Int = 10): List<WebArticle> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&format=json&list=search&srlimit=$limit&srsearch=$encoded"
        val body = executeGet(url) ?: return emptyList()
        val items = JSONObject(body).optJSONObject("query")?.optJSONArray("search") ?: return emptyList()
        val list = mutableListOf<WebArticle>()
        for (i in 0 until items.length()) {
            val obj = items.optJSONObject(i) ?: continue
            val pageId = obj.optInt("pageid", -1)
            val title = obj.optString("title").trim()
            val snippet = stripHtml(obj.optString("snippet"))
            if (pageId > 0 && title.isNotBlank()) {
                list.add(
                    WebArticle(
                        id = "wiki_$pageId",
                        title = title,
                        summary = snippet,
                        sourceName = "Wikipedia EN",
                        sourceUrl = "https://en.wikipedia.org/?curid=$pageId",
                        category = ResourceCategory.WIKI,
                        readingTimeMin = 5,
                        wikiPageId = pageId
                    )
                )
            }
        }
        return list
    }

    private fun fetchWikipediaExtractById(pageId: Int): String {
        val url = "https://en.wikipedia.org/w/api.php?action=query&format=json&prop=extracts&explaintext=1&exchars=6500&pageids=$pageId"
        val body = executeGet(url) ?: return ""
        val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return ""
        val page = pages.optJSONObject(pageId.toString()) ?: return ""
        return cleanWikiExtract(page.optString("extract"))
    }

    private fun fetchWikipediaExtractByTitle(title: String): String {
        val encoded = URLEncoder.encode(title, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&format=json&prop=extracts&explaintext=1&exchars=6500&titles=$encoded"
        val body = executeGet(url) ?: return ""
        val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return ""
        val keys = pages.keys()
        if (!keys.hasNext()) return ""
        return cleanWikiExtract(pages.optJSONObject(keys.next())?.optString("extract").orEmpty())
    }

    private fun cleanWikiExtract(raw: String): String {
        return raw
            .replace(Regex("={2,}\\s*([^=]+?)\\s*={2,}"), "\n\n$1\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun fetchGutenbergBooks(query: String, limit: Int): List<WebArticle> {
        val url = if (query.isBlank()) {
            "https://gutendex.com/books/?languages=en"
        } else {
            "https://gutendex.com/books/?languages=en&search=${URLEncoder.encode(query, "UTF-8")}"
        }
        val body = executeGet(url) ?: return emptyList()
        val results = JSONObject(body).optJSONArray("results") ?: return emptyList()
        val list = mutableListOf<WebArticle>()
        for (i in 0 until minOf(results.length(), limit)) {
            val obj = results.optJSONObject(i) ?: continue
            val id = obj.optInt("id", i)
            val title = obj.optString("title").trim()
            val authorsArr = obj.optJSONArray("authors")
            val author = authorsArr?.optJSONObject(0)?.optString("name").orEmpty()
            val formats = obj.optJSONObject("formats")
            val cover = formats?.optString("image/jpeg").orEmpty()
            val textUrl = formats?.optString("text/plain; charset=utf-8").orEmpty()
                .ifBlank { formats?.optString("text/plain; charset=us-ascii").orEmpty() }
                .ifBlank { formats?.optString("text/plain").orEmpty() }
            val subjects = obj.optJSONArray("subjects")
            val subjectText = buildString {
                if (author.isNotBlank()) append("By $author. ")
                if (subjects != null && subjects.length() > 0) {
                    append(subjects.optString(0))
                } else {
                    append("Classic English literature from Project Gutenberg.")
                }
            }
            if (title.isNotBlank()) {
                list.add(
                    WebArticle(
                        id = "gut_$id",
                        title = title,
                        summary = subjectText,
                        sourceName = "Project Gutenberg",
                        sourceUrl = "https://www.gutenberg.org/ebooks/$id",
                        imageUrl = cover,
                        category = ResourceCategory.CLASSICS,
                        readingTimeMin = 8,
                        extraTextUrl = textUrl
                    )
                )
            }
        }
        return list
    }

    private fun fetchGutenbergExcerpt(textUrl: String): String {
        if (!NetworkModule.isSafePublicHttpUrl(textUrl)) return ""
        val raw = executeGet(textUrl, maxBytes = 65_000) ?: return ""
        val startMarker = Regex("\\*\\*\\*\\s*START OF (THE|THIS) PROJECT GUTENBERG.*?\\*\\*\\*", RegexOption.IGNORE_CASE)
        val match = startMarker.find(raw)
        val afterHeader = if (match != null) raw.substring(match.range.last + 1) else raw
        val normalized = afterHeader
            .replace("\r\n", "\n")
            .trim()
            .take(9000)
        // Reflow single line breaks inside paragraphs while preserving paragraph breaks
        val paragraphs = normalized.split(Regex("\n\\s*\n"))
            .map { p -> p.replace(Regex("\\s+"), " ").trim() }
            .filter { it.length > 45 }
            .take(18)
        return paragraphs.joinToString("\n\n")
    }

    private fun fetchHackerNews(query: String, limit: Int): List<WebArticle> {
        val url = if (query.isBlank()) {
            "https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=$limit"
        } else {
            "https://hn.algolia.com/api/v1/search?tags=story&hitsPerPage=$limit&query=${URLEncoder.encode(query, "UTF-8")}"
        }
        val body = executeGet(url) ?: return emptyList()
        val hits = JSONObject(body).optJSONArray("hits") ?: return emptyList()
        val list = mutableListOf<WebArticle>()
        for (i in 0 until hits.length()) {
            val obj = hits.optJSONObject(i) ?: continue
            val objectId = obj.optString("objectID", i.toString())
            val title = obj.optString("title").trim()
            val link = obj.optString("url").trim()
            val points = obj.optInt("points", 0)
            val author = obj.optString("author", "HN")
            if (title.isNotBlank() && link.startsWith("http")) {
                list.add(
                    WebArticle(
                        id = "hn_$objectId",
                        title = title,
                        summary = "$points points · shared by $author · Tap to fetch full English tech article from the web.",
                        sourceName = "Hacker News",
                        sourceUrl = link,
                        category = ResourceCategory.TECH,
                        readingTimeMin = 5
                    )
                )
            }
        }
        return list
    }

    private fun extractReadableArticleFromUrl(url: String): Pair<String, String> {
        if (!NetworkModule.isSafePublicHttpUrl(url)) return "" to ""
        val html = executeGet(url, maxBytes = 250_000) ?: return "" to ""
        val titleMatch = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)
        val title = stripHtml(titleMatch?.groupValues?.getOrNull(1).orEmpty()).trim()

        val cleaned = html
            .replace(Regex("<script[^>]*>.*?</script>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("<noscript[^>]*>.*?</noscript>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("<nav[^>]*>.*?</nav>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("<footer[^>]*>.*?</footer>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")

        val pMatches = Regex("<p[^>]*>(.*?)</p>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).findAll(cleaned)
        val paragraphs = pMatches
            .map { stripHtml(it.groupValues[1]).replace(Regex("\\s+"), " ").trim() }
            .filter { it.length >= 45 && !it.startsWith("Cookie", ignoreCase = true) && !it.contains("JavaScript is disabled", ignoreCase = true) }
            .distinct()
            .take(30)
            .toList()

        return title to paragraphs.joinToString("\n\n")
    }

    private fun stripHtml(input: String): String {
        return input
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&rsquo;", "’")
            .replace("&lsquo;", "‘")
            .replace("&rdquo;", "”")
            .replace("&ldquo;", "“")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun executeGet(url: String, maxBytes: Int = 512_000): String? {
        return try {
            val request = Request.Builder().url(url).get().build()
            NetworkModule.httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body ?: return null
                val source = body.source()
                source.request(maxBytes.toLong())
                val buffer = source.buffer.clone()
                val readSize = minOf(buffer.size, maxBytes.toLong())
                buffer.readUtf8(readSize)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun interleave(vararg lists: List<WebArticle>): List<WebArticle> {
        val result = mutableListOf<WebArticle>()
        val maxLen = lists.maxOfOrNull { it.size } ?: 0
        for (i in 0 until maxLen) {
            for (list in lists) {
                if (i < list.size) result.add(list[i])
            }
        }
        return result.distinctBy { it.id }
    }
}
