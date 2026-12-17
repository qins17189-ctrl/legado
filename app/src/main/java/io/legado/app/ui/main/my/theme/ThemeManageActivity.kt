package io.legado.app.ui.main.my.theme

import android.os.Bundle
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.constant.EventBus
import io.legado.app.constant.PreferKey
import io.legado.app.databinding.ActivityThemeManageBinding
import io.legado.app.help.config.AppConfig
import io.legado.app.help.config.ReadBookConfig
import io.legado.app.lib.dialogs.alert
import io.legado.app.ui.config.ConfigActivity
import io.legado.app.ui.config.ConfigTag
import io.legado.app.ui.font.FontSelectDialog
import io.legado.app.utils.getPrefString
import io.legado.app.utils.postEvent
import io.legado.app.utils.showDialogFragment
import io.legado.app.utils.startActivity
import io.legado.app.utils.viewbindingdelegate.viewBinding

/**
 * [HOME-MOD] 主题设置页（录屏里的「主题管理」点进来就是这一页）。
 *
 * - 顶部：主题广场 / 图标广场两个入口。
 * - 主题设置：日间模式 / 夜间模式各可单独选主题（点开进主题广场，只显示对应模式的主题），
 *   选中的名字存在 PreferKey.themeDayName / themeNightName 里。
 * - 字体：三项沿用 Legado 原有字体选择——
 *   常规字体走 FontSelectDialog，选完直接写 ReadBookConfig.textFont（和阅读器里选字体同一条路）；
 *   导航字体 / 标题字体走 AppConfig.systemTypefaces（Legado 原有的系统字体设置）。
 *   注意：Legado 没有独立的导航字体、标题字体两项设置，两项共用系统字体设置，
 *   这里如实展示，不虚构不存在的设置项。
 * - 封面：打开 Legado 自带的封面设置（ConfigActivity COVER_CONFIG）。
 */
class ThemeManageActivity : BaseActivity<ActivityThemeManageBinding>(),
    FontSelectDialog.CallBack {

    override val binding by viewBinding(ActivityThemeManageBinding::inflate)

    override val curFontPath: String
        get() = ReadBookConfig.textFont

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.run {
            entrySquare.setOnClickListener {
                startActivity<ThemeSquareActivity>()
            }
            entryIconSquare.setOnClickListener {
                startActivity<IconSquareActivity>()
            }
            rowDay.setOnClickListener {
                startActivity<ThemeSquareActivity> {
                    putExtra("mode", "day")
                }
            }
            rowNight.setOnClickListener {
                startActivity<ThemeSquareActivity> {
                    putExtra("mode", "night")
                }
            }
            rowFontNav.setOnClickListener { selectSystemFont(isNav = true) }
            rowFontTitle.setOnClickListener { selectSystemFont(isNav = false) }
            rowFontBody.setOnClickListener {
                showDialogFragment<FontSelectDialog>()
            }
            rowCover.setOnClickListener {
                startActivity<ConfigActivity> {
                    putExtra("configTag", ConfigTag.COVER_CONFIG)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        upView()
    }

    private fun upView() = binding.run {
        tvDayTheme.text =
            getPrefString(PreferKey.themeDayName) ?: getString(R.string.theme_not_selected)
        tvNightTheme.text =
            getPrefString(PreferKey.themeNightName) ?: getString(R.string.theme_not_selected)
        val typefaces = resources.getStringArray(R.array.system_typefaces)
        val sysIndex = AppConfig.systemTypefaces
        val sysName = typefaces.getOrNull(sysIndex) ?: typefaces.firstOrNull().orEmpty()
        tvFontNav.text = getString(R.string.theme_font_follow) + "：" + sysName
        tvFontTitle.text = getString(R.string.theme_font_follow) + "：" + sysName
        val followChip = getString(R.string.theme_font_follow_chip)
        val customChip = getString(R.string.theme_font_custom_chip)
        chipFontNav.text = if (sysIndex == 0) followChip else customChip
        chipFontTitle.text = if (sysIndex == 0) followChip else customChip
        val bodyFont = ReadBookConfig.textFont
        if (bodyFont.isBlank()) {
            tvFontBody.text = getString(R.string.theme_font_follow)
            chipFontBody.text = followChip
        } else {
            tvFontBody.text = bodyFont.substringAfterLast("/").substringAfterLast("\\")
            chipFontBody.text = customChip
        }
    }

    /** 系统字体选择（Legado 原有的 AppConfig.systemTypefaces） */
    private fun selectSystemFont(isNav: Boolean) {
        alert(titleResource = R.string.system_typeface) {
            items(resources.getStringArray(R.array.system_typefaces).toList()) { _, i ->
                AppConfig.systemTypefaces = i
                upView()
            }
        }
    }

    /** 常规字体：和阅读器里选字体同一条路，写 ReadBookConfig.textFont */
    override fun selectFont(path: String) {
        if (path != ReadBookConfig.textFont || path.isEmpty()) {
            ReadBookConfig.textFont = path
            postEvent(EventBus.UP_CONFIG, arrayListOf(2, 5))
        }
        upView()
    }
}
