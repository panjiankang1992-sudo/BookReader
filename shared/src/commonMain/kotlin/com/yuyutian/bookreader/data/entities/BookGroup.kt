package com.yuyutian.bookreader.data.entities

/**
 * 书籍分组
 */
data class BookGroup(
    val groupId: Int,                     // 分组ID
    var groupName: String = "",            // 分组名称
    var groupOrder: Int = 0,               // 排序
    var groupType: Int = 0                // 分组类型
) {
    companion object {
        const val GROUP_ALL = 0           // 全部
        const val GROUP_LOCAL = -1        // 本地
        const val GROUP_RECENT = -2       // 最近
        const val GROUP_DURING = -3       // 阅读中
    }
}
