package io.legado.app.ui.main.home

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.data.entities.Book
import io.legado.app.databinding.ItemHomeContinueBinding
import io.legado.app.utils.startActivityForBook

/**
 * [HOME-MOD] 首页「继续阅读」横向书单
 */
class HomeContinueAdapter : RecyclerView.Adapter<HomeContinueAdapter.ViewHolder>() {

    private val items = ArrayList<Book>()

    fun setItems(books: List<Book>) {
        items.clear()
        items.addAll(books)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeContinueBinding.inflate(
            android.view.LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemHomeContinueBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) = binding.run {
            ivCover.load(book.getDisplayCover(), book.name, book.author, false, book.origin)
            tvName.text = book.name
            val percent = if (book.totalChapterNum > 0) {
                (book.durChapterIndex * 100 / book.totalChapterNum).coerceIn(0, 100)
            } else {
                0
            }
            pbProgress.progress = percent
            tvPercent.text = String.format("%.1f%%", percent.toFloat())
            root.setOnClickListener {
                it.context.startActivityForBook(book)
            }
        }
    }
}
