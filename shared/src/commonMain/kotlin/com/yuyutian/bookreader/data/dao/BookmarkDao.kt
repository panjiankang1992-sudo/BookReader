package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.Bookmark

/**
 * 书签数据访问接口
 */
expect class BookmarkDao() {
    suspend fun getByBook(bookUrl: String): List<Bookmark>
    suspend fun getByBookAndIndex(bookUrl: String, chapterIndex: Int): List<Bookmark>
    suspend fun insert(bookmark: Bookmark)
    suspend fun update(bookmark: Bookmark)
    suspend fun delete(id: Long)
    suspend fun deleteByBook(bookUrl: String)
}
