package com.yuyutian.bookreader.data.entities.rule

/**
 * 探索规则
 * 用于发现页面
 */
data class ExploreRule(
    var exploreKind: List<ExploreKind> = emptyList()
)

data class ExploreKind(
    var title: String? = null,             // 标题
    var url: String? = null,               // URL
    var style: String? = null              // 样式
)
