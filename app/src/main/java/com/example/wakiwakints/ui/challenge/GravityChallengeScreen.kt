package com.example.wakiwakints.ui.challenge

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wakiwakints.ui.theme.AccentGreen
import com.example.wakiwakints.ui.theme.BoneWhite
import com.example.wakiwakints.ui.theme.DangerRed
import com.example.wakiwakints.ui.theme.PureBlack

@Composable
fun GravityChallengeScreen(onChallengeComplete: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    var xTilt by remember { mutableFloatStateOf(0f) }
    var yTilt by remember { mutableFloatStateOf(0f) }
    var secondsInCenter by remember { mutableIntStateOf(0) }
    
    val isCentered = Math.abs(xTilt) < 0.5f && Math.abs(yTilt) < 0.5f

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    xTilt = it.values[0]
                    yTilt = it.values[1]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        val gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_UI)
        
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LaunchedEffect(isCentered) {
        if (isCentered) {
            while (secondsInCenter < 10) {
                kotlinx.coroutines.delay(1000)
                secondsInCenter++
            }
            onChallengeComplete()
        } else {
            secondsInCenter = 0
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CERO GRAVEDAD",
            color = BoneWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Mantén el nivel por ${10 - secondsInCenter}s",
            color = if (isCentered) AccentGreen else DangerRed,
            modifier = Modifier.padding(bottom = 40.dp)
        )

        Box(
            modifier = Modifier.size(300.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Círculo objetivo
                drawCircle(
                    color = BoneWhite,
                    radius = 40.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // Burbuja de nivel
                val centerX = size.width / 2
                val centerY = size.height / 2
                val offsetX = (xTilt * 20).dp.toPx()
                val offsetY = (yTilt * 20).dp.toPx()
                
                drawCircle(
                    color = if (isCentered) AccentGreen else DangerRed,
                    radius = 20.dp.toPx(),
                    center = Offset(centerX - offsetX, centerY + offsetY)
                )
            }
        }
    }
}