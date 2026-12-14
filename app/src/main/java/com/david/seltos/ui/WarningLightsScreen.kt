package com.david.seltos.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.david.seltos.data.Severity
import com.david.seltos.data.WarningLight
import com.david.seltos.data.warningLights
import com.david.seltos.ui.theme.AmberStrong
import com.david.seltos.ui.theme.SignalBlue
import com.david.seltos.ui.theme.SignalRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarningLightsScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Todos") }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    val filters = listOf("Todos") + Severity.entries.map { it.label }

    val results = warningLights.filter { light ->
        val matchesText = query.isBlank() ||
            light.title.contains(query, ignoreCase = true) ||
            light.description.contains(query, ignoreCase = true) ||
            light.actions.any { it.contains(query, ignoreCase = true) }
        val matchesFilter = filter == "Todos" || light.severity.label == filter
        matchesText && matchesFilter
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar un testigo o un síntoma") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEach { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(item) },
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (results.isEmpty()) {
            Text("No hay testigos que coincidan con la búsqueda.", style = MaterialTheme.typography.bodyMedium)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(results, key = { it.id }) { light ->
                WarningLightCard(
                    light = light,
                    expanded = expandedId == light.id,
                    onClick = { expandedId = if (expandedId == light.id) null else light.id },
                )
            }
        }

        Disclaimer()
    }
}

@Composable
private fun WarningLightCard(
    light: WarningLight,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val color = when (light.severity) {
        Severity.CRITICO -> SignalRed
        Severity.PRECAUCION -> AmberStrong
        Severity.INFORMACION -> SignalBlue
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(14.dp)) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(light.glyph, fontSize = 20.sp)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(light.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = light.severity.label,
                    color = color,
                    style = MaterialTheme.typography.labelMedium,
                )

                if (expanded) {
                    Spacer(Modifier.height(10.dp))
                    Text(light.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("Qué hacer", style = MaterialTheme.typography.titleSmall, color = color)
                    light.actions.forEachIndexed { index, action ->
                        Text(
                            text = "${index + 1}. $action",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))
            Text(if (expanded) "▲" else "▼", style = MaterialTheme.typography.labelMedium)
        }
    }
}
