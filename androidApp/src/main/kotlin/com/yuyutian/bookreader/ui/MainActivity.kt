package com.yuyutian.bookreader.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * 主 Activity，作为启动入口跳转到书架
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 跳转到书架页面
        startActivity(Intent(this, BookshelfActivity::class.java))
        finish()
    }
}
