package com.yuyutian.bookreader.layout

import com.yuyutian.bookreader.data.entities.BookChapter

/**
 * 章节排版数据
 *
 * 参照 Legado 的 TextChapter 实现
 * 四级数据结构的顶层
 */
data class TextChapter(
    val chapter: BookChapter,         // 原始章节数据
    var title: String = "",           // 显示标题
    val index: Int = 0,              // 章节索引
    val chaptersSize: Int = 0,        // 总章节数
    val pages: MutableList<TextPage> = mutableListOf(),  // 页面列表
    var isCompleted: Boolean = false  // 排版完成
) {
    /**
     * 获取所有行（从所有页面扁平化）
     */
    val lines: List<TextLine>
        get() = pages.flatMap { it.lines }

    /**
     * 添加页面
     */
    fun addPage(page: TextPage) {
        pages.add(page)
    }

    /**
     * 获取页面数
     */
    fun getPageCount(): Int = pages.size

    /**
     * 获取字符总数
     */
    fun getCharCount(): Int {
        return pages.sumOf { it.text.length }
    }

    companion object {
        /**
         * 创建空章节
         */
        fun empty(): TextChapter {
            return TextChapter(
                chapter = BookChapter(url = "", title = "", bookUrl = ""),
                title = "",
                index = 0,
                chaptersSize = 0
            )
        }
    }
}

/**
 * 页面排版数据
 *
 * 参照 Legado 的 TextPage 实现
 * 四级数据结构的第二层
 */
data class TextPage(
    var index: Int = 0,                    // 页索引
    var text: String = "",                 // 页面文本
    var title: String = "",                 // 页面标题
    val lines: MutableList<TextLine> = mutableListOf(),  // 行列表
    var height: Float = 0f,               // 页面高度
    var chapterSize: Int = 0,              // 总章节数
    var chapterIndex: Int = 0,             // 章节索引
    var chapterPosition: Int = 0,         // 章节字符位置
    var leftLineSize: Int = 0,            // 左列行数(双页)
    var renderHeight: Int = 0,            // 渲染高度
    var isMsgPage: Boolean = false,        // 消息页
    var isCompleted: Boolean = false,      // 完成状态
    var hasReadAloudSpan: Boolean = false, // 有朗读标记
    var doublePage: Boolean = false        // 双页模式
) {
    /**
     * 添加行
     */
    fun addLine(line: TextLine) {
        lines.add(line)
    }

    /**
     * 获取行数
     */
    fun getLineCount(): Int = lines.size

    /**
     * 获取字符数
     */
    fun getCharCount(): Int = text.length.coerceAtLeast(1)

    /**
     * 是否左列
     */
    fun isLeftLine(lineIndex: Int): Boolean {
        return if (doublePage) {
            lineIndex < leftLineSize
        } else true
    }
}

/**
 * 行排版数据
 *
 * 参照 Legado 的 TextLine 实现
 * 四级数据结构的第三层
 */
data class TextLine(
    var text: String = "",                 // 行文本
    val columns: MutableList<BaseColumn> = mutableListOf(),  // 列列表
    var lineTop: Float = 0f,              // 行顶部Y
    var lineBase: Float = 0f,              // 基线Y
    var lineBottom: Float = 0f,            // 行底部Y
    var indentWidth: Float = 0f,           // 缩进宽度
    var paragraphNum: Int = 0,             // 段落号
    var chapterPosition: Int = 0,          // 章节字符位置
    var pagePosition: Int = 0,             // 页面字符位置
    var isTitle: Boolean = false,          // 是否标题行
    var isParagraphEnd: Boolean = false,    // 是否段落结尾
    var isImage: Boolean = false,          // 是否图片行
    var startX: Float = 0f,               // 起始X
    var indentSize: Int = 0,               // 缩进字符数
    var extraLetterSpacing: Float = 0f,    // 额外字间距
    var wordSpacing: Float = 0f,           // 单词间距
    var exceed: Boolean = false,           // 超出边界
    var onlyTextColumn: Boolean = true,    // 仅文字列
    var isReadAloud: Boolean = false,      // 朗读高亮
    var searchResultColumnCount: Int = 0   // 搜索结果数
) {
    /**
     * 添加列
     */
    fun addColumn(column: BaseColumn) {
        columns.add(column)
        if (column !is TextColumn) {
            onlyTextColumn = false
        }
    }

    /**
     * 获取行高
     */
    fun getHeight(): Float = lineBottom - lineTop
}

/**
 * 列基类
 *
 * 参照 Legado 的 BaseColumn 实现
 * 四级数据结构的第四层
 */
sealed class BaseColumn(
    var start: Float = 0f,              // 起始X
    var end: Float = 0f,               // 结束X
    var charData: String = "",          // 字符数据（用于选中）
    var selected: Boolean = false,      // 选中状态
    var isReadAloud: Boolean = false   // 朗读高亮
) {
    /**
     * 获取宽度
     */
    open fun getWidth(): Float = end - start

    /**
     * 绘制（平台特定）
     */
    open fun draw() {}
}

/**
 * 文字列
 */
class TextColumn(
    start: Float = 0f,
    end: Float = 0f,
    charData: String = "",
    selected: Boolean = false
) : BaseColumn(start, end, charData, selected) {
    override fun draw() {
        // 平台特定绘制实现
    }
}

/**
 * 图片列
 */
class ImageColumn(
    var src: String = "",              // 图片URL
    var imageWidth: Float = 0f,            // 图片宽度
    var imageHeight: Float = 0f,            // 图片高度
    start: Float = 0f,
    end: Float = 0f,
    charData: String = "",
    selected: Boolean = false
) : BaseColumn(start, end, charData, selected) {

    // 平台特定：图片位图
    // var imageBitmap: Any? = null

    override fun draw() {
        // 平台特定绘制实现
    }
}

/**
 * 按钮列
 */
class ButtonColumn(
    var text: String = "",
    var action: String = "",
    start: Float = 0f,
    end: Float = 0f
) : BaseColumn(start, end) {
    override fun draw() {
        // 平台特定绘制实现
    }
}
