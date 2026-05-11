package com.yuyutian.bookreader.data.dao

import android.content.Context
import androidx.room.*
import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter

/**
 * Android BookDao 实现
 */
class AndroidBookDao private constructor(private val context: Context) : BookDao {
    private val database by lazy {
        AppDatabase.getInstance(context)
    }

    private val dao: BookDaoImpl get() = database.bookDao()

    override suspend fun getAll(): List<Book> {
        return dao.allBooks().map { it.toBook() }
    }

    override suspend fun getByUrl(url: String): Book? {
        return dao.getBookByUrl(url)?.toBook()
    }

    override suspend fun getByNameAndAuthor(name: String, author: String): Book? {
        return dao.getBookByNameAndAuthor(name, author)?.toBook()
    }

    override suspend fun getByGroup(group: Int): List<Book> {
        return dao.getBooksByGroup(group).map { it.toBook() }
    }

    override suspend fun has(bookUrl: String): Boolean {
        return dao.hasBook(bookUrl)
    }

    override suspend fun has(name: String, author: String): Boolean {
        return dao.hasBookByNameAndAuthor(name, author)
    }

    override suspend fun insert(book: Book) {
        dao.insertBook(book.toEntity())
    }

    override suspend fun update(book: Book) {
        dao.updateBook(book.toEntity())
    }

    override suspend fun delete(book: Book) {
        dao.deleteBook(book.toEntity())
    }

    override suspend fun deleteByUrl(bookUrl: String) {
        dao.deleteBookByUrl(bookUrl)
    }

    override suspend fun updateProgress(bookUrl: String, chapterIndex: Int, chapterPos: Int) {
        dao.updateBookProgress(bookUrl, chapterIndex, chapterPos)
    }

    override suspend fun updateDurChapter(bookUrl: String, chapterIndex: Int, chapterTitle: String) {
        dao.updateBookDurChapter(bookUrl, chapterIndex, chapterTitle)
    }

    companion object {
        @Volatile
        private var instance: AndroidBookDao? = null
        fun getInstance(context: Context): AndroidBookDao {
            return instance ?: synchronized(this) {
                instance ?: AndroidBookDao(context).also { instance = it }
            }
        }
    }
}

/**
 * Android BookChapterDao 实现
 */
class AndroidBookChapterDao private constructor(private val context: Context) : BookChapterDao {
    private val database by lazy {
        AppDatabase.getInstance(context)
    }
    private val dao: BookChapterDaoImpl get() = database.bookChapterDao()

    override suspend fun getByBook(bookUrl: String): List<BookChapter> {
        return dao.getChaptersByBook(bookUrl).map { it.toBookChapter() }
    }

    override suspend fun getByUrl(url: String): BookChapter? {
        return dao.getChapterByUrl(url)?.toBookChapter()
    }

    override suspend fun getChapterByIndex(bookUrl: String, index: Int): BookChapter? {
        return dao.getChapterByIndex(bookUrl, index)?.toBookChapter()
    }

    override suspend fun getChapterCount(bookUrl: String): Int {
        return dao.getChapterCount(bookUrl)
    }

    override suspend fun insert(chapter: BookChapter) {
        dao.insertChapter(chapter.toEntity())
    }

    override suspend fun insert(chapters: List<BookChapter>) {
        dao.insertChapters(chapters.map { it.toEntity() })
    }

    override suspend fun update(chapter: BookChapter) {
        dao.updateChapter(chapter.toEntity())
    }

    override suspend fun deleteByBook(bookUrl: String) {
        dao.deleteChaptersByBook(bookUrl)
    }

    override suspend fun updateContent(url: String, content: String) {
        dao.updateChapterContent(url, content)
    }

    companion object {
        @Volatile
        private var instance: AndroidBookChapterDao? = null
        fun getInstance(context: Context): AndroidBookChapterDao {
            return instance ?: synchronized(this) {
                instance ?: AndroidBookChapterDao(context).also { instance = it }
            }
        }
    }
}

/**
 * Android BookSourceDao 实现
 */
class AndroidBookSourceDao private constructor(private val context: Context) : BookSourceDao {
    private val database by lazy {
        AppDatabase.getInstance(context)
    }
    private val dao: BookSourceDaoImpl get() = database.bookSourceDao()

    override suspend fun getAll(): List<com.yuyutian.bookreader.data.entities.BookSource> {
        return dao.allSources().map { it.toBookSource() }
    }

    override suspend fun getByUrl(url: String): com.yuyutian.bookreader.data.entities.BookSource? {
        return dao.getSourceByUrl(url)?.toBookSource()
    }

    override suspend fun getEnabled(): List<com.yuyutian.bookreader.data.entities.BookSource> {
        return dao.getEnabledSources().map { it.toBookSource() }
    }

    override suspend fun getByGroup(group: String): List<com.yuyutian.bookreader.data.entities.BookSource> {
        return dao.getSourcesByGroup(group).map { it.toBookSource() }
    }

    override suspend fun has(url: String): Boolean {
        return dao.hasSource(url)
    }

    override suspend fun insert(source: com.yuyutian.bookreader.data.entities.BookSource) {
        dao.insertSource(source.toEntity())
    }

    override suspend fun update(source: com.yuyutian.bookreader.data.entities.BookSource) {
        dao.updateSource(source.toEntity())
    }

    override suspend fun delete(url: String) {
        dao.deleteSource(url)
    }

    override suspend fun updateLastUpdateTime(url: String, time: Long) {
        dao.updateSourceLastUpdateTime(url, time)
    }

    companion object {
        @Volatile
        private var instance: AndroidBookSourceDao? = null
        fun getInstance(context: Context): AndroidBookSourceDao {
            return instance ?: synchronized(this) {
                instance ?: AndroidBookSourceDao(context).also { instance = it }
            }
        }
    }
}

// Book Entity
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey var bookUrl: String = "",
    var name: String? = null,
    var author: String? = null,
    var coverUrl: String? = null,
    var intro: String? = null,
    var durChapterIndex: Int = 0,
    var durChapterPos: Int = 0,
    var durChapterTime: Long = 0,
    var durChapterTitle: String? = null,
    var group: Int = 0,
    var latestChapterTime: Long? = null,
    var totalChapterNum: Int = 0
)

fun BookEntity.toBook() = Book(
    bookUrl = bookUrl,
    name = name,
    author = author,
    coverUrl = coverUrl,
    intro = intro,
    durChapterIndex = durChapterIndex,
    durChapterPos = durChapterPos,
    durChapterTime = durChapterTime,
    durChapterTitle = durChapterTitle,
    group = group,
    latestChapterTime = latestChapterTime,
    totalChapterNum = totalChapterNum
)

fun Book.toEntity() = BookEntity(
    bookUrl = bookUrl,
    name = name,
    author = author,
    coverUrl = coverUrl,
    intro = intro,
    durChapterIndex = durChapterIndex,
    durChapterPos = durChapterPos,
    durChapterTime = durChapterTime,
    durChapterTitle = durChapterTitle,
    group = group,
    latestChapterTime = latestChapterTime,
    totalChapterNum = totalChapterNum
)

// BookChapter Entity
@Entity(tableName = "book_chapters", indices = [Index(value = ["bookUrl"])])
data class BookChapterEntity(
    @PrimaryKey var url: String = "",
    var title: String = "",
    var isVolume: Boolean = false,
    var baseUrl: String = "",
    var bookUrl: String = "",
    var index: Int = 0,
    var isVip: Boolean = false,
    var isPay: Boolean = false,
    var resourceUrl: String? = null,
    var tag: String? = null,
    var wordCount: String? = null,
    var content: String? = null
)

fun BookChapterEntity.toBookChapter() = BookChapter(
    url = url,
    title = title,
    isVolume = isVolume,
    baseUrl = baseUrl,
    bookUrl = bookUrl,
    index = index,
    isVip = isVip,
    isPay = isPay,
    resourceUrl = resourceUrl,
    tag = tag,
    wordCount = wordCount,
    content = content
)

fun BookChapter.toEntity() = BookChapterEntity(
    url = url,
    title = title,
    isVolume = isVolume,
    baseUrl = baseUrl,
    bookUrl = bookUrl,
    index = index,
    isVip = isVip,
    isPay = isPay,
    resourceUrl = resourceUrl,
    tag = tag,
    wordCount = wordCount,
    content = content
)

// BookSource Entity
@Entity(tableName = "book_sources")
data class BookSourceEntity(
    @PrimaryKey var bookSourceUrl: String = "",
    var bookSourceName: String = "",
    var bookSourceGroup: String? = null,
    var bookSourceType: Int = 0,
    var enabled: Boolean = true,
    var enabledExplore: Boolean = true,
    var searchUrl: String? = null,
    var header: String? = null,
    var lastUpdateTime: Long = 0
)

fun BookSourceEntity.toBookSource() = com.yuyutian.bookreader.data.entities.BookSource(
    bookSourceUrl = bookSourceUrl,
    bookSourceName = bookSourceName,
    bookSourceGroup = bookSourceGroup,
    bookSourceType = bookSourceType,
    enabled = enabled,
    enabledExplore = enabledExplore,
    searchUrl = searchUrl,
    header = header,
    lastUpdateTime = lastUpdateTime
)

fun com.yuyutian.bookreader.data.entities.BookSource.toEntity() = BookSourceEntity(
    bookSourceUrl = bookSourceUrl,
    bookSourceName = bookSourceName,
    bookSourceGroup = bookSourceGroup,
    bookSourceType = bookSourceType,
    enabled = enabled,
    enabledExplore = enabledExplore,
    searchUrl = searchUrl,
    header = header,
    lastUpdateTime = lastUpdateTime
)

// DAOs
@Dao
interface BookDaoImpl {
    @Query("SELECT * FROM books") suspend fun allBooks(): List<BookEntity>
    @Query("SELECT * FROM books WHERE bookUrl = :url") suspend fun getBookByUrl(url: String): BookEntity?
    @Query("SELECT * FROM books WHERE name = :name AND author = :author") suspend fun getBookByNameAndAuthor(name: String, author: String): BookEntity?
    @Query("SELECT * FROM books WHERE `group` = :group") suspend fun getBooksByGroup(group: Int): List<BookEntity>
    @Query("SELECT COUNT(*) > 0 FROM books WHERE bookUrl = :bookUrl") suspend fun hasBook(bookUrl: String): Boolean
    @Query("SELECT COUNT(*) > 0 FROM books WHERE name = :name AND author = :author") suspend fun hasBookByNameAndAuthor(name: String, author: String): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertBook(book: BookEntity)
    @Update suspend fun updateBook(book: BookEntity)
    @Delete suspend fun deleteBook(book: BookEntity)
    @Query("DELETE FROM books WHERE bookUrl = :bookUrl") suspend fun deleteBookByUrl(bookUrl: String)
    @Query("UPDATE books SET durChapterIndex = :chapterIndex, durChapterPos = :chapterPos WHERE bookUrl = :bookUrl") suspend fun updateBookProgress(bookUrl: String, chapterIndex: Int, chapterPos: Int)
    @Query("UPDATE books SET durChapterIndex = :chapterIndex, durChapterTitle = :chapterTitle WHERE bookUrl = :bookUrl") suspend fun updateBookDurChapter(bookUrl: String, chapterIndex: Int, chapterTitle: String)
}

@Dao
interface BookChapterDaoImpl {
    @Query("SELECT * FROM book_chapters WHERE bookUrl = :bookUrl ORDER BY `index`") suspend fun getChaptersByBook(bookUrl: String): List<BookChapterEntity>
    @Query("SELECT * FROM book_chapters WHERE url = :url") suspend fun getChapterByUrl(url: String): BookChapterEntity?
    @Query("SELECT * FROM book_chapters WHERE bookUrl = :bookUrl AND `index` = :index") suspend fun getChapterByIndex(bookUrl: String, index: Int): BookChapterEntity?
    @Query("SELECT COUNT(*) FROM book_chapters WHERE bookUrl = :bookUrl") suspend fun getChapterCount(bookUrl: String): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertChapter(chapter: BookChapterEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertChapters(chapters: List<BookChapterEntity>)
    @Update suspend fun updateChapter(chapter: BookChapterEntity)
    @Query("DELETE FROM book_chapters WHERE bookUrl = :bookUrl") suspend fun deleteChaptersByBook(bookUrl: String)
    @Query("UPDATE book_chapters SET content = :content WHERE url = :url") suspend fun updateChapterContent(url: String, content: String)
}

@Dao
interface BookSourceDaoImpl {
    @Query("SELECT * FROM book_sources") suspend fun allSources(): List<BookSourceEntity>
    @Query("SELECT * FROM book_sources WHERE bookSourceUrl = :url") suspend fun getSourceByUrl(url: String): BookSourceEntity?
    @Query("SELECT * FROM book_sources WHERE enabled = 1") suspend fun getEnabledSources(): List<BookSourceEntity>
    @Query("SELECT * FROM book_sources WHERE bookSourceGroup = :group") suspend fun getSourcesByGroup(group: String): List<BookSourceEntity>
    @Query("SELECT COUNT(*) > 0 FROM book_sources WHERE bookSourceUrl = :url") suspend fun hasSource(url: String): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSource(source: BookSourceEntity)
    @Update suspend fun updateSource(source: BookSourceEntity)
    @Query("DELETE FROM book_sources WHERE bookSourceUrl = :url") suspend fun deleteSource(url: String)
    @Query("UPDATE book_sources SET lastUpdateTime = :time WHERE bookSourceUrl = :url") suspend fun updateSourceLastUpdateTime(url: String, time: Long)
}

// Database
@Database(entities = [BookEntity::class, BookChapterEntity::class, BookSourceEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDaoImpl
    abstract fun bookChapterDao(): BookChapterDaoImpl
    abstract fun bookSourceDao(): BookSourceDaoImpl

    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "book_reader.db"
                ).build().also { instance = it }
            }
        }
    }
}
