package com.yuyutian.bookreader.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yuyutian.bookreader.R
import com.yuyutian.bookreader.data.dao.DaoFactory
import com.yuyutian.bookreader.data.entities.Book
import com.yuyutian.bookreader.data.entities.BookChapter
import com.yuyutian.bookreader.ui.copilot.CopilotDialog
import com.yuyutian.bookreader.ui.copilot.CopilotSettingsDialog
import com.yuyutian.bookreader.ui.reader.adapter.ChapterAdapter
import com.yuyutian.bookreader.ui.reader.dialog.DirectoryDialog
import com.yuyutian.bookreader.ui.reader.dialog.BookmarkItem
import com.yuyutian.bookreader.ui.reader.dialog.ReaderSettingsDialog
import com.yuyutian.bookreader.ui.reader.dialog.SearchDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * 阅读器 Activity - 与开源阅读(Legado)体验一致
 * 支持：滚动、点击翻页、仿真翻页
 * 点击左1/3区域=上一页，点击中1/3=显示设置，点击右1/3=下一页
 */
class ReaderActivity : AppCompatActivity(),
    DirectoryDialog.DirectoryListener,
    SearchDialog.SearchListener,
    ReaderSettingsDialog.SettingsListener,
    CopilotDialog.CopilotListener {

    // Views
    private lateinit var contentScrollView: NestedScrollView
    private lateinit var chapterTitleView: TextView
    private lateinit var chapterContentView: TextView
    private lateinit var progressText: TextView
    private lateinit var progressSeekBar: SeekBar
    private lateinit var modeLabel: TextView
    private lateinit var prevButton: View
    private lateinit var nextButton: View
    private lateinit var modeButton: View
    private lateinit var fontButton: View
    private lateinit var bgButton: View
    private lateinit var paragraphButton: View
    private lateinit var topBar: com.google.android.material.appbar.MaterialToolbar
    private lateinit var toolbarButtons: View
    private lateinit var bottomBar: View
    private lateinit var pageContainer: View
    private lateinit var centerClickArea: View

    // 顶部工具栏视图
    private var bookTitle: TextView? = null
    private var chapterInfoBar: View? = null
    private var sourceUrl: TextView? = null
    private var bookSourceName: TextView? = null

    // 底部导航视图
    private var navDirectory: View? = null
    private var navSearch: View? = null
    private var navSettings: View? = null
    private var navCopilot: View? = null

    // 工具栏按钮
    private var btnChangeSource: ImageButton? = null
    private var btnFilter: ImageButton? = null
    private var btnDownload: ImageButton? = null
    private var btnMore: ImageButton? = null

    // Panels
    private lateinit var fontPanel: View
    private lateinit var bgPanel: View
    private lateinit var paragraphPanel: View
    private lateinit var fontSizeSeekBar: SeekBar
    private lateinit var fontSizeValue: TextView
    private lateinit var lineSpacingSeekBar: SeekBar
    private lateinit var lineSpacingValue: TextView
    private lateinit var bgColorPreview: View
    private lateinit var bgOptionLabel: TextView

    // Data
    private val bookDao = DaoFactory.getBookDao()
    private val chapterDao = DaoFactory.getBookChapterDao()
    private lateinit var configManager: ReaderConfigManager
    private var config = ReaderConfig()

    private var bookUrl: String = ""
    private var book: Book? = null
    private var currentChapter: BookChapter? = null
    private var chapterIndex: Int = 0
    private var chapterCount: Int = 0
    private var chapters: List<BookChapter> = emptyList()

    private val scope = CoroutineScope(Dispatchers.Main)
    private var loadJob: Job? = null
    private var gestureDetector: GestureDetector? = null

    // 仿真翻页
    private var isFlipping = false
    private var currentPageBitmap: Bitmap? = null
    private var nextPageBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        configManager = ReaderConfigManager.getInstance(this)
        config = configManager.loadConfig()

        initViews()
        initListeners()
        applyConfig()

        bookUrl = intent.getStringExtra("bookUrl") ?: ""
        if (bookUrl.isEmpty()) {
            Toast.makeText(this, "书籍信息无效", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 保持亮屏
        if (config.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        loadJob = scope.launch { initReader() }
    }

    private fun initViews() {
        contentScrollView = findViewById(R.id.contentScrollView)
        pageContainer = findViewById(R.id.pageContainer)
        centerClickArea = findViewById(R.id.centerClickArea)
        chapterContentView = findViewById(R.id.chapterContent)
        progressText = findViewById(R.id.progressText)
        progressSeekBar = findViewById(R.id.progressSeekBar)
        modeLabel = findViewById(R.id.modeLabel)
        prevButton = findViewById(R.id.prevButton)
        nextButton = findViewById(R.id.nextButton)
        modeButton = findViewById(R.id.modeButton)
        fontButton = findViewById(R.id.fontButton)
        bgButton = findViewById(R.id.bgButton)
        paragraphButton = findViewById(R.id.paragraphButton)
        topBar = findViewById(R.id.topBar)
        toolbarButtons = findViewById(R.id.toolbarButtons)
        bottomBar = findViewById(R.id.bottomBar)

        // 顶部工具栏视图
        bookTitle = findViewById(R.id.bookTitle)
        chapterInfoBar = findViewById(R.id.chapterInfoBar)
        chapterTitleView = findViewById(R.id.chapterTitle)
        sourceUrl = findViewById(R.id.sourceUrl)
        bookSourceName = findViewById(R.id.bookSourceName)

        // 底部导航视图
        navDirectory = findViewById(R.id.navDirectory)
        navSearch = findViewById(R.id.navSearch)
        navSettings = findViewById(R.id.navSettings)
        navCopilot = findViewById(R.id.navCopilot)

        // 工具栏按钮
        btnChangeSource = findViewById(R.id.btnChangeSource)
        btnFilter = findViewById(R.id.btnFilter)
        btnDownload = findViewById(R.id.btnDownload)
        btnMore = findViewById(R.id.btnMore)

        // Panels
        fontPanel = findViewById(R.id.fontPanel)
        bgPanel = findViewById(R.id.bgPanel)
        paragraphPanel = findViewById(R.id.paragraphPanel)
        fontSizeSeekBar = findViewById(R.id.fontSizeSeekBar)
        fontSizeValue = findViewById(R.id.fontSizeValue)
        lineSpacingSeekBar = findViewById(R.id.lineSpacingSeekBar)
        lineSpacingValue = findViewById(R.id.lineSpacingValue)
        bgColorPreview = findViewById(R.id.bgColorPreview)
        bgOptionLabel = findViewById(R.id.bgOptionLabel)

        // Gesture detector
        gestureDetector = GestureDetector(this, ReaderGestureListener())
    }

    private fun initListeners() {
        // 触摸事件统一处理
        contentScrollView.setOnTouchListener { _, event ->
            gestureDetector?.onTouchEvent(event)
            false
        }

        // 中心点击区域 - 显示/隐藏工具栏
        centerClickArea.setOnClickListener { toggleBars() }

        // 返回
        topBar.setNavigationOnClickListener { finish() }

        // 上一章/下一章
        prevButton.setOnClickListener { loadPrevChapter() }
        nextButton.setOnClickListener { loadNextChapter() }

        // 进度条
        progressSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    progressText.text = "${progress}%"
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val targetChapter = ((seekBar?.progress ?: 0) * (chapterCount - 1)) / 100
                loadJob = scope.launch { loadChapter(targetChapter) }
            }
        })

        // 滚动监听
        contentScrollView.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, _, _, _ ->
            if (topBar.visibility == View.VISIBLE) {
                hideAllPanels()
            }
            updateScrollProgress()
        })

        // 设置按钮
        modeButton.setOnClickListener { cyclePageMode() }
        fontButton.setOnClickListener { togglePanel(fontPanel) }
        bgButton.setOnClickListener { togglePanel(bgPanel) }
        paragraphButton.setOnClickListener { togglePanel(paragraphPanel) }

        // 底部导航按钮
        navDirectory?.setOnClickListener { showDirectoryDialog() }
        navSearch?.setOnClickListener { showSearchDialog() }
        navSettings?.setOnClickListener { showReaderSettingsDialog() }
        navCopilot?.setOnClickListener { showCopilotDialog() }

        // 顶部工具栏按钮
        btnChangeSource?.setOnClickListener { showChangeSourceDialog() }
        btnFilter?.setOnClickListener { showFilterDialog() }
        btnDownload?.setOnClickListener { downloadChapter() }
        btnMore?.setOnClickListener { showMoreMenu() }

        // 字体大小
        fontSizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val fontSize = 12 + progress
                    fontSizeValue.text = "${fontSize}sp"
                    chapterContentView.textSize = fontSize.toFloat()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val fontSize = 12 + (seekBar?.progress ?: 6)
                config.fontSize = fontSize
                configManager.saveConfig(config)
            }
        })

        // 行间距
        lineSpacingSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val spacing = progress.toFloat()
                    lineSpacingValue.text = "${spacing}dp"
                    chapterContentView.setLineSpacing(spacing, 1f)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val spacing = (seekBar?.progress ?: 8).toFloat()
                config.lineSpacingExtra = spacing
                configManager.saveConfig(config)
            }
        })

        // 背景选项
        listOf(R.id.bgOption0, R.id.bgOption1, R.id.bgOption2, R.id.bgOption3).forEach { id ->
            findViewById<View>(id)?.setOnClickListener { view ->
                val bgIndex = view.tag.toString().toIntOrNull() ?: 0
                setBackground(bgIndex)
            }
        }
    }

    private fun applyConfig() {
        // 翻页模式
        updateModeLabel()
        updatePageMode()

        // 字体大小
        val fontProgress = config.fontSize - 12
        fontSizeSeekBar.progress = fontProgress.coerceIn(0, 24)
        fontSizeValue.text = "${config.fontSize}sp"
        chapterContentView.textSize = config.fontSize.toFloat()

        // 行间距
        lineSpacingSeekBar.progress = config.lineSpacingExtra.toInt().coerceIn(0, 20)
        lineSpacingValue.text = "${config.lineSpacingExtra.toInt()}dp"
        chapterContentView.setLineSpacing(config.lineSpacingExtra, 1f)

        // 背景颜色
        applyBackground(config.backgroundColor)
    }

    // ========== 工具栏 ==========

    private fun toggleBars() {
        if (topBar.visibility == View.VISIBLE) {
            hideBars()
        } else {
            showBars()
        }
    }

    private fun showBars() {
        hideAllPanels()
        topBar.visibility = View.VISIBLE
        toolbarButtons.visibility = View.VISIBLE
        chapterInfoBar?.visibility = View.VISIBLE
        bottomBar.visibility = View.VISIBLE
    }

    private fun hideBars() {
        topBar.visibility = View.GONE
        toolbarButtons.visibility = View.GONE
        chapterInfoBar?.visibility = View.GONE
        bottomBar.visibility = View.GONE
        hideAllPanels()
    }

    private fun hideAllPanels() {
        fontPanel.visibility = View.GONE
        bgPanel.visibility = View.GONE
        paragraphPanel.visibility = View.GONE
    }

    private fun togglePanel(panel: View) {
        if (panel.visibility == View.VISIBLE) {
            panel.visibility = View.GONE
        } else {
            hideAllPanels()
            panel.visibility = View.VISIBLE
        }
    }

    // ========== 翻页模式 ==========

    private fun cyclePageMode() {
        // 循环切换：滚动 -> 点击 -> 仿真 -> 滚动
        config.pageTurnMode = when (config.pageTurnMode) {
            ReaderConfig.MODE_SCROLL -> ReaderConfig.MODE_TAP
            ReaderConfig.MODE_TAP -> ReaderConfig.MODE_SIMULATION
            ReaderConfig.MODE_SIMULATION -> ReaderConfig.MODE_SCROLL
            else -> ReaderConfig.MODE_TAP
        }
        configManager.saveConfig(config)
        updateModeLabel()
        updatePageMode()
        Toast.makeText(this, ReaderConfig.getPageModeName(config.pageTurnMode), Toast.LENGTH_SHORT).show()
    }

    private fun updateModeLabel() {
        modeLabel.text = ReaderConfig.getPageModeName(config.pageTurnMode)
    }

    private fun updatePageMode() {
        // 仿真模式下禁用滚动条
        contentScrollView.isVerticalScrollBarEnabled = config.pageTurnMode != ReaderConfig.MODE_SIMULATION
    }

    // ========== 背景颜色 ==========

    private fun setBackground(bgIndex: Int) {
        config.backgroundColor = bgIndex
        configManager.saveConfig(config)
        applyBackground(bgIndex)
    }

    private fun applyBackground(bgIndex: Int) {
        val scheme = ReaderColors.getScheme(bgIndex)
        contentScrollView.setBackgroundColor(scheme.bgColor)
        chapterContentView.setBackgroundColor(scheme.bgColor)
        chapterContentView.setTextColor(scheme.textColor)
        bgColorPreview.setBackgroundColor(scheme.bgColor)
        bgOptionLabel.text = scheme.hint
    }

    // ========== 翻页逻辑 ==========

    private fun pageDown() {
        when (config.pageTurnMode) {
            ReaderConfig.MODE_SCROLL -> scrollPageDown()
            ReaderConfig.MODE_TAP -> scrollPageDown()
            ReaderConfig.MODE_SIMULATION -> simulationPageDown()
        }
    }

    private fun pageUp() {
        when (config.pageTurnMode) {
            ReaderConfig.MODE_SCROLL -> scrollPageUp()
            ReaderConfig.MODE_TAP -> scrollPageUp()
            ReaderConfig.MODE_SIMULATION -> simulationPageUp()
        }
    }

    // 滚动翻页/点击翻页
    private fun scrollPageDown() {
        val scrollView = contentScrollView
        val currentY = scrollView.scrollY
        val maxY = (scrollView.getChildAt(0)?.height ?: 0) - scrollView.height
        val pageStep = (scrollView.height * 0.9).toInt()

        val targetY = minOf(currentY + pageStep, max(maxY, 0))
        scrollView.smoothScrollTo(0, targetY)

        // 延迟检查是否到达底部
        contentScrollView.postDelayed({
            val newY = scrollView.scrollY
            val newMaxY = (scrollView.getChildAt(0)?.height ?: 0) - scrollView.height
            if (newY >= newMaxY - 10) {
                loadNextChapterInternal()
            }
        }, 350)
    }

    private fun scrollPageUp() {
        val scrollView = contentScrollView
        val currentY = scrollView.scrollY
        val pageStep = (scrollView.height * 0.9).toInt()

        val targetY = maxOf(currentY - pageStep, 0)
        scrollView.smoothScrollTo(0, targetY)
    }

    private fun updateScrollProgress() {
        val scrollView = contentScrollView
        val content = scrollView.getChildAt(0) ?: return
        val totalHeight = content.height - scrollView.height
        if (totalHeight <= 0) return

        val progress = (scrollView.scrollY * 100 / totalHeight).coerceIn(0, 100)
        val globalProgress = if (chapterCount > 1) {
            (chapterIndex * 100 + progress) / chapterCount
        } else {
            progress
        }
        progressSeekBar.progress = globalProgress
        progressText.text = "${chapterIndex + 1}/$chapterCount"
    }

    // ========== 仿真翻页 ==========

    private fun simulationPageDown() {
        if (isFlipping) return
        if (chapterIndex >= chapterCount - 1) {
            Toast.makeText(this, "已是最后一章", Toast.LENGTH_SHORT).show()
            return
        }
        isFlipping = true

        // 截图当前页面
        captureCurrentPage { currentBitmap ->
            if (currentBitmap == null) {
                isFlipping = false
                return@captureCurrentPage
            }

            // 预加载下一页内容
            preloadNextChapter {
                performPageFlipAnimation(currentBitmap, nextPageBitmap, isNext = true)
            }
        }
    }

    private fun simulationPageUp() {
        if (isFlipping) return
        if (chapterIndex <= 0) {
            Toast.makeText(this, "已是第一章", Toast.LENGTH_SHORT).show()
            return
        }
        isFlipping = true

        preloadPrevChapter {
            captureCurrentPage { currentBitmap ->
                if (currentBitmap == null) {
                    isFlipping = false
                    return@captureCurrentPage
                }
                performPageFlipAnimation(currentBitmap, nextPageBitmap, isNext = false)
            }
        }
    }

    private fun captureCurrentPage(callback: (Bitmap?) -> Unit) {
        val view = contentScrollView
        try {
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            callback(bitmap)
        } catch (e: Exception) {
            callback(null)
        }
    }

    private fun preloadNextChapter(callback: () -> Unit) {
        scope.launch {
            val savedChapter = currentChapter
            loadChapter(chapterIndex + 1, preloadOnly = true)
            withContext(Dispatchers.Main) {
                captureCurrentPage { bitmap ->
                    nextPageBitmap = bitmap
                    callback()
                }
            }
            // 恢复到当前章节
            if (savedChapter != null) {
                currentChapter = savedChapter
            }
        }
    }

    private fun preloadPrevChapter(callback: () -> Unit) {
        scope.launch {
            val savedChapter = currentChapter
            loadChapter(chapterIndex - 1, preloadOnly = true)
            withContext(Dispatchers.Main) {
                captureCurrentPage { bitmap ->
                    nextPageBitmap = bitmap
                    callback()
                }
            }
            // 恢复到当前章节
            if (savedChapter != null) {
                currentChapter = savedChapter
            }
        }
    }

    private fun performPageFlipAnimation(currentBitmap: Bitmap, nextBitmap: Bitmap?, isNext: Boolean) {
        // 创建仿真翻页视图
        val flipView = SimulationPageView(this).apply {
            setBitmaps(currentBitmap, nextBitmap)
        }

        val parent = contentScrollView.parent as? android.widget.FrameLayout
        parent?.addView(flipView, android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // 执行翻页动画
        flipView.startFlip(isNext) {
            parent?.removeView(flipView)
            // 加载目标章节
            if (isNext) {
                loadNextChapterInternal()
            } else {
                loadPrevChapterInternal()
            }
            isFlipping = false
        }
    }

    // ========== 目录 ==========

    // ========== 新对话框方法 ==========

    private fun showDirectoryDialog() {
        if (chapters.isEmpty()) {
            Toast.makeText(this, "暂无目录", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = DirectoryDialog.newInstance()
        dialog.setDirectoryListener(this)
        dialog.setChapters(chapters)
        dialog.setCurrentChapterIndex(chapterIndex)
        dialog.show(supportFragmentManager, DirectoryDialog.TAG)
    }

    private fun showSearchDialog() {
        val dialog = SearchDialog.newInstance()
        dialog.setSearchListener(this)
        dialog.show(supportFragmentManager, SearchDialog.TAG)
    }

    private fun showReaderSettingsDialog() {
        val dialog = ReaderSettingsDialog.newInstance()
        dialog.setSettingsListener(this)
        dialog.show(supportFragmentManager, ReaderSettingsDialog.TAG)
    }

    private fun showCopilotDialog() {
        val dialog = CopilotDialog.newInstance()
        dialog.setCopilotListener(this)
        dialog.show(supportFragmentManager, CopilotDialog.TAG)
    }

    private fun showCopilotSettingsDialog() {
        val dialog = CopilotSettingsDialog.newInstance()
        dialog.show(supportFragmentManager, CopilotSettingsDialog.TAG)
    }

    // ========== 顶部工具栏按钮 ==========

    private fun showChangeSourceDialog() {
        Toast.makeText(this, "换源功能开发中", Toast.LENGTH_SHORT).show()
    }

    private fun showFilterDialog() {
        Toast.makeText(this, "筛选功能开发中", Toast.LENGTH_SHORT).show()
    }

    private fun downloadChapter() {
        Toast.makeText(this, "下载功能开发中", Toast.LENGTH_SHORT).show()
    }

    private fun showMoreMenu() {
        // 显示更多菜单（更新目录、添加书签、编辑内容、拉取云端、净化、AI矫正）
        val popup = android.widget.PopupMenu(this, btnMore)
        popup.menu.add(0, 1, 0, "更新目录")
        popup.menu.add(0, 2, 1, "添加书签")
        popup.menu.add(0, 3, 2, "编辑内容")
        popup.menu.add(0, 4, 3, "拉取云端进度")
        popup.menu.add(0, 5, 4, "智能净化")
        popup.menu.add(0, 6, 5, "AI矫正")
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> { Toast.makeText(this, "更新目录", Toast.LENGTH_SHORT).show(); true }
                2 -> { addBookmark(); true }
                3 -> { Toast.makeText(this, "编辑内容", Toast.LENGTH_SHORT).show(); true }
                4 -> { Toast.makeText(this, "拉取云端进度", Toast.LENGTH_SHORT).show(); true }
                5 -> { Toast.makeText(this, "智能净化", Toast.LENGTH_SHORT).show(); true }
                6 -> { aiCorrectText(); true }
                else -> false
            }
        }
        popup.show()
    }

    private fun addBookmark() {
        Toast.makeText(this, "已添加书签：${currentChapter?.title}", Toast.LENGTH_SHORT).show()
    }

    private fun aiCorrectText() {
        Toast.makeText(this, "AI矫正功能开发中", Toast.LENGTH_SHORT).show()
    }

    // ========== 章节管理 ==========

    private suspend fun initReader() {
        book = withContext(Dispatchers.IO) {
            bookDao.getByUrl(bookUrl)
        }

        if (book == null) {
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ReaderActivity, "书籍不存在", Toast.LENGTH_SHORT).show()
                finish()
            }
            return
        }

        chapters = withContext(Dispatchers.IO) {
            chapterDao.getByBook(bookUrl)
        }

        chapterCount = chapters.size
        if (chapterCount == 0) {
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ReaderActivity, "没有章节", Toast.LENGTH_SHORT).show()
                finish()
            }
            return
        }

        chapterIndex = book!!.durChapterIndex.coerceIn(0, chapterCount - 1)
        loadChapter(chapterIndex)
    }

    private suspend fun loadChapter(index: Int, preloadOnly: Boolean = false) {
        if (index !in chapters.indices) return

        currentChapter = chapters[index]
        chapterIndex = index

        withContext(Dispatchers.Main) {
            updateUI()
            if (!preloadOnly) {
                saveProgress()
                contentScrollView.scrollTo(0, 0)
                updateScrollProgress()
                updatePageMode()
            }
        }
    }

    private fun updateUI() {
        bookTitle?.text = book?.name ?: "未知书籍"
        chapterTitleView.text = currentChapter?.title ?: "未知章节"
        chapterContentView.text = currentChapter?.content ?: "内容加载中..."
    }

    private suspend fun saveProgress() {
        withContext(Dispatchers.IO) {
            book?.let { b ->
                val updated = Book(
                    bookUrl = b.bookUrl,
                    name = b.name,
                    author = b.author,
                    coverUrl = b.coverUrl,
                    intro = b.intro,
                    durChapterIndex = chapterIndex,
                    durChapterPos = contentScrollView.scrollY,
                    durChapterTime = System.currentTimeMillis(),
                    durChapterTitle = currentChapter?.title,
                    group = b.group,
                    latestChapterTime = b.latestChapterTime,
                    totalChapterNum = b.totalChapterNum
                )
                bookDao.update(updated)
            }
        }
    }

    private fun loadNextChapterInternal() {
        if (chapterIndex < chapterCount - 1) {
            loadJob = scope.launch { loadChapter(chapterIndex + 1) }
        } else {
            Toast.makeText(this, "已是最后一章", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPrevChapterInternal() {
        if (chapterIndex > 0) {
            loadJob = scope.launch {
                loadChapter(chapterIndex - 1)
                // 滚动到章节底部
                contentScrollView.post {
                    val bottom = (contentScrollView.getChildAt(0)?.height ?: 0) - contentScrollView.height
                    contentScrollView.scrollTo(0, max(bottom, 0))
                }
            }
        } else {
            Toast.makeText(this, "已是第一章", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPrevChapter() {
        if (chapterIndex > 0) {
            loadJob = scope.launch { loadChapter(chapterIndex - 1) }
        }
    }

    private fun loadNextChapter() {
        if (chapterIndex < chapterCount - 1) {
            loadJob = scope.launch { loadChapter(chapterIndex + 1) }
        }
    }

    // ========== 手势处理 ==========

    inner class ReaderGestureListener : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            val viewWidth = contentScrollView.width
            val x = e.x
            val leftZone = viewWidth / 3
            val rightZone = viewWidth * 2 / 3

            when (config.pageTurnMode) {
                ReaderConfig.MODE_SCROLL -> {
                    // 滚动模式下单击中间区域显示设置
                    if (x >= leftZone && x <= rightZone) {
                        toggleBars()
                    }
                    return true
                }
                ReaderConfig.MODE_TAP, ReaderConfig.MODE_SIMULATION -> {
                    // 点击/仿真模式：左1/3=上一页，中1/3=设置，右1/3=下一页
                    if (x < leftZone) {
                        pageUp()
                    } else if (x > rightZone) {
                        pageDown()
                    } else {
                        toggleBars()
                    }
                    return true
                }
            }
            return false
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (config.pageTurnMode == ReaderConfig.MODE_SIMULATION) {
                // 仿真模式下支持滑动翻页
                val dx = e2.x - (e1?.x ?: e2.x)
                val dy = e2.y - (e1?.y ?: e2.y)
                if (abs(dx) > abs(dy) && abs(dx) > 100) {
                    if (dx < 0) {
                        simulationPageDown()
                    } else {
                        simulationPageUp()
                    }
                    return true
                }
            }
            return false
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            toggleBars()
            return true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        loadJob?.cancel()
        currentPageBitmap?.recycle()
        nextPageBitmap?.recycle()
    }

    // ========== DirectoryDialog.DirectoryListener ==========

    override fun onChapterSelected(chapter: BookChapter, index: Int) {
        loadJob = scope.launch { loadChapter(index) }
    }

    override fun onBookmarkSelected(bookmark: BookmarkItem) {
        loadJob = scope.launch { loadChapter(bookmark.chapterIndex) }
    }

    // ========== SearchDialog.SearchListener ==========

    override fun onSearch(query: String, mode: SearchDialog.SearchMode): List<SearchDialog.SearchResult> {
        // 实现搜索逻辑
        val results = mutableListOf<SearchDialog.SearchResult>()
        chapters.forEachIndexed { index, chapter ->
            val content = chapter.content ?: ""
            if (content.contains(query, ignoreCase = true)) {
                // 简单计算匹配次数
                val lowerContent = content.lowercase()
                val lowerQuery = query.lowercase()
                var matchCount = 0
                var pos = 0
                while (lowerContent.indexOf(lowerQuery, pos).also { pos = it } != -1) {
                    matchCount++
                    pos += 1
                }
                val startIndex = content.indexOf(query, ignoreCase = true)
                val contextText = content.substring(
                    maxOf(0, startIndex - 20),
                    minOf(content.length, startIndex + query.length + 20)
                )
                results.add(
                    SearchDialog.SearchResult(
                        chapterIndex = index,
                        chapterTitle = chapter.title,
                        matchedContent = "...$contextText...",
                        matchCount = matchCount
                    )
                )
            }
        }
        return results
    }

    override fun onResultSelected(result: SearchDialog.SearchResult) {
        loadJob = scope.launch { loadChapter(result.chapterIndex) }
    }

    override fun onSearchHistoryAdded(query: String) {
        // 保存搜索历史
    }

    override fun getSearchHistory(): List<String> {
        return emptyList() // 从 SharedPreferences 读取
    }

    override fun clearSearchHistory() {
        // 清除搜索历史
    }

    // ========== ReaderSettingsDialog.SettingsListener ==========

    override fun onConfigChanged(config: ReaderConfig) {
        this.config = config
        configManager.saveConfig(config)
        applyConfig()
    }

    override fun getCurrentConfig(): ReaderConfig {
        return config
    }

    // ========== CopilotDialog.CopilotListener ==========

    override fun onSettingsClicked() {
        showCopilotSettingsDialog()
    }

    override fun onHistoryClicked() {
        // 显示聊天历史
    }

    override fun getBookContext(): CopilotDialog.BookContext {
        return CopilotDialog.BookContext(
            bookTitle = book?.name ?: "",
            currentChapter = currentChapter?.title ?: "",
            chapterContent = currentChapter?.content ?: "",
            allChapters = chapters.mapIndexed { index, chapter -> index to chapter.title }
        )
    }
}

/**
 * 仿真翻页自定义视图
 */
class SimulationPageView(private val context: android.content.Context) : View(context) {

    private var currentBitmap: Bitmap? = null
    private var nextBitmap: Bitmap? = null
    private var flipProgress = 0f
    private var isNext = true
    private var onFlipComplete: (() -> Unit)? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun setBitmaps(current: Bitmap?, next: Bitmap?) {
        currentBitmap = current
        nextBitmap = next
        invalidate()
    }

    fun startFlip(next: Boolean, complete: () -> Unit) {
        isNext = next
        onFlipComplete = complete
        flipProgress = 0f

        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 300
            addUpdateListener { animator ->
                flipProgress = animator.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    complete()
                }
            })
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (isNext) {
            // 向前翻页
            nextBitmap?.let { canvas.drawBitmap(it, 0f, 0f, paint) }

            if (flipProgress > 0) {
                val clipWidth = (width * flipProgress).toInt()

                // 绘制阴影
                val shadowGradient = LinearGradient(
                    (width - clipWidth).toFloat(), 0f,
                    width.toFloat(), 0f,
                    intArrayOf(Color.TRANSPARENT, Color.argb((flipProgress * 80).toInt(), 0, 0, 0)),
                    null,
                    Shader.TileMode.CLAMP
                )
                shadowPaint.shader = shadowGradient
                shadowPaint.alpha = 255
                canvas.drawRect((width - clipWidth).toFloat(), 0f, width.toFloat(), height.toFloat(), shadowPaint)

                // 翻页卷曲效果
                canvas.drawColor(Color.argb((flipProgress * 150).toInt(), 0, 0, 0))
            }
        } else {
            // 向后翻页
            nextBitmap?.let { canvas.drawBitmap(it, 0f, 0f, paint) }

            if (flipProgress > 0) {
                val clipWidth = (width * flipProgress).toInt()

                // 绘制阴影
                val shadowGradient = LinearGradient(
                    0f, 0f,
                    clipWidth.toFloat(), 0f,
                    intArrayOf(Color.argb((flipProgress * 80).toInt(), 0, 0, 0), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                shadowPaint.shader = shadowGradient
                shadowPaint.alpha = 255
                canvas.drawRect(0f, 0f, clipWidth.toFloat(), height.toFloat(), shadowPaint)

                canvas.drawColor(Color.argb((flipProgress * 150).toInt(), 0, 0, 0))
            }
        }
    }
}
