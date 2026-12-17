package io.legado.app.ui.main.my.theme

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.constant.EventBus
import io.legado.app.databinding.ActivityReadBgBinding
import io.legado.app.databinding.ItemReadBgBinding
import io.legado.app.help.config.ReadBookConfig
import io.legado.app.ui.book.read.config.BgTextConfigDialog
import io.legado.app.utils.postEvent
import io.legado.app.utils.showDialogFragment
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding

/**
 * [HOME-MOD] 阅读背景：列出全部阅读排版方案（ReadBookConfig.configList），
 * 点一下切换当前排版（和阅读器里点排版同一条路：styleSelect + UP_CONFIG），
 * 长按打开排版详细设置（BgTextConfigDialog），「新建排版」新增一个方案。
 */
class ReadBgActivity : BaseActivity<ActivityReadBgBinding>() {

    override val binding by viewBinding(ActivityReadBgBinding::inflate)

    private val adapter by lazy {
        ReadBgAdapter(
            onClick = { position -> selectStyle(position) },
            onLongClick = { position ->
                selectStyle(position)
                showDialogFragment<BgTextConfigDialog>()
            }
        )
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.rvBg.layoutManager = GridLayoutManager(this, 2)
        binding.rvBg.adapter = adapter
        binding.btnNewBg.setOnClickListener {
            ReadBookConfig.configList.add(ReadBookConfig.Config())
            ReadBookConfig.save()
            selectStyle(ReadBookConfig.configList.lastIndex)
            showDialogFragment<BgTextConfigDialog>()
        }
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val list = ReadBookConfig.configList.toList()
        adapter.setItems(list)
        binding.tvEmpty.visibility =
            if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        binding.rvBg.visibility =
            if (list.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun selectStyle(position: Int) {
        if (position == ReadBookConfig.styleSelect) return
        ReadBookConfig.styleSelect = position
        ReadBookConfig.save()
        postEvent(EventBus.UP_CONFIG, arrayListOf(1, 2, 5))
        toastOnUi(R.string.theme_bg_applied)
        adapter.notifyDataSetChanged()
    }

    private inner class ReadBgAdapter(
        private val onClick: (Int) -> Unit,
        private val onLongClick: (Int) -> Unit
    ) : RecyclerView.Adapter<ReadBgAdapter.ViewHolder>() {

        private val items = ArrayList<ReadBookConfig.Config>()

        fun setItems(list: List<ReadBookConfig.Config>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemReadBgBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position], position)
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(
            private val binding: ItemReadBgBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(config: ReadBookConfig.Config, position: Int) = binding.run {
                ivBg.setImageDrawable(config.curBgDrawable(150, 220))
                tvName.text = config.name.ifBlank { "排版 ${position + 1}" }
                ivChecked.visibility =
                    if (position == ReadBookConfig.styleSelect) android.view.View.VISIBLE
                    else android.view.View.GONE
                root.setOnClickListener { onClick(position) }
                root.setOnLongClickListener {
                    onLongClick(position)
                    true
                }
            }
        }
    }
}
