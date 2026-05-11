package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.Bookmark

/**
 * Android BookmarkDao implementation
 */
actual class BookmarkDao {
    actual suspend fun getByBook(bookUrl: String): List<Bookmark> = emptyList()
    actual suspend fun getByBookAndIndex(bookUrl: String, chapterIndex: Int): List<Bookmark> = emptyList()
    actual suspend fun insert(bookmark: Bookmark) {}
    actual suspend fun update(bookmark: Bookmark) {}
    actual suspend fun delete(id: Long) {}
    actual suspend fun deleteByBook(bookUrl: String) {}
}
