package com.yuyutian.bookreader.ui

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.data.entities.BookSource
import com.yuyutian.bookreader.data.entities.SearchBook

/**
 * 书架页面接口
 */
interface BookshelfView {
    suspend fun loadBooks()
    suspend fun loadBookGroups()
    suspend fun addBook(book: Book)
    suspend fun deleteBook(book: Book)
    suspend fun updateBook(book: Book)
}

/**
 * 搜索页面接口
 */
interface SearchView {
    suspend fun search(keyword: String, page: Int)
    suspend fun loadSearchHistory()
    suspend fun clearHistory()
}

/**
 * 书籍详情页面接口
 */
interface BookDetailView {
    suspend fun loadBookInfo(bookUrl: String)
    suspend fun loadChapters()
    suspend fun addToBookshelf()
}

/**
 * 阅读器页面接口
 */
interface ReaderView {
    suspend fun loadChapter(chapterIndex: Int)
    suspend fun loadPrevChapter()
    suspend fun loadNextChapter()
    suspend fun updateProgress(position: Int)
    suspend fun saveProgress()
}

/**
 * 书源管理页面接口
 */
interface SourceManageView {
    suspend fun loadSources()
    suspend fun addSource(source: BookSource)
    suspend fun deleteSource(url: String)
    suspend fun updateSource(source: BookSource)
    suspend fun toggleSource(url: String, enabled: Boolean)
}

/**
 * 阅读进度数据
 */
data class ReadProgress(
    val bookUrl: String,
    val chapterIndex: Int,
    val chapterPos: Int,
    val chapterTitle: String,
    val timestamp: Long
)

/**
 * 阅读菜单配置
 */
data class ReaderMenuConfig(
    var showStatusBar: Boolean = true,
    var showNavigationBar: Boolean = true,
    var brightness: Float = -1f,
    var fontSize: Float = 16f,
    var lineSpacing: Float = 1.5f,
    var pageTurnMode: PageTurnMode = PageTurnMode.COVER
)

/**
 * 翻页模式
 */
enum class PageTurnMode {
    COVER,      // 覆盖翻页
    SLIDE,      // 滑动翻页
    SCROLL,     // 滚动翻页
    SIMULATION  // 仿真翻页
}

/**
 * 书架排序方式
 */
enum class BookshelfSort {
    LAST_READ,    // 最近阅读
    LAST_UPDATE,  // 最近更新
    NAME,         // 书名
    AUTHOR,       // 作者
    CHAPTER_COUNT // 章节数
}

/**
 * 书籍列表项
 */
data class BookListItem(
    val book: Book,
    val coverUrl: String?,
    val progress: ReadProgress?
)

/**
 * 搜索结果列表项
 */
data class SearchResultItem(
    val searchBook: SearchBook,
    val bookSource: BookSource?
)
