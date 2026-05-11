package com.yuyutian.bookreader.model.rule

/**
 * JSONPath 解析器
 *
 * 参照 Legado 的 AnalyzeByJSonPath 实现
 * 使用 JSONPath-Plus 或 jsonpath-plus
 */
class AnalyzeByJSonPath {

    /**
     * 获取字符串列表
     * @param rule JSONPath 规则
     * @param content JSON 内容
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
     * @param rule JSONPath 规则
     * @param content JSON 内容
     */
    fun getElements(rule: String, content: String): List<Any> {
        if (rule.isBlank()) return emptyList()

        // 移除 @Json: 前缀
        val jsonPath = rule.removePrefix("@Json:")

        return queryJsonPath(jsonPath, content)
    }

    /**
     * JSONPath 查询
     */
    protected open fun queryJsonPath(jsonPath: String, content: String): List<Any> {
        return emptyList()
    }

    /**
     * 从元素获取字符串
     */
    protected open fun getStringFromElement(element: Any): String? {
        return when (element) {
            is String -> element
            is Number -> element.toString()
            is Boolean -> element.toString()
            is Map<*, *> -> element.toString()
            is List<*> -> element.toString()
            null -> null
            else -> element.toString()
        }
    }

    companion object {
        // JSONPath 特征前缀
        // $.store.book[*].author  标准格式
        // $[0].name              数组索引
        // $..name                递归下降

        /**
         * 检测是否为 JSONPath
         */
        fun isJsonPath(rule: String): Boolean {
            return rule.startsWith("$. ") ||
                    rule.startsWith("$[") ||
                    rule.startsWith("@Json:")
        }
    }
}
