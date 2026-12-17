package io.legado.app.ui.main.my.theme

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.databinding.ActivityThemeSquareBinding
import io.legado.app.databinding.DialogEditTextBinding
import io.legado.app.lib.dialogs.alert
import io.legado.app.ui.association.ImportThemeDialog
import io.legado.app.utils.GSON
import io.legado.app.utils.showDialogFragment
import io.legado.app.utils.startActivity
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding

/**
 * [HOME-MOD] 主题广场：分类 chips + 主题卡片网格 + 从网络导入。
 *
 * 数据来源：内置 34 个主题（ThemeSquareData，28 自创 + 4 AOAOSTAR + 2 水墨），
 * 加上用户之前从网络导入过的主题（ThemeConfig.configList 里不在内置列表中的）。
 * 不编造任何主题下载站；网络导入只接受用户自己粘贴的主题源地址。
 *
 * intent extra "mode"：all（默认）/ day（只显示日间）/ night（只显示夜间），
 * 主题设置页的日间/夜间入口会带 mode 进来。
 */
class ThemeSquareActivity : BaseActivity<ActivityThemeSquareBinding>() {

    override val binding by viewBinding(ActivityThemeSquareBinding::inflate)

    private val mode: String get() = intent.getStringExtra("mode") ?: "all"

    private var category = ThemeSquareData.CAT_ALL

    private val adapter by lazy {
        ThemeSquareAdapter { theme ->
            startActivity<ThemeDetailActivity> {
                putExtra("theme", GSON.toJson(theme))
            }
        }
    }

    private val chipAdapter: CategoryAdapter by lazy {
        CategoryAdapter { cat ->
            category = cat
            chipAdapter.setSelected(cat)
            loadData()
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.rvCategory.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        binding.rvCategory.adapter = chipAdapter
        chipAdapter.setItems(ThemeSquareData.categories)
        chipAdapter.setSelected(category)
        binding.rvTheme.layoutManager = GridLayoutManager(this, 2)
        binding.rvTheme.adapter = adapter
        binding.rvTheme.addItemDecoration(GridSpaceDecoration(8))
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    override fun onCompatCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.theme_square, menu)
        return super.onCompatCreateOptionsMenu(menu)
    }

    override fun onCompatOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_import_net -> importFromNet()
        }
        return super.onCompatOptionsItemSelected(item)
    }

    private fun loadData() {
        val list = ArrayList<ThemeSquareData.SquareTheme>()
        list.addAll(ThemeSquareData.byCategory(category))
        // 已导入的主题只在「全部」里出现（没有分类信息，不硬编分类）
        if (category == ThemeSquareData.CAT_ALL) {
            list.addAll(ThemeSquareData.importedExtras())
        }
        val filtered = when (mode) {
            "day" -> list.filter { !it.isNightTheme }
            "night" -> list.filter { it.isNightTheme }
            else -> list
        }
        adapter.setItems(filtered)
        binding.tvEmpty.visibility =
            if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    /** 从网络导入：粘贴主题源地址，走 Legado 自带的 ImportThemeDialog */
    private fun importFromNet() {
        alert(R.string.theme_import_net) {
            val alertBinding = DialogEditTextBinding.inflate(layoutInflater).apply {
                editView.hint = getString(R.string.theme_import_url_hint)
            }
            customView { alertBinding.root }
            okButton {
                val url = alertBinding.editView.text?.toString()?.trim().orEmpty()
                if (url.isEmpty()) {
                    toastOnUi(R.string.theme_url_empty)
                } else {
                    showDialogFragment(ImportThemeDialog(url))
                }
            }
            cancelButton()
        }
    }

    /** 分类 chips */
    private inner class CategoryAdapter(
        private val onSelect: (String) -> Unit
    ) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

        private val items = ArrayList<Pair<String, String>>()
        private var selected = ThemeSquareData.CAT_ALL

        fun setItems(list: List<Pair<String, String>>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        fun setSelected(cat: String) {
            selected = cat
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val binding = io.legado.app.databinding.ItemThemeChipBinding.inflate(
                android.view.LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(
            private val binding: io.legado.app.databinding.ItemThemeChipBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: Pair<String, String>) = binding.run {
                tvText.text = item.second
                if (item.first == selected) {
                    root.setBackgroundResource(R.drawable.bg_home_btn_primary)
                    tvText.setTextColor(android.graphics.Color.WHITE)
                } else {
                    root.setBackgroundResource(R.drawable.bg_home_chip)
                    tvText.setTextColor(
                        root.context.getColor(R.color.home_card_text)
                    )
                }
                root.setOnClickListener { onSelect(item.first) }
            }
        }
    }

    /** 网格间距 */
    private inner class GridSpaceDecoration(private val spaceDp: Int) :
        RecyclerView.ItemDecoration() {

        override fun getItemOffsets(
            outRect: android.graphics.Rect,
            view: android.view.View,
            parent: RecyclerView,
            state: RecyclerView.State
        ) {
            val space = (spaceDp * resources.displayMetrics.density).toInt()
            val pos = parent.getChildAdapterPosition(view)
            val spanCount = 2
            val col = pos % spanCount
            outRect.left = space - col * space / spanCount
            outRect.right = (col + 1) * space / spanCount
            outRect.top = space
            outRect.bottom = space
        }
    }
}
