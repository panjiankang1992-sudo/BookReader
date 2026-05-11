package com.yuyutian.bookreader

import android.app.Application
import com.yuyutian.bookreader.data.dao.DaoFactory

class BookReaderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化 DAO 工厂
        DaoFactory.init(this)
    }
}
