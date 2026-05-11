package com.yuyutian.bookreader.data.dao

import com.yuyutian.bookreader.data.entities.Book
import ohos.data.relational.*

/**
 * HarmonyOS 平台 BookDao 实现
 * 使用 relationalStore (SQLite)
 */
actual class BookDao {

    private var rdbStore: RdbStore? = null

    actual suspend fun getAll(): List<Book> {
        val store = rdbStore ?: return emptyList()
        val resultSet = store.query(
            TableSnapshot("books", null, null, null)
        )
        return resultSetToBooks(resultSet)
    }

    actual suspend fun getByUrl(url: String): Book? {
        val store = rdbStore ?: return null
        val predicates = RdbPredicates("books").equalTo("bookUrl", url)
        val resultSet = store.query(predicates)
        return resultSetToBooks(resultSet).firstOrNull()
    }

    actual suspend fun getByNameAndAuthor(name: String, author: String): Book? {
        val store = rdbStore ?: return null
        val predicates = RdbPredicates("books")
            .equalTo("name", name)
            .and()
            .equalTo("author", author)
        val resultSet = store.query(predicates)
        return resultSetToBooks(resultSet).firstOrNull()
    }

    actual suspend fun getByGroup(group: Int): List<Book> {
        val store = rdbStore ?: return emptyList()
        val predicates = RdbPredicates("books").equalTo("group", group)
        val resultSet = store.query(predicates)
        return resultSetToBooks(resultSet)
    }

    actual suspend fun has(bookUrl: String): Boolean {
        return getByUrl(bookUrl) != null
    }

    actual suspend fun has(name: String, author: String): Boolean {
        return getByNameAndAuthor(name, author) != null
    }

    actual suspend fun insert(book: Book) {
        val store = rdbStore ?: return
        val valueBucket = bookToBucket(book)
        store.insert("books", valueBucket)
    }

    actual suspend fun update(book: Book) {
        val store = rdbStore ?: return
        val valueBucket = bookToBucket(book)
        val predicates = RdbPredicates("books").equalTo("bookUrl", book.bookUrl)
        store.update("books", valueBucket, predicates)
    }

    actual suspend fun delete(book: Book) {
        val store = rdbStore ?: return
        val predicates = RdbPredicates("books").equalTo("bookUrl", book.bookUrl)
        store.delete("books", predicates)
    }

    actual suspend fun deleteByUrl(bookUrl: String) {
        val store = rdbStore ?: return
        val predicates = RdbPredicates("books").equalTo("bookUrl", bookUrl)
        store.delete("books", predicates)
    }

    actual suspend fun updateProgress(bookUrl: String, chapterIndex: Int, chapterPos: Int) {
        val store = rdbStore ?: return
        val valueBucket = ValuesBucket()
        valueBucket.putInteger("durChapterIndex", chapterIndex)
        valueBucket.putInteger("durChapterPos", chapterPos)
        val predicates = RdbPredicates("books").equalTo("bookUrl", bookUrl)
        store.update("books", valueBucket, predicates)
    }

    actual suspend fun updateDurChapter(bookUrl: String, chapterIndex: Int, chapterTitle: String) {
        val store = rdbStore ?: return
        val valueBucket = ValuesBucket()
        valueBucket.putInteger("durChapterIndex", chapterIndex)
        valueBucket.putString("durChapterTitle", chapterTitle)
        val predicates = RdbPredicates("books").equalTo("bookUrl", bookUrl)
        store.update("books", valueBucket, predicates)
    }

    companion object {
        private var instance: BookDao? = null

        fun getInstance(store: RdbStore): BookDao {
            if (instance == null) {
                instance = BookDao()
            }
            instance!!.rdbStore = store
            return instance!!
        }

        private fun resultSetToBooks(resultSet: ResultSet): List<Book> {
            val books = mutableListOf<Book>()
            while (resultSet.goToNextRow()) {
                books.add(
                    Book(
                        bookUrl = resultSet.getString(resultSet.getColumnIndexForName("bookUrl")) ?: "",
                        tocUrl = resultSet.getString(resultSet.getColumnIndexForName("tocUrl")),
                        origin = resultSet.getString(resultSet.getColumnIndexForName("origin")),
                        originName = resultSet.getString(resultSet.getColumnIndexForName("originName")),
                        name = resultSet.getString(resultSet.getColumnIndexForName("name")),
                        author = resultSet.getString(resultSet.getColumnIndexForName("author")),
                        kind = resultSet.getString(resultSet.getColumnIndexForName("kind")),
                        customTag = resultSet.getString(resultSet.getColumnIndexForName("customTag")),
                        coverUrl = resultSet.getString(resultSet.getColumnIndexForName("coverUrl")),
                        customCoverUrl = resultSet.getString(resultSet.getColumnIndexForName("customCoverUrl")),
                        intro = resultSet.getString(resultSet.getColumnIndexForName("intro")),
                        customIntro = resultSet.getString(resultSet.getColumnIndexForName("customIntro")),
                        charset = resultSet.getString(resultSet.getColumnIndexForName("charset")),
                        type = resultSet.getLong(resultSet.getColumnIndexForName("type")).toInt(),
                        wordCount = resultSet.getString(resultSet.getColumnIndexForName("wordCount")),
                        durChapterIndex = resultSet.getLong(resultSet.getColumnIndexForName("durChapterIndex")).toInt(),
                        durChapterPos = resultSet.getLong(resultSet.getColumnIndexForName("durChapterPos")).toInt(),
                        durChapterTime = resultSet.getLong(resultSet.getColumnIndexForName("durChapterTime")),
                        totalChapterNum = resultSet.getLong(resultSet.getColumnIndexForName("totalChapterNum")).toInt(),
                        durChapterTitle = resultSet.getString(resultSet.getColumnIndexForName("durChapterTitle")),
                        latestChapterTitle = resultSet.getString(resultSet.getColumnIndexForName("latestChapterTitle")),
                        latestChapterTime = resultSet.getLong(resultSet.getColumnIndexForName("latestChapterTime")),
                        group = resultSet.getLong(resultSet.getColumnIndexForName("group")).toInt(),
                        order = resultSet.getLong(resultSet.getColumnIndexForName("order")),
                        originOrder = resultSet.getLong(resultSet.getColumnIndexForName("originOrder")),
                        canUpdate = resultSet.getLong(resultSet.getColumnIndexForName("canUpdate")) == 1L,
                        readConfig = resultSet.getString(resultSet.getColumnIndexForName("readConfig")),
                        variable = resultSet.getString(resultSet.getColumnIndexForName("variable")),
                        syncTime = resultSet.getLong(resultSet.getColumnIndexForName("syncTime"))
                    )
                )
            }
            resultSet.close()
            return books
        }

        private fun bookToBucket(book: Book): ValuesBucket {
            val bucket = ValuesBucket()
            bucket.putString("bookUrl", book.bookUrl)
            book.tocUrl?.let { bucket.putString("tocUrl", it) }
            book.origin?.let { bucket.putString("origin", it) }
            book.originName?.let { bucket.putString("originName", it) }
            book.name?.let { bucket.putString("name", it) }
            book.author?.let { bucket.putString("author", it) }
            book.kind?.let { bucket.putString("kind", it) }
            book.customTag?.let { bucket.putString("customTag", it) }
            book.coverUrl?.let { bucket.putString("coverUrl", it) }
            book.customCoverUrl?.let { bucket.putString("customCoverUrl", it) }
            book.intro?.let { bucket.putString("intro", it) }
            book.customIntro?.let { bucket.putString("customIntro", it) }
            book.charset?.let { bucket.putString("charset", it) }
            bucket.putInteger("type", book.type)
            book.wordCount?.let { bucket.putString("wordCount", it) }
            bucket.putInteger("durChapterIndex", book.durChapterIndex)
            bucket.putInteger("durChapterPos", book.durChapterPos)
            bucket.putLong("durChapterTime", book.durChapterTime)
            bucket.putInteger("totalChapterNum", book.totalChapterNum)
            book.durChapterTitle?.let { bucket.putString("durChapterTitle", it) }
            book.latestChapterTitle?.let { bucket.putString("latestChapterTitle", it) }
            book.latestChapterTime?.let { bucket.putLong("latestChapterTime", it) }
            bucket.putInteger("group", book.group)
            bucket.putLong("order", book.order)
            bucket.putLong("originOrder", book.originOrder)
            bucket.putLong("canUpdate", if (book.canUpdate) 1 else 0)
            book.readConfig?.let { bucket.putString("readConfig", it) }
            book.variable?.let { bucket.putString("variable", it) }
            bucket.putLong("syncTime", book.syncTime)
            return bucket
        }
    }
}

// DatabaseManager HarmonyOS 实现
actual object DatabaseManager {
    private var rdbStore: RdbStore? = null

    actual fun init(path: String) {
        val config = RdbStoreConfig(path)
        rdbStore = RdbStoreHelper.getRdbStore(config)
    }

    actual fun getBookDao(): BookDao {
        return BookDao.getInstance(rdbStore!!)
    }

    actual fun getBookChapterDao(): BookChapterDao {
        return BookChapterDao.getInstance(rdbStore!!)
    }

    actual fun getBookSourceDao(): BookSourceDao {
        return BookSourceDao.getInstance(rdbStore!!)
    }

    actual fun close() {
        rdbStore?.close()
    }
}
