package com.example.wakiwakints.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isSmartMode: Boolean = false,
    val daysOfWeek: String = "1111111", // MTWTFSS
    val challengeType: String = "GRAVITY"
)