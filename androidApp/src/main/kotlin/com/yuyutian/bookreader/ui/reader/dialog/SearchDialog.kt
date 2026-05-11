package com.yuyutian.bookreader.ui.reader.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import com.yuyutian.bookreader.R

/**
 * 搜索对话框
 * 支持智能搜索和关键字搜索
 */
class SearchDialog : DialogFragment() {

    private var listener: SearchListener? = null
    private var searchMode = SearchMode.SMART

    enum class SearchMode {
        SMART,  // 智能搜索
        KEYWORD // 关键字搜索
    }

    data class SearchResult(
        val chapterIndex: Int,
        val chapterTitle: String,
        val matchedContent: String,
        val matchCount: Int
    )

    interface SearchListener {
        fun onSearch(query: String, mode: SearchMode): List<SearchResult>
        fun onResultSelected(result: SearchResult)
        fun onSearchHistoryAdded(query: String)
        fun getSearchHistory(): List<String>
        fun clearSearchHistory()
    }

    fun setSearchListener(listener: SearchListener) {
        this.listener = listener
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is SearchListener) {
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
        return inflater.inflate(R.layout.dialog_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack: ImageButton = view.findViewById(R.id.btnBack)
        val searchInput: TextInputEditText = view.findViewById(R.id.searchInput)
        val btnSearch: ImageButton = view.findViewById(R.id.btnSearch)
        val modeTabs: TabLayout = view.findViewById(R.id.searchModeTabs)
        val resultsRecyclerView: RecyclerView = view.findViewById(R.id.resultsRecyclerView)
        val historyRecyclerView: RecyclerView = view.findViewById(R.id.historyRecyclerView)
        val emptyState: View = view.findViewById(R.id.emptyState)

        // 返回按钮
        btnBack.setOnClickListener { dismiss() }

        // 搜索模式切换
        modeTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                searchMode = when (tab?.position) {
                    0 -> SearchMode.SMART
                    1 -> SearchMode.KEYWORD
                    else -> SearchMode.SMART
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // 搜索结果适配器
        val resultsAdapter = SearchResultAdapter { result ->
            listener?.onResultSelected(result)
            listener?.onSearchHistoryAdded(searchInput.text?.toString() ?: "")
            dismiss()
        }
        resultsRecyclerView.layoutManager = LinearLayoutManager(context)
        resultsRecyclerView.adapter = resultsAdapter

        // 搜索历史适配器
        val historyAdapter = SearchHistoryAdapter(
            onHistoryClick = { query ->
                searchInput.setText(query)
                performSearch(query)
            },
            onHistoryDelete = { /* 删除历史记录 */ }
        )
        historyRecyclerView.layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
        historyRecyclerView.adapter = historyAdapter

        // 显示搜索历史
        listener?.getSearchHistory()?.let { history ->
            if (history.isNotEmpty()) {
                historyRecyclerView.visibility = View.VISIBLE
                historyAdapter.submitList(history)
            }
        }

        // 输入框变化监听
        searchInput.addTextChangedListener { text ->
            val query = text?.toString() ?: ""
            if (query.isEmpty()) {
                emptyState.visibility = View.VISIBLE
                resultsRecyclerView.visibility = View.GONE
            }
        }

        // 键盘搜索按钮
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchInput.text?.toString() ?: "")
                true
            } else {
                false
            }
        }

        // 搜索按钮
        btnSearch.setOnClickListener {
            performSearch(searchInput.text?.toString() ?: "")
        }

        // 自动聚焦搜索框
        searchInput.requestFocus()
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return

        val results = listener?.onSearch(query, searchMode) ?: emptyList()
        val view = view ?: return

        val resultsRecyclerView: RecyclerView = view.findViewById(R.id.resultsRecyclerView)
        val emptyState: View = view.findViewById(R.id.emptyState)
        val historyRecyclerView: RecyclerView = view.findViewById(R.id.historyRecyclerView)

        // 隐藏历史记录
        historyRecyclerView.visibility = View.GONE

        if (results.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            resultsRecyclerView.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            resultsRecyclerView.visibility = View.VISIBLE
            (resultsRecyclerView.adapter as? SearchResultAdapter)?.submitList(results)
        }

        listener?.onSearchHistoryAdded(query)
    }

    override fun show(fragmentManager: FragmentManager, tag: String?) {
        try {
            super.show(fragmentManager, tag)
        } catch (e: Exception) {
            // Dialog already showing
        }
    }

    companion object {
        const val TAG = "SearchDialog"

        fun newInstance(): SearchDialog {
            return SearchDialog()
        }
    }
}

/**
 * 搜索结果适配器
 */
class SearchResultAdapter(
    private val onResultClick: (SearchDialog.SearchResult) -> Unit
) : RecyclerView.Adapter<SearchResultAdapter.ViewHolder>() {

    private var results = emptyList<SearchDialog.SearchResult>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val chapterTitle: TextView = itemView.findViewById(R.id.chapterTitle)
        val matchedContent: TextView = itemView.findViewById(R.id.matchedContent)
        val matchCount: TextView = itemView.findViewById(R.id.chapterIndex)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = results[position]
        holder.chapterTitle.text = result.chapterTitle
        holder.matchedContent.text = result.matchedContent
        holder.matchCount.text = "匹配 ${result.matchCount} 次"

        holder.itemView.setOnClickListener {
            onResultClick(result)
        }
    }

    override fun getItemCount(): Int = results.size

    fun submitList(newResults: List<SearchDialog.SearchResult>) {
        results = newResults
        notifyDataSetChanged()
    }
}

/**
 * 搜索历史适配器
 */
class SearchHistoryAdapter(
    private val onHistoryClick: (String) -> Unit,
    private val onHistoryDelete: (String) -> Unit
) : RecyclerView.Adapter<SearchHistoryAdapter.ViewHolder>() {

    private var history = emptyList<String>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val text: TextView = itemView.findViewById(R.id.historyText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = history[position]
        holder.text.text = item
        holder.itemView.setOnClickListener {
            onHistoryClick(item)
        }
    }

    override fun getItemCount(): Int = history.size

    fun submitList(newHistory: List<String>) {
        history = newHistory
        notifyDataSetChanged()
    }
}
