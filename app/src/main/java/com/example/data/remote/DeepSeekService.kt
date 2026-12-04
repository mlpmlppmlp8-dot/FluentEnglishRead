package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class CoachMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val content: String
)

data class AiQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class DeepSeekService {

    companion object {
        private const val ENDPOINT = "https://api.deepseek.com/chat/completions"
        private const val MODEL = "deepseek-chat"
        private const val PLACEHOLDER_KEY = "MY_DEEPSEEK_API_KEY"
    }

    fun isConfigured(): Boolean {
        val key = BuildConfig.DEEPSEEK_API_KEY.trim()
        return key.isNotBlank() && key != PLACEHOLDER_KEY
    }

    suspend fun analyzeSentence(text: String): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("DeepSeek API Key 尚未配置。请在 AI Studio 的 Secrets 面板中添加 DEEPSEEK_API_KEY 后重新构建，即可启用 DeepSeek 深度语法精析。")
            )
        }
        val systemPrompt = """
            You are an elite bilingual English-Chinese language coach inside the LexiPulse app.
            Analyze the user's English text concisely in Chinese with clear sections:
            1. 【地道中文译文】Natural idiomatic Chinese translation.
            2. 【核心语法拆解】Break down sentence structure, clauses, or tense clearly.
            3. 【高阶词汇与搭配】List 2-4 high-value words/phrases with brief meanings.
            4. 【母语者替换表达】Give 1-2 more natural or idiomatic ways to express the same idea.
            Keep formatting clean and scannable without excessive markdown symbols.
        """.trimIndent()

        callDeepSeek(
            messages = listOf(
                "system" to systemPrompt,
                "user" to "请精析以下英文内容：\n$text"
            ),
            temperature = 0.4
        )
    }

    suspend fun chatWithCoach(
        scenarioTitle: String,
        scenarioInstruction: String,
        history: List<CoachMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("DeepSeek API Key 尚未配置。请在 AI Studio 的 Secrets 面板中添加 DEEPSEEK_API_KEY 后重新构建，即可与 DeepSeek AI 教练自由对话。")
            )
        }
        val systemPrompt = """
            You are Lexi, an encouraging, witty English speaking coach in LexiPulse.
            Current scenario: $scenarioTitle — $scenarioInstruction
            Rules:
            - Reply primarily in natural, engaging English (2-4 sentences) to keep the conversation flowing.
            - If the learner made any grammar or phrasing mistake, add a brief, friendly section at the end starting with "💡 Polish:" showing the more natural expression and a 1-line Chinese explanation.
            - End with an engaging follow-up question in English.
        """.trimIndent()

        val apiMessages = mutableListOf("system" to systemPrompt)
        history.takeLast(12).forEach { msg ->
            apiMessages.add((if (msg.isUser) "user" else "assistant") to msg.content)
        }
        callDeepSeek(messages = apiMessages, temperature = 0.7)
    }

    suspend fun generateReadingQuiz(articleTitle: String, excerpt: String): Result<List<AiQuizQuestion>> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("DeepSeek API Key 尚未配置。请在 AI Studio 的 Secrets 面板中添加 DEEPSEEK_API_KEY 后即可为当前外刊自动生成阅读理解测验。")
            )
        }
        val systemPrompt = """
            You are an English reading comprehension quiz generator.
            Return ONLY valid JSON (no markdown code fences) with this exact schema:
            {
              "questions": [
                {
                  "question": "English question about the passage?",
                  "options": ["Option A", "Option B", "Option C", "Option D"],
                  "correctIndex": 0,
                  "explanation": "Brief bilingual explanation in Chinese + English."
                }
              ]
            }
            Create exactly 3 high-quality multiple-choice questions testing comprehension and vocabulary in context.
        """.trimIndent()

        val rawResult = callDeepSeek(
            messages = listOf(
                "system" to systemPrompt,
                "user" to "Article Title: $articleTitle\n\nPassage:\n${excerpt.take(2600)}"
            ),
            temperature = 0.3
        )
        rawResult.mapCatching { rawText ->
            val cleaned = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val startIdx = cleaned.indexOf('{')
            val endIdx = cleaned.lastIndexOf('}')
            val jsonSlice = if (startIdx >= 0 && endIdx > startIdx) {
                cleaned.substring(startIdx, endIdx + 1)
            } else cleaned

            val root = JSONObject(jsonSlice)
            val arr = root.getJSONArray("questions")
            val list = mutableListOf<AiQuizQuestion>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsArr = obj.getJSONArray("options")
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
                if (opts.size >= 2) {
                    list.add(
                        AiQuizQuestion(
                            question = obj.getString("question"),
                            options = opts,
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex),
                            explanation = obj.optString("explanation", "")
                        )
                    )
                }
            }
            if (list.isEmpty()) throw IllegalStateException("DeepSeek 返回的测验数据为空，请重试。")
            list
        }
    }

    private fun callDeepSeek(
        messages: List<Pair<String, String>>,
        temperature: Double
    ): Result<String> {
        return runCatching {
            val apiKey = BuildConfig.DEEPSEEK_API_KEY.trim()
            val msgArray = JSONArray()
            messages.forEach { (role, content) ->
                msgArray.put(
                    JSONObject()
                        .put("role", role)
                        .put("content", content)
                )
            }
            val payload = JSONObject()
                .put("model", MODEL)
                .put("temperature", temperature)
                .put("messages", msgArray)

            val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(ENDPOINT)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(requestBody)
                .build()

            NetworkModule.aiHttpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(bodyStr).optJSONObject("error")?.optString("message")
                    }.getOrNull().orEmpty()
                    throw IllegalStateException(
                        if (errMsg.isNotBlank()) "DeepSeek 请求失败 (${response.code}): $errMsg"
                        else "DeepSeek 请求失败 (HTTP ${response.code})"
                    )
                }
                val json = JSONObject(bodyStr)
                val content = json.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    .orEmpty()
                    .trim()
                if (content.isBlank()) throw IllegalStateException("DeepSeek 返回内容为空，请重试。")
                content
            }
        }
    }
}
