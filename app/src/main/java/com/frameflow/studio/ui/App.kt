package com.frameflow.studio.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.frameflow.studio.features.*

enum class Section(val title: String, val icon: ImageVector, val plan: String) {
    Home("Home", Icons.Outlined.Home, ""),
    Video("Video", Icons.Outlined.Movie, "Trim and export a video."),
    Photo("Photo", Icons.Outlined.Image, "Non-destructive photo editing."),
    Audio("Audio", Icons.Outlined.GraphicEq, "Waveforms, trimming and audio effects."),
    Assets("Assets", Icons.Outlined.LibraryMusic, "Licensed music and sound search."),
    Settings("Settings", Icons.Outlined.Settings, "")
}

@Composable
fun FrameFlowApp(mode: ThemeMode, onMode: (ThemeMode) -> Unit) {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    fun open(s: Section) = nav.navigate(s.name) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    Scaffold(bottomBar = {
        NavigationBar {
            Section.entries.forEach { s ->
                NavigationBarItem(
                    selected = current == s.name,
                    onClick = { open(s) },
                    icon = { Icon(s.icon, contentDescription = s.title) },
                    label = { Text(s.title, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }) { pad ->
        NavHost(nav, startDestination = Section.Home.name, Modifier.padding(pad).fillMaxSize()) {
            Section.entries.forEach { s ->
                composable(s.name) {
                    when (s) {
                        Section.Home -> HomeScreen(::open)
                        Section.Settings -> SettingsScreen(mode, onMode)
                        Section.Video -> VideoScreen()
                        else -> PlannedScreen(s)
                    }
                }
            }
        }
    }
}
