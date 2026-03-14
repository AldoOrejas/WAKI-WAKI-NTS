package com.example.wakiwakints.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wakiwakints.data.local.dao.AlarmDao
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.data.local.entity.AlarmHistoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val alarmDao: AlarmDao
) : ViewModel() {

    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive

    val alarms: StateFlow<List<AlarmEntity>> = alarmDao.getAllAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<AlarmHistoryEntity>> = alarmDao.getAllHistory()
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
            alarmDao.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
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
            alarmDao.insertHistory(historyEntry)
            _isAlarmActive.value = false
        }
    }
}