package com.example.wakiwakints.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wakiwakints.core.util.AlarmScheduler
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.data.local.entity.AlarmHistoryEntity
import com.example.wakiwakints.data.repository.AlarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AlarmRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive

    val alarms: StateFlow<List<AlarmEntity>> = repository.getAllAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<AlarmHistoryEntity>> = repository.getHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSmartModeEnabled = MutableStateFlow(true)
    val isSmartModeEnabled: StateFlow<Boolean> = _isSmartModeEnabled

    fun setAlarmActive(active: Boolean) {
        _isAlarmActive.value = active
    }

    fun toggleSmartMode(enabled: Boolean) {
        _isSmartModeEnabled.value = enabled
    }

    fun toggleAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            val updatedAlarm = alarm.copy(isEnabled = !alarm.isEnabled)
            repository.updateAlarm(updatedAlarm)
            
            if (updatedAlarm.isEnabled) {
                alarmScheduler.schedule(updatedAlarm)
            } else {
                alarmScheduler.cancel(updatedAlarm)
            }
        }
    }

    fun addAlarm(hour: Int, minute: Int) {
        viewModelScope.launch {
            val newAlarm = AlarmEntity(hour = hour, minute = minute, isEnabled = true)
            val id = repository.insertAlarm(newAlarm)
            alarmScheduler.schedule(newAlarm.copy(id = id.toInt()))
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmScheduler.cancel(alarm)
            repository.deleteAlarm(alarm)
        }
    }

    fun completeChallenge(challengeName: String, startTime: Long) {
        val endTime = System.currentTimeMillis()
        val latency = ((endTime - startTime) / 1000).toInt()
        
        viewModelScope.launch {
            val historyEntry = AlarmHistoryEntity(
                date = System.currentTimeMillis(),
                sleepTime = 0L,
                targetTime = startTime,
                wakeUpTime = endTime,
                challengeUsed = challengeName,
                latencySeconds = latency,
                isAutomatic = false,
                challengeRating = latency
            )
            repository.insertHistory(historyEntry)
            _isAlarmActive.value = false
        }
    }
}
