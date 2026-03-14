package com.example.wakiwakints.ui.challenge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wakiwakints.ui.theme.*

@Composable
fun CodeCopyistChallengeScreen(onChallengeComplete: () -> Unit) {
    val phrases = listOf(
        "No postergare mi exito hoy.",
        "La disciplina es el puente entre metas y logros.",
        "Despierto con proposito, actuo con determinacion.",
        "Mi futuro se construye con lo que hago ahora.",
        "Vencer el sueño es la primera victoria del dia."
    )
    
    val targetPhrase = remember { phrases.random() }
    var userInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "EL COPISTA DE CODIGO",
            color = AccentGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "Escribe la frase exactamente igual para desbloquear",
            color = GrayText,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = SecondaryDark),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Text(
                text = targetPhrase,
                color = BoneWhite,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(16.dp)
            )
        }

        OutlinedTextField(
            value = userInput,
            onValueChange = {
                // Prevenir copy-paste es difícil solo con Compose, pero podemos 
                // mitigar comparando la longitud del cambio o simplemente dejando
                // que el usuario escriba y validando al final.
                userInput = it
                if (userInput == targetPhrase) {
                    keyboardController?.hide()
                    onChallengeComplete()
                }
            },
            label = { Text("Escribe aqui...") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentGreen,
                unfocusedBorderColor = GrayText,
                focusedTextColor = BoneWhite,
                unfocusedTextColor = BoneWhite
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            singleLine = false,
            maxLines = 3
        )

        if (userInput.isNotEmpty() && !targetPhrase.startsWith(userInput)) {
            Text(
                text = "Error en la escritura detectado",
                color = DangerRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}