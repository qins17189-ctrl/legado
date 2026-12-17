package io.legado.app.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * [HOME-MOD] 每日阅读记录（首页仪表盘数据来源）
 * 一天一行，date 为 yyyy-MM-dd，readMillis 为当天累计阅读毫秒数。
 * 旧的 readRecord 表只有累计值、没有按天拆分，所以升级后历史无法还原，
 * 统计从升级当天开始累计。
 */
@Entity(tableName = "dailyReadRecord")
data class DailyReadRecord(
    @PrimaryKey
    val date: String = "",
    @ColumnInfo(defaultValue = "0")
    var readMillis: Long = 0L
)
