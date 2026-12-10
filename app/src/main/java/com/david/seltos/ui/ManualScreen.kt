package com.david.seltos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class ManualSection { TESTIGOS, GUIAS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualScreen() {
    var section by rememberSaveable { mutableStateOf(ManualSection.TESTIGOS) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = section == ManualSection.TESTIGOS,
                onClick = { section = ManualSection.TESTIGOS },
                label = { Text("Testigos") },
            )
            FilterChip(
                selected = section == ManualSection.GUIAS,
                onClick = { section = ManualSection.GUIAS },
                label = { Text("Guías") },
            )
        }

        Box(Modifier.weight(1f)) {
            when (section) {
                ManualSection.TESTIGOS -> WarningLightsScreen()
                ManualSection.GUIAS -> GuidesScreen()
            }
        }
    }
}
