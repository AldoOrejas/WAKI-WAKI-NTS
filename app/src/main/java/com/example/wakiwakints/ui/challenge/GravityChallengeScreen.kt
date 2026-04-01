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
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GravityChallengeScreen(onChallengeComplete: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    
    // Inclinación actual detectada por el acelerómetro
    var xTilt by remember { mutableFloatStateOf(0f) }
    var yTilt by remember { mutableFloatStateOf(0f) }
    
    // Coordenadas del objetivo que el usuario debe "perseguir"
    var targetX by remember { mutableFloatStateOf(0f) }
    var targetY by remember { mutableFloatStateOf(0f) }
    
    var secondsInCenter by remember { mutableIntStateOf(0) }
    
    // Verificamos si la burbuja está sobre el objetivo (con un margen de error de 0.8f)
    val isCentered = Math.abs(xTilt - targetX) < 0.8f && Math.abs(yTilt - targetY) < 0.8f

    // Cambia la posición del objetivo aleatoriamente cada 3 segundos
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            // Generamos valores aleatorios para obligar a inclinar el móvil en distintos ángulos
            targetX = Random.nextFloat() * 14f - 7f
            targetY = Random.nextFloat() * 14f - 7f
        }
    }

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

    // Lógica del contador de progreso
    LaunchedEffect(isCentered) {
        if (isCentered) {
            while (secondsInCenter < 10) {
                delay(1000)
                secondsInCenter++
            }
            onChallengeComplete()
        }
        // El contador no se reinicia a 0 si el objetivo se mueve, 
        // para que sea un reto de "acumular" tiempo sobre los puntos.
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CERO GRAVEDAD DINÁMICO",
            color = BoneWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "¡Persigue el círculo!: ${10 - secondsInCenter}s",
            color = if (isCentered) AccentGreen else DangerRed,
            modifier = Modifier.padding(bottom = 40.dp)
        )

        Box(
            modifier = Modifier.size(300.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2
                val centerY = size.height / 2
                
                // 1. Dibujar el OBJETIVO (A donde hay que llevar la burbuja)
                val targetOffsetX = (targetX * 20).dp.toPx()
                val targetOffsetY = (targetY * 20).dp.toPx()
                
                drawCircle(
                    color = BoneWhite,
                    radius = 45.dp.toPx(),
                    center = Offset(centerX - targetOffsetX, centerY + targetOffsetY),
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // 2. Dibujar la BURBUJA (Posición actual del móvil)
                val playerOffsetX = (xTilt * 20).dp.toPx()
                val playerOffsetY = (yTilt * 20).dp.toPx()
                
                drawCircle(
                    color = if (isCentered) AccentGreen else DangerRed,
                    radius = 20.dp.toPx(),
                    center = Offset(centerX - playerOffsetX, centerY + playerOffsetY)
                )
            }
        }
    }
}
