package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.ReplaceRule

/**
 * Android ReplaceRuleDao implementation
 */
actual class ReplaceRuleDao {
    actual suspend fun getAll(): List<ReplaceRule> = emptyList()
    actual suspend fun getEnabled(): List<ReplaceRule> = emptyList()
    actual suspend fun getByScope(scope: Int): List<ReplaceRule> = emptyList()
    actual suspend fun insert(rule: ReplaceRule) {}
    actual suspend fun update(rule: ReplaceRule) {}
    actual suspend fun delete(id: Long) {}
}
