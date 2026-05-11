package com.yuyutian.bookreader.ui.copilot

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yuyutian.bookreader.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Copilot AI 对话框
 */
class CopilotDialog : DialogFragment() {

    private lateinit var copilotAgent: CopilotAgent
    private lateinit var messagesAdapter: CopilotMessageAdapter

    private var listener: CopilotListener? = null

    enum class MessageRole { USER, ASSISTANT, SYSTEM, TOOL }

    data class ChatMessage(
        val id: String = UUID.randomUUID().toString(),
        val role: MessageRole,
        val content: String,
        val timestamp: Long = System.currentTimeMillis(),
        val toolCalls: List<ToolCall>? = null,
        val isLoading: Boolean = false
    )

    data class ToolCall(
        val id: String,
        val name: String,
        val input: String
    )

    interface CopilotListener {
        fun onSettingsClicked()
        fun onHistoryClicked()
        fun getBookContext(): BookContext
    }

    data class BookContext(
        val bookTitle: String,
        val currentChapter: String,
        val chapterContent: String,
        val allChapters: List<Pair<Int, String>>
    )

    fun setCopilotListener(listener: CopilotListener) {
        this.listener = listener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        // 初始化 Copilot Agent（在 onAttach 中 context 可用）
        copilotAgent = CopilotAgent(context)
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
        return inflater.inflate(R.layout.dialog_copilot, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupAgent()
    }

    private fun initViews(view: View) {
        val btnBack: ImageButton = view.findViewById(R.id.btnBack)
        val btnHistory: ImageButton = view.findViewById(R.id.btnHistory)
        val btnNewChat: ImageButton = view.findViewById(R.id.btnNewChat)
        val btnSettings: ImageButton = view.findViewById(R.id.btnSettings)
        val modelSpinner: Spinner = view.findViewById(R.id.modelSpinner)
        val messagesRecyclerView: RecyclerView = view.findViewById(R.id.messagesRecyclerView)
        val emptyState: View = view.findViewById(R.id.emptyState)
        val loadingState: View = view.findViewById(R.id.loadingState)
        val inputText: TextView = view.findViewById(R.id.inputText)
        val btnSend: FloatingActionButton = view.findViewById(R.id.btnSend)

        // 返回按钮
        btnBack.setOnClickListener { dismiss() }

        // 历史记录
        btnHistory.setOnClickListener {
            listener?.onHistoryClicked()
        }

        // 新建聊天
        btnNewChat.setOnClickListener {
            messagesAdapter.clearMessages()
            emptyState.visibility = View.VISIBLE
            copilotAgent.clearHistory()
        }

        // 设置
        btnSettings.setOnClickListener {
            listener?.onSettingsClicked()
        }

        // 模型选择
        val models = listOf(
            "Claude 3.5 Sonnet",
            "Claude 3 Opus",
            "Claude 3 Haiku",
            "GPT-4",
            "GPT-3.5 Turbo"
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, models)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        modelSpinner.adapter = adapter

        // 消息列表
        messagesAdapter = CopilotMessageAdapter { message ->
            // 处理消息点击（如有需要）
        }
        messagesRecyclerView.layoutManager = LinearLayoutManager(context).apply {
            stackFromEnd = true
        }
        messagesRecyclerView.adapter = messagesAdapter

        // 输入框变化
        inputText.addTextChangedListener { text ->
            val hasText = !text.isNullOrBlank()
            btnSend.isEnabled = hasText
        }

        // 发送按钮
        btnSend.setOnClickListener {
            val message = inputText.text?.toString()?.trim() ?: return@setOnClickListener
            if (message.isEmpty()) return@setOnClickListener

            // 清空输入框
            inputText.text = ""

            // 添加用户消息
            addUserMessage(message)

            // 发送消息
            sendMessage(message)
        }
    }

    private fun setupAgent() {
        // 监听 Agent 状态
        scope.launch {
            copilotAgent.messages.collect { messages ->
                updateMessages(messages)
            }
        }
    }

    private val scope = CoroutineScope(Dispatchers.Main)

    private fun addUserMessage(content: String) {
        val message = ChatMessage(role = MessageRole.USER, content = content)
        messagesAdapter.addMessage(message)

        // 隐藏空状态
        view?.findViewById<View>(R.id.emptyState)?.visibility = View.GONE

        // 滚动到底部
        scrollToBottom()
    }

    private fun addAssistantMessage(content: String, isLoading: Boolean = false) {
        val message = ChatMessage(role = MessageRole.ASSISTANT, content = content, isLoading = isLoading)
        messagesAdapter.addMessage(message)
        scrollToBottom()
    }

    private fun addLoadingMessage() {
        val message = ChatMessage(role = MessageRole.ASSISTANT, content = "", isLoading = true)
        messagesAdapter.addMessage(message)
        view?.findViewById<View>(R.id.loadingState)?.visibility = View.VISIBLE
        scrollToBottom()
    }

    private fun removeLoadingMessage() {
        view?.findViewById<View>(R.id.loadingState)?.visibility = View.GONE
        messagesAdapter.removeLoadingMessage()
    }

    private fun scrollToBottom() {
        view?.findViewById<RecyclerView>(R.id.messagesRecyclerView)?.post {
            val itemCount = messagesAdapter.itemCount
            if (itemCount > 0) {
                view?.findViewById<RecyclerView>(R.id.messagesRecyclerView)
                    ?.smoothScrollToPosition(itemCount - 1)
            }
        }
    }

    private fun sendMessage(message: String) {
        // 获取书籍上下文
        val context = listener?.getBookContext()

        // 添加加载状态
        addLoadingMessage()

        scope.launch {
            try {
                val response = copilotAgent.chat(message, context)
                removeLoadingMessage()

                // 添加 AI 回复
                if (response.isNotEmpty()) {
                    addAssistantMessage(response)
                }
            } catch (e: Exception) {
                removeLoadingMessage()
                addAssistantMessage("抱歉，发生了错误: ${e.message}")
            }
        }
    }

    private fun updateMessages(messages: List<ChatMessage>) {
        messagesAdapter.submitList(messages.toList())
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.launch {
            copilotAgent.shutdown()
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
        const val TAG = "CopilotDialog"

        fun newInstance(): CopilotDialog {
            return CopilotDialog()
        }
    }
}
