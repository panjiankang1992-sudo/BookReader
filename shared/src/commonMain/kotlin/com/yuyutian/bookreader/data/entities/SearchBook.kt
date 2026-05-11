package com.yuyutian.bookreader.data.entities

/**
 * 搜索书籍结果
 * 非持久化，仅用于搜索结果展示
 */
data class SearchBook(
    var name: String? = null,             // 书名
    var author: String? = null,           // 作者
    var bookUrl: String? = null,          // 详情URL
    var coverUrl: String? = null,         // 封面URL
    var intro: String? = null,            // 简介
    var kind: String? = null,             // 分类
    var wordCount: String? = null,        // 字数
    var lastChapter: String? = null,       // 最新章节
    var updateTime: String? = null,        // 更新时间
    var bookSource: String? = null        // 来源书源
)
