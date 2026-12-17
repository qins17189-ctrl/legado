package io.legado.app.ui.main.my.theme

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.databinding.ItemThemeSquareBinding

/**
 * [HOME-MOD] 主题广场卡片列表。
 * 预览区直接用主题的真实配色画出来（背景色 + 主色条 + 点缀色文字/按钮），不是截图。
 */
class ThemeSquareAdapter(
    private val onClick: (ThemeSquareData.SquareTheme) -> Unit
) : RecyclerView.Adapter<ThemeSquareAdapter.ViewHolder>() {

    private val items = ArrayList<ThemeSquareData.SquareTheme>()

    fun setItems(list: List<ThemeSquareData.SquareTheme>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemThemeSquareBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemThemeSquareBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(theme: ThemeSquareData.SquareTheme) = binding.run {
            val bg = runCatching { Color.parseColor(theme.backgroundColor) }.getOrDefault(Color.LTGRAY)
            val primary = runCatching { Color.parseColor(theme.primaryColor) }.getOrDefault(bg)
            val accent = runCatching { Color.parseColor(theme.accentColor) }.getOrDefault(Color.BLUE)
            previewArea.setBackgroundColor(bg)
            previewBar.setBackgroundColor(primary)
            previewText.setTextColor(accent)
            previewBtn.setBackgroundColor(accent)
            if (theme.isNightTheme) {
                ivBadge.setImageResource(R.drawable.ic_theme_moon)
                tvBadge.setText(R.string.theme_night_badge)
            } else {
                ivBadge.setImageResource(R.drawable.ic_theme_sun)
                tvBadge.setText(R.string.theme_day_badge)
            }
            tvName.text = theme.name
            tvAuthor.text = theme.author
            tvVersion.text = theme.version
            root.setOnClickListener { onClick(theme) }
        }
    }
}
