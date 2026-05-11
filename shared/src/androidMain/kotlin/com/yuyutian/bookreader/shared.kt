package com.yuyutian.bookreader

actual val platformName: String = "Android"

actual object DatabaseConfig {
    actual const val name: String = "book_reader.db"
    actual const val version: Int = 1
}
