package com.yuyutian.bookreader.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.yuyutian.bookreader.data.dao.DaoFactory
import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.model.local.TextFile
import java.io.File

/**
 * 本地书籍导入器
 */
class LocalBookImporter(private val context: Context) {

    private val daoFactory = DaoFactory

    suspend fun importBook(fileUri: Uri): ImportResult {
        Log.d(TAG, ">>> importBook called with: $fileUri")
        return try {
            Log.d(TAG, "开始导入书籍: $fileUri")

            // 尝试获取持久化读取权限
            try {
                context.contentResolver.takePersistableUriPermission(
                    fileUri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                Log.w(TAG, "无法获取持久化权限，继续尝试访问")
            }

            // 创建缓存目录
            val cacheDir = File(context.cacheDir, "books")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }

            // 从 URI 获取文件名
            val fileName = getFileNameFromUri(fileUri) ?: "unknown_${System.currentTimeMillis()}.txt"
            Log.d(TAG, "文件名: $fileName")

            // 复制文件到缓存目录
            val cacheFile = File(cacheDir, fileName)
            Log.d(TAG, "缓存文件路径: ${cacheFile.absolutePath}")

            val inputStream = context.contentResolver.openInputStream(fileUri)
            if (inputStream == null) {
                Log.e(TAG, "无法打开文件输入流")
                return ImportResult.Error("无法访问文件，请确保已授予文件访问权限")
            }

            inputStream.use { input ->
                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Log.d(TAG, "文件复制完成，大小: ${cacheFile.length()} bytes")

            // 检测编码
            val detectedCharset = CharsetDetector.detect(cacheFile)
            Log.d(TAG, "检测到编码: $detectedCharset")

            // 解析 TXT 文件
            val textFile = TextFile(cacheFile)
            val textBook = textFile.parse(charset = detectedCharset)
            Log.d(TAG, "解析完成，编码: ${textBook.charset}，章节数: ${textBook.chapters.size}")

            // 检查是否有乱码
            val hasGarbled = textBook.chapters.any { it.content.contains("�") }
            if (hasGarbled) {
                Log.w(TAG, "检测到乱码，尝试其他编码...")

                // 尝试 GB18030
                val gb18030Book = textFile.parse(charset = "GB18030")
                if (!gb18030Book.chapters.any { it.content.contains("�") }) {
                    Log.d(TAG, "使用 GB18030 解析成功")
                    return handleImportSuccess(cacheFile, "GB18030", gb18030Book.chapters.size)
                }

                // 尝试 GBK
                val gbkBook = textFile.parse(charset = "GBK")
                if (!gbkBook.chapters.any { it.content.contains("�") }) {
                    Log.d(TAG, "使用 GBK 解析成功")
                    return handleImportSuccess(cacheFile, "GBK", gbkBook.chapters.size)
                }

                // 尝试 GB2312
                val gb2312Book = textFile.parse(charset = "GB2312")
                if (!gb2312Book.chapters.any { it.content.contains("�") }) {
                    Log.d(TAG, "使用 GB2312 解析成功")
                    return handleImportSuccess(cacheFile, "GB2312", gb2312Book.chapters.size)
                }
            }

            return handleImportSuccess(cacheFile, textBook.charset, textBook.chapters.size)

        } catch (e: Exception) {
            Log.e(TAG, "导入失败", e)
            ImportResult.Error("导入失败：${e.message}")
        }
    }

    private suspend fun handleImportSuccess(cacheFile: File, charset: String, chapterCount: Int): ImportResult {
        // 创建书籍记录
        val book = Book(
            bookUrl = cacheFile.absolutePath,
            name = cacheFile.nameWithoutExtension,
            author = "本地书籍",
            type = Book.TYPE_TEXT,
            totalChapterNum = chapterCount,
            durChapterTime = System.currentTimeMillis(),
            charset = charset
        )

        // 检查是否已存在
        val existing = daoFactory.getBookDao().getByUrl(book.bookUrl)
        if (existing != null) {
            Log.d(TAG, "书籍已存在: ${existing.name}")
            return ImportResult.Existing(existing)
        }

        // 保存书籍
        daoFactory.getBookDao().insert(book)
        Log.d(TAG, "书籍保存成功: ${book.name}")

        // 保存章节（重新加载以获取正确的内容）
        val textFile = TextFile(cacheFile)
        val textBook = textFile.parse(charset = charset)

        val chapters = textBook.chapters.mapIndexed { index, chapter ->
            BookChapter(
                url = "${book.bookUrl}#${index}",
                title = chapter.title,
                bookUrl = book.bookUrl,
                index = index,
                content = chapter.content,
                start = chapter.start,
                end = chapter.end
            )
        }
        daoFactory.getBookChapterDao().insert(chapters)
        Log.d(TAG, "章节保存成功: ${chapters.size} 章")

        return ImportResult.Success(book)
    }

    private fun getFileNameFromUri(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val displayNameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (displayNameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(displayNameIndex)
                } else {
                    uri.lastPathSegment
                }
            } ?: uri.lastPathSegment
        } catch (e: Exception) {
            Log.e(TAG, "获取文件名失败", e)
            uri.lastPathSegment
        }
    }

    companion object {
        private const val TAG = "LocalBookImporter"
    }
}

/**
 * 导入结果
 */
sealed class ImportResult {
    data class Success(val book: Book) : ImportResult()
    data class Existing(val book: Book) : ImportResult()
    data class Error(val message: String) : ImportResult()
}
