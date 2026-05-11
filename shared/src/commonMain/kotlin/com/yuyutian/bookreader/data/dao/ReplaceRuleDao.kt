package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.ReplaceRule

/**
 * 替换规则数据访问接口
 */
expect class ReplaceRuleDao() {
    suspend fun getAll(): List<ReplaceRule>
    suspend fun getEnabled(): List<ReplaceRule>
    suspend fun getByScope(scope: Int): List<ReplaceRule>
    suspend fun insert(rule: ReplaceRule)
    suspend fun update(rule: ReplaceRule)
    suspend fun delete(id: Long)
}
