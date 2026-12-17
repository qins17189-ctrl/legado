package io.legado.app.ui.main.explore

import android.os.Bundle
import android.view.View
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import io.legado.app.R
import io.legado.app.base.VMBaseFragment
import io.legado.app.databinding.FragmentExploreTabBinding
import io.legado.app.ui.book.search.SearchActivity
import io.legado.app.ui.book.source.manage.BookSourceActivity
import io.legado.app.ui.main.MainActivity
import io.legado.app.ui.main.MainFragmentInterface
import io.legado.app.utils.startActivity
import io.legado.app.utils.viewbindingdelegate.viewBinding

/**
 * [HOME-MOD] 探索页：顶部搜索 + 全网热门榜（各站真实榜单汇总）。
 * 没配书源 / 没有榜单类发现页 / 拉取失败时显示对应提示，不造假数据。
 */
class ExploreTabFragment() : VMBaseFragment<ExploreTabViewModel>(R.layout.fragment_explore_tab),
    MainFragmentInterface {

    constructor(position: Int) : this() {
        val bundle = Bundle()
        bundle.putInt("position", position)
        arguments = bundle
    }

    override val position: Int? get() = arguments?.getInt("position")

    override val viewModel by viewModels<ExploreTabViewModel>()
    private val binding by viewBinding(FragmentExploreTabBinding::bind)
    private val adapter by lazy { HomeRankAdapter() }

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvRank.layoutManager = LinearLayoutManager(context)
        binding.rvRank.adapter = adapter
        binding.searchBox.setOnClickListener {
            startActivity<SearchActivity>()
        }
        viewModel.stateLiveData.observe(viewLifecycleOwner) { state ->
            when (state) {
                is RankState.Loading -> {
                    binding.tvRankEmpty.isVisible = true
                    binding.tvRankEmpty.setText(R.string.home_rank_loading)
                    binding.rvRank.isGone = true
                    binding.btnGoExplore.isGone = true
                }

                is RankState.Loaded -> {
                    adapter.setItems(state.list)
                    binding.tvRankEmpty.isGone = true
                    binding.rvRank.isVisible = true
                    binding.btnGoExplore.isVisible = true
                    binding.btnGoExplore.setText(R.string.home_go_explore)
                    binding.btnGoExplore.setOnClickListener {
                        (activity as? MainActivity)?.switchToExplore()
                    }
                }

                is RankState.NoSources -> {
                    binding.tvRankEmpty.isVisible = true
                    binding.tvRankEmpty.setText(R.string.home_rank_no_source)
                    binding.rvRank.isGone = true
                    binding.btnGoExplore.isVisible = true
                    binding.btnGoExplore.setText(R.string.home_go_source)
                    binding.btnGoExplore.setOnClickListener {
                        startActivity<BookSourceActivity>()
                    }
                }

                is RankState.NoRankKinds -> {
                    binding.tvRankEmpty.isVisible = true
                    binding.tvRankEmpty.setText(R.string.home_rank_no_rank)
                    binding.rvRank.isGone = true
                    binding.btnGoExplore.isVisible = true
                    binding.btnGoExplore.setText(R.string.home_go_explore)
                    binding.btnGoExplore.setOnClickListener {
                        (activity as? MainActivity)?.switchToExplore()
                    }
                }

                is RankState.Failed -> {
                    binding.tvRankEmpty.isVisible = true
                    binding.tvRankEmpty.setText(R.string.home_rank_failed)
                    binding.rvRank.isGone = true
                    binding.btnGoExplore.isVisible = true
                    binding.btnGoExplore.setText(R.string.home_retry)
                    binding.btnGoExplore.setOnClickListener {
                        viewModel.loadData(force = true)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadData()
    }
}
