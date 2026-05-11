package com.yuyutian.bookreader.model.reader

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.data.dao.BookDao
import com.yuyutian.bookreader.data.dao.BookChapterDao

/**
 * 阅读控制器
 *
 * 参照 Legado 的 ReadBook 实现
 * 负责：
 * - 阅读进度管理
 * - 章节切换
 * - 预加载下一章
 */
class ReadBook(
    private val book: Book,
    private val bookDao: BookDao,
    private val chapterDao: BookChapterDao
) {
    // 当前章节
    private var currentChapter: BookChapter? = null
    private var currentChapterIndex: Int = 0
    private var currentPosition: Int = 0

    // 章节列表
    private var chapters: List<BookChapter> = emptyList()

    // 回调
    var onChapterChanged: ((BookChapter, Int) -> Unit)? = null
    var onProgressChanged: ((Int, Int) -> Unit)? = null
    var onContentLoaded: ((String) -> Unit)? = null

    init {
        currentChapterIndex = book.durChapterIndex
        currentPosition = book.durChapterPos
    }

    /**
     * 加载书籍
     */
    suspend fun loadBook() {
        // 加载章节列表
        chapters = chapterDao.getByBook(book.bookUrl)

        if (chapters.isEmpty()) {
            return
        }

        // 定位到当前章节
        if (currentChapterIndex >= chapters.size) {
            currentChapterIndex = 0
        }

        currentChapter = chapters[currentChapterIndex]

        // 加载当前章节内容
        loadCurrentChapter()
    }

    /**
     * 加载当前章节
     */
    private suspend fun loadCurrentChapter() {
        val chapter = currentChapter ?: return

        // 如果没有缓存内容，需要从网络或文件加载
        if (chapter.content == null) {
            // 触发内容加载回调
            onContentLoaded?.invoke("")
        } else {
            onContentLoaded?.invoke(chapter.content!!)
        }

        onChapterChanged?.invoke(chapter, currentPosition)
    }

    /**
     * 跳转到指定章节
     */
    suspend fun goToChapter(index: Int) {
        if (index < 0 || index >= chapters.size) return

        currentChapterIndex = index
        currentChapter = chapters[index]
        currentPosition = 0

        // 保存进度
        saveProgress()

        // 加载内容
        loadCurrentChapter()
    }

    /**
     * 跳转到下一章
     */
    suspend fun nextChapter() {
        if (currentChapterIndex < chapters.size - 1) {
            goToChapter(currentChapterIndex + 1)
        }
    }

    /**
     * 跳转到上一章
     */
    suspend fun prevChapter() {
        if (currentChapterIndex > 0) {
            goToChapter(currentChapterIndex - 1)
        }
    }

    /**
     * 更新阅读位置
     */
    suspend fun updatePosition(position: Int) {
        currentPosition = position

        // 更新章节缓存
        currentChapter?.let { chapter ->
            chapterDao.updateContent(chapter.url, "")
        }

        // 保存进度
        saveProgress()

        // 回调
        onProgressChanged?.invoke(currentChapterIndex, currentPosition)
    }

    /**
     * 保存阅读进度
     */
    suspend fun saveProgress() {
        val chapter = currentChapter ?: return

        // 更新书籍进度
        bookDao.updateProgress(book.bookUrl, currentChapterIndex, currentPosition)
        bookDao.updateDurChapter(
            book.bookUrl,
            currentChapterIndex,
            chapter.title
        )
    }

    /**
     * 获取章节总数
     */
    fun getChapterCount(): Int = chapters.size

    /**
     * 获取当前章节索引
     */
    fun getCurrentChapterIndex(): Int = currentChapterIndex

    /**
     * 获取当前章节
     */
    fun getCurrentChapter(): BookChapter? = currentChapter

    /**
     * 获取当前章节内容
     */
    fun getCurrentContent(): String? = currentChapter?.content

    /**
     * 是否第一章
     */
    fun isFirstChapter(): Boolean = currentChapterIndex == 0

    /**
     * 是否最后一章
     */
    fun isLastChapter(): Boolean = currentChapterIndex == chapters.size - 1

    /**
     * 获取上一章 URL
     */
    fun getPrevChapterUrl(): String? {
        return if (currentChapterIndex > 0) {
            chapters[currentChapterIndex - 1].url
        } else null
    }

    /**
     * 获取下一章 URL
     */
    fun getNextChapterUrl(): String? {
        return if (currentChapterIndex < chapters.size - 1) {
            chapters[currentChapterIndex + 1].url
        } else null
    }

    companion object {
        /**
         * 创建 ReadBook 实例
         */
        suspend fun create(bookUrl: String, bookDao: BookDao, chapterDao: BookChapterDao): ReadBook? {
            val book = bookDao.getByUrl(bookUrl) ?: return null
            val readBook = ReadBook(book, bookDao, chapterDao)
            readBook.loadBook()
            return readBook
        }
    }
}
