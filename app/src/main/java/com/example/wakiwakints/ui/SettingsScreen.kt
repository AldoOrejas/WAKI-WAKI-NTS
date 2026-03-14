package com.example.wakiwakints.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wakiwakints.ui.theme.*

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val isSmartMode by viewModel.isSmartModeEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "CONFIGURACIÓN",
            color = AccentGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        SettingsSection(title = "Motor de Inteligencia") {
            SettingsToggleItem(
                title = "Optimización de Ciclos",
                subtitle = "Ajusta la alarma a ciclos de 1.5h",
                checked = isSmartMode,
                onCheckedChange = { viewModel.toggleSmartMode(it) },
                icon = Icons.Default.Bedtime
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Ventana de Seguridad",
                color = BoneWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "No despertar nunca antes de las 06:00 AM",
                color = GrayText,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        SettingsSection(title = "Seguridad Tryhard") {
            SettingsItem(
                title = "System Alert Window",
                subtitle = "Impide cerrar la app durante el reto",
                icon = Icons.Default.Security
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = GrayText, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Versión 1.0.0 - Tryhard Edition", color = GrayText, fontSize = 12.sp)
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            color = AccentGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = SecondaryDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = AccentGreen)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, color = BoneWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(text = subtitle, color = GrayText, fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentGreen,
                checkedTrackColor = AccentGreen.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AccentGreen)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, color = BoneWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = GrayText, fontSize = 12.sp)
        }
    }
}