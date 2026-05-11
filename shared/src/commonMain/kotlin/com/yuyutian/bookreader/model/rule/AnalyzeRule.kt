package com.yuyutian.bookreader.model.rule

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookSource
import com.yuyutian.bookreader.data.entities.BookChapter

/**
 * 规则执行器
 *
 * 参照 Legado 的 AnalyzeRule 实现
 * 是规则引擎的总入口，负责规则编排和解析器分发
 *
 * 调用链:
 * getString(rule) / getElements(rule)
 *   → splitSourceRuleCacheString() 解析规则
 *   → for SourceRule: makeUpRule() + dispatch by Mode
 *   → evalJS / AnalyzeByXPath / AnalyzeByJSonPath / AnalyzeByJSoup / AnalyzeByRegex
 */
class AnalyzeRule(
    private val ruleData: RuleData,
    private val source: BookSource? = null,
    private val book: Book? = null,
    private val chapter: BookChapter? = null
) {

    // 内容提供者接口
    interface ContentProvider {
        fun getContent(): String
        fun getBaseUrl(): String
    }

    private var contentProvider: ContentProvider? = null

    // JS 引擎桥接
    private val jsBridge: JSBridge? = null

    // 解析器缓存
    private val jsoupParser by lazy { AnalyzeByJSoup() }
    private val xpathParser by lazy { AnalyzeByXPath() }
    private val jsonPathParser by lazy { AnalyzeByJSonPath() }
    private val regexParser by lazy { AnalyzeByRegex() }

    /**
     * 设置内容
     */
    fun setContent(content: String, baseUrl: String = "") {
        ruleData.content = content
        ruleData.baseUrl = baseUrl
    }

    /**
     * 设置内容提供者
     */
    fun setContentProvider(provider: ContentProvider) {
        contentProvider = provider
    }

    /**
     * 获取字符串结果
     * @param rule 规则字符串
     */
    fun getString(rule: String?): String? {
        if (rule.isNullOrBlank()) return null

        val rules = splitSourceRuleCacheString(rule)
        for (sourceRule in rules) {
            val result = getString(sourceRule)
            if (!result.isNullOrBlank()) {
                return result
            }
        }
        return null
    }

    /**
     * 获取字符串列表
     * @param rule 规则字符串
     */
    fun getStringList(rule: String?): List<String> {
        if (rule.isNullOrBlank()) return emptyList()

        val result = arrayListOf<String>()
        val rules = splitSourceRuleCacheString(rule)

        for (sourceRule in rules) {
            val values = getStringListBySourceRule(sourceRule)
            result.addAll(values)
        }

        return result.distinct()
    }

    /**
     * 获取元素列表
     * @param rule 规则字符串
     */
    fun getElements(rule: String?): List<Any> {
        if (rule.isNullOrBlank()) return emptyList()

        val result = arrayListOf<Any>()
        val rules = splitSourceRuleCacheString(rule)

        for (sourceRule in rules) {
            val elements = getElementsBySourceRule(sourceRule)
            result.addAll(elements)
        }

        return result
    }

    /**
     * 获取元素属性
     * @param rule 规则字符串
     * @param attr 属性名
     */
    fun getString(rule: String?, attr: String): String? {
        if (rule.isNullOrBlank()) return null

        val elementRule = RuleAnalyzer.splitAnd(rule)
        if (elementRule.isEmpty()) return null

        val elements = getElements(elementRule.first())
        if (elements.isEmpty()) return null

        // 获取属性
        val element = elements.first()
        return getStringByElement(element, attr)
    }

    /**
     * 获取字符串列表 (内部)
     */
    private fun getStringListBySourceRule(sourceRule: SourceRule): List<String> {
        // 处理 @put: 变量
        sourceRule.putMap.forEach { (key, value) ->
            ruleData.put(key, value)
        }

        // 规则求值
        val evaluatedRule = makeUpRule(sourceRule.rule)

        return when (sourceRule.mode) {
            Mode.Js -> {
                // JS 模式需要特殊处理
                val result = evalJS(evaluatedRule)
                if (result is String) listOf(result) else emptyList()
            }
            Mode.Json -> {
                jsonPathParser.getStringList(evaluatedRule, ruleData.content)
            }
            Mode.XPath -> {
                xpathParser.getStringList(evaluatedRule, ruleData.content)
            }
            Mode.Regex -> {
                regexParser.getStringList(evaluatedRule, ruleData.content)
            }
            Mode.Default -> {
                jsoupParser.getStringList(evaluatedRule, ruleData.content, ruleData.baseUrl)
            }
        }.mapNotNull { value ->
            // 后置正则替换
            val replaced = replaceRegex(value, sourceRule)
            // HTML 实体解码
            unescapeHtml4(replaced)
        }
    }

    /**
     * 获取元素列表 (内部)
     */
    private fun getElementsBySourceRule(sourceRule: SourceRule): List<Any> {
        // 处理 @put: 变量
        sourceRule.putMap.forEach { (key, value) ->
            ruleData.put(key, value)
        }

        // 规则求值
        val evaluatedRule = makeUpRule(sourceRule.rule)

        return when (sourceRule.mode) {
            Mode.Js -> {
                // JS 模式返回空列表（JS 通常返回字符串）
                emptyList()
            }
            Mode.Json -> {
                jsonPathParser.getElements(evaluatedRule, ruleData.content)
            }
            Mode.XPath -> {
                xpathParser.getElements(evaluatedRule, ruleData.content)
            }
            Mode.Regex -> {
                regexParser.getElements(evaluatedRule, ruleData.content)
            }
            Mode.Default -> {
                jsoupParser.getElements(evaluatedRule, ruleData.content, ruleData.baseUrl)
            }
        }
    }

    /**
     * 获取字符串 (SourceRule)
     */
    private fun getString(sourceRule: SourceRule): String? {
        val values = getStringListBySourceRule(sourceRule)
        return values.firstOrNull()
    }

    /**
     * 获取元素属性
     */
    private fun getStringByElement(element: Any, attr: String): String? {
        return when (element) {
            is String -> element
            is Map<*, *> -> element[attr]?.toString()
            else -> null
        }
    }

    /**
     * 切分规则字符串为 SourceRule 数组
     */
    private fun splitSourceRuleCacheString(ruleStr: String): List<SourceRule> {
        // 先按 && 切分（串联）
        val andRules = RuleAnalyzer.splitAnd(ruleStr)

        return andRules.flatMap { andRule ->
            // 再按 || 切分（并联）
            RuleAnalyzer.splitOr(andRule).map { orRule ->
                // 解析 SourceRule
                parseSourceRule(orRule)
            }
        }
    }

    /**
     * 解析单条 SourceRule
     */
    private fun parseSourceRule(ruleStr: String): SourceRule {
        var rule = ruleStr.trim()

        // 检测并处理 @put: 变量
        val putMap = if (rule.startsWith("@put:")) {
            val putData = ruleData.parsePutRule(rule)
            rule = "" // @put: 规则不返回内容
            putData
        } else {
            emptyMap()
        }

        // 检测模式
        val mode = detectMode(rule)

        // 处理后置正则替换 ##regex##replacement##[1]
        var replaceRegex: String? = null
        var replacement: String? = null
        var replaceFirst = false

        if (rule.contains("##")) {
            val regexResult = parseReplaceRegex(rule)
            if (regexResult != null) {
                replaceRegex = regexResult.first
                replacement = regexResult.second
                replaceFirst = rule.endsWith("1")
                rule = rule.substringBefore("##")
            }
        }

        // 移除模式前缀
        rule = removeModePrefix(rule, mode)

        return SourceRule(
            rule = rule,
            mode = mode,
            replaceRegex = replaceRegex,
            replacement = replacement,
            replaceFirst = replaceFirst,
            putMap = putMap
        )
    }

    /**
     * 解析后置正则替换
     */
    private fun parseReplaceRegex(rule: String): Pair<String, String>? {
        val parts = rule.split("##")
        if (parts.size < 3) return null

        return Pair(parts[0], parts[1])
    }

    /**
     * 规则内部求值
     * 处理 {{js}}, @get:{key}, $数字 等
     */
    private fun makeUpRule(rule: String): String {
        var result = rule

        // 处理 @get:{key} - 获取变量
        val getRegex = """@get:\{([^}]+)\}""".toRegex()
        getRegex.findAll(result).forEach { match ->
            val key = match.groupValues[1]
            val value = ruleData.get(key) ?: ""
            result = result.replace(match.value, value)
        }

        // 处理 {{js_code}} - JS 求值
        val jsRegex = """\{\{([^}]+)\}\}""".toRegex()
        jsRegex.findAll(result).forEach { match ->
            val jsCode = match.groupValues[1]
            val jsResult = evalJS(jsCode)
            if (jsResult is String) {
                result = result.replace(match.value, jsResult)
            }
        }

        // 处理 $数字 - 正则分组引用（需要在 getStringList 层面处理）

        return result
    }

    /**
     * JS 引擎求值
     */
    private fun evalJS(jsCode: String): Any? {
        // TODO: 调用 JS 引擎桥接
        return null
    }

    /**
     * 后置正则替换
     */
    private fun replaceRegex(value: String, sourceRule: SourceRule): String {
        val regex = sourceRule.replaceRegex ?: return value
        val replacement = sourceRule.replacement ?: return value

        return try {
            if (sourceRule.replaceFirst) {
                value.replaceFirst(regex.toRegex(), replacement)
            } else {
                value.replace(regex.toRegex(), replacement)
            }
        } catch (e: Exception) {
            value
        }
    }

    /**
     * HTML 实体解码
     */
    private fun unescapeHtml4(text: String): String {
        return text
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&#x27;", "'")
    }

    /**
     * 检测模式
     */
    private fun detectMode(rule: String): Mode {
        val trimmed = rule.trim()
        return when {
            trimmed.startsWith("@XPath:") || trimmed.startsWith("/") -> Mode.XPath
            trimmed.startsWith("@Json:") || trimmed.startsWith("$. ") || trimmed.startsWith("$[") -> Mode.Json
            trimmed.startsWith("@CSS:") || trimmed.startsWith("@@") -> Mode.Default
            trimmed.contains("##") -> Mode.Regex
            trimmed.startsWith("<js>") -> Mode.Js
            else -> Mode.Default
        }
    }

    /**
     * 移除模式前缀
     */
    private fun removeModePrefix(rule: String, mode: Mode): String {
        return when (mode) {
            Mode.XPath -> rule.removePrefix("@XPath:")
            Mode.Json -> rule.removePrefix("@Json:")
            Mode.Js -> rule.removePrefix("<js>").removeSuffix("</js>")
            else -> rule
        }.trim()
    }
}

/**
 * JS 引擎桥接接口
 */
expect class JSBridge() {
    fun eval(script: String, bindings: Map<String, Any?>): Any?
}
