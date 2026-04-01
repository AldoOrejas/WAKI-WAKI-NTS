package com.example.wakiwakints.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wakiwakints.data.local.entity.AlarmEntity
import com.example.wakiwakints.ui.theme.*
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onStartTestAlarm: () -> Unit
) {
    val alarms by viewModel.alarms.collectAsState()
    val isSmartMode by viewModel.isSmartModeEnabled.collectAsState()

    // Lógica para encontrar la PRÓXIMA alarma activa
    val nextAlarm = alarms
        .filter { it.isEnabled }
        .sortedWith(compareBy({ it.hour }, { it.minute }))
        .firstOrNull { alarm ->
            val now = Calendar.getInstance()
            val alarmTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.minute)
                set(Calendar.SECOND, 0)
            }
            alarmTime.after(now)
        } ?: alarms.filter { it.isEnabled }.minByOrNull { it.hour * 60 + it.minute }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onStartTestAlarm,
                containerColor = AccentGreen,
                contentColor = PureBlack
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Alarm")
            }
        },
        containerColor = PureBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = if (nextAlarm == null) "--:--" else String.format(Locale.getDefault(), "%02d:%02d", nextAlarm.hour, nextAlarm.minute),
                    fontSize = 80.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoneWhite,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "PRÓXIMA ALARMA",
                    fontSize = 12.sp,
                    color = GrayText,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Status Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SecondaryDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = null,
                            tint = AccentGreen,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Aprendiendo hábitos",
                                color = BoneWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Día 4/7 • Tu promedio: 7.5h",
                                color = GrayText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Modo Inteligente Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SecondaryDark, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Modo Inteligente",
                        color = BoneWhite,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = isSmartMode,
                        onCheckedChange = { viewModel.toggleSmartMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentGreen,
                            checkedTrackColor = AccentGreen.copy(alpha = 0.5f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "ALARMAS ACTIVAS",
                    color = GrayText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
            }

            items(alarms) { alarm ->
                AlarmItem(alarm = alarm, onToggle = { viewModel.toggleAlarm(alarm) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun AlarmItem(alarm: AlarmEntity, onToggle: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SecondaryDark),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alarm.isEnabled) BoneWhite else GrayText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (alarm.isSmartMode) Icons.Default.Psychology else Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (alarm.isEnabled) AccentGreen else GrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (alarm.isSmartMode) "Modo IA" else "Tradicional",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AccentGreen,
                    checkedTrackColor = AccentGreen.copy(alpha = 0.3f)
                )
            )
        }
    }
}
