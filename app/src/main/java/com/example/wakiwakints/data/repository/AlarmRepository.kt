package com.example.wakiwakints.data.repository

import com.example.wakiwakints.data.local.dao.AlarmDao
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.data.local.entity.AlarmHistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmRepository @Inject constructor(
    private val alarmDao: AlarmDao
) {
    fun getAllAlarms(): Flow<List<AlarmEntity>> = alarmDao.getAllAlarms()
    
    fun getHistory(): Flow<List<AlarmHistoryEntity>> = alarmDao.getAllHistory()

    suspend fun insertAlarm(alarm: AlarmEntity) = alarmDao.insertAlarm(alarm)

    suspend fun updateAlarm(alarm: AlarmEntity) = alarmDao.updateAlarm(alarm)

    suspend fun deleteAlarm(alarm: AlarmEntity) = alarmDao.deleteAlarm(alarm)

    suspend fun insertHistory(history: AlarmHistoryEntity) = alarmDao.insertHistory(history)

    suspend fun getAverageSleep(): Double? = alarmDao.getAverageSleepDuration()
}