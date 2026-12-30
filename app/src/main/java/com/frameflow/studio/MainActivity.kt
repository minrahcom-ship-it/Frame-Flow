package com.frameflow.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.frameflow.studio.ui.FrameFlowApp
import com.frameflow.studio.ui.FrameFlowTheme
import com.frameflow.studio.ui.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            var mode by remember {
                mutableStateOf(ThemeMode.entries.firstOrNull { it.name == prefs.getString("theme", null) } ?: ThemeMode.System)
            }
            FrameFlowTheme(mode) {
                FrameFlowApp(mode) {
                    mode = it
                    prefs.edit().putString("theme", it.name).apply()
                }
            }
        }
    }
}
