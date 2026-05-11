package com.yuyutian.bookreader.data.entities.rule

/**
 * 书籍详情规则
 * 用于解析书籍详情页
 */
data class BookInfoRule(
    var name: String? = null,
    var author: String? = null,
    var intro: String? = null,
    var coverUrl: String? = null,
    var kind: String? = null,
    var wordCount: String? = null,
    var tocUrl: String? = null,
    var lastChapter: String? = null,
    var updateTime: String? = null,
    var retry: String? = null
)
