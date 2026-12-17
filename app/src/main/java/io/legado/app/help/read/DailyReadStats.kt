package io.legado.app.help.read

import io.legado.app.data.appDb
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * [HOME-MOD] 首页仪表盘统计工具：按天切分阅读时长、连续天数、本周统计、字数解析。
 * 日期一律用系统默认时区的 yyyy-MM-dd。
 */
object DailyReadStats {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val zone: ZoneId get() = ZoneId.systemDefault()

    /** 单次写入截断上限（4 小时）：防止应用后台挂起后下次翻页把几小时虚增到某一天 */
    private const val MAX_SINGLE_SEGMENT_MILLIS = 4 * 60 * 60 * 1000L

    fun todayKey(): String = LocalDate.now(zone).format(dateFormatter)

    fun dateKey(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().format(dateFormatter)

    fun dayStartMillis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    /** 本周一的日期 key */
    fun weekStartKey(): String =
        LocalDate.now(zone).with(DayOfWeek.MONDAY).format(dateFormatter)

    /** 最近 n 天（含今天），按日期升序 */
    fun lastNDays(n: Int): List<LocalDate> {
        val today = LocalDate.now(zone)
        return (n - 1 downTo 0).map { today.minusDays(it.toLong()) }
    }

    /** weekday 单字：日一二三四五六 */
    fun weekdayChar(date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "一"
        DayOfWeek.TUESDAY -> "二"
        DayOfWeek.WEDNESDAY -> "三"
        DayOfWeek.THURSDAY -> "四"
        DayOfWeek.FRIDAY -> "五"
        DayOfWeek.SATURDAY -> "六"
        DayOfWeek.SUNDAY -> "日"
    }

    /**
     * 把 [startMs, endMs) 按自然天切分，返回 (日期 key, 当天毫秒数) 列表。
     * 跨午夜的阅读会分到两天里。
     */
    fun splitMillisByDay(startMs: Long, endMs: Long): List<Pair<String, Long>> {
        if (endMs <= startMs) return emptyList()
        val result = ArrayList<Pair<String, Long>>()
        var cursor = startMs
        while (cursor < endMs) {
            val day = Instant.ofEpochMilli(cursor).atZone(zone).toLocalDate()
            val nextDayStart = dayStartMillis(day.plusDays(1))
            val segmentEnd = minOf(endMs, nextDayStart)
            result.add(day.format(dateFormatter) to (segmentEnd - cursor))
            cursor = segmentEnd
        }
        return result
    }

    /**
     * 由 ReadBook.upReadTime() 调用：把一段阅读时长按天写入 dailyReadRecord 表。
     * 必须在后台线程调用（调用方已在 executor 线程里）。
     */
    fun recordMillis(startMs: Long, endMs: Long) {
        if (endMs <= startMs) return
        // 单次超长先截断，防止后台挂起虚增
        val safeEnd = minOf(endMs, startMs + MAX_SINGLE_SEGMENT_MILLIS)
        splitMillisByDay(startMs, safeEnd).forEach { (date, millis) ->
            runCatching {
                appDb.dailyReadRecordDao.addMillis(date, millis)
            }
        }
    }

    /**
     * 连续阅读天数：从今天算起（今天还没读则从昨天算起），
     * 往前数每天都有阅读记录的天数。
     */
    fun streakDays(records: Map<String, Long>): Int {
        var day = LocalDate.now(zone)
        if ((records[day.format(dateFormatter)] ?: 0L) <= 0) {
            day = day.minusDays(1)
        }
        var streak = 0
        while ((records[day.format(dateFormatter)] ?: 0L) > 0) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    /** 毫秒 → 分钟（向下取整） */
    fun millisToMinutes(millis: Long): Long = millis / 60000L

    /** 分钟 → "HH:MM"（如 6 分钟 → 00:06） */
    fun minutesToHHMM(minutes: Long): String {
        val h = minutes / 60
        val m = minutes % 60
        return String.format("%02d:%02d", h, m)
    }

    /** 毫秒 → "X 秒" / "X 分 Y 秒" / "X 小时 Y 分"（用于“本书已读”） */
    fun formatReadTime(millis: Long): String {
        val seconds = millis / 1000
        return when {
            seconds < 60 -> "${seconds} 秒"
            seconds < 3600 -> "${seconds / 60} 分 ${seconds % 60} 秒"
            else -> "${seconds / 3600} 小时 ${(seconds % 3600) / 60} 分"
        }
    }

    /**
     * 解析书籍字数文本（如 "1.3万字"、"123万"、"4567"、"120.5万字"），
     * 返回字数 Long；解析失败返回 0。
     */
    fun parseWordCount(text: String?): Long {
        if (text.isNullOrBlank()) return 0L
        val match = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*(亿|万)?").find(text) ?: return 0L
        val number = match.groupValues[1].toDoubleOrNull() ?: return 0L
        val unit = match.groupValues[2]
        val multiplier = when (unit) {
            "亿" -> 100_000_000L
            "万" -> 10_000L
            else -> 1L
        }
        return (number * multiplier).toLong()
    }

    /** 字数格式化：>=1 亿 → "X.X亿字"，>=1 万 → "X.X万字"，否则 "N字" */
    fun formatWordCount(words: Long): String = when {
        words >= 100_000_000L -> String.format("%.1f亿字", words / 100_000_000.0)
        words >= 10_000L -> String.format("%.1f万字", words / 10_000.0)
        else -> "${words}字"
    }
}
