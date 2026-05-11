package com.yuyutian.bookreader.network

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/**
 * Android 平台 AnalyzeUrl 实现
 * 使用 OkHttp
 */
actual class AnalyzeUrl actual constructor(
    private val mUrl: String,
    private val key: String,
    private val page: Int,
    private val baseUrl: String?,
    private val source: Any?
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .cookieJar(object : CookieJar {
            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                cookies.forEach { cookie ->
                    CookieStore.setCookie(url.toString(), cookie.toString())
                }
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                val cookies = CookieStore.getCookie(url.toString())
                return cookies?.let { parseCookies(it, url) } ?: emptyList()
            }
        })
        .build()

    private var headers: Headers.Builder = Headers.Builder()

    actual fun addHeader(key: String, value: String): AnalyzeUrl {
        headers.add(key, value)
        return this
    }

    private fun setHeaders(headerMap: Map<String, String>): AnalyzeUrl {
        headerMap.forEach { (key, value) ->
            headers.add(key, value)
        }
        return this
    }

    actual suspend fun getStrResponseAwait(): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val request = Request.Builder()
            .url(url)
            .headers(headers.build())
            .get()
            .build()

        return execute(request)
    }

    actual suspend fun getStrResponse(body: Map<String, String>): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)

        val formBody = FormBody.Builder()
        body.forEach { (key, value) ->
            formBody.add(key, value)
        }

        val request = Request.Builder()
            .url(url)
            .headers(headers.build())
            .post(formBody.build())
            .build()

        return execute(request)
    }

    actual suspend fun postJson(body: String): String {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)

        val requestBody = body.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .headers(headers.build())
            .post(requestBody)
            .build()

        return execute(request)
    }

    actual suspend fun getResponse(): HttpResponse {
        val url = UrlVariables.replace(mUrl, key, page, baseUrl)
        val request = Request.Builder()
            .url(url)
            .headers(headers.build())
            .get()
            .build()

        val response = client.newCall(request).execute()
        return HttpResponse(
            body = response.body?.string() ?: "",
            code = response.code,
            headers = response.headers.toMap(),
            contentType = response.header("Content-Type"),
            encoding = response.header("Content-Encoding")
        )
    }

    private suspend fun execute(request: Request): String = suspendCoroutine { continuation ->
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val body = response.body?.string() ?: ""
                    continuation.resume(body)
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            }
        })
    }

    private fun parseCookies(cookieString: String, url: HttpUrl): List<Cookie> {
        return cookieString.split(";").mapNotNull { cookie ->
            try {
                Cookie.Builder()
                    .name(cookie.substringBefore("=").trim())
                    .value(cookie.substringAfter("=").trim())
                    .domain(url.host)
                    .build()
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun Headers.toMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        for (name in names()) {
            map[name] = get(name) ?: ""
        }
        return map
    }
}

/**
 * Android HttpResponse 实现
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
 * Android CookieStore 实现
 */
actual object CookieStore {
    private val cookies = mutableMapOf<String, String>()

    actual fun setCookie(url: String, cookie: String) {
        cookies[url] = cookie
    }

    actual fun getCookie(url: String): String? {
        return cookies[url]
    }

    actual fun clear() {
        cookies.clear()
    }
}

/**
 * Android HttpClient 实现
 */
actual class HttpClient actual constructor() {
    private val client = OkHttpClient()

    actual suspend fun get(url: String, headers: Map<String, String>?): HttpResponse {
        val requestBuilder = Request.Builder().url(url)
        headers?.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }

        val response = client.newCall(requestBuilder.get().build()).execute()
        return HttpResponse(
            body = response.body?.string() ?: "",
            code = response.code,
            headers = response.headers.toMap(),
            contentType = response.header("Content-Type"),
            encoding = response.header("Content-Encoding")
        )
    }

    actual suspend fun post(url: String, body: String, headers: Map<String, String>?): HttpResponse {
        val requestBuilder = Request.Builder().url(url)
        headers?.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }

        val requestBody = body.toRequestBody("application/json".toMediaType())
        val response = client.newCall(requestBuilder.post(requestBody).build()).execute()
        return HttpResponse(
            body = response.body?.string() ?: "",
            code = response.code,
            headers = response.headers.toMap(),
            contentType = response.header("Content-Type"),
            encoding = response.header("Content-Encoding")
        )
    }

    private fun Headers.toMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        for (name in names()) {
            map[name] = get(name) ?: ""
        }
        return map
    }
}
