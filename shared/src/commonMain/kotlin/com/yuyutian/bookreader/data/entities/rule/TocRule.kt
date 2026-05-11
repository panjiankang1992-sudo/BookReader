package com.yuyutian.bookreader.data.entities.rule

/**
 * 目录规则
 * 用于解析书籍目录
 */
data class TocRule(
    var chapterList: String? = null,        // 章节列表
    var chapterName: String? = null,        // 章节名
    var chapterUrl: String? = null,         // 章节URL
    var isVolume: String? = null,           // 是否卷名
    var volumeName: String? = null,         // 卷名
    var chapterSize: String? = null,        // 章节数
    var nextTocUrl: String? = null,        // 下一页URL
    var preChapterUrl: String? = null,      // 上一章URL
    var nextChapterUrl: String? = null      // 下一章URL
)
