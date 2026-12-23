package com.david.seltos.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import com.david.seltos.data.GarageRepository
import kotlinx.coroutines.launch

enum class Tab(val title: String) {
    INICIO("Inicio"),
    MANUAL("Manual"),
    MANTENIMIENTO("Mantenimiento"),
    PREGUNTALE("Pregúntale"),
}

private fun iconFor(tab: Tab, selected: Boolean): ImageVector = when (tab) {
    Tab.INICIO -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    Tab.MANUAL -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
    Tab.MANTENIMIENTO -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
    Tab.PREGUNTALE -> if (selected) Icons.AutoMirrored.Filled.Send else Icons.AutoMirrored.Outlined.Send
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SeltosApp(repository: GarageRepository, assistant: AssistantViewModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.INICIO) }
    var openTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    val tabStates = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Cada pestaña empieza con la barra en reposo: comparte barra, pero no desplazamiento.
    val scrollBehavior = key(tab) { TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()) }

    BackHandler(enabled = tab != Tab.INICIO) { tab = Tab.INICIO }

    // La sección nueva se abre arriba: la barra vuelve a su tono de reposo.
    val restBar = { scrollBehavior.state.contentOffset = 0f }

    val density = LocalDensity.current
    val window = with(density) { LocalWindowInfo.current.containerSize.toSize().toDpSize() }

    // En horizontal, el teclado y la barra juntos no dejan sitio para el campo que se escribe.
    val hideTopBar = WindowInsets.isImeVisible && window.height < 480.dp

    // «Mantenimiento» mide unos 80 dp sin espacio entre letras, más un margen: el texto de las pestañas crece solo hasta donde cabe entero.
    val tabWidth = (window.width - 24.dp) / Tab.entries.size
    val tabDensity = Density(density.density, density.fontScale.coerceAtMost((tabWidth / 84.dp).coerceAtLeast(1f)))

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (!hideTopBar) {
                TopAppBar(
                    title = { Text("Seltos · ${tab.title}") },
                    scrollBehavior = scrollBehavior,
                )
            }
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(iconFor(item, tab == item), contentDescription = null) },
                        label = {
                            CompositionLocalProvider(LocalDensity provides tabDensity) {
                                Text(
                                    item.title,
                                    letterSpacing = 0.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            tabStates.SaveableStateProvider(tab) {
                when (tab) {
                    Tab.INICIO -> HomeScreen(repository, onOpenCalendar = { taskId ->
                        // Los accesos de Inicio llevan al calendario, no a la última sección abierta.
                        tabStates.removeState(Tab.MANTENIMIENTO)
                        openTaskId = taskId
                        tab = Tab.MANTENIMIENTO
                    })
                    Tab.MANUAL -> ManualScreen(onSectionChange = restBar)
                    Tab.MANTENIMIENTO -> MaintenanceScreen(repository, openTaskId, onSectionChange = restBar, onMessage = { message ->
                        scope.launch {
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar(message)
                        }
                    })
                    Tab.PREGUNTALE -> AssistantScreen(repository, assistant)
                }
            }
        }
    }
}
