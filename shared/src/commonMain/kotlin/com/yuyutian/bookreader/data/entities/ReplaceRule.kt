package com.yuyutian.bookreader.data.entities

/**
 * 替换规则
 * 用于正文内容净化
 */
data class ReplaceRule(
    val id: Long = 0,
    var name: String = "",                 // 规则名称
    var pattern: String = "",               // 正则模式
    var replacement: String = "",           // 替换文本
    var scope: Int = 0,                    // 范围: 0正文/1书名/2作者
    var enabled: Boolean = true            // 启用状态
) {
    companion object {
        const val SCOPE_CONTENT = 0
        const val SCOPE_BOOK_NAME = 1
        const val SCOPE_AUTHOR = 2
    }
}
