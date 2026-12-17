package io.legado.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import io.legado.app.data.entities.DailyReadRecord

/**
 * [HOME-MOD] 每日阅读记录 DAO
 */
@Dao
interface DailyReadRecordDao {

    @Query("select * from dailyReadRecord where date = :date")
    fun get(date: String): DailyReadRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(record: DailyReadRecord)

    @Query("select * from dailyReadRecord order by date desc")
    fun all(): List<DailyReadRecord>

    @Query("select sum(readMillis) from dailyReadRecord where date >= :fromDate")
    fun sumSince(fromDate: String): Long?

    @Query("select count(*) from dailyReadRecord where readMillis > 0")
    fun readDays(): Int

    @Query("select * from dailyReadRecord where date between :fromDate and :toDate order by date")
    fun range(fromDate: String, toDate: String): List<DailyReadRecord>

    /** 累加某天的阅读毫秒数（不存在则新建一行） */
    @Transaction
    fun addMillis(date: String, millis: Long) {
        if (millis <= 0) return
        val old = get(date)
        if (old == null) {
            insert(DailyReadRecord(date, millis))
        } else {
            insert(old.copy(readMillis = old.readMillis + millis))
        }
    }
}
