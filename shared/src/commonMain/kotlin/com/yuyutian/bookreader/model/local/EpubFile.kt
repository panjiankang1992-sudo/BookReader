package com.yuyutian.bookreader.model.local

import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * EPUB 电子书解析器
 *
 * 参照 Legado 的 EpubFile 实现
 * 流程：
 * - 解压 ZIP
 * - 解析 container.xml 找到 OPF 文件
 * - 解析 OPF 获取元数据和内容
 * - 提取 HTML 内容
 */
class EpubFile(private val file: File) {

    private var zipFile: ZipFile? = null
    private var opfContent: String? = null
    private var opfPath: String? = null
    private var basePath: String? = null

    /**
     * 解析 EPUB 文件
     */
    suspend fun parse(): EpubBook {
        zipFile = ZipFile(file)

        // 1. 找到并解析 container.xml
        val containerEntry = zipFile!!.getEntry("META-INF/container.xml")
        if (containerEntry == null) {
            throw EpubException("Invalid EPUB: container.xml not found")
        }

        val containerXml = zipFile!!.getInputStream(containerEntry).bufferedReader().readText()
        opfPath = parseOpfPath(containerXml)

        // 2. 解析 OPF 文件
        opfContent = zipFile!!.getInputStream(zipFile!!.getEntry(opfPath!!)).bufferedReader().readText()
        basePath = opfPath!!.substringBeforeLast("/")

        // 3. 提取元数据
        val metadata = parseMetadata(opfContent!!)

        // 4. 提取章节
        val chapters = parseChapters(opfContent!!)

        return EpubBook(
            name = metadata["title"] ?: file.nameWithoutExtension,
            author = metadata["author"],
            coverUrl = metadata["cover"],
            intro = metadata["description"],
            chapters = chapters
        )
    }

    /**
     * 从 container.xml 获取 OPF 路径
     */
    private fun parseOpfPath(containerXml: String): String {
        // 简单解析：查找 rootfile 的 full-path 属性
        val regex = """full-path="([^"]+)"""".toRegex()
        val match = regex.find(containerXml)
        return match?.groupValues?.get(1) ?: "OEBPS/content.opf"
    }

    /**
     * 解析 OPF 元数据
     */
    private fun parseMetadata(opfXml: String): Map<String, String?> {
        val metadata = mutableMapOf<String, String?>()

        // 解析 title
        val titleRegex = """<dc:title[^>]*>([^<]+)</dc:title>""".toRegex(RegexOption.IGNORE_CASE)
        metadata["title"] = titleRegex.find(opfXml)?.groupValues?.get(1)?.trim()

        // 解析 author/creator
        val authorRegex = """<dc:creator[^>]*>([^<]+)</dc:creator>""".toRegex(RegexOption.IGNORE_CASE)
        metadata["author"] = authorRegex.find(opfXml)?.groupValues?.get(1)?.trim()

        // 解析 description
        val descRegex = """<dc:description[^>]*>([^<]+)</dc:description>""".toRegex(RegexOption.IGNORE_CASE)
        metadata["description"] = descRegex.find(opfXml)?.groupValues?.get(1)?.trim()

        // 解析封面 (简化处理)
        val coverRegex = """<meta[^>]*name="cover"[^>]*content="([^"]+)"""".toRegex(RegexOption.IGNORE_CASE)
        val coverId = coverRegex.find(opfXml)?.groupValues?.get(1)
        if (coverId != null) {
            // 查找对应的 item
            val coverItemRegex = """id="$coverId"[^>]*href="([^"]+)"""".toRegex(RegexOption.IGNORE_CASE)
            val coverHref = coverItemRegex.find(opfXml)?.groupValues?.get(1)
            metadata["cover"] = coverHref?.let { resolvePath(it) }
        }

        return metadata
    }

    /**
     * 解析章节列表
     */
    private fun parseChapters(opfXml: String): List<EpubChapter> {
        val chapters = mutableListOf<EpubChapter>()

        // 解析 spine 获取阅读顺序
        val spineRegex = """<itemref[^>]*idref="([^"]+)"""".toRegex(RegexOption.IGNORE_CASE)
        val idRefs = spineRegex.findAll(opfXml).map { it.groupValues[1] }.toList()

        // 解析 manifest 获取 id -> href 映射
        val manifestRegex = """<item[^>]*id="([^"]+)"[^>]*href="([^"]+)"""".toRegex(RegexOption.IGNORE_CASE)
        val manifestMap = manifestRegex.findAll(opfXml).associate {
            it.groupValues[1] to resolvePath(it.groupValues[2])
        }

        // 按 spine 顺序构建章节
        for ((index, idRef) in idRefs.withIndex()) {
            val href = manifestMap[idRef] ?: continue
            val entry = zipFile!!.getEntry(href) ?: continue

            val title = extractTitle(zipFile!!.getInputStream(entry))
            chapters.add(EpubChapter(
                index = index,
                title = title ?: "第 ${index + 1} 章",
                href = href
            ))
        }

        return chapters
    }

    /**
     * 从 HTML 中提取标题
     */
    private fun extractTitle(inputStream: InputStream): String? {
        val content = inputStream.bufferedReader().readText()

        // 查找 <title> 标签
        val titleRegex = """<title[^>]*>([^<]+)</title>""".toRegex(RegexOption.IGNORE_CASE)
        val title = titleRegex.find(content)?.groupValues?.get(1)?.trim()

        if (title != null) return title

        // 查找第一个 <h1> 或 <h2>
        val h1Regex = """<h1[^>]*>([^<]+)</h1>""".toRegex(RegexOption.IGNORE_CASE)
        return h1Regex.find(content)?.groupValues?.get(1)?.trim()
    }

    /**
     * 解析路径
     */
    private fun resolvePath(href: String): String {
        return if (href.startsWith("/")) {
            href.removePrefix("/")
        } else if (basePath != null) {
            "$basePath/$href"
        } else {
            href
        }
    }

    /**
     * 获取章节内容
     */
    fun getChapterContent(chapter: EpubChapter): String {
        val entry = zipFile!!.getEntry(chapter.href)
        if (entry == null) return ""

        return zipFile!!.getInputStream(entry).bufferedReader().readText()
    }

    /**
     * 清理资源
     */
    fun close() {
        zipFile?.close()
    }
}

/**
 * EPUB 解析结果
 */
data class EpubBook(
    val name: String,
    val author: String?,
    val coverUrl: String?,
    val intro: String?,
    val chapters: List<EpubChapter>
)

/**
 * EPUB 章节
 */
data class EpubChapter(
    val index: Int,
    val title: String,
    val href: String,
    var content: String? = null
)

/**
 * EPUB 解析异常
 */
class EpubException(message: String) : Exception(message)
