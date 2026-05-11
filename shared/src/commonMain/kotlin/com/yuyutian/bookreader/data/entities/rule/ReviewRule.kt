package com.yuyutian.bookreader.data.entities.rule

/**
 * 评论规则
 * 用于解析段评
 */
data class ReviewRule(
    var reviewCount: String? = null,       // 评论数
    var reviewUrl: String? = null,         // 评论URL
    var reviewList: String? = null,        // 评论列表
    var reviewContent: String? = null,      // 评论内容
    var reviewTime: String? = null,        // 评论时间
    var reviewAuthor: String? = null       // 评论作者
)
