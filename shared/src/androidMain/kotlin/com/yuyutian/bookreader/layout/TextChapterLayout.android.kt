package com.yuyutian.bookreader.layout

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.model.search.BookContent
import kotlin.coroutines.CoroutineContext

/**
 * Android TextChapterLayout implementation
 */
actual class TextChapterLayout actual constructor(
    private val scope: CoroutineContext,
    private val textChapter: TextChapter,
    private val book: Book,
    private val bookContent: BookContent
) {
    private var cancelled = false

    actual fun getTextChapter(): TextChapter = textChapter

    actual fun cancel() {
        cancelled = true
    }

    actual fun setOnLayoutProgressListener(listener: LayoutProgressListener) {
        // Stub implementation
    }
}
