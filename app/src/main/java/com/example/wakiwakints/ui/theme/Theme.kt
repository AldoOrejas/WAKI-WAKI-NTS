package com.example.wakiwakints.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TryhardColorScheme = darkColorScheme(
    primary = AccentGreen,
    onPrimary = PureBlack,
    secondary = SecondaryDark,
    onSecondary = BoneWhite,
    background = PureBlack,
    surface = SecondaryDark,
    onBackground = BoneWhite,
    onSurface = BoneWhite,
    error = DangerRed,
    onError = PureBlack
)

@Composable
fun WAKIWAKINTSTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PureBlack.toArgb()
            window.navigationBarColor = PureBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = TryhardColorScheme,
        typography = Typography,
        content = content
    )
}