package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.BookChapter

/**
 * 章节数据访问接口
 */
interface BookChapterDao {
    suspend fun getByBook(bookUrl: String): List<BookChapter>
    suspend fun getByUrl(url: String): BookChapter?
    suspend fun getChapterByIndex(bookUrl: String, index: Int): BookChapter?
    suspend fun getChapterCount(bookUrl: String): Int
    suspend fun insert(chapter: BookChapter)
    suspend fun insert(chapters: List<BookChapter>)
    suspend fun update(chapter: BookChapter)
    suspend fun deleteByBook(bookUrl: String)
    suspend fun updateContent(url: String, content: String)
}
