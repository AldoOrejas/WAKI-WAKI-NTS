package com.example.wakiwakints.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarm_history")
data class AlarmHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long, // Timestamp del día
    val sleepTime: Long, // Detectado por UsageStatsManager
    val targetTime: Long, // La hora a la que debía sonar
    val wakeUpTime: Long, // Cuando se completó el minijuego
    val challengeUsed: String,
    val latencySeconds: Int, // Segundos desde que empezó la alarma hasta que se resolvió
    val isAutomatic: Boolean,
    val challengeRating: Int // Cuánto tiempo tardó en resolverlo
)