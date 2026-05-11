package com.yuyutian.bookreader.ui.copilot

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.yuyutian.bookreader.R

/**
 * Copilot 消息适配器
 */
class CopilotMessageAdapter(
    private val onMessageClick: (CopilotDialog.ChatMessage) -> Unit
) : RecyclerView.Adapter<CopilotMessageAdapter.ViewHolder>() {

    private val messages = mutableListOf<CopilotDialog.ChatMessage>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userContainer: View = itemView.findViewById(R.id.userMessageContainer)
        val userText: TextView = itemView.findViewById(R.id.userMessageText)
        val aiContainer: View = itemView.findViewById(R.id.aiMessageContainer)
        val aiText: TextView = itemView.findViewById(R.id.aiMessageText)
        val toolCallsContainer: LinearLayout = itemView.findViewById(R.id.toolCallsContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_copilot_message, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]

        when (message.role) {
            CopilotDialog.MessageRole.USER -> {
                holder.userContainer.visibility = View.VISIBLE
                holder.aiContainer.visibility = View.GONE
                holder.userText.text = message.content
            }
            CopilotDialog.MessageRole.ASSISTANT -> {
                holder.userContainer.visibility = View.GONE
                holder.aiContainer.visibility = View.VISIBLE

                if (message.isLoading) {
                    holder.aiText.text = "正在思考..."
                } else {
                    holder.aiText.text = message.content
                }

                // 工具调用
                if (message.toolCalls != null && message.toolCalls.isNotEmpty()) {
                    holder.toolCallsContainer.visibility = View.VISIBLE
                    holder.toolCallsContainer.removeAllViews()

                    message.toolCalls.forEach { toolCall ->
                        val toolView = LayoutInflater.from(holder.itemView.context)
                            .inflate(R.layout.item_tool_call, holder.toolCallsContainer, false)

                        val toolName: TextView = toolView.findViewById(R.id.toolName)
                        val toolInput: TextView = toolView.findViewById(R.id.toolInput)

                        toolName.text = toolCall.name
                        toolInput.text = toolCall.input

                        holder.toolCallsContainer.addView(toolView)
                    }
                } else {
                    holder.toolCallsContainer.visibility = View.GONE
                }
            }
            else -> {
                holder.userContainer.visibility = View.GONE
                holder.aiContainer.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: CopilotDialog.ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    fun submitList(newMessages: List<CopilotDialog.ChatMessage>) {
        val diffCallback = MessageDiffCallback(messages, newMessages)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        messages.clear()
        messages.addAll(newMessages)
        diffResult.dispatchUpdatesTo(this)
    }

    fun clearMessages() {
        val size = messages.size
        messages.clear()
        notifyItemRangeRemoved(0, size)
    }

    fun removeLoadingMessage() {
        val index = messages.indexOfFirst { it.isLoading }
        if (index >= 0) {
            messages.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    class MessageDiffCallback(
        private val oldList: List<CopilotDialog.ChatMessage>,
        private val newList: List<CopilotDialog.ChatMessage>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].id == newList[newItemPosition].id
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}
