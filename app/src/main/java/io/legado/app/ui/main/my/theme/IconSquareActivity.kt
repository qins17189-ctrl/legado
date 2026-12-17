package io.legado.app.ui.main.my.theme

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.databinding.ActivityIconSquareBinding
import io.legado.app.help.LauncherIconHelp
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding

/**
 * [HOME-MOD] 图标广场：7 个图标选项（默认 + Launcher1..6）。
 *
 * 切换办法沿用 Legado 自带的 LauncherIconHelp.changeIcon（activity-alias 开关），
 * Manifest 里 6 个 Launcher alias（Launcher1..6，@mipmap/launcher1..6）本来就存在，
 * 不需要新增 alias（见 PATCHES.md）。点默认图标时传 "WelcomeActivity"，
 * 没有 alias 匹配，LauncherIconHelp 会重新启用主入口。
 * 图标用 PackageManager 读出来的真实图标，不是画的假图。
 * 注意：Android 8.0 以下换图标会报错，LauncherIconHelp 里已有 SDK 判断。
 */
class IconSquareActivity : BaseActivity<ActivityIconSquareBinding>() {

    override val binding by viewBinding(ActivityIconSquareBinding::inflate)

    data class IconOption(val name: String, val component: String)

    private val options = listOf(
        IconOption("default", "WelcomeActivity"),
        IconOption("icon1", "Launcher1"),
        IconOption("icon2", "Launcher2"),
        IconOption("icon3", "Launcher3"),
        IconOption("icon4", "Launcher4"),
        IconOption("icon5", "Launcher5"),
        IconOption("icon6", "Launcher6")
    )

    private val adapter: IconSquareAdapter by lazy {
        IconSquareAdapter { option ->
            LauncherIconHelp.changeIcon(option.component)
            toastOnUi(R.string.theme_icon_changed)
            adapter.setCurrent(option.component)
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.rvIcon.layoutManager = GridLayoutManager(this, 4)
        binding.rvIcon.adapter = adapter
        adapter.setItems(options.map { it to loadIcon(it) })
        adapter.setCurrent(currentIcon())
    }

    private fun loadIcon(option: IconOption): Drawable? {
        return runCatching {
            val cn = ComponentName(
                packageName, "io.legado.app.ui.welcome.${option.component}"
            )
            packageManager.getActivityIcon(cn)
        }.getOrNull() ?: runCatching { applicationInfo.loadIcon(packageManager) }.getOrNull()
    }

    /** 当前正在用的图标：哪个 alias 是启用状态就是哪个，都没启用就是默认 */
    private fun currentIcon(): String {
        val pm = packageManager
        for (option in options) {
            if (option.component == "WelcomeActivity") continue
            val cn = ComponentName(
                packageName, "io.legado.app.ui.welcome.${option.component}"
            )
            if (pm.getComponentEnabledSetting(cn) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            ) {
                return option.component
            }
        }
        return "WelcomeActivity"
    }

    private inner class IconSquareAdapter(
        private val onClick: (IconOption) -> Unit
    ) : RecyclerView.Adapter<IconSquareAdapter.ViewHolder>() {

        private val items = ArrayList<Pair<IconOption, Drawable?>>()
        private var current = "WelcomeActivity"

        fun setItems(list: List<Pair<IconOption, Drawable?>>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        fun setCurrent(component: String) {
            current = component
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val binding = io.legado.app.databinding.ItemIconSquareBinding.inflate(
                android.view.LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(
            private val binding: io.legado.app.databinding.ItemIconSquareBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: Pair<IconOption, Drawable?>) = binding.run {
                val (option, drawable) = item
                ivIcon.setImageDrawable(drawable)
                tvName.text = if (option.component == "WelcomeActivity") {
                    getString(R.string.theme_icon_default)
                } else {
                    getString(
                        R.string.theme_icon_n,
                        option.component.removePrefix("Launcher")
                    )
                }
                ivChecked.visibility =
                    if (option.component == current) android.view.View.VISIBLE
                    else android.view.View.GONE
                root.setOnClickListener { onClick(option) }
            }
        }
    }
}
