package com.yuyutian.bookreader.layout

/**
 * 排版参数提供者
 *
 * 参照 Legado 的 ChapterProvider 实现
 * 管理阅读器的所有排版参数
 */
expect class ChapterProvider {
    // 视口参数
    var viewWidth: Float
    var viewHeight: Float
    var visibleWidth: Float
    var visibleHeight: Float
    var paddingLeft: Float
    var paddingTop: Float
    var paddingRight: Float
    var paddingBottom: Float

    // 排版参数
    var lineSpacingExtra: Float    // 行间距倍率
    var paragraphSpacing: Int      // 段间距
    var titleTopSpacing: Int       // 标题上间距
    var titleBottomSpacing: Int    // 标题下间距
    var indentCharWidth: Float     // 缩进字符宽度

    // 双页模式
    var doublePage: Boolean

    // 只读属性
    val visibleRight: Float
    val visibleBottom: Float

    companion object {
        var instance: ChapterProvider

        fun init(
            viewWidth: Float,
            viewHeight: Float,
            paddingLeft: Float,
            paddingTop: Float,
            paddingRight: Float,
            paddingBottom: Float
        )
    }
}

/**
 * 排版配置
 */
data class LayoutConfig(
    // 字体
    var fontFamily: String = "系统默认",
    var fontSize: Float = 16f,
    var titleFontSize: Float = 20f,

    // 间距
    var lineSpacing: Float = 1.5f,
    var paragraphSpacing: Int = 8,
    var indentSize: Int = 2,

    // 颜色
    var textColor: Int = 0xFF333333.toInt(),
    var titleColor: Int = 0xFF000000.toInt(),
    var backgroundColor: Int = 0xFFFFFFFF.toInt(),

    // 翻页
    var pageTurnMode: PageTurnMode = PageTurnMode.COVER,
    var showStatusBar: Boolean = true,

    // 亮度
    var brightness: Float = -1f,  // -1 表示跟随系统
    var autoBrightness: Boolean = true
)

/**
 * 翻页模式
 */
enum class PageTurnMode {
    COVER,      // 覆盖
    SLIDE,      // 平移
    SCROLL,     // 滚动
    SIMULATION  // 仿真
}

/**
 * 排版样式
 */
object LayoutStyles {
    // 默认样式（白底黑字）
    val defaultLight = LayoutConfig(
        textColor = 0xFF333333.toInt(),
        titleColor = 0xFF000000.toInt(),
        backgroundColor = 0xFFFFFFFF.toInt()
    )

    // 夜间模式（黑底白字）
    val defaultDark = LayoutConfig(
        textColor = 0xFFAAAAAA.toInt(),
        titleColor = 0xFFFFFFFF.toInt(),
        backgroundColor = 0xFF1A1A1A.toInt()
    )

    // 护眼模式（淡黄底）
    val eyeCare = LayoutConfig(
        textColor = 0xFF5A5A5A.toInt(),
        titleColor = 0xFF333333.toInt(),
        backgroundColor = 0xFFF5F0E0.toInt()
    )
}
