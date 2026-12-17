package io.legado.app.ui.main.explore

import android.app.Application
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import io.legado.app.base.BaseViewModel
import io.legado.app.data.appDb
import io.legado.app.data.entities.SearchBook
import io.legado.app.data.entities.rule.ExploreKind
import io.legado.app.help.source.exploreKindsJson
import io.legado.app.model.webBook.WebBook
import io.legado.app.utils.GSON
import io.legado.app.utils.GSONStrict
import io.legado.app.utils.fromJsonArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * [HOME-MOD] 探索页数据：全网热门榜。
 * 从用户已启用的书源里，实时拉取各站自带的榜单类发现页（起点畅销榜、番茄热搜榜等），
 * 各取前几名汇总成一个榜展示，每条都标明来自哪个站、本站第几名。
 * 没有造假的排名：哪个站拉不到就不出现；一个榜单类发现页都没有就提示去导入书源。
 */
data class RankBook(
    /** 汇总后的展示名次 */
    val rank: Int,
    val searchBook: SearchBook,
    /** 来源站名，如“番茄小说” */
    val sourceName: String,
    /** 榜名，如“热搜榜” */
    val kindTitle: String,
    /** 本站榜内名次 */
    val sourceRank: Int
)

sealed interface RankState {
    data object Loading : RankState
    data class Loaded(val list: List<RankBook>) : RankState

    /** 一个已启用发现的书源都没有 */
    data object NoSources : RankState

    /** 有书源，但没有任何榜单类发现页 */
    data object NoRankKinds : RankState

    /** 全部拉取失败（网络问题或书源规则失效） */
    data object Failed : RankState
}

class ExploreTabViewModel(application: Application) : BaseViewModel(application) {

    val stateLiveData = MutableLiveData<RankState>()

    private var lastLoadTime = 0L

    companion object {
        /** 每个站取前几名 */
        private const val PER_SOURCE_TOP = 5

        /** 最多同时拉几个站的榜 */
        private const val MAX_SOURCES = 5

        /** 单个站拉取超时（毫秒） */
        private const val FETCH_TIMEOUT_MS = 15_000L

        /** 榜单缓存有效期：10 分钟内不重复拉取 */
        private const val CACHE_VALID_MS = 10 * 60 * 1000L

        /** 榜单类发现页的标题关键词 */
        private val RANK_KEYWORDS =
            listOf("榜", "排行", "畅销", "热门", "热搜", "推荐", "月票", "点击", "收藏")
    }

    fun loadData(force: Boolean = false) {
        if (!force && stateLiveData.value is RankState.Loaded
            && System.currentTimeMillis() - lastLoadTime < CACHE_VALID_MS
        ) {
            return
        }
        viewModelScope.launch {
            stateLiveData.value = RankState.Loading
            val state = withContext(Dispatchers.IO) { fetchRank() }
            if (state is RankState.Loaded) {
                lastLoadTime = System.currentTimeMillis()
            }
            stateLiveData.value = state
        }
    }

    private suspend fun fetchRank(): RankState {
        // 1. 已启用发现的书源
        val sources = appDb.bookSourceDao.allEnabledExplore
            .filter { it.enabled && !it.exploreUrl.isNullOrBlank() }
        if (sources.isEmpty()) return RankState.NoSources
        // 2. 每站挑第一个榜单类发现页
        val targets = sources.mapNotNull { source ->
            val kinds = parseKinds(source.exploreKindsJson())
            val kind = kinds.firstOrNull { kind ->
                kind.url != null && RANK_KEYWORDS.any { kind.title.contains(it) }
            } ?: return@mapNotNull null
            source to kind
        }.take(MAX_SOURCES)
        if (targets.isEmpty()) return RankState.NoRankKinds
        // 3. 各站并发拉第一页，只取前几名；单个站失败不影响其他站
        val perSource: List<Triple<String, String, List<SearchBook>>> = coroutineScope {
            targets.map { (source, kind) ->
                async {
                    val books = withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                        runCatching {
                            WebBook.exploreBookAwait(source, kind.url!!, 1)
                        }.getOrNull()
                    }?.filter { it.name.isNotBlank() }?.take(PER_SOURCE_TOP)
                        ?: emptyList()
                    Triple(source.bookSourceName, kind.title, books)
                }
            }.awaitAll()
        }
        // 4. 轮询交叉汇总 + 按书名作者去重（同一本书出现在多站只留第一次出现）
        val seen = linkedSetOf<String>()
        val merged = ArrayList<RankBook>()
        for (round in 0 until PER_SOURCE_TOP) {
            for ((sourceName, kindTitle, books) in perSource) {
                val book = books.getOrNull(round) ?: continue
                val key = "${book.name}-${book.author}"
                if (!seen.add(key)) continue
                merged.add(
                    RankBook(
                        rank = merged.size + 1,
                        searchBook = book,
                        sourceName = sourceName,
                        kindTitle = kindTitle,
                        sourceRank = round + 1
                    )
                )
            }
        }
        if (merged.isEmpty()) return RankState.Failed
        return RankState.Loaded(merged)
    }

    private fun parseKinds(json: String): List<ExploreKind> {
        if (json.isBlank()) return emptyList()
        return GSONStrict.fromJsonArray<ExploreKind>(json).getOrNull()
            ?: GSON.fromJsonArray<ExploreKind>(json).getOrNull()
            ?: emptyList()
    }
}
