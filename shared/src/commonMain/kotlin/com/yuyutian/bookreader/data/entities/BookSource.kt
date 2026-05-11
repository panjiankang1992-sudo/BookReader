package com.yuyutian.bookreader.data.entities

/**
 * 书源实体
 * 对应 Legado 的 BookSource 实体
 */
data class BookSource(
    val bookSourceUrl: String,             // 书源URL (Primary Key)

    // 基本信息
    var bookSourceName: String = "",        // 书源名称
    var bookSourceGroup: String? = null,   // 分组
    var bookSourceType: Int = 0,           // 类型: 0文本/1音频/2图片/3文件

    // URL匹配
    var bookUrlPattern: String? = null,    // 书籍URL正则

    // 排序与状态
    var customOrder: Int = 0,              // 自定义排序
    var enabled: Boolean = true,            // 启用状态
    var enabledExplore: Boolean = true,     // 启用发现

    // JS库
    var jsLib: String? = null,             // JS库

    // Cookie
    var enabledCookieJar: Boolean? = true, // 启用Cookie罐

    // 并发限制
    var concurrentRate: String? = null,     // 并发率限制

    // 请求头
    var header: String? = null,            // 请求头 (JSON)

    // 登录
    var loginUrl: String? = null,          // 登录URL
    var loginUi: String? = null,           // 登录UI
    var loginCheckJs: String? = null,     // 登录检查JS

    // 封面解码
    var coverDecodeJs: String? = null,     // 封面解密JS

    // 注释
    var bookSourceComment: String? = null, // 书源备注
    var variableComment: String? = null,   // 变量备注

    // 状态
    var lastUpdateTime: Long = 0,         // 最后更新时间
    var respondTime: Long = 180000L,      // 响应时间
    var weight: Int = 0,                  // 权重

    // URL
    var exploreUrl: String? = null,        // 发现URL
    var searchUrl: String? = null,         // 搜索URL

    // 规则 (存储为JSON字符串)
    var ruleSearch: String? = null,        // 搜索规则
    var ruleBookInfo: String? = null,      // 详情规则
    var ruleToc: String? = null,           // 目录规则
    var ruleContent: String? = null        // 正文规则
) {
    companion object {
        const val TYPE_TEXT = 0
        const val TYPE_AUDIO = 1
        const val TYPE_IMAGE = 2
        const val TYPE_FILE = 3
    }
}
