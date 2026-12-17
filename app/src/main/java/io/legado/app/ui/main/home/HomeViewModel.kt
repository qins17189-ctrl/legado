package io.legado.app.ui.main.home

import android.app.Application
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import io.legado.app.base.BaseViewModel
import io.legado.app.data.appDb
import io.legado.app.data.entities.Book
import io.legado.app.data.entities.Bookmark
import io.legado.app.help.read.DailyReadStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * [HOME-MOD] 首页仪表盘数据
 */
data class HomeStats(
    val todayMillis: Long = 0L,
    val weekMillis: Long = 0L,
    val streakDays: Int = 0,
    val last7Days: List<HomeDayMinutes> = emptyList(),
    val last7TotalMillis: Long = 0L,
    val readDays: Int = 0,
    val finishedCount: Int = 0,
    val totalWordsText: String = "0字",
    val totalBooks: Int = 0,
    val readingCount: Int = 0,
    val unreadCount: Int = 0,
    val finishedBooks: Int = 0,
    val lastBook: Book? = null,
    val lastBookReadMillis: Long = 0L,
    val continueBooks: List<Book> = emptyList(),
    val recentNotes: List<Bookmark> = emptyList()
)

data class HomeDayMinutes(
    val label: String,
    val minutes: Long
)

class HomeViewModel(application: Application) : BaseViewModel(application) {

    val statsLiveData = MutableLiveData<HomeStats>()

    fun loadData() {
        viewModelScope.launch {
            val stats = withContext(Dispatchers.IO) { computeStats() }
            statsLiveData.value = stats
        }
    }

    private fun computeStats(): HomeStats {
        val todayKey = DailyReadStats.todayKey()
        val weekStartKey = DailyReadStats.weekStartKey()
        val dailyRecords = appDb.dailyReadRecordDao.all()
        val byDate = dailyRecords.associate { it.date to it.readMillis }
        val todayMillis = byDate[todayKey] ?: 0L
        val weekMillis = appDb.dailyReadRecordDao.sumSince(weekStartKey) ?: 0L
        val streakDays = DailyReadStats.streakDays(byDate)
        val last7Dates = DailyReadStats.lastNDays(7)
        val last7Days = last7Dates.map { date ->
            HomeDayMinutes(
                label = DailyReadStats.weekdayChar(date),
                minutes = DailyReadStats.millisToMinutes(byDate[date.toString()] ?: 0L)
            )
        }
        val last7TotalMillis = last7Dates.sumOf { byDate[it.toString()] ?: 0L }
        val readDays = appDb.dailyReadRecordDao.readDays()

        val allBooks = appDb.bookDao.all
        var finished = 0
        var reading = 0
        var unread = 0
        var totalWords = 0L
        for (book in allBooks) {
            totalWords += DailyReadStats.parseWordCount(book.wordCount)
            when {
                book.totalChapterNum > 0 && book.durChapterIndex >= book.totalChapterNum - 1 -> finished++
                book.durChapterIndex > 0 || book.durChapterPos > 0 -> reading++
                else -> unread++
            }
        }

        val lastBook = appDb.bookDao.lastReadBook
        val lastBookReadMillis = lastBook?.let {
            appDb.readRecordDao.getReadTime(it.name) ?: 0L
        } ?: 0L
        val continueBooks = allBooks
            .sortedByDescending { it.durChapterTime }
            .take(10)
        val recentNotes = runCatching {
            appDb.bookmarkDao.recent(3)
        }.getOrDefault(emptyList())

        return HomeStats(
            todayMillis = todayMillis,
            weekMillis = weekMillis,
            streakDays = streakDays,
            last7Days = last7Days,
            last7TotalMillis = last7TotalMillis,
            readDays = readDays,
            finishedCount = finished,
            totalWordsText = DailyReadStats.formatWordCount(totalWords),
            totalBooks = allBooks.size,
            readingCount = reading,
            unreadCount = unread,
            finishedBooks = finished,
            lastBook = lastBook,
            lastBookReadMillis = lastBookReadMillis,
            continueBooks = continueBooks,
            recentNotes = recentNotes
        )
    }
}
