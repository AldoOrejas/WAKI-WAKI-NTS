package com.example.wakiwakints

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.wakiwakints.core.util.AlarmState
import com.example.wakiwakints.service.AlarmService
import com.example.wakiwakints.ui.MainScreen
import com.example.wakiwakints.ui.MainViewModel
import com.example.wakiwakints.ui.theme.WAKIWAKINTSTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Desbloquear pantalla y encenderla para el reto
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        // 1. Limpiar el estado de "Ringing" si abrimos la app normal y no hay un servicio activo real
        // Esto evita que el estado global "recuerde" una alarma antigua.
        if (intent?.action != AlarmService.ACTION_START_ALARM_UI) {
            AlarmState.setRinging(false)
            viewModel.setAlarmActive(false)
        } else {
            viewModel.setAlarmActive(true)
        }

        enableEdgeToEdge()
        setContent {
            WAKIWAKINTSTheme {
                MainScreen(
                    viewModel = viewModel,
                    onStopAlarm = { 
                        stopAlarmService()
                        viewModel.setAlarmActive(false)
                        AlarmState.setRinging(false)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // Muy importante para que el proximo chequeo de action funcione
        if (intent.action == AlarmService.ACTION_START_ALARM_UI) {
            viewModel.setAlarmActive(true)
        }
    }

    private fun stopAlarmService() {
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(intent)
    }
}
