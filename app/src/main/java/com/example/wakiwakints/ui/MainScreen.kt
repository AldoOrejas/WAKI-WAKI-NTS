package com.example.wakiwakints.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.wakiwakints.ui.challenge.CodeCopyistChallengeScreen
import com.example.wakiwakints.ui.challenge.GravityChallengeScreen
import com.example.wakiwakints.ui.challenge.LightChallengeScreen
import com.example.wakiwakints.ui.history.HistoryScreen
import com.example.wakiwakints.ui.theme.AccentGreen
import com.example.wakiwakints.ui.theme.SecondaryDark

sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object History : Screen("history", "Historial", Icons.Default.History)
    data object Settings : Screen("settings", "Ajustes", Icons.Default.Settings)
}

enum class ChallengeType { GRAVITY, CODE, LIGHT }

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
    onStopAlarm: () -> Unit
) {
    val navController = rememberNavController()
    val isAlarmActive by viewModel.isAlarmActive.collectAsState()
    var showTimePicker by remember { mutableStateOf(false) }
    
    // Estado para el reto aleatorio actual
    var activeChallenge by remember { mutableStateOf<ChallengeType?>(null) }
    // Guardamos el momento de inicio para el historial
    var challengeStartTime by remember { mutableLongStateOf(0L) }

    // Lógica para elegir un reto al azar cuando la alarma se activa
    LaunchedEffect(isAlarmActive) {
        if (isAlarmActive) {
            if (activeChallenge == null) {
                activeChallenge = ChallengeType.entries.random()
                challengeStartTime = System.currentTimeMillis()
            }
        } else {
            activeChallenge = null
        }
    }

    if (isAlarmActive && activeChallenge != null) {
        when (activeChallenge) {
            ChallengeType.GRAVITY -> {
                GravityChallengeScreen(
                    onChallengeComplete = {
                        onStopAlarm()
                        viewModel.completeChallenge("GRAVITY", challengeStartTime)
                    }
                )
            }
            ChallengeType.CODE -> {
                CodeCopyistChallengeScreen(
                    onChallengeComplete = {
                        onStopAlarm()
                        viewModel.completeChallenge("CODE", challengeStartTime)
                    }
                )
            }
            ChallengeType.LIGHT -> {
                LightChallengeScreen(
                    onChallengeComplete = {
                        onStopAlarm()
                        viewModel.completeChallenge("LIGHT", challengeStartTime)
                    }
                )
            }
            else -> {}
        }
    } else {
        Scaffold(
            bottomBar = {
                val items = listOf(Screen.Dashboard, Screen.History, Screen.Settings)
                NavigationBar(
                    containerColor = SecondaryDark,
                    contentColor = AccentGreen
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentGreen,
                                unselectedIconColor = androidx.compose.ui.graphics.Color.Gray,
                                selectedTextColor = AccentGreen,
                                indicatorColor = SecondaryDark
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController, 
                startDestination = Screen.Dashboard.route, 
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel, 
                        onStartTestAlarm = { showTimePicker = true }
                    )
                }
                composable(Screen.History.route) {
                    HistoryScreen(viewModel)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(viewModel)
                }
            }
        }

        if (showTimePicker) {
            AddAlarmDialog(
                onDismiss = { showTimePicker = false },
                onAlarmTimeSelected = { hour, minute ->
                    viewModel.addAlarm(hour, minute)
                    showTimePicker = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onAlarmTimeSelected: (Int, Int) -> Unit
) {
    val timePickerState = rememberTimePickerState()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { 
                onAlarmTimeSelected(timePickerState.hour, timePickerState.minute)
            }) {
                Text("GUARDAR", color = AccentGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR", color = androidx.compose.ui.graphics.Color.Gray)
            }
        },
        title = { Text("Nueva Alarma", color = androidx.compose.ui.graphics.Color.White) },
        text = {
            TimePicker(state = timePickerState)
        },
        containerColor = SecondaryDark
    )
}
