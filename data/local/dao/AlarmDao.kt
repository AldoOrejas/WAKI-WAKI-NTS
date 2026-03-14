package com.example.wakiwakints.data.local.dao

import androidx.room.*
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.data.local.entity.AlarmHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    @Query("SELECT * FROM alarms")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity): Int

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: AlarmHistoryEntity): Long

    @Query("SELECT * FROM alarm_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<AlarmHistoryEntity>>

    @Query("SELECT AVG(wakeUpTime - sleepTime) FROM alarm_history WHERE isAutomatic = 1")
    suspend fun getAverageSleepDuration(): Double?
}