package com.yuyutian.bookreader.ui.screens

import com.yuyutian.bookreader.data.entities.BookSource
import com.yuyutian.bookreader.data.entities.SearchBook

/**
 * 搜索页面
 *
 * 使用 Kuikly Compose 实现
 * 功能：
 * - 搜索书籍
 * - 搜索历史
 * - 书源选择
 *
 * 注意: 此文件为占位符，实际实现在 androidApp 中
 */
class SearchScreen {

    private val searchHistory = mutableListOf<String>()

    /**
     * 搜索书籍
     */
    suspend fun search(keyword: String, page: Int = 1, source: BookSource? = null): List<SearchBook> {
        // 保存搜索历史
        if (keyword.isNotBlank() && !searchHistory.contains(keyword)) {
            searchHistory.add(0, keyword)
            if (searchHistory.size > 20) {
                searchHistory.removeAt(searchHistory.lastIndex)
            }
        }
        return emptyList()
    }

    /**
     * 获取搜索历史
     */
    fun getSearchHistory(): List<String> {
        return searchHistory.toList()
    }

    /**
     * 清除搜索历史
     */
    fun clearHistory() {
        searchHistory.clear()
    }

    /**
     * 删除单条搜索历史
     */
    fun deleteHistory(keyword: String) {
        searchHistory.remove(keyword)
    }

    /**
     * 获取所有启用的书源
     */
    suspend fun getEnabledSources(): List<BookSource> {
        return emptyList()
    }

    /**
     * 搜索建议（简单实现）
     */
    fun getSuggestions(keyword: String): List<String> {
        if (keyword.isBlank()) return emptyList()
        return searchHistory.filter { it.contains(keyword) }.take(5)
    }

    companion object {
        /**
         * 创建搜索屏幕实例
         */
        fun create(): SearchScreen {
            return SearchScreen()
        }
    }
}
