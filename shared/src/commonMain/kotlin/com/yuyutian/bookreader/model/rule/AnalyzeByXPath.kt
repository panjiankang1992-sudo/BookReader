package com.yuyutian.bookreader.model.rule

/**
 * XPath 解析器
 *
 * 参照 Legado 的 AnalyzeByXPath 实现
 * Android 使用 JXNode，HarmonyOS 使用 xpath-ts
 */
class AnalyzeByXPath {

    /**
     * 获取字符串列表
     * @param rule XPath 规则
     * @param content XML/HTML 内容
     */
    fun getStringList(rule: String, content: String): List<String> {
        if (rule.isBlank()) return emptyList()

        val elements = getElements(rule, content)
        return elements.mapNotNull { element ->
            getStringFromElement(element)
        }
    }

    /**
     * 获取元素列表
     * @param rule XPath 规则
     * @param content XML/HTML 内容
     */
    fun getElements(rule: String, content: String): List<Any> {
        if (rule.isBlank()) return emptyList()

        // 移除 @XPath: 前缀
        val xpath = rule.removePrefix("@XPath:")

        return queryXPath(xpath, content)
    }

    /**
     * XPath 查询
     * 由平台特定实现提供
     */
    protected open fun queryXPath(xpath: String, content: String): List<Any> {
        return emptyList()
    }

    /**
     * 从元素获取文本
     */
    protected open fun getStringFromElement(element: Any): String? {
        return element.toString()
    }

    companion object {
        // 支持的 XPath 核心方法
        // - /book/chapter 绝对路径
        // - //chapter 相对路径
        // - @href 属性
        // - [1] 位置索引
        // - contains(text(), 'xxx') 文本包含
        // - starts-with(@class, 'xxx') 属性前缀

        /**
         * 验证 XPath 表达式
         */
        fun isValidXPath(xpath: String): Boolean {
            return xpath.contains("/") || xpath.startsWith("//")
        }
    }
}
