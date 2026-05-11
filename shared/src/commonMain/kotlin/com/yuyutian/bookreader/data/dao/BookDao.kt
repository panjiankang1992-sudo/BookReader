package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.Book

/**
 * 书籍数据访问接口
 */
interface BookDao {
    suspend fun getAll(): List<Book>
    suspend fun getByUrl(url: String): Book?
    suspend fun getByNameAndAuthor(name: String, author: String): Book?
    suspend fun getByGroup(group: Int): List<Book>
    suspend fun has(bookUrl: String): Boolean
    suspend fun has(name: String, author: String): Boolean
    suspend fun insert(book: Book)
    suspend fun update(book: Book)
    suspend fun delete(book: Book)
    suspend fun deleteByUrl(bookUrl: String)
    suspend fun updateProgress(bookUrl: String, chapterIndex: Int, chapterPos: Int)
    suspend fun updateDurChapter(bookUrl: String, chapterIndex: Int, chapterTitle: String)
}
