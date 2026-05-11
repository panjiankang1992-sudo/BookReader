package com.yuyutian.bookreader.ui

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.yuyutian.bookreader.R

/**
 * 阅读器配置
 */
data class ReaderConfig(
    // 翻页模式: 0=滚动, 1=点击翻页, 2=仿真翻页
    var pageTurnMode: Int = 1,

    // 字体设置
    var fontSize: Int = 18,              // 字体大小
    var fontFamily: String = "default",   // 字体族

    // 背景设置
    var bgColorIndex: Int = 0,           // 背景色索引 (0=默认米黄, 1=白色, 2=护眼绿, 3=夜间黑)
    var textColor: Int = 0,             // 文字色

    // 段落设置
    var lineSpacing: Int = 8,            // 行间距
    var paragraphSpacing: Int = 8,        // 段间距
    var firstLineIndent: Boolean = true, // 首行缩进

    // 显示设置
    var useSystemBrightness: Boolean = true, // 使用系统亮度
    var eyeProtection: Boolean = false,   // 护眼模式

    // 其他
    var keepScreenOn: Boolean = true,   // 保持亮屏
    var showProgress: Boolean = true,     // 显示进度
    var autoPage: Boolean = false,       // 自动翻页
    var autoPageInterval: Int = 30       // 自动翻页间隔（秒）
) {
    // 兼容旧属性
    var backgroundColor: Int
        get() = bgColorIndex
        set(value) { bgColorIndex = value }

    var lineSpacingExtra: Float
        get() = lineSpacing.toFloat()
        set(value) { lineSpacing = value.toInt() }

    companion object {
        // 翻页模式常量
        const val MODE_SCROLL = 0
        const val MODE_TAP = 1
        const val MODE_SIMULATION = 2

        // 背景预设
        const val BG_DEFAULT = 0    // 米黄色 #FBF7F0
        const val BG_WHITE = 1    // 白色 #FFFFFF
        const val BG_GREEN = 2     // 护眼绿 #C8E6C9
        const val BG_NIGHT = 3    // 夜间黑 #1A1A1A

        fun getPageModeName(mode: Int): String = when (mode) {
            MODE_SCROLL -> "滚动"
            MODE_TAP -> "点击"
            MODE_SIMULATION -> "仿真"
            else -> "未知"
        }

        fun getPageModeCount(): Int = 3
    }
}

/**
 * 阅读器配置管理器
 */
class ReaderConfigManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveConfig(config: ReaderConfig) {
        prefs.edit().putString(KEY_CONFIG, gson.toJson(config)).apply()
    }

    fun loadConfig(): ReaderConfig {
        val json = prefs.getString(KEY_CONFIG, null)
        return if (json != null) {
            try {
                gson.fromJson(json, ReaderConfig::class.java)
            } catch (e: Exception) {
                ReaderConfig()
            }
        } else {
            ReaderConfig()
        }
    }

    fun updatePageTurnMode(mode: Int) {
        val config = loadConfig()
        config.pageTurnMode = mode
        saveConfig(config)
    }

    fun updateFontSize(size: Int) {
        val config = loadConfig()
        config.fontSize = size
        saveConfig(config)
    }

    fun updateBackground(bgIndex: Int) {
        val config = loadConfig()
        config.backgroundColor = bgIndex
        saveConfig(config)
    }

    fun updateLineSpacing(spacing: Float) {
        val config = loadConfig()
        config.lineSpacingExtra = spacing
        saveConfig(config)
    }

    fun getConfig() = loadConfig()

    companion object {
        private const val PREFS_NAME = "reader_config"
        private const val KEY_CONFIG = "config"

        @Volatile
        private var instance: ReaderConfigManager? = null

        fun getInstance(context: Context): ReaderConfigManager {
            return instance ?: synchronized(this) {
                instance ?: ReaderConfigManager(context.applicationContext).also { instance = it }
            }
        }
    }
}

/**
 * 阅读器颜色主题
 */
object ReaderColors {
    data class ColorScheme(
        val bgColor: Int,
        val textColor: Int,
        val titleColor: Int,
        val dividerColor: Int,
        val hint: String
    )

    val schemes = listOf(
        ColorScheme(0xFFFBF7F0.toInt(), 0xFF424242.toInt(), 0xFF3E2723.toInt(), 0xFFE0E0E0.toInt(), "默认（米黄）"),
        ColorScheme(0xFFFFFFFF.toInt(), 0xFF333333.toInt(), 0xFF000000.toInt(), 0xFFE0E0E0.toInt(), "白色"),
        ColorScheme(0xFFC8E6C9.toInt(), 0xFF1B5E20.toInt(), 0xFF1B5E20.toInt(), 0xFFA5D6A7.toInt(), "护眼绿"),
        ColorScheme(0xFF1A1A1A.toInt(), 0xFFB0B0B0.toInt(), 0xFFE0E0E0.toInt(), 0xFF333333.toInt(), "夜间模式")
    )

    fun getScheme(index: Int): ColorScheme {
        return schemes.getOrElse(index) { schemes[0] }
    }
}
