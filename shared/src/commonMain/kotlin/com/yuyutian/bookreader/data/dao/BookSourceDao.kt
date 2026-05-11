package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.BookSource

/**
 * 书源数据访问接口
 */
interface BookSourceDao {
    suspend fun getAll(): List<BookSource>
    suspend fun getByUrl(url: String): BookSource?
    suspend fun getEnabled(): List<BookSource>
    suspend fun getByGroup(group: String): List<BookSource>
    suspend fun has(url: String): Boolean
    suspend fun insert(source: BookSource)
    suspend fun update(source: BookSource)
    suspend fun delete(url: String)
    suspend fun updateLastUpdateTime(url: String, time: Long)
}
