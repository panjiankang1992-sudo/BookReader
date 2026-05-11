package com.yuyutian.bookreader.data.entities

/**
 * 书籍实体
 * 对应 Legado 的 Book 实体
 */
data class Book(
    // 标识字段
    val bookUrl: String,                    // 详情页URL或本地路径 (Primary Key)
    var tocUrl: String? = null,             // 目录页URL
    var origin: String? = null,             // 书源URL
    var originName: String? = null,         // 书源名称

    // 基本信息
    var name: String? = null,               // 书名
    var author: String? = null,             // 作者
    var kind: String? = null,               // 分类
    var customTag: String? = null,          // 自定义标签
    var coverUrl: String? = null,           // 封面URL
    var customCoverUrl: String? = null,     // 自定义封面
    var intro: String? = null,              // 简介
    var customIntro: String? = null,        // 自定义简介
    var charset: String? = null,           // 字符集(本地书)
    var type: Int = 0,                     // 书籍类型: 0文本/1音频/2图片/3文件
    var wordCount: String? = null,          // 字数

    // 阅读进度
    var durChapterIndex: Int = 0,           // 当前章节索引
    var durChapterPos: Int = 0,             // 当前阅读位置
    var durChapterTime: Long = 0,           // 最近阅读时间
    var totalChapterNum: Int = 0,           // 总章节数
    var durChapterTitle: String? = null,    // 当前章节标题
    var latestChapterTitle: String? = null, // 最新章节标题
    var latestChapterTime: Long? = null,    // 最新章节时间

    // 组织管理
    var group: Int = 0,                    // 分组索引
    var order: Long = 0,                    // 手动排序
    var originOrder: Long = 0,             // 书源排序
    var canUpdate: Boolean = true,         // 允许刷新

    // 设置
    var readConfig: String? = null,         // 阅读配置(JSON)
    var variable: String? = null,           // 自定义变量
    var syncTime: Long = 0                  // 同步时间
) {
    companion object {
        const val TYPE_TEXT = 0
        const val TYPE_AUDIO = 1
        const val TYPE_IMAGE = 2
        const val TYPE_FILE = 3
    }
}
