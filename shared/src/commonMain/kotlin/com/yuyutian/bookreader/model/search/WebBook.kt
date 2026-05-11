package com.yuyutian.bookreader.model.search

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.data.entities.BookSource
import com.yuyutian.bookreader.data.entities.SearchBook
import com.yuyutian.bookreader.network.AnalyzeUrl

/**
 * 网络书籍业务逻辑
 *
 * 参照 Legado 的 WebBook 实现
 * 负责：
 * - 书籍搜索
 * - 详情获取
 * - 目录解析
 * - 正文获取
 */
class WebBook(
    private val bookSource: BookSource,
    private val book: Book? = null
) {
    /**
     * 搜索书籍
     * @param key 搜索关键词
     * @param page 页码
     */
    suspend fun searchBookAwait(key: String, page: Int): List<SearchBook> {
        val searchUrl = bookSource.searchUrl ?: return emptyList()

        return try {
            val analyzeUrl = AnalyzeUrl(
                mUrl = searchUrl,
                key = key,
                page = page,
                baseUrl = bookSource.bookSourceUrl
            )

            bookSource.header?.let { headerJson ->
                parseHeader(headerJson)?.forEach { (k, v) ->
                    analyzeUrl.addHeader(k, v)
                }
            }

            val body = analyzeUrl.getStrResponseAwait()
            parseSearchResults(body)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取书籍详情
     * @param bookUrl 书籍详情页 URL
     */
    suspend fun getBookInfoAwait(bookUrl: String): Book? {
        return try {
            val analyzeUrl = AnalyzeUrl(
                mUrl = bookUrl,
                key = "",
                page = 0,
                baseUrl = bookSource.bookSourceUrl
            )

            bookSource.header?.let { headerJson ->
                parseHeader(headerJson)?.forEach { (k, v) ->
                    analyzeUrl.addHeader(k, v)
                }
            }

            val body = analyzeUrl.getStrResponseAwait()
            Book(bookUrl = bookUrl, name = "Book from $bookUrl")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 获取书籍目录
     * @param tocUrl 目录页 URL
     */
    suspend fun getChapterListAwait(tocUrl: String): List<BookChapter> {
        return try {
            val analyzeUrl = AnalyzeUrl(
                mUrl = tocUrl,
                key = "",
                page = 0,
                baseUrl = bookSource.bookSourceUrl
            )

            val body = analyzeUrl.getStrResponseAwait()
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取章节正文
     */
    suspend fun getContentAwait(
        chapter: BookChapter,
        baseUrl: String,
        body: String
    ): BookContent {
        return BookContent(textList = mutableListOf(body))
    }

    private fun parseSearchResults(html: String): List<SearchBook> {
        // Stub implementation - returns empty list
        // Full implementation would parse HTML using Jsoup/CSS selectors
        return emptyList()
    }

    private fun parseHeader(headerJson: String): Map<String, String>? {
        return try {
            val result = mutableMapOf<String, String>()
            val regex = """"([^"]+)":\s*"?([^'",}]+)"?""".toRegex()
            regex.findAll(headerJson).forEach { match ->
                result[match.groupValues[1]] = match.groupValues[2]
            }
            result
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * 正文内容
 */
data class BookContent(
    var title: String = "",
    var textList: MutableList<String> = mutableListOf(),
    var imageList: MutableList<String> = mutableListOf()
) {
    fun getText(): String = textList.joinToString("\n")
    fun getImageUrls(): List<String> = imageList
}
