package com.example.wakiwakints.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AlarmState {
    private val _isRinging = MutableStateFlow(false)
    val isRinging = _isRinging.asStateFlow()

    fun setRinging(ringing: Boolean) {
        _isRinging.value = ringing
    }
}
