package com.yuyutian.bookreader.model.rule

/**
 * CSS 选择器解析器
 *
 * 参照 Legado 的 AnalyzeByJSoup 实现
 * Android 使用 Jsoup，HarmonyOS 使用 cheerio+htmlparser2
 */
class AnalyzeByJSoup {

    /**
     * 获取字符串列表
     * @param rule CSS 选择器规则
     * @param content HTML 内容
     * @param baseUrl 基础 URL
     */
    fun getStringList(rule: String, content: String, baseUrl: String = ""): List<String> {
        if (rule.isBlank()) return emptyList()

        val elements = getElementsInternal(rule, content, baseUrl)
        return elements.mapNotNull { element ->
            getStringFromElement(element)
        }
    }

    /**
     * 获取元素列表
     * @param rule CSS 选择器规则
     * @param content HTML 内容
     * @param baseUrl 基础 URL
     */
    fun getElements(rule: String, content: String, baseUrl: String = ""): List<Any> {
        if (rule.isBlank()) return emptyList()
        return getElementsInternal(rule, content, baseUrl)
    }

    /**
     * 内部实现：获取元素
     */
    private fun getElementsInternal(rule: String, content: String, baseUrl: String): List<Any> {
        // 解析 HTML
        val document = parseHtml(content)

        // 按规则获取
        return when {
            rule.startsWith("@CSS:") || rule.startsWith("@@") -> {
                val selector = rule.removePrefix("@CSS:").removePrefix("@@")
                queryCssSelector(document, selector)
            }
            else -> {
                queryCssSelector(document, rule)
            }
        }
    }

    /**
     * CSS 选择器查询
     * 由平台特定实现提供
     */
    protected open fun queryCssSelector(element: Any, selector: String): List<Any> {
        return emptyList()
    }

    /**
     * 从元素获取文本
     */
    protected open fun getStringFromElement(element: Any): String? {
        return element.toString()
    }

    /**
     * 获取元素属性
     */
    protected open fun getAttributeFromElement(element: Any, attr: String): String? {
        return null
    }

    /**
     * 解析 HTML
     * 由平台特定实现
     */
    protected open fun parseHtml(content: String): Any {
        return content
    }

    /**
     * 获取绝对 URL
     */
    protected open fun getAbsoluteUrl(baseUrl: String, relativeUrl: String): String {
        if (relativeUrl.startsWith("http://") || relativeUrl.startsWith("https://")) {
            return relativeUrl
        }
        if (relativeUrl.startsWith("//")) {
            return "https:$relativeUrl"
        }
        if (relativeUrl.startsWith("/")) {
            val base = if (baseUrl.endsWith("/")) baseUrl.dropLast(1) else baseUrl
            return "$base$relativeUrl"
        }
        val base = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return "$base$relativeUrl"
    }

    companion object {
        // 属性选择器前缀
        private val ATTR_REGEX = """@(\w+)""".toRegex()

        /**
         * 解析属性选择器
         * 格式: tag@attr 或 tag@text 或 tag@href
         */
        fun parseAttributeSelector(rule: String): Pair<String, String> {
            val match = ATTR_REGEX.find(rule)
            if (match != null) {
                val tag = rule.substring(0, match.range.first)
                val attr = match.groupValues[1]
                return Pair(tag, attr)
            }
            return Pair(rule, "text")
        }
    }
}
