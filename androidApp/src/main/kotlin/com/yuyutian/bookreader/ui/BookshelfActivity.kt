package com.yuyutian.bookreader.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yuyutian.bookreader.R
import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.dao.DaoFactory
import com.yuyutian.bookreader.util.LocalBookImporter
import com.yuyutian.bookreader.util.ImportResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 书架 Activity
 * 显示书籍列表，支持添加和删除书籍
 */
class BookshelfActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View
    private lateinit var addBookFab: FloatingActionButton
    private lateinit var adapter: BookAdapter
    private val bookDao = DaoFactory.getBookDao()
    private val importer = LocalBookImporter(this)

    private val scope = CoroutineScope(Dispatchers.Main)
    private var loadJob: Job? = null
    private var isLoading = false  // 防止重复加载

    // 使用新的 Activity Result API
    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { importBook(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookshelf)

        setSupportActionBar(findViewById(R.id.toolbar))

        recyclerView = findViewById(R.id.bookshelfRecyclerView)
        emptyState = findViewById(R.id.emptyState)
        addBookFab = findViewById(R.id.addBookFab)

        adapter = BookAdapter(
            onBookClick = { book -> openReader(book) },
            onDeleteClick = { book -> deleteBook(book) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        addBookFab.setOnClickListener {
            selectBookFile()
        }

        Log.d(TAG, "onCreate: 加载书籍列表")
        loadBooks()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: 刷新书籍列表")
        loadBooks()
    }

    private fun selectBookFile() {
        openDocumentLauncher.launch(arrayOf("text/plain", "*/*"))
    }

    private fun importBook(uri: Uri) {
        Log.d(TAG, "导入书籍: $uri")
        // Use GlobalScope to avoid Main dispatcher issues
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                Log.d(TAG, ">>> 开始执行导入...")
                val result = importer.importBook(uri)
                Log.d(TAG, "导入完成，结果: $result")
                withContext(Dispatchers.Main) {
                    when (result) {
                        is ImportResult.Success -> {
                            Toast.makeText(this@BookshelfActivity, "导入成功：${result.book.name}", Toast.LENGTH_SHORT).show()
                            Log.d(TAG, "导入成功，重新加载书籍列表")
                            loadBooks()
                        }
                        is ImportResult.Existing -> {
                            Toast.makeText(this@BookshelfActivity, "书籍已存在：${result.book.name}", Toast.LENGTH_SHORT).show()
                            Log.d(TAG, "书籍已存在: ${result.book.name}")
                        }
                        is ImportResult.Error -> {
                            Toast.makeText(this@BookshelfActivity, result.message, Toast.LENGTH_SHORT).show()
                            Log.e(TAG, "导入失败: ${result.message}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "导入过程异常", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BookshelfActivity, "导入异常：${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadBooks() {
        // 如果正在加载，取消之前的任务
        loadJob?.cancel()
        loadJob = scope.launch {
            // 防止重复加载
            if (isLoading) {
                Log.d(TAG, "正在加载中，跳过")
                return@launch
            }
            isLoading = true
            try {
                Log.d(TAG, "开始加载书籍...")
                val books = bookDao.getAll()
                Log.d(TAG, "加载完成，书籍数量: ${books.size}")
                books.forEach { book ->
                    Log.d(TAG, "  - ${book.name} (${book.bookUrl})")
                }
                adapter.submitList(books)
                // Update empty state visibility
                emptyState.visibility = if (books.isEmpty()) View.VISIBLE else View.GONE
                recyclerView.visibility = if (books.isEmpty()) View.GONE else View.VISIBLE
            } catch (e: Exception) {
                Log.e(TAG, "加载书籍失败", e)
            } finally {
                isLoading = false
            }
        }
    }

    private fun deleteBook(book: Book) {
        loadJob = scope.launch {
            bookDao.delete(book)
            Toast.makeText(this@BookshelfActivity, "已删除：${book.name}", Toast.LENGTH_SHORT).show()
            loadBooks()
        }
    }

    private fun openReader(book: Book) {
        val intent = Intent(this, ReaderActivity::class.java).apply {
            putExtra("bookUrl", book.bookUrl)
            putExtra("bookName", book.name)
        }
        startActivity(intent)
    }

    companion object {
        private const val TAG = "BookshelfActivity"
        private const val REQUEST_SELECT_BOOK = 1001
    }
}

/**
 * 书籍列表适配器
 */
class BookAdapter(
    private val onBookClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    private var books: List<Book> = emptyList()

    fun submitList(newBooks: List<Book>) {
        // 检查列表是否有变化，避免不必要的更新
        if (books == newBooks) {
            return
        }
        books = newBooks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount() = books.size

    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val bookCover: ImageView = itemView.findViewById(R.id.bookCover)
        private val bookTitle: TextView = itemView.findViewById(R.id.bookTitle)
        private val bookAuthor: TextView = itemView.findViewById(R.id.bookAuthor)
        private val bookProgressBar: ProgressBar = itemView.findViewById(R.id.bookProgressBar)
        private val bookProgress: TextView = itemView.findViewById(R.id.bookProgress)
        private val lastReadTime: TextView = itemView.findViewById(R.id.lastReadTime)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)

        fun bind(book: Book) {
            bookTitle.text = book.name ?: "未知书名"
            bookAuthor.text = book.author ?: "未知作者"

            // 计算阅读进度
            val progressPercent = if (book.totalChapterNum > 0) {
                ((book.durChapterIndex.toFloat() / book.totalChapterNum) * 100).toInt()
            } else {
                0
            }
            bookProgressBar.progress = progressPercent
            bookProgress.text = "${progressPercent}%"

            // 格式化最后阅读时间
            lastReadTime.text = if (book.durChapterTime > 0) {
                val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
                "阅读 ${sdf.format(Date(book.durChapterTime))}"
            } else {
                "尚未阅读"
            }

            itemView.setOnClickListener {
                onBookClick(book)
            }

            deleteButton.setOnClickListener {
                onDeleteClick(book)
            }
        }
    }
}
