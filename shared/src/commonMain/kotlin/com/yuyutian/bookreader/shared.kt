package com.yuyutian.bookreader

/**
 * BookReader - 开源阅读应用
 *
 * 基于 Kuikly 框架的双平台阅读器应用
 * 支持 Android 和 HarmonyOS
 */

// 平台配置
expect val platformName: String

// 数据库配置
expect object DatabaseConfig {
    val name: String
    val version: Int
}
