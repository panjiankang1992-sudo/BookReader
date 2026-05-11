package com.yuyutian.bookreader.data.dao

import android.content.Context

/**
 * Android DAO 工厂
 * 直接实现，不使用 expect/actual
 */
object DaoFactory {
    private var context: Context? = null

    fun init(ctx: Context) {
        context = ctx.applicationContext
    }

    private fun checkInit() {
        check(context != null) { "DaoFactory not initialized. Call init() first." }
    }

    fun getBookDao(): BookDao {
        checkInit()
        return AndroidBookDao.getInstance(context!!)
    }

    fun getBookChapterDao(): BookChapterDao {
        checkInit()
        return AndroidBookChapterDao.getInstance(context!!)
    }

    fun getBookSourceDao(): BookSourceDao {
        checkInit()
        return AndroidBookSourceDao.getInstance(context!!)
    }
}
