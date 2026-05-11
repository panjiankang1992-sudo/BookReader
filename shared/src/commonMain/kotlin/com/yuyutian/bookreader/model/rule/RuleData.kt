package com.yuyutian.bookreader.model.rule

/**
 * 规则解析模式枚举
 *
 * 决定如何解析规则字符串
 */
enum class Mode {
    Default,  // CSS选择器 (Jsoup/cheerio)
    XPath,    // XPath (JXNode/xpath-ts)
    Json,     // JSONPath
    Regex,    // 正则
    Js        // JavaScript
}

/**
 * 规则数据容器
 * 包含规则解析所需的所有运行时数据
 */
class RuleData {
    // 变量存储 (用于 @get:{key} 和 @put:{JSON})
    val variables = mutableMapOf<String, String>()

    // 内容
    var content: String = ""
    var baseUrl: String = ""

    // 来源
    var sourceUrl: String? = null
    var bookUrl: String? = null
    var chapterUrl: String? = null
    var chapterTitle: String? = null
    var nextChapterUrl: String? = null

    /**
     * 存储变量
     */
    fun put(key: String, value: String) {
        variables[key] = value
    }

    /**
     * 获取变量
     */
    fun get(key: String): String? {
        return variables[key]
    }

    /**
     * 清空变量
     */
    fun clearVariables() {
        variables.clear()
    }

    /**
     * 从 @put:{JSON} 解析变量
     * 格式: @put:{"key": "value"}
     */
    fun parsePutRule(putStr: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val json = putStr.removePrefix("@put:")

        // 简单 JSON 解析 (不依赖外部库)
        // 匹配 "key": "value" 或 "key": value
        val regex = """"([^"]+)":\s*"?([^",}]+)"?""".toRegex()
        regex.findAll(json).forEach { match ->
            result[match.groupValues[1]] = match.groupValues[2]
        }

        return result
    }
}

/**
 * 单条规则对象
 * 包含规则的原始字符串、解析模式和替换规则
 */
data class SourceRule(
    val rule: String,           // 原始规则字符串
    val mode: Mode,            // 解析模式
    val begin: Int = 0,        // 起始位置
    val end: Int = 0,          // 结束位置
    val replaceRegex: String? = null,  // 后置正则替换 - 正则
    val replacement: String? = null,    // 后置正则替换 - 替换内容
    val replaceFirst: Boolean = false,  // 后置正则替换 - 仅替换首个
    val putMap: Map<String, String> = emptyMap()  // @put: 变量暂存
) {
    companion object {
        /**
         * 从规则字符串解析 SourceRule
         * 自动检测模式前缀
         */
        fun parse(ruleStr: String): SourceRule {
            var rule = ruleStr.trim()
            val mode = detectMode(rule)

            // 移除模式前缀
            rule = removeModePrefix(rule, mode)

            return SourceRule(
                rule = rule,
                mode = mode
            )
        }

        /**
         * 检测解析模式
         */
        private fun detectMode(rule: String): Mode {
            return when {
                rule.startsWith("@XPath:") || rule.startsWith("/") -> Mode.XPath
                rule.startsWith("@Json:") || rule.startsWith("$. ") || rule.startsWith("$[") -> Mode.Json
                rule.startsWith("@CSS:") || rule.startsWith("@@") -> Mode.Default
                rule.contains("##") && rule.contains("##") -> Mode.Regex
                rule.startsWith("<js>") || rule.endsWith("</js>") -> Mode.Js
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
                Mode.Default -> rule.removePrefix("@CSS:").removePrefix("@@")
                Mode.Js -> rule.removePrefix("<js>").removeSuffix("</js>")
                else -> rule
            }
        }
    }
}

/**
 * 解析结果包装
 */
sealed class ParseResult {
    data class StringResult(val value: String) : ParseResult()
    data class ListResult(val values: List<String>) : ParseResult()
    data class ElementResult(val elements: List<Any>) : ParseResult()
    data class ErrorResult(val message: String) : ParseResult()
}
