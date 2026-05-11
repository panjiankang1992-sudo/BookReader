package com.yuyutian.bookreader.data.entities

/**
 * 章节实体
 * 对应 Legado 的 BookChapter 实体
 */
data class BookChapter(
    // 核心字段
    var url: String = "",                   // 章节URL (Primary Key)
    var title: String = "",                 // 章节标题
    var isVolume: Boolean = false,         // 是否为卷名
    var baseUrl: String = "",              // 相对URL解析基础
    var bookUrl: String = "",               // 所属书籍URL
    var index: Int = 0,                     // 章节顺序号

    // 状态字段
    var isVip: Boolean = false,            // VIP状态
    var isPay: Boolean = false,             // 购买状态
    var resourceUrl: String? = null,        // 音频URL(有声书)
    var tag: String? = null,               // 更新时间或附加信息
    var wordCount: String? = null,         // 字数

    // EPUB专用
    var start: Long? = null,                // 章节起始位置
    var end: Long? = null,                 // 章节结束位置
    var startFragmentId: String? = null,   // 当前章节fragment ID
    var endFragmentId: String? = null,     // 下一章节fragment ID

    // 动态字段
    var variable: String? = null,           // JSON序列化的变量Map

    // 缓存内容 (非持久化字段)
    var content: String? = null
)
