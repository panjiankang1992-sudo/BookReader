package com.yuyutian.bookreader.model.rule

/**
 * 正则解析器
 *
 * 参照 Legado 的 AnalyzeByRegex 实现
 * 使用原生 RegExp
 */
class AnalyzeByRegex {

    /**
     * 获取字符串列表
     * @param rule 正则表达式规则
     * @param content 原始内容
     */
    fun getStringList(rule: String, content: String): List<String> {
        if (rule.isBlank()) return emptyList()

        // 提取正则和分组
        val regexResult = parseRegexRule(rule)
        if (regexResult == null) return emptyList()

        val (regex, groupIndex) = regexResult

        return try {
            val pattern = regex.toRegex()
            val matches = pattern.findAll(content)

            if (groupIndex > 0) {
                // 返回特定分组
                matches.mapNotNull { match ->
                    match.groupValues.getOrNull(groupIndex)
                }.toList()
            } else {
                // 返回所有匹配
                matches.map { it.value }.toList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取匹配元素（正则不返回元素，只返回文本）
     */
    fun getElements(rule: String, content: String): List<Any> {
        return getStringList(rule, content)
    }

    /**
     * 解析正则规则
     * 格式: ##regex## 或 ##regex##1 (捕获分组1)
     */
    private fun parseRegexRule(rule: String): Pair<String, Int>? {
        // 移除 ## 前缀
        var regex = rule.trim()
        if (regex.startsWith("##")) {
            regex = regex.removePrefix("##")
        }

        // 查找最后一个 ##
        val lastIndex = regex.lastIndexOf("##")
        if (lastIndex > 0) {
            val regexPart = regex.substring(0, lastIndex)
            val suffix = regex.substring(lastIndex + 2)

            // 检查是否为数字（分组索引）
            val groupIndex = suffix.toIntOrNull() ?: 0
            return Pair(regexPart, groupIndex)
        }

        return Pair(regex, 0)
    }

    /**
     * 执行正则替换
     * @param content 原始内容
     * @param pattern 正则模式
     * @param replacement 替换文本
     * @param replaceFirst 仅替换首个
     */
    fun replace(
        content: String,
        pattern: String,
        replacement: String,
        replaceFirst: Boolean = false
    ): String {
        return try {
            val regex = pattern.toRegex()
            if (replaceFirst) {
                content.replaceFirst(regex, replacement)
            } else {
                content.replace(regex, replacement)
            }
        } catch (e: Exception) {
            content
        }
    }

    companion object {
        /**
         * 验证正则表达式是否有效
         */
        fun isValidRegex(pattern: String): Boolean {
            return try {
                pattern.toRegex()
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}
