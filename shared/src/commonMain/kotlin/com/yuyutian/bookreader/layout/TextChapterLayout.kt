package com.yuyutian.bookreader.layout

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.model.search.BookContent
import kotlin.coroutines.CoroutineContext

/**
 * 章节排版引擎
 *
 * 参照 Legado 的 TextChapterLayout 实现
 * 负责将文本内容排版成分页
 */
expect class TextChapterLayout(
    scope: CoroutineContext,
    textChapter: TextChapter,
    book: Book,
    bookContent: BookContent
) {
    fun getTextChapter(): TextChapter
    fun cancel()
    fun setOnLayoutProgressListener(listener: LayoutProgressListener)
}

/**
 * 排版进度监听器
 */
interface LayoutProgressListener {
    fun onLayoutPageCompleted(index: Int, page: TextPage)
    fun onLayoutCompleted()
}
