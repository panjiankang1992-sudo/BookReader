package com.yuyutian.bookreader.ui.copilot

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Copilot Agent
 * 处理与 AI 的通信，支持工具调用
 */
class CopilotAgent(private val context: Context) {

    data class Tool(
        val name: String,
        val description: String,
        val inputSchema: JSONObject
    )

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _messages = MutableStateFlow<List<CopilotDialog.ChatMessage>>(emptyList())
    val messages: Flow<List<CopilotDialog.ChatMessage>> = _messages.asStateFlow()

    private val messageHistory = mutableListOf<CopilotDialog.ChatMessage>()

    // 可用工具 - 简化版本
    private val tools: List<Tool> by lazy {
        val bookContextSchema = JSONObject()
        bookContextSchema.put("type", "object")
        val bookContextProps = JSONObject()
        val bookContextType = JSONObject()
        bookContextType.put("type", "string")
        bookContextType.put("enum", JSONArray().put("current_chapter").put("book_info").put("all_chapters"))
        bookContextProps.put("type", bookContextType)
        bookContextSchema.put("properties", bookContextProps)
        bookContextSchema.put("required", JSONArray().put("type"))

        val regexSchema = JSONObject()
        regexSchema.put("type", "object")
        val regexProps = JSONObject()
        val textObj = JSONObject()
        textObj.put("type", "string")
        textObj.put("description", "要匹配的文本")
        val patternObj = JSONObject()
        patternObj.put("type", "string")
        patternObj.put("description", "正则表达式模式")
        regexProps.put("text", textObj)
        regexProps.put("pattern", patternObj)
        regexSchema.put("properties", regexProps)
        regexSchema.put("required", JSONArray().put("text").put("pattern"))

        listOf(
            Tool("book_context", "获取当前阅读的书籍上下文信息", bookContextSchema),
            Tool("regex_extract", "使用正则表达式从文本中提取信息", regexSchema)
        )
    }

    /**
     * 发送消息并获取 AI 回复
     */
    suspend fun chat(userMessage: String, bookContext: CopilotDialog.BookContext?): String = withContext(Dispatchers.IO) {
        // 构建系统提示词
        val systemPrompt = buildSystemPrompt(bookContext)

        // 添加用户消息到历史
        val userMsg = CopilotDialog.ChatMessage(
            role = CopilotDialog.MessageRole.USER,
            content = userMessage
        )
        messageHistory.add(userMsg)
        _messages.value = messageHistory.toList()

        try {
            // 调用 AI API
            val response = callAI(systemPrompt, userMessage)

            // 解析响应
            val assistantMessage = parseAIResponse(response)

            // 添加助手消息到历史
            val assistantMsg = CopilotDialog.ChatMessage(
                role = CopilotDialog.MessageRole.ASSISTANT,
                content = assistantMessage
            )
            messageHistory.add(assistantMsg)
            _messages.value = messageHistory.toList()

            assistantMessage
        } catch (e: Exception) {
            "错误: ${e.message}"
        }
    }

    private fun buildSystemPrompt(bookContext: CopilotDialog.BookContext?): String {
        return buildString {
            appendLine("你是一个阅读助手，可以帮助用户理解书籍内容。")
            appendLine()
            appendLine("你具有以下工具能力:")
            appendLine("- book_context: 获取当前阅读的书籍上下文信息")
            appendLine("- regex_extract: 使用正则表达式从文本中提取信息")
            appendLine()
            appendLine("请用简洁、易懂的语言回答用户的问题。")
            appendLine()

            // 添加书籍上下文
            bookContext?.let { ctx ->
                appendLine("当前阅读的书籍信息:")
                appendLine("- 书名: ${ctx.bookTitle}")
                appendLine("- 当前章节: ${ctx.currentChapter}")
                if (ctx.chapterContent.isNotEmpty()) {
                    appendLine("- 章节内容片段:")
                    appendLine(ctx.chapterContent.take(2000))
                }
            }
        }
    }

    private suspend fun callAI(systemPrompt: String, userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = prefs.getString(KEY_API_KEY, "") ?: ""
        val baseUrl = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        val model = prefs.getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL

        if (apiKey.isEmpty()) {
            throw Exception("请先在设置中配置 API Key")
        }

        val requestBody = JSONObject()
        requestBody.put("model", model)
        requestBody.put("max_tokens", 4096)
        requestBody.put("temperature", 0.7)

        // 消息
        val messages = JSONArray()
        val systemMsg = JSONObject()
        systemMsg.put("role", "system")
        systemMsg.put("content", systemPrompt)
        val userMsg = JSONObject()
        userMsg.put("role", "user")
        userMsg.put("content", userMessage)
        messages.put(systemMsg)
        messages.put(userMsg)
        requestBody.put("messages", messages)

        // 工具
        if (isOpenAIFormat(baseUrl)) {
            val toolsArray = JSONArray()
            for (tool in tools) {
                val toolObj = JSONObject()
                toolObj.put("type", "function")
                val functionObj = JSONObject()
                functionObj.put("name", tool.name)
                functionObj.put("description", tool.description)
                functionObj.put("parameters", tool.inputSchema)
                toolObj.put("function", functionObj)
                toolsArray.put(toolObj)
            }
            requestBody.put("tools", toolsArray)
        }

        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("API 请求失败: ${response.code} - ${response.message}")
            }

            val body = response.body?.string() ?: throw Exception("空响应")
            body
        }
    }

    private fun isOpenAIFormat(baseUrl: String): Boolean {
        return baseUrl.contains("openai") || baseUrl.contains("groq") || baseUrl.contains("together")
    }

    private fun parseAIResponse(responseBody: String): String {
        return try {
            val json = JSONObject(responseBody)
            val choices = json.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                val firstChoice = choices.getJSONObject(0)
                val message = firstChoice.optJSONObject("message")
                if (message != null) {
                    return message.optString("content", "")
                }
            }
            ""
        } catch (e: Exception) {
            "解析响应失败: ${e.message}"
        }
    }

    /**
     * 清除历史记录
     */
    fun clearHistory() {
        messageHistory.clear()
        _messages.value = emptyList()
    }

    /**
     * 关闭 Agent
     */
    suspend fun shutdown() {
        client.dispatcher.executorService.shutdown()
        client.connectionPool.evictAll()
    }

    companion object {
        private const val PREFS_NAME = "copilot_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_MODEL = "model"

        const val DEFAULT_BASE_URL = "https://api.openai.com/v1"
        const val DEFAULT_MODEL = "gpt-3.5-turbo"
    }
}
