package com.example.wakiwakints.ui.challenge

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wakiwakints.ui.theme.*

@Composable
fun LightChallengeScreen(onChallengeComplete: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    var luxValue by remember { mutableFloatStateOf(0f) }
    
    val targetLux = 500f
    val progress = (luxValue / targetLux).coerceIn(0f, 1f)
    
    val infiniteTransition = rememberInfiniteTransition(label = "LightPulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    if (it.sensor.type == Sensor.TYPE_LIGHT) {
                        luxValue = it.values[0]
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_UI)
        
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LaunchedEffect(luxValue) {
        if (luxValue >= targetLux) {
            onChallengeComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "BUSCADOR DE LUZ",
            color = if (luxValue >= targetLux) AccentGreen else BoneWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "Detecta > 500 lux para continuar",
            color = GrayText,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 60.dp)
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(200.dp)
        ) {
            // Fondo pulsante
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(AccentGreen.copy(alpha = alpha * progress))
            )
            
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = if (progress > 0.8f) AccentGreen else BoneWhite,
                modifier = Modifier.size(100.dp)
            )
        }

        Spacer(modifier = Modifier.height(60.dp))

        // Barra de progreso de Luz
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = AccentGreen,
            trackColor = SecondaryDark,
        )
        
        Text(
            text = "${luxValue.toInt()} / ${targetLux.toInt()} LUX",
            color = if (luxValue >= targetLux) AccentGreen else BoneWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}