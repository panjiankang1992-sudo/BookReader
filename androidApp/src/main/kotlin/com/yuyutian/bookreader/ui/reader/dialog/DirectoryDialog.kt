package com.yuyutian.bookreader.ui.reader.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.yuyutian.bookreader.R
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.ui.reader.adapter.ChapterAdapter

/**
 * 目录对话框
 * 支持目录和书签两个页签
 */
class DirectoryDialog : DialogFragment() {

    private var listener: DirectoryListener? = null
    private var chapters: List<BookChapter> = emptyList()
    private var bookmarks: List<BookmarkItem> = emptyList()
    private var currentChapterIndex: Int = 0
    private var isAscending: Boolean = true

    interface DirectoryListener {
        fun onChapterSelected(chapter: BookChapter, index: Int)
        fun onBookmarkSelected(bookmark: BookmarkItem)
    }

    fun setDirectoryListener(listener: DirectoryListener) {
        this.listener = listener
    }

    fun getListener(): DirectoryListener? = listener

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is DirectoryListener) {
            listener = context
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.apply {
                setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
                setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_directory, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tabLayout: TabLayout = view.findViewById(R.id.tabLayout)
        val viewPager: ViewPager2 = view.findViewById(R.id.viewPager)
        val btnBack: ImageButton = view.findViewById(R.id.btnBack)
        val btnSort: ImageButton = view.findViewById(R.id.btnSort)

        // 返回按钮
        btnBack.setOnClickListener { dismiss() }

        // 排序按钮 - 显示排序方向并更新
        btnSort.setOnClickListener {
            isAscending = !isAscending
            // 重新排序章节列表
            chapters = if (isAscending) {
                chapters.sortedBy { it.index }
            } else {
                chapters.sortedByDescending { it.index }
            }
            // 更新适配器
            (viewPager.adapter as? DirectoryPagerAdapter)?.updateChapters(chapters)
        }

        // 设置 ViewPager
        val adapter = DirectoryPagerAdapter(this)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "目录"
                1 -> "书签"
                else -> ""
            }
        }.attach()
    }

    fun setChapters(chapters: List<BookChapter>) {
        this.chapters = chapters
    }

    fun setBookmarks(bookmarks: List<BookmarkItem>) {
        this.bookmarks = bookmarks
    }

    fun setCurrentChapterIndex(index: Int) {
        this.currentChapterIndex = index
    }

    fun getChapters(): List<BookChapter> = chapters

    fun getBookmarks(): List<BookmarkItem> = bookmarks

    fun getCurrentChapterIndex(): Int = currentChapterIndex

    fun isAscending(): Boolean = isAscending

    fun toggleSort() {
        isAscending = !isAscending
        chapters = if (isAscending) {
            chapters.sortedBy { it.index }
        } else {
            chapters.sortedByDescending { it.index }
        }
    }

    override fun show(fragmentManager: FragmentManager, tag: String?) {
        try {
            super.show(fragmentManager, tag)
        } catch (e: Exception) {
            // Dialog already showing
        }
    }

    companion object {
        const val TAG = "DirectoryDialog"

        fun newInstance(): DirectoryDialog {
            return DirectoryDialog()
        }
    }
}

/**
 * 书签项
 */
data class BookmarkItem(
    val id: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val bookTitle: String,
    val content: String,
    val position: Int,
    val createdAt: Long
)

/**
 * ViewPager 适配器
 */
class DirectoryPagerAdapter(
    private val dialog: DirectoryDialog
) : FragmentStateAdapter(dialog) {

    private var chapterListFragment: ChapterListFragment? = null

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): androidx.fragment.app.Fragment {
        return when (position) {
            0 -> ChapterListFragment.newInstance().also { chapterListFragment = it }
            1 -> BookmarkListFragment.newInstance()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }

    fun toggleSort() {
        dialog.toggleSort()
    }

    fun updateChapters(chapters: List<BookChapter>) {
        chapterListFragment?.updateChapters(chapters)
    }
}

/**
 * 章节列表 Fragment
 */
class ChapterListFragment : androidx.fragment.app.Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChapterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        recyclerView = RecyclerView(requireContext()).apply {
            layoutManager = LinearLayoutManager(context)
            clipToPadding = false
            setPadding(0, 8, 0, 8)
        }
        return recyclerView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dialog = parentFragment as? DirectoryDialog ?: return

        adapter = ChapterAdapter(
            chapters = dialog.getChapters(),
            currentIndex = dialog.getCurrentChapterIndex(),
            onChapterClick = { chapter, index ->
                dialog.getListener()?.onChapterSelected(chapter, index)
                dialog.dismiss()
            }
        )
        recyclerView.adapter = adapter

        // 滚动到当前章节
        scrollToCurrentChapter(dialog.getCurrentChapterIndex())
    }

    fun scrollToCurrentChapter(currentIndex: Int) {
        recyclerView.post {
            if (currentIndex >= 0 && currentIndex < adapter.itemCount) {
                // 使用 smoothScrollToPosition 让滚动更平滑，同时滚动到中间位置
                val layoutManager = recyclerView.layoutManager as? LinearLayoutManager
                layoutManager?.scrollToPositionWithOffset(currentIndex, 200)
            }
        }
    }

    fun updateChapters(chapters: List<BookChapter>) {
        if (::adapter.isInitialized) {
            val currentIdx = adapter.getCurrentIndex()
            adapter.updateChapters(chapters, currentIdx)
        }
    }

    companion object {
        fun newInstance() = ChapterListFragment()
    }
}

/**
 * 书签列表 Fragment
 */
class BookmarkListFragment : androidx.fragment.app.Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookmarkAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        recyclerView = RecyclerView(requireContext()).apply {
            layoutManager = LinearLayoutManager(context)
            clipToPadding = false
            setPadding(0, 8, 0, 8)
        }
        return recyclerView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dialog = parentFragment as? DirectoryDialog ?: return

        adapter = BookmarkAdapter(
            bookmarks = dialog.getBookmarks(),
            onBookmarkClick = { bookmark ->
                dialog.getListener()?.onBookmarkSelected(bookmark)
                dialog.dismiss()
            }
        )
        recyclerView.adapter = adapter
    }

    companion object {
        fun newInstance() = BookmarkListFragment()
    }
}

/**
 * 书签适配器
 */
class BookmarkAdapter(
    private val bookmarks: List<BookmarkItem>,
    private val onBookmarkClick: (BookmarkItem) -> Unit
) : RecyclerView.Adapter<BookmarkAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val chapterTitle: TextView = itemView.findViewById(R.id.chapterTitle)
        val content: TextView = itemView.findViewById(R.id.chapterIndex)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chapter, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bookmark = bookmarks[position]
        holder.chapterTitle.text = bookmark.chapterTitle
        holder.content.text = bookmark.content.take(50)

        holder.itemView.setOnClickListener {
            onBookmarkClick(bookmark)
        }
    }

    override fun getItemCount(): Int = bookmarks.size
}
