package io.legado.app.ui.main.my.theme

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.constant.PreferKey
import io.legado.app.databinding.ActivityThemeDetailBinding
import io.legado.app.databinding.DialogEditTextBinding
import io.legado.app.help.config.ThemeConfig
import io.legado.app.lib.dialogs.alert
import io.legado.app.utils.GSON
import io.legado.app.utils.fromJsonObject
import io.legado.app.utils.getPrefString
import io.legado.app.utils.putPrefString
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding
import java.net.URLEncoder

/**
 * [HOME-MOD] 主题详情：配色预览 + 作者/更新/分类/版本 + 简介 + 导入排版 + 应用主题。
 *
 * 应用主题走 Legado 自带的 ThemeConfig.applyConfig（真实生效，不是假按钮）；
 * 导入排版走 Legado 自带的一键导入（legado://import/readConfig?src=），
 * 地址由用户自己粘贴，本页不提供任何排版下载站。
 */
class ThemeDetailActivity : BaseActivity<ActivityThemeDetailBinding>() {

    override val binding by viewBinding(ActivityThemeDetailBinding::inflate)

    private val theme: ThemeSquareData.SquareTheme by lazy {
        GSON.fromJsonObject<ThemeSquareData.SquareTheme>(
            intent.getStringExtra("theme") ?: "{}"
        ).getOrThrow()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.run {
            val bg = runCatching { Color.parseColor(theme.backgroundColor) }.getOrDefault(Color.LTGRAY)
            val primary = runCatching { Color.parseColor(theme.primaryColor) }.getOrDefault(bg)
            val accent = runCatching { Color.parseColor(theme.accentColor) }.getOrDefault(Color.BLUE)
            val textOnBg = if (theme.isNightTheme) Color.WHITE else Color.BLACK
            val lineColor = Color.argb(60, Color.red(accent), Color.green(accent), Color.blue(accent))
            previewMock.setBackgroundColor(bg)
            previewBar.setBackgroundColor(primary)
            previewBigText.setTextColor(textOnBg)
            previewLine1.setBackgroundColor(lineColor)
            previewLine2.setBackgroundColor(lineColor)
            previewBtn.setBackgroundColor(accent)
            tvName.text = theme.name
            tvBadge.setText(
                if (theme.isNightTheme) R.string.theme_night_badge else R.string.theme_day_badge
            )
            tvAuthor.text = getString(R.string.theme_author) + "：" + theme.author
            tvUpdate.text = getString(R.string.theme_update) + "：" + theme.update
            tvCategory.text = getString(R.string.theme_category) + "：" +
                ThemeSquareData.categoryName(theme.category)
            tvVersion.text = getString(R.string.theme_version) + "：" + theme.version
            tvIntro.text = theme.intro
            btnImportLayout.setOnClickListener { importLayout() }
            btnApply.setOnClickListener { applyTheme() }
            upApplyState()
        }
    }

    private fun isApplied(): Boolean {
        val key = if (theme.isNightTheme) PreferKey.themeNightName else PreferKey.themeDayName
        return getPrefString(key) == theme.name
    }

    private fun upApplyState() {
        binding.btnApply.setText(
            if (isApplied()) R.string.theme_applied else R.string.theme_apply
        )
    }

    private fun applyTheme() {
        if (isApplied()) return
        val config = theme.toConfig()
        ThemeConfig.addConfig(config)
        ThemeConfig.applyConfig(this, config)
        val key = if (theme.isNightTheme) PreferKey.themeNightName else PreferKey.themeDayName
        putPrefString(key, theme.name)
        toastOnUi(R.string.theme_apply_ok)
        upApplyState()
    }

    /** 导入排版：粘贴 readConfig 地址，走系统一键导入 */
    private fun importLayout() {
        alert(R.string.theme_import_layout) {
            val alertBinding = DialogEditTextBinding.inflate(layoutInflater).apply {
                editView.hint = getString(R.string.theme_layout_url_hint)
            }
            customView { alertBinding.root }
            okButton {
                val url = alertBinding.editView.text?.toString()?.trim().orEmpty()
                if (url.isEmpty()) {
                    toastOnUi(R.string.theme_url_empty)
                } else {
                    val encoded = URLEncoder.encode(url, "UTF-8")
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("legado://import/readConfig?src=$encoded")
                    )
                    startActivity(intent)
                }
            }
            cancelButton()
        }
    }
}
