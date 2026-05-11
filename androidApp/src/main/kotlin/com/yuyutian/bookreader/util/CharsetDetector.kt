package com.yuyutian.bookreader.util

import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.charset.*

/**
 * 编码检测器 - 专门用于中文 TXT 文件
 *
 * 优先级：GB18030 > GBK > GB2312 > UTF-8 > BIG5
 */
object CharsetDetector {
    private const val TAG = "CharsetDetector"
    private const val SAMPLE_SIZE = 8192

    // 中文编码列表（按优先级排序）
    private val CHINESE_CHARSETS = listOf(
        CharsetInfo("GB18030", true),   // 最全面，优先级最高
        CharsetInfo("GBK", true),       // 扩展 GB2312
        CharsetInfo("GB2312", true),    // 基础中文编码
        CharsetInfo("UTF-8", false),     // UTF-8
        CharsetInfo("BIG5", true),      // 繁体中文
        CharsetInfo("UTF-16LE", false), // Unicode LE
        CharsetInfo("UTF-16BE", false)  // Unicode BE
    )

    data class CharsetInfo(val name: String, val isSingleByte: Boolean)

    /**
     * 检测文件编码
     * @param file 要检测的文件
     * @return 检测到的编码名称
     */
    fun detect(file: File): String {
        val bytes = readFileBytes(file) ?: return "UTF-8"

        // 1. BOM 检测
        detectBom(bytes)?.let { return it }

        // 2. 先检测是否是纯 ASCII（ASCII 范围内没有中文）
        if (isPureAscii(bytes)) {
            Log.d(TAG, "检测结果: ASCII (当作 UTF-8)")
            return "UTF-8"
        }

        // 3. 尝试检测中文编码
        return detectChineseCharset(bytes)
    }

    /**
     * 读取文件字节
     */
    private fun readFileBytes(file: File): ByteArray? {
        return try {
            FileInputStream(file).use { stream ->
                val size = minOf(file.length(), SAMPLE_SIZE.toLong()).toInt()
                stream.readNBytes(size)
            }
        } catch (e: Exception) {
            Log.e(TAG, "读取文件失败: ${e.message}")
            null
        }
    }

    /**
     * BOM 检测
     */
    private fun detectBom(bytes: ByteArray): String? {
        if (bytes.size >= 3) {
            // UTF-8 BOM
            if (bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
                Log.d(TAG, "BOM 检测: UTF-8")
                return "UTF-8"
            }
        }
        if (bytes.size >= 2) {
            // UTF-16 LE BOM
            if (bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
                Log.d(TAG, "BOM 检测: UTF-16LE")
                return "UTF-16LE"
            }
            // UTF-16 BE BOM
            if (bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
                Log.d(TAG, "BOM 检测: UTF-16BE")
                return "UTF-16BE"
            }
        }
        return null
    }

    /**
     * 检测是否是纯 ASCII
     */
    private fun isPureAscii(bytes: ByteArray): Boolean {
        // 如果所有字节都在 ASCII 范围内（0-127），则是纯 ASCII
        return bytes.all { it.toInt() and 0xFF <= 127 }
    }

    /**
     * 检测中文编码
     * 策略：尝试用每种编码解码，检测是否有合理的文本内容
     */
    private fun detectChineseCharset(bytes: ByteArray): String {
        var bestCharset: String? = null
        var bestScore = 0

        for (info in CHINESE_CHARSETS) {
            val score = testCharset(bytes, info.name)
            Log.d(TAG, "测试编码 ${info.name}: 得分 $score")
            if (score > bestScore) {
                bestScore = score
                bestCharset = info.name
            }
        }

        // 如果得分太低，默认 UTF-8
        if (bestScore < 50) {
            Log.d(TAG, "得分太低，默认 UTF-8")
            return "UTF-8"
        }

        Log.d(TAG, "最终选择: $bestCharset (得分: $bestScore)")
        return bestCharset ?: "UTF-8"
    }

    /**
     * 测试某个编码的得分
     * 返回 0-100 的得分，分数越高表示越可能是该编码
     */
    private fun testCharset(bytes: ByteArray, charsetName: String): Int {
        return try {
            val decoder = Charset.forName(charsetName).newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)

            val buffer = ByteBuffer.wrap(bytes)
            val charBuffer = decoder.decode(buffer)
            val text = charBuffer.toString()

            if (text.isEmpty()) return 0

            // 计算得分
            var score = 0

            // 1. 中文字符比例（最重要）
            val chineseCount = text.count { char ->
                char in '一'..'鿿' ||  // CJK 统一汉字
                char in '㐀'..'䶿' || // CJK 统一汉字扩展 A
                char in '豈'..'﫿' || // CJK 兼容汉字
                char == '　' ||                 // 全角空格
                char in '〇'..'十'              // 中文数字符号
            }
            val chineseRatio = chineseCount.toFloat() / text.length
            score += (chineseRatio * 50).toInt()  // 最多 50 分

            // 2. 常见标点符号
            val punctuationSet = "，。！？；：\"''（）【】《》…——".toSet()
            val punctuationCount = text.count { char ->
                char in punctuationSet || char == '·' || char == '～'
            }
            val punctuationRatio = punctuationCount.toFloat() / text.length
            score += (punctuationRatio * 20).toInt()  // 最多 20 分

            // 3. 换行和空格（正常文本）
            val spaceNewlineCount = text.count { it == '\n' || it == '\r' || it == ' ' }
            if (spaceNewlineCount > 0 && spaceNewlineCount < text.length * 0.7) {
                score += 10  // 有正常换行/空格 +10 分
            }

            // 4. 检测是否有乱码特征
            val hasGarbledChars = text.contains('�') || text.contains('�')
            if (hasGarbledChars) {
                score -= 30  // 有替换字符 -30 分
            }

            // 5. 检测是否像章节标题（"第X章"）
            val hasChapterPattern = text.contains(Regex("第[一二三四五六七八九十百千\\d]+章"))
            if (hasChapterPattern) {
                score += 15  // 有章节模式 +15 分
            }

            score.coerceIn(0, 100)
        } catch (e: Exception) {
            0  // 解码失败返回 0 分
        }
    }

    /**
     * 读取文件内容（使用检测到的编码）
     */
    fun readFile(file: File, charset: String? = null): String {
        val detectedCharset = charset ?: detect(file)
        return try {
            FileInputStream(file).use { stream ->
                stream.bufferedReader(Charset.forName(detectedCharset)).readText()
            }
        } catch (e: Exception) {
            Log.e(TAG, "读取文件失败: ${e.message}")
            // 回退到 UTF-8
            try {
                FileInputStream(file).use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                }
            } catch (e2: Exception) {
                ""
            }
        }
    }
}
