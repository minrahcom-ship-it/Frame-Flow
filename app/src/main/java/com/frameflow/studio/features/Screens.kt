package com.frameflow.studio.features

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.frameflow.studio.ui.Section
import com.frameflow.studio.ui.ThemeMode

@Composable
private fun Page(title: String, content: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }

@Composable
fun HomeScreen(open: (Section) -> Unit) = Page("FrameFlow Studio") {
    listOf(Section.Video, Section.Photo, Section.Audio, Section.Assets).forEach { s ->
        Card(Modifier.fillMaxWidth().clickable { open(s) }) {
            ListItem(
                headlineContent = { Text("${s.title} Studio") },
                supportingContent = { Text(if (s == Section.Video) s.plan else "Planned: ${s.plan}") },
                leadingContent = { Icon(s.icon, contentDescription = null) }
            )
        }
    }
}

@Composable
fun PlannedScreen(s: Section) = Page("${s.title} Studio") {
    Text("Not built yet.")
    Text("Planned: ${s.plan}")
}

@Composable
fun SettingsScreen(mode: ThemeMode, onMode: (ThemeMode) -> Unit) = Page("Settings") {
    Text("Theme")
    ThemeMode.entries.forEach { m ->
        Row(Modifier.fillMaxWidth().clickable { onMode(m) }, verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = m == mode, onClick = { onMode(m) })
            Text(m.name)
        }
    }
}
