package io.legado.app.ui.main.my.theme

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import io.legado.app.R
import io.legado.app.base.BaseActivity
import io.legado.app.constant.EventBus
import io.legado.app.constant.PreferKey
import io.legado.app.databinding.ActivityFontManageBinding
import io.legado.app.help.config.ReadBookConfig
import io.legado.app.ui.font.FontAdapter
import io.legado.app.utils.FileDoc
import io.legado.app.utils.FileUtils
import io.legado.app.utils.cnCompare
import io.legado.app.utils.externalFiles
import io.legado.app.utils.getPrefString
import io.legado.app.utils.isContentScheme
import io.legado.app.utils.list
import io.legado.app.utils.listFileDocs
import io.legado.app.utils.postEvent
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * [HOME-MOD] 字体管理：列出本机字体文件，点一下设为正文字体，可添加新字体。
 *
 * 字体来源和 FontSelectDialog（阅读器里选字体）同一套：
 * 本地字体文件夹 externalFiles/font + PreferKey.fontFolder 指向的字体文件夹。
 * 点选字体后写 ReadBookConfig.textFont（和阅读器里选字体同一条路）。
 * 空态显示「还没有添加字体」（和录屏一致）。
 */
class FontManageActivity : BaseActivity<ActivityFontManageBinding>(),
    FontAdapter.CallBack {

    override val binding by viewBinding(ActivityFontManageBinding::inflate)

    private val fontRegex = Regex("(?i).*\\.[ot]tf")

    private val adapter by lazy {
        FontAdapter(this, ReadBookConfig.textFont, this)
    }

    private val pickFont = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@registerForActivityResult
        val name = DocumentFile.fromSingleUri(this, uri)?.name
            ?: return@registerForActivityResult
        if (!name.matches(fontRegex)) {
            toastOnUi(R.string.theme_font_not_font)
            return@registerForActivityResult
        }
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val dir = File(FileUtils.getPath(externalFiles, "font"))
                if (!dir.exists()) dir.mkdirs()
                contentResolver.openInputStream(uri)?.use { input ->
                    File(dir, name).outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }.onSuccess {
                withContext(Dispatchers.Main) { loadFonts() }
            }.onFailure {
                withContext(Dispatchers.Main) { toastOnUi(it.localizedMessage) }
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        binding.rvFont.layoutManager = LinearLayoutManager(this)
        binding.rvFont.adapter = adapter
        binding.btnAddFont.setOnClickListener { pickFont.launch("*/*") }
        loadFonts()
    }

    private fun getLocalFonts(): ArrayList<FileDoc> {
        val path = FileUtils.getPath(externalFiles, "font")
        return File(path).listFileDocs {
            it.name.matches(fontRegex)
        }
    }

    private fun loadFonts() {
        val fontPath = getPrefString(PreferKey.fontFolder)
        lifecycleScope.launch(Dispatchers.IO) {
            val items: List<FileDoc> = when {
                fontPath.isNullOrEmpty() -> getLocalFonts()
                fontPath.isContentScheme() -> {
                    val doc = DocumentFile.fromTreeUri(
                        this@FontManageActivity, Uri.parse(fontPath)
                    )
                    if (doc?.canRead() == true) {
                        mergeFontItems(
                            doc.let { FileDoc.fromDocumentFile(it) }
                                .list { it.name.matches(fontRegex) } ?: ArrayList(),
                            getLocalFonts()
                        )
                    } else {
                        getLocalFonts()
                    }
                }
                else -> mergeFontItems(
                    FileDoc.fromFile(File(fontPath))
                        .list { it.name.matches(fontRegex) } ?: ArrayList(),
                    getLocalFonts()
                )
            }
            withContext(Dispatchers.Main) {
                adapter.setItems(items)
                binding.tvEmpty.visibility =
                    if (items.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                binding.rvFont.visibility =
                    if (items.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
            }
        }
    }

    private fun mergeFontItems(
        items1: ArrayList<FileDoc>,
        items2: ArrayList<FileDoc>
    ): List<FileDoc> {
        val items = ArrayList(items1)
        items2.forEach { item2 ->
            if (items1.none { it.name == item2.name }) {
                items.add(item2)
            }
        }
        return items.sortedWith { o1, o2 -> o1.name.cnCompare(o2.name) }
    }

    /** 点选字体：和阅读器里选字体同一条路 */
    override fun onFontSelect(docItem: FileDoc) {
        val path = docItem.toString()
        if (path != ReadBookConfig.textFont) {
            ReadBookConfig.textFont = path
            postEvent(EventBus.UP_CONFIG, arrayListOf(2, 5))
            toastOnUi(R.string.theme_font_set_ok)
            loadFonts()
        }
    }
}
