package com.yuyutian.bookreader.network

import ohos.net.HttpRequest
import ohos.net.HttpResponse as HarmonyHttpResponse
import ohos.net.HttpClient as HarmonyHttpClient
import ohos.data.cookie.CookieManager

/**
 * HarmonyOS 平台 AnalyzeUrl 实现
 * 使用 @ohos.net.http
 */
actual class AnalyzeUrl actual constructor(
    private val mUrl: String,
    private val key: String,
    private val page: Int,
    private val baseUrl: String? = null,
    private val source: Any? = null
) {
    private var headers: Map<string, string> = emptyMap()

    /**
     * 添加请求头
     */
    fun addHeader(key: String, value: String): AnalyzeUrl {
        headers = headers.plus(key to value)
        return this
    }

    /**
     * 设置请求头
     */
    fun setHeaders(headerMap: Map<String, String>): AnalyzeUrl {
        headers = headerMap
        return this
    }

    actual suspend fun getStrResponseAwait(): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val response = request(url, "GET", null, headers)
        return response?.body ?: ""
    }

    actual suspend fun getStrResponse(body: Map<String, String>): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val bodyStr = body.entries.joinToString("&") { "${it.key}=${it.value}" }
        return request(url, "POST", bodyStr, headers) ?: ""
    }

    actual suspend fun postJson(body: String): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val headersWithContent = headers.plus("Content-Type" to "application/json")
        return request(url, "POST", body, headersWithContent) ?: ""
    }

    actual suspend fun getResponse(): HttpResponse {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val response = request(url, "GET", null, headers)
        return if (response != null) {
            HttpResponse(
                body = response,
                code = 200,
                headers = emptyMap(),
                contentType = null,
                encoding = null
            )
        } else {
            HttpResponse(
                body = "",
                code = 0,
                headers = emptyMap(),
                contentType = null,
                encoding = null
            )
        }
    }

    private suspend fun request(
        url: String,
        method: String,
        body: String?,
        headers: Map<String, String>
    ): String? {
        return try {
            val request = HttpRequest.request(url, method)
            headers.forEach { (key, value) ->
                request.addHeader(key, value)
            }
            if (body != null && (method == "POST" || method == "PUT")) {
                request.setRequestBody(body)
            }

            val httpClient = HttpClient()
            val response = httpClient.request(request, null)

            response?.getResponseBody()?.toString()
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * HarmonyOS HttpResponse 实现
 */
actual class HttpResponse actual constructor() {
    actual var body: String = ""
    actual var code: Int = 0
    actual var headers: Map<String, String> = emptyMap()
    actual var contentType: String? = null
    actual var encoding: String? = null

    constructor(
        body: String,
        code: Int,
        headers: Map<String, String>,
        contentType: String?,
        encoding: String?
    ) : this() {
        this.body = body
        this.code = code
        this.headers = headers
        this.contentType = contentType
        this.encoding = encoding
    }
}

/**
 * HarmonyOS CookieStore 实现
 */
actual object CookieStoreImpl {
    private val cookieManager = CookieManager.getInstance()

    actual fun setCookie(url: String, cookie: String) {
        cookieManager.setCookie(url, cookie)
    }

    actual fun getCookie(url: String): String? {
        return cookieManager.getCookie(url)
    }

    actual fun clear() {
        cookieManager.clearAllCookies()
    }
}

/**
 * HarmonyOS HttpClient 实现
 */
actual class HttpClient actual constructor() {
    actual suspend fun get(url: String, headers: Map<String, String>?): HttpResponse {
        val request = HttpRequest.request(url, "GET")
        headers?.forEach { (key, value) ->
            request.addHeader(key, value)
        }

        val response = sendRequest(request)
        return response ?: HttpResponse()
    }

    actual suspend fun post(url: String, body: String, headers: Map<String, String>?): HttpResponse {
        val request = HttpRequest.request(url, "POST")
        headers?.forEach { (key, value) ->
            request.addHeader(key, value)
        }
        request.setRequestBody(body)

        val response = sendRequest(request)
        return response ?: HttpResponse()
    }

    private fun sendRequest(request: HttpRequest): HttpResponse? {
        return try {
            val client = HttpClient()
            val response = client.request(request, null)
            if (response != null) {
                HttpResponse(
                    body = response.getResponseBody()?.toString() ?: "",
                    code = response.getResponseCode(),
                    headers = emptyMap(),
                    contentType = null,
                    encoding = null
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
