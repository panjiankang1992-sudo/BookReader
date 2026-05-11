package com.yuyutian.bookreader.model.rule

/**
 * 规则切分器
 *
 * 参照 Legado 的 RuleAnalyzer 实现
 * 使用标记-切片算法 (Mark-and-Slice) 而非正则匹配
 *
 * 功能：
 * - 按分隔符切分规则字符串
 * - 处理平衡括号 [], ()
 * - 处理引号内转义
 * - 支持 &&, ||, %% 三种连接符
 */
class RuleAnalyzer(private var source: String) {

    private var index: Int = 0
    private val elements = arrayListOf<String>()
    private var startX: Int = 0
    private var elementsType: String? = null

    /**
     * 首段匹配 - 用于首次切分规则
     * @param split 分隔符数组
     */
    fun splitRule(vararg split: String): ArrayList<String> {
        if (source.isEmpty()) {
            return arrayListOf()
        }

        index = 0
        startX = 0
        elements.clear()

        if (split.size == 1) {
            elementsType = split[0]
            return splitRule()
        }

        // 多分隔符，查找首个匹配
        while (index < source.length) {
            val result = consumeToAny(*split)
            when {
                result == -1 -> {
                    // 无更多分隔符
                    if (startX < source.length) {
                        elements.add(source.substring(startX))
                    }
                    break
                }
                result == startX -> {
                    // 分隔符在起点
                    if (elements.isNotEmpty() || source.isNotEmpty()) {
                        elements.add("")
                    }
                }
                else -> {
                    elements.add(source.substring(startX, result))
                }
            }
            startX = result + 1
        }

        return elements
    }

    /**
     * 二段匹配 - 当 elementsType 已设置时快速查找
     */
    private fun splitRule(): ArrayList<String> {
        val split = elementsType ?: return elements

        while (index < source.length) {
            // 跳过空白
            while (index < source.length && source[index].isWhitespace()) {
                index++
            }

            if (index >= source.length) break

            // 检查平衡括号
            when (source[index]) {
                '[' -> {
                    val balancedIndex = chompBalanced('[', ']')
                    if (balancedIndex > 0) {
                        index = balancedIndex + 1
                        continue
                    }
                }
                '(' -> {
                    val balancedIndex = chompBalanced('(', ')')
                    if (balancedIndex > 0) {
                        index = balancedIndex + 1
                        continue
                    }
                }
            }

            val result = source.indexOf(split, index)
            if (result == -1) {
                // 无更多分隔符
                val remaining = source.substring(index).trim()
                if (remaining.isNotEmpty()) {
                    elements.add(remaining)
                }
                break
            }

            // 检查分隔符是否在引号内
            if (isInsideQuotes(result)) {
                index = result + split.length
                continue
            }

            val element = source.substring(index, result).trim()
            if (element.isNotEmpty()) {
                elements.add(element)
            }
            index = result + split.length
        }

        return elements
    }

    /**
     * 查找首个匹配的分隔符位置
     */
    private fun consumeToAny(vararg splits: String): Int {
        var minIndex = -1
        for (split in splits) {
            val indexOf = source.indexOf(split, startX)
            if (indexOf != -1 && (minIndex == -1 || indexOf < minIndex)) {
                minIndex = indexOf
            }
        }
        return minIndex
    }

    /**
     * 验证平衡括号
     * @return 闭合括号位置，-1 表示未找到
     */
    private fun chompBalanced(open: Char, close: Char): Int {
        var depth = 0
        var inQuote: Char? = null
        var i = index

        while (i < source.length) {
            val c = source[i]

            when {
                // 处理引号
                c == '\'' || c == '"' -> {
                    if (inQuote == null) {
                        inQuote = c
                    } else if (inQuote == c) {
                        inQuote = null
                    }
                }
                // 引号内不处理括号
                inQuote != null -> {}
                // 开括号
                c == open -> depth++
                // 闭括号
                c == close -> {
                    depth--
                    if (depth == 0) {
                        return i
                    }
                }
            }
            i++
        }
        return -1
    }

    /**
     * 检查位置是否在引号内
     */
    private fun isInsideQuotes(pos: Int): Boolean {
        var inQuote = false
        var quoteChar: Char? = null

        for (i in 0 until pos) {
            val c = source[i]
            when {
                c == '\'' || c == '"' -> {
                    if (inQuote && source[i] == quoteChar) {
                        inQuote = false
                        quoteChar = null
                    } else if (!inQuote) {
                        inQuote = true
                        quoteChar = source[i]
                    }
                }
            }
        }
        return inQuote
    }

    /**
     * 提取平衡的代码块
     */
    fun chompCodeBalanced(open: String, close: String): String {
        if (source.isEmpty()) return ""

        var depth = 0
        var inQuote: Char? = null
        var i = index

        while (i < source.length) {
            val c = source[i]

            when {
                c == '\'' || c == '"' -> {
                    if (inQuote == null) {
                        inQuote = c
                    } else if (inQuote == c) {
                        inQuote = null
                    }
                }
                inQuote != null -> {}
                source.startsWith(open, i) -> {
                    depth++
                    i += open.length - 1
                }
                source.startsWith(close, i) -> {
                    depth--
                    if (depth == 0) {
                        val result = source.substring(index, i)
                        index = i + close.length
                        return result
                    }
                    i += close.length - 1
                }
            }
            i++
        }

        // 未找到闭合，返回剩余内容
        val result = source.substring(index)
        index = source.length
        return result
    }

    companion object {
        const val AND = "&&"   // 串联：前一步输出→后一步输入
        const val OR = "||"   // 并联：同一数据源多规则
        const val ALT = "%%"  // 交替：任一非空即返回

        /**
         * 快捷方法：按 && 切分
         */
        fun splitAnd(source: String): List<String> {
            return RuleAnalyzer(source).splitRule(AND)
        }

        /**
         * 快捷方法：按 || 切分
         */
        fun splitOr(source: String): List<String> {
            return RuleAnalyzer(source).splitRule(OR)
        }

        /**
         * 快捷方法：按 %% 切分
         */
        fun splitAlt(source: String): List<String> {
            return RuleAnalyzer(source).splitRule(ALT)
        }
    }
}
