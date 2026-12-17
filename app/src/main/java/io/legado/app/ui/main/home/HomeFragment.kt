package io.legado.app.ui.main.home

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import io.legado.app.R
import io.legado.app.base.VMBaseFragment
import io.legado.app.constant.PreferKey
import io.legado.app.databinding.DialogEditTextBinding
import io.legado.app.databinding.DialogHomeLayoutBinding
import io.legado.app.databinding.FragmentHomeBinding
import io.legado.app.help.read.DailyReadStats
import io.legado.app.lib.dialogs.alert
import io.legado.app.ui.about.ReadRecordActivity
import io.legado.app.ui.book.bookmark.AllBookmarkActivity
import io.legado.app.ui.main.MainActivity
import io.legado.app.ui.main.MainFragmentInterface
import io.legado.app.utils.getPrefBoolean
import io.legado.app.utils.getPrefInt
import io.legado.app.utils.putPrefBoolean
import io.legado.app.utils.putPrefInt
import io.legado.app.utils.startActivity
import io.legado.app.utils.startActivityForBook
import io.legado.app.utils.viewbindingdelegate.viewBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * [HOME-MOD] 首页仪表盘（轻悦时光风格）：问候、正在读、今日目标圆环、
 * 继续阅读、阅读趋势、累计统计、书库概览、最近笔记。
 * 本页不做书架/发现的活，只做展示和跳转。
 */
class HomeFragment() : VMBaseFragment<HomeViewModel>(R.layout.fragment_home),
    MainFragmentInterface {

    constructor(position: Int) : this() {
        val bundle = Bundle()
        bundle.putInt("position", position)
        arguments = bundle
    }

    override val position: Int? get() = arguments?.getInt("position")

    override val viewModel by viewModels<HomeViewModel>()
    private val binding by viewBinding(FragmentHomeBinding::bind)
    private val continueAdapter by lazy { HomeContinueAdapter() }
    private val notesAdapter by lazy { HomeNotesAdapter() }

    private val goalMinutes: Int
        get() = getPrefInt(PreferKey.dailyReadGoalMinutes, 30).coerceIn(5, 480)

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvContinue.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        binding.rvContinue.adapter = continueAdapter
        binding.rvNotes.layoutManager = LinearLayoutManager(context)
        binding.rvNotes.adapter = notesAdapter
        binding.btnHomeTrend.setOnClickListener {
            startActivity<ReadRecordActivity>()
        }
        binding.btnHomeLayout.setOnClickListener {
            showLayoutDialog()
        }
        binding.btnHomeRefresh.setOnClickListener {
            viewModel.loadData()
        }
        binding.btnAdjustLayout.setOnClickListener {
            showLayoutDialog()
        }
        binding.ringGoal.setOnClickListener {
            showGoalDialog()
        }
        binding.tvGoalTime.setOnClickListener {
            showGoalDialog()
        }
        viewModel.statsLiveData.observe(viewLifecycleOwner) { stats ->
            bindStats(stats)
        }
    }

    override fun onResume() {
        super.onResume()
        bindHeader()
        viewModel.loadData()
    }

    fun gotoTop() {
        binding.scrollHome.smoothScrollTo(0, 0)
    }

    private fun bindHeader() = binding.run {
        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = when (hour) {
            in 5..8 -> getString(R.string.home_greeting_morning)
            in 9..11 -> getString(R.string.home_greeting_forenoon)
            in 12..13 -> getString(R.string.home_greeting_noon)
            in 14..17 -> getString(R.string.home_greeting_afternoon)
            in 18..23 -> getString(R.string.home_greeting_evening)
            else -> getString(R.string.home_greeting_night)
        }
        val dateText = SimpleDateFormat("M月d日 · EEEE", Locale.CHINA).format(Date())
        tvDateLine.tag = dateText // 日期单独存一份，今日已读分钟在 bindStats 里拼
        tvDateLine.text = dateText
    }

    private fun bindStats(stats: HomeStats) = binding.run {
        val todayMinutes = DailyReadStats.millisToMinutes(stats.todayMillis)
        val dateText = tvDateLine.tag as? String ?: ""
        tvDateLine.text = getString(
            R.string.home_date_today_read, dateText, todayMinutes
        )
        tvStreakChip.text = getString(R.string.home_streak_days, stats.streakDays)
        tvWeekChip.text = getString(
            R.string.home_week_minutes, DailyReadStats.millisToMinutes(stats.weekMillis)
        )

        // 正在读
        val lastBook = stats.lastBook
        cardReading.isVisible = lastBook != null
        if (lastBook != null) {
            tvReadingChapter.text = getString(
                R.string.home_reading_chapter,
                lastBook.durChapterIndex + 1,
                lastBook.durChapterTitle ?: ""
            )
            ivReadingCover.load(
                lastBook.getDisplayCover(), lastBook.name, lastBook.author,
                false, lastBook.origin
            )
            tvReadingName.text = lastBook.name
            tvReadingAuthor.text = lastBook.author
            tvReadingTime.text = getString(
                R.string.home_book_read_time,
                DailyReadStats.formatReadTime(stats.lastBookReadMillis)
            )
            val openBook = {
                requireContext().startActivityForBook(lastBook)
            }
            cardReading.setOnClickListener { openBook() }
            btnReadingPlay.setOnClickListener { openBook() }
        }

        // 今日目标
        val goal = goalMinutes
        ringGoal.progress = if (goal > 0) {
            (todayMinutes.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        tvGoalTime.text = DailyReadStats.minutesToHHMM(todayMinutes)
        tvGoalSub.text = getString(R.string.home_goal_sub, todayMinutes, goal)
        btnContinueReading.setOnClickListener {
            lastBook?.let { requireContext().startActivityForBook(it) }
        }

        // 继续阅读
        cardContinue.isVisible =
            getPrefBoolean(PreferKey.homeShowContinue, true) && stats.continueBooks.isNotEmpty()
        continueAdapter.setItems(stats.continueBooks)

        // 阅读趋势
        cardTrend.isVisible = getPrefBoolean(PreferKey.homeShowTrend, true)
        tvTrendSub.text = getString(
            R.string.home_trend_sub,
            DailyReadStats.millisToMinutes(stats.last7TotalMillis)
        )
        chartTrend.setData(stats.last7Days)

        // 累计统计
        cardStats.isVisible = getPrefBoolean(PreferKey.homeShowStats, true)
        tvStat7d.text = getString(
            R.string.home_minutes_value,
            DailyReadStats.millisToMinutes(stats.last7TotalMillis)
        )
        tvStatDays.text = getString(R.string.home_days_value, stats.readDays)
        tvStatFinished.text = getString(R.string.home_books_value, stats.finishedCount)
        tvStatWords.text = stats.totalWordsText

        // 书库概览
        cardLibrary.isVisible = getPrefBoolean(PreferKey.homeShowLibrary, true)
        tvLibraryTotal.text = getString(R.string.home_library_total, stats.totalBooks)
        tvLibAll.text = stats.totalBooks.toString()
        tvLibReading.text = stats.readingCount.toString()
        tvLibUnread.text = stats.unreadCount.toString()
        tvLibFinished.text = stats.finishedBooks.toString()
        val toBookshelf = {
            (activity as? MainActivity)?.switchToBookshelf()
        }
        colLibAll.setOnClickListener { toBookshelf() }
        colLibReading.setOnClickListener { toBookshelf() }
        colLibUnread.setOnClickListener { toBookshelf() }
        colLibFinished.setOnClickListener { toBookshelf() }

        // 最近笔记
        cardNotes.isVisible = getPrefBoolean(PreferKey.homeShowNotes, true)
        tvNotesEmpty.isGone = stats.recentNotes.isNotEmpty()
        rvNotes.isVisible = stats.recentNotes.isNotEmpty()
        notesAdapter.setItems(stats.recentNotes)
        cardNotes.setOnClickListener {
            startActivity<AllBookmarkActivity>()
        }
    }

    private fun showGoalDialog() {
        alert(getString(R.string.daily_goal_title)) {
            val editBinding = DialogEditTextBinding.inflate(layoutInflater).apply {
                editView.inputType = InputType.TYPE_CLASS_NUMBER
                editView.hint = goalMinutes.toString()
                editView.setText(goalMinutes.toString())
            }
            customView { editBinding.root }
            okButton {
                val value = editBinding.editView.text?.toString()?.toIntOrNull()
                    ?.coerceIn(5, 480) ?: return@okButton
                putPrefInt(PreferKey.dailyReadGoalMinutes, value)
                viewModel.loadData()
            }
            cancelButton()
        }
    }

    private fun showLayoutDialog() {
        alert(getString(R.string.home_adjust_layout)) {
            val layoutBinding = DialogHomeLayoutBinding.inflate(layoutInflater).apply {
                cbContinue.isChecked = getPrefBoolean(PreferKey.homeShowContinue, true)
                cbTrend.isChecked = getPrefBoolean(PreferKey.homeShowTrend, true)
                cbStats.isChecked = getPrefBoolean(PreferKey.homeShowStats, true)
                cbLibrary.isChecked = getPrefBoolean(PreferKey.homeShowLibrary, true)
                cbNotes.isChecked = getPrefBoolean(PreferKey.homeShowNotes, true)
            }
            customView { layoutBinding.root }
            okButton {
                layoutBinding.run {
                    putPrefBoolean(PreferKey.homeShowContinue, cbContinue.isChecked)
                    putPrefBoolean(PreferKey.homeShowTrend, cbTrend.isChecked)
                    putPrefBoolean(PreferKey.homeShowStats, cbStats.isChecked)
                    putPrefBoolean(PreferKey.homeShowLibrary, cbLibrary.isChecked)
                    putPrefBoolean(PreferKey.homeShowNotes, cbNotes.isChecked)
                }
                viewModel.loadData()
            }
            cancelButton()
        }
    }
}
