package com.example.wakiwakints.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.wakiwakints.data.local.dao.AlarmDao
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.data.local.entity.AlarmHistoryEntity

@Database(entities = [AlarmHistoryEntity::class, AlarmEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
}