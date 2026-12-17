package io.legado.app.ui.main.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.data.entities.Bookmark
import io.legado.app.databinding.ItemHomeNoteBinding
import io.legado.app.ui.book.bookmark.AllBookmarkActivity
import io.legado.app.utils.startActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [HOME-MOD] 首页「最近笔记」列表
 */
class HomeNotesAdapter : RecyclerView.Adapter<HomeNotesAdapter.ViewHolder>() {

    private val items = ArrayList<Bookmark>()
    private val dateFormat = SimpleDateFormat("M月d日 HH:mm", Locale.CHINA)

    fun setItems(notes: List<Bookmark>) {
        items.clear()
        items.addAll(notes)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemHomeNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Bookmark) = binding.run {
            tvBook.text = note.bookName
            tvChapter.text = note.chapterName
            tvContent.text = note.content
            tvTime.text = dateFormat.format(Date(note.time))
            root.setOnClickListener {
                it.context.startActivity<AllBookmarkActivity>()
            }
        }
    }
}
