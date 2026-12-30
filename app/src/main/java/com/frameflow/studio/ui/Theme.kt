package com.frameflow.studio.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode { System, Light, Dark }

@Composable
fun FrameFlowTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = mode == ThemeMode.Dark || (mode == ThemeMode.System && isSystemInDarkTheme())
    val colors = if (dark) darkColorScheme(primary = Color(0xFF8FB4FF))
    else lightColorScheme(primary = Color(0xFF2456C7))
    MaterialTheme(colorScheme = colors, content = content)
}
