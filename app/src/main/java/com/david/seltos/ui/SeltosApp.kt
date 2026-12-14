package com.david.seltos.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.david.seltos.data.GarageRepository

enum class Tab(val title: String) {
    INICIO("Inicio"),
    MANUAL("Manual"),
    MANTENIMIENTO("Mantenimiento"),
    PREGUNTALE("Pregúntale"),
}

private fun iconFor(tab: Tab): ImageVector = when (tab) {
    Tab.INICIO -> Icons.Filled.Home
    Tab.MANUAL -> Icons.Filled.Info
    Tab.MANTENIMIENTO -> Icons.Filled.Build
    Tab.PREGUNTALE -> Icons.AutoMirrored.Filled.Send
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeltosApp(repository: GarageRepository) {
    var tab by rememberSaveable { mutableStateOf(Tab.INICIO) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seltos · ${tab.title}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(iconFor(item), contentDescription = null) },
                        label = {
                            Text(
                                item.title,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.INICIO -> HomeScreen(repository, onNavigate = { tab = it })
                Tab.MANUAL -> ManualScreen()
                Tab.MANTENIMIENTO -> MaintenanceScreen(repository)
                Tab.PREGUNTALE -> AssistantScreen(repository)
            }
        }
    }
}
