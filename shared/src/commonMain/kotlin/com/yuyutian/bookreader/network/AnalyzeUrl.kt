package com.yuyutian.bookreader.network

/**
 * URL 分析器 & HTTP 请求引擎
 *
 * 参照 Legado 的 AnalyzeUrl 实现 (851行)
 * 负责：
 * - URL 模板变量替换
 * - HTTP 请求发送
 * - Cookie 管理
 * - 重定向处理
 */
expect class AnalyzeUrl(
    mUrl: String,
    key: String,
    page: Int,
    baseUrl: String? = null,
    source: Any? = null
) {
    fun addHeader(key: String, value: String): AnalyzeUrl
    suspend fun getStrResponseAwait(): String
    suspend fun getStrResponse(body: Map<String, String>): String
    suspend fun postJson(body: String): String
    suspend fun getResponse(): HttpResponse
}

expect class HttpResponse() {
    var body: String
    var code: Int
    var headers: Map<String, String>
    var contentType: String?
    var encoding: String?
}

expect object CookieStore {
    fun setCookie(url: String, cookie: String)
    fun getCookie(url: String): String?
    fun clear()
}

expect class HttpClient() {
    suspend fun get(url: String, headers: Map<String, String>?): HttpResponse
    suspend fun post(url: String, body: String, headers: Map<String, String>?): HttpResponse
}

/**
 * URL 模板变量
 *
 * 支持的变量:
 * - {{key}}        → URL 编码的搜索关键词
 * - {{page}}       → 页码
 * - {{baseUrl}}    → 基础 URL
 * - {{speakText}}  → TTS 文本
 * - {{speakSpeed}} → TTS 速度
 */
object UrlVariables {
    fun replace(url: String, key: String, page: Int, baseUrl: String? = null): String {
        var result = url
            .replace("{{key}}", key.urlEncode())
            .replace("{{page}}", page.toString())
            .replace("{{baseUrl}}", baseUrl ?: "")

        // 移除其他未处理的变量
        result = result.replace(Regex("""\{\{[^}]+\}\}"""), "")

        return result
    }

    private fun String.urlEncode(): String {
        return java.net.URLEncoder.encode(this, "UTF-8")
    }
}
