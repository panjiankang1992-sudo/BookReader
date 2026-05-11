package com.yuyutian.bookreader.ui.reader.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.yuyutian.bookreader.R
import com.yuyutian.bookreader.data.entities.BookChapter

/**
 * 章节列表适配器
 */
class ChapterAdapter(
    private var chapters: List<BookChapter>,
    private var currentIndex: Int,
    private val onChapterClick: (BookChapter, Int) -> Unit
) : RecyclerView.Adapter<ChapterAdapter.ViewHolder>() {

    private var isLoading = false

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val chapterIndex: TextView = itemView.findViewById(R.id.chapterIndex)
        val chapterTitle: TextView = itemView.findViewById(R.id.chapterTitle)
        val downloadedIcon: ImageView = itemView.findViewById(R.id.downloadedIcon)
        val currentIndicator: View = itemView.findViewById(R.id.currentIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chapter, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val chapter = chapters[position]
        val context = holder.itemView.context

        holder.chapterIndex.text = "${position + 1}"
        holder.chapterTitle.text = chapter.title

        // 当前章节高亮
        if (position == currentIndex) {
            holder.itemView.setBackgroundColor(
                ContextCompat.getColor(context, R.color.primary_light)
            )
            holder.currentIndicator.visibility = View.VISIBLE
            holder.chapterTitle.setTextColor(
                ContextCompat.getColor(context, R.color.primary)
            )
        } else {
            holder.itemView.setBackgroundColor(
                ContextCompat.getColor(context, android.R.color.transparent)
            )
            holder.currentIndicator.visibility = View.GONE
            holder.chapterTitle.setTextColor(
                ContextCompat.getColor(context, R.color.text_primary)
            )
        }

        // 下载状态
        holder.downloadedIcon.visibility = if (chapter.content != null) {
            View.VISIBLE
        } else {
            View.GONE
        }

        holder.itemView.setOnClickListener {
            onChapterClick(chapter, position)
        }
    }

    override fun getItemCount(): Int = chapters.size

    fun getCurrentIndex(): Int = currentIndex

    fun updateChapters(newChapters: List<BookChapter>, newCurrentIndex: Int) {
        if (isLoading) return
        isLoading = true

        val diffCallback = ChapterDiffCallback(chapters, newChapters)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        chapters = newChapters
        currentIndex = newCurrentIndex
        diffResult.dispatchUpdatesTo(this)

        isLoading = false
    }

    fun setCurrentIndex(index: Int) {
        val oldIndex = currentIndex
        currentIndex = index
        if (oldIndex >= 0 && oldIndex < itemCount) {
            notifyItemChanged(oldIndex)
        }
        if (index >= 0 && index < itemCount) {
            notifyItemChanged(index)
        }
    }

    class ChapterDiffCallback(
        private val oldList: List<BookChapter>,
        private val newList: List<BookChapter>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].url == newList[newItemPosition].url
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}
