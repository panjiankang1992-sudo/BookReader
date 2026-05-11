package com.yuyutian.bookreader.data.entities.rule

/**
 * 搜索规则
 * 用于解析搜索结果
 */
data class SearchRule(
    var bookList: String? = null,           // 书籍列表CSS/XPath
    var name: String? = null,              // 书名
    var author: String? = null,             // 作者
    var intro: String? = null,              // 简介
    var kind: String? = null,               // 分类
    var lastChapter: String? = null,        // 最新章节
    var updateTime: String? = null,         // 更新时间
    var bookUrl: String? = null,            // 书籍URL
    var coverUrl: String? = null,           // 封面URL
    var wordCount: String? = null,          // 字数
    var checkKeyWord: String? = null        // 检查关键词
)
