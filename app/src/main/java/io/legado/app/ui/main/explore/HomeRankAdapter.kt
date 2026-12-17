package io.legado.app.ui.main.explore

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.databinding.ItemHomeRankBinding
import io.legado.app.ui.book.info.BookInfoActivity
import io.legado.app.utils.startActivity

/**
 * [HOME-MOD] 探索页「全网热门榜」列表：每条标明来源站和本站名次
 */
class HomeRankAdapter : RecyclerView.Adapter<HomeRankAdapter.ViewHolder>() {

    private val items = ArrayList<RankBook>()

    fun setItems(list: List<RankBook>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeRankBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemHomeRankBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RankBook) = binding.run {
            tvRank.text = item.rank.toString()
            // 前 3 名高亮角标
            val rankBg = when (item.rank) {
                1 -> R.drawable.bg_rank_1
                2, 3 -> R.drawable.bg_rank_2
                else -> R.drawable.bg_rank_other
            }
            tvRank.setBackgroundResource(rankBg)
            val book = item.searchBook
            ivCover.load(
                book.coverUrl, book.name, book.author, false, book.origin
            )
            tvName.text = book.name
            tvAuthor.text = book.author
            val intro = book.intro?.trim().orEmpty()
            tvIntro.text = intro
            tvIntro.isVisible = intro.isNotEmpty()
            // 来源站 · 榜名（本站第 N 名），名次是本站榜单里的真实名次
            tvTime.text = root.context.getString(
                R.string.home_rank_source,
                item.sourceName, item.kindTitle, item.sourceRank
            )
            root.setOnClickListener {
                it.context.startActivity<BookInfoActivity> {
                    putExtra("name", book.name)
                    putExtra("author", book.author)
                    putExtra("bookUrl", book.bookUrl)
                }
            }
        }
    }
}
