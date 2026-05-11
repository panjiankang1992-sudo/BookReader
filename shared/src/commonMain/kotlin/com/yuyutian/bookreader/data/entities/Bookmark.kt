package com.yuyutian.bookreader.data.entities

/**
 * 书签实体
 */
data class Bookmark(
    val bookUrl: String,                   // 书籍URL
    val chapterIndex: Int,                 // 章节索引
    val chapterName: String? = null,       // 章节名
    var text: String? = null,               // 书签文本
    var position: Int = 0,                 // 位置
    var createTime: Long = System.currentTimeMillis()  // 创建时间
)
