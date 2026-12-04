package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

data class YoudaoSuggestion(
    val entry: String,
    val explain: String
)

data class DictionaryMeaning(
    val partOfSpeech: String,
    val definitions: List<String>,
    val examples: List<String>,
    val synonyms: List<String>
)

data class TranslationResult(
    val query: String,
    val primaryTranslation: String,
    val phonetic: String = "",
    val usAudioUrl: String = "",
    val ukAudioUrl: String = "",
    val youdaoSuggestions: List<YoudaoSuggestion> = emptyList(),
    val englishMeanings: List<DictionaryMeaning> = emptyList(),
    val sourceLabel: String = "有道词典 · MyMemory · FreeDict"
)

class TranslationService {

    suspend fun lookup(rawText: String, enToZh: Boolean = true): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("请输入需要翻译或查询的内容"))
        }

        val isSingleWord = enToZh && text.matches(Regex("^[A-Za-z][A-Za-z'-]{0,32}$"))
        val isShortEnglish = enToZh && text.length <= 45 && !text.contains("\n")

        runCatching {
            coroutineScope {
                val youdaoJob = async {
                    if (isShortEnglish) fetchYoudaoSuggest(text) else emptyList()
                }
                val freeDictJob = async {
                    if (isSingleWord) fetchFreeDictionary(text.lowercase()) else null
                }
                val myMemoryJob = async {
                    fetchMyMemoryTranslation(text, enToZh)
                }

                val youdaoList = youdaoJob.await()
                val dictInfo = freeDictJob.await()
                val machineTranslation = myMemoryJob.await()

                val exactYoudao = youdaoList.firstOrNull { it.entry.equals(text, ignoreCase = true) }
                    ?: youdaoList.firstOrNull()

                val primaryZh = when {
                    isSingleWord && exactYoudao != null && exactYoudao.explain.isNotBlank() -> exactYoudao.explain
                    machineTranslation.isNotBlank() -> machineTranslation
                    exactYoudao != null -> exactYoudao.explain
                    else -> ""
                }

                if (primaryZh.isBlank() && dictInfo == null) {
                    throw IllegalStateException("暂时无法连接到翻译服务，请检查网络连接后重试。")
                }

                val encodedForVoice = URLEncoder.encode(if (enToZh) text else primaryZh.take(80), "UTF-8")
                val usVoice = "https://dict.youdao.com/dictvoice?audio=$encodedForVoice&type=2"
                val ukVoice = "https://dict.youdao.com/dictvoice?audio=$encodedForVoice&type=1"

                TranslationResult(
                    query = text,
                    primaryTranslation = primaryZh.ifBlank {
                        dictInfo?.meanings?.firstOrNull()?.definitions?.firstOrNull().orEmpty()
                    },
                    phonetic = dictInfo?.phonetic.orEmpty(),
                    usAudioUrl = dictInfo?.usAudio.orEmpty().ifBlank { usVoice },
                    ukAudioUrl = dictInfo?.ukAudio.orEmpty().ifBlank { ukVoice },
                    youdaoSuggestions = youdaoList,
                    englishMeanings = dictInfo?.meanings.orEmpty(),
                    sourceLabel = buildString {
                        val engines = mutableListOf<String>()
                        if (youdaoList.isNotEmpty()) engines.add("网易有道词典")
                        if (dictInfo != null) engines.add("FreeDict IPA")
                        if (machineTranslation.isNotBlank()) engines.add("MyMemory 免费翻译")
                        append(engines.joinToString(" · ").ifBlank { "在线词典" })
                    }
                )
            }
        }
    }

    private fun fetchYoudaoSuggest(query: String): List<YoudaoSuggestion> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://dict.youdao.com/suggest?q=$encoded&le=eng&num=6&doctype=json"
            val body = executeGet(url) ?: return emptyList()
            val root = JSONObject(body)
            val entries = root.optJSONObject("data")?.optJSONArray("entries") ?: return emptyList()
            val result = mutableListOf<YoudaoSuggestion>()
            for (i in 0 until entries.length()) {
                val item = entries.optJSONObject(i) ?: continue
                val entry = item.optString("entry").trim()
                val explain = item.optString("explain").trim()
                if (entry.isNotBlank() && explain.isNotBlank()) {
                    result.add(YoudaoSuggestion(entry = entry, explain = explain))
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private data class FreeDictData(
        val phonetic: String,
        val usAudio: String,
        val ukAudio: String,
        val meanings: List<DictionaryMeaning>
    )

    private fun fetchFreeDictionary(word: String): FreeDictData? {
        return try {
            val encoded = URLEncoder.encode(word, "UTF-8")
            val url = "https://api.dictionaryapi.dev/api/v2/entries/en/$encoded"
            val body = executeGet(url) ?: return null
            val array = JSONArray(body)
            if (array.length() == 0) return null
            val first = array.optJSONObject(0) ?: return null

            var phonetic = first.optString("phonetic").trim()
            var usAudio = ""
            var ukAudio = ""
            val phonetics = first.optJSONArray("phonetics")
            if (phonetics != null) {
                for (i in 0 until phonetics.length()) {
                    val p = phonetics.optJSONObject(i) ?: continue
                    val pText = p.optString("text").trim()
                    val pAudio = p.optString("audio").trim()
                    if (phonetic.isBlank() && pText.isNotBlank()) phonetic = pText
                    if (pAudio.contains("-us", ignoreCase = true) && usAudio.isBlank()) usAudio = pAudio
                    if (pAudio.contains("-uk", ignoreCase = true) && ukAudio.isBlank()) ukAudio = pAudio
                    if (usAudio.isBlank() && pAudio.startsWith("http")) usAudio = pAudio
                }
            }

            val meaningsArr = first.optJSONArray("meanings")
            val meanings = mutableListOf<DictionaryMeaning>()
            if (meaningsArr != null) {
                for (i in 0 until minOf(meaningsArr.length(), 4)) {
                    val m = meaningsArr.optJSONObject(i) ?: continue
                    val pos = m.optString("partOfSpeech").trim()
                    val defsArr = m.optJSONArray("definitions")
                    val defs = mutableListOf<String>()
                    val examples = mutableListOf<String>()
                    if (defsArr != null) {
                        for (j in 0 until minOf(defsArr.length(), 3)) {
                            val d = defsArr.optJSONObject(j) ?: continue
                            val defText = d.optString("definition").trim()
                            val exText = d.optString("example").trim()
                            if (defText.isNotBlank()) defs.add(defText)
                            if (exText.isNotBlank()) examples.add(exText)
                        }
                    }
                    val synArr = m.optJSONArray("synonyms")
                    val synonyms = mutableListOf<String>()
                    if (synArr != null) {
                        for (j in 0 until minOf(synArr.length(), 5)) {
                            val s = synArr.optString(j).trim()
                            if (s.isNotBlank()) synonyms.add(s)
                        }
                    }
                    if (defs.isNotEmpty()) {
                        meanings.add(
                            DictionaryMeaning(
                                partOfSpeech = pos,
                                definitions = defs,
                                examples = examples,
                                synonyms = synonyms
                            )
                        )
                    }
                }
            }
            FreeDictData(phonetic = phonetic, usAudio = usAudio, ukAudio = ukAudio, meanings = meanings)
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchMyMemoryTranslation(text: String, enToZh: Boolean): String {
        return try {
            val truncated = text.take(480)
            val encoded = URLEncoder.encode(truncated, "UTF-8")
            val pair = if (enToZh) "en|zh-CN" else "zh-CN|en"
            val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=$pair"
            val body = executeGet(url) ?: return ""
            val root = JSONObject(body)
            val translated = root.optJSONObject("responseData")?.optString("translatedText").orEmpty().trim()
            if (translated.startsWith("MYMEMORY WARNING", ignoreCase = true)) "" else translated
        } catch (_: Exception) {
            ""
        }
    }

    private fun executeGet(url: String): String? {
        return try {
            val req = Request.Builder().url(url).get().build()
            NetworkModule.httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }
}
