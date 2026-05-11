package com.yuyutian.bookreader.model.local

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.charset.Charset

/**
 * TXT 文本解析器
 *
 * 参照 Legado 的 TextFile 实现
 * 功能：
 * - 编码检测
 * - BOM 处理
 * - 章节正则分割
 */
class TextFile(private val file: File) {

    /**
     * 解析 TXT 文件
     * @param charset 指定编码，为 null 时自动检测
     * @param chapterRule 章节分割正则
     */
    suspend fun parse(charset: String? = null, chapterRule: String? = null): TextBook {
        // 检测编码
        val detectedCharset = charset ?: detectCharset()
        val content = readContent(detectedCharset)

        // 移除 BOM
        val cleanContent = removeBom(content, detectedCharset)

        // 分割章节
        val chapters = if (chapterRule != null) {
            splitByChapter(cleanContent, chapterRule)
        } else {
            splitByDefault(cleanContent)
        }

        return TextBook(
            name = file.nameWithoutExtension,
            chapters = chapters,
            charset = detectedCharset
        )
    }

    /**
     * 检测文件编码
     */
    private fun detectCharset(): String {
        val bytes = file.readBytes()

        // 检测 BOM
        when {
            bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() -> {
                return "UTF-8"
            }
            bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() -> {
                return "UTF-16LE"
            }
            bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() -> {
                return "UTF-16BE"
            }
        }

        // 简单编码检测：尝试解析前几行
        val sample = String(bytes.sliceArray(0 until minOf(4096, bytes.size)), Charsets.ISO_8859_1)
        return if (sample.contains("�")) {
            "GBK"
        } else {
            "UTF-8"
        }
    }

    /**
     * 读取文件内容
     */
    private fun readContent(charset: String): String {
        return BufferedReader(InputStreamReader(FileInputStream(file), Charset.forName(charset))).use { reader ->
            reader.readText()
        }
    }

    /**
     * 移除 BOM
     */
    private fun removeBom(content: String, charset: String): String {
        return when (charset) {
            "UTF-8" -> content.removePrefix("\uFEFF")
            else -> content
        }
    }

    /**
     * 按规则分割章节
     */
    private fun splitByChapter(content: String, rule: String): List<TextChapter> {
        val chapters = mutableListOf<TextChapter>()
        val pattern = rule.toRegex(RegexOption.IGNORE_CASE)

        var lastIndex = 0
        val matches = pattern.findAll(content)

        for (match in matches) {
            val title = match.value.trim()
            val start = match.range.last + 1

            if (lastIndex < start) {
                val text = content.substring(lastIndex, start).trim()
                if (text.isNotBlank()) {
                    chapters.add(TextChapter(title = title, content = text))
                }
            }
            lastIndex = start
        }

        // 最后一章
        if (lastIndex < content.length) {
            val text = content.substring(lastIndex).trim()
            if (text.isNotBlank()) {
                chapters.add(TextChapter(title = "尾声", content = text))
            }
        }

        return chapters
    }

    /**
     * 默认分割（按空行或章节名模式）
     */
    private fun splitByDefault(content: String): List<TextChapter> {
        // 常见章节名模式
        val chapterPatterns = listOf(
            Regex("""第[一二三四五六七八九十百千零\d]+章\s*.+"""),
            Regex("""第[一二三四五六七八九十百千零\d]+节\s*.+"""),
            Regex("""第[一二三四五六七八九十百千零\d]+卷\s*.+"""),
            Regex("""chapter\s*\d+\s*.+""", RegexOption.IGNORE_CASE),
            Regex("""ch\s*\d+\s*.+""", RegexOption.IGNORE_CASE),
            Regex("""^\s*第[一二三四五六七八九十百千零\d]+章""", RegexOption.MULTILINE),
            Regex("""^\s*第[一二三四五六七八九十百千零\d]+节""", RegexOption.MULTILINE)
        )

        // 找到第一个匹配的模式
        for (pattern in chapterPatterns) {
            if (pattern.containsMatchIn(content)) {
                return splitByChapter(content, pattern.pattern)
            }
        }

        // 默认按固定长度分割
        return splitByLength(content)
    }

    /**
     * 按固定长度分割
     */
    private fun splitByLength(content: String, maxLength: Int = 50000): List<TextChapter> {
        val chapters = mutableListOf<TextChapter>()
        var index = 0
        var chapterIndex = 1

        while (index < content.length) {
            val end = minOf(index + maxLength, content.length)
            val text = content.substring(index, end)
            chapters.add(TextChapter(title = "第$chapterIndex 章", content = text))
            index = end
            chapterIndex++
        }

        return chapters
    }
}

/**
 * TXT 解析结果
 */
data class TextBook(
    val name: String,
    val chapters: List<TextChapter>,
    val charset: String
)

/**
 * 解析后的章节
 */
data class TextChapter(
    val title: String,
    val content: String,
    var start: Long = 0,
    var end: Long = 0
)
