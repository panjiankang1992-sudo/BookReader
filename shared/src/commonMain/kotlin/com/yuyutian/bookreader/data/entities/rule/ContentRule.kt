package com.yuyutian.bookreader.data.entities.rule

/**
 * 正文规则
 * 用于解析章节正文内容
 */
data class ContentRule(
    var content: String? = null,            // 正文内容
    var title: String? = null,             // 标题
    var nextContentUrl: String? = null,     // 下一章URL
    var webJs: String? = null,             // Web JS
    var sourceRegex: String? = null,        // 源正则
    var replaceRegex: String? = null,       // 替换正则
    var imageStyle: String? = null,         // 图片样式
    var imageDecode: String? = null,        // 图片解密JS
    var payAction: String? = null           // 购买操作
)
