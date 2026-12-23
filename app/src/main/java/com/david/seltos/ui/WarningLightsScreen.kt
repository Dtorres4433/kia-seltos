package com.david.seltos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.david.seltos.data.Severity
import com.david.seltos.data.WarningLight
import com.david.seltos.data.guides
import com.david.seltos.data.matches
import com.david.seltos.data.warningLights
import com.david.seltos.ui.theme.LocalStatusColors
import com.david.seltos.ui.theme.color

@Composable
fun WarningLightsScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Todos") }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    val filters = listOf("Todos") + Severity.entries.map { it.label }

    val results = warningLights.filter { light ->
        val matchesFilter = filter == "Todos" || light.severity.label == filter
        light.matches(query) && matchesFilter
    }
    // Un síntoma puede estar explicado en una guía y no en un testigo.
    val guideResults = if (query.isBlank()) emptyList() else guides.filter { it.matches(query) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar un testigo o un síntoma") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEach { item ->
                SeltosChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = item,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (results.isEmpty() && guideResults.isEmpty()) {
            Text(
                if (filter == "Todos") "No hay testigos ni guías que coincidan. Prueba con otra palabra."
                else "No hay testigos ni guías que coincidan. Prueba con otra palabra o con el filtro Todos.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(results, key = { it.id }) { light ->
                WarningLightRow(
                    light = light,
                    expanded = expandedId == light.id,
                    onClick = { expandedId = if (expandedId == light.id) null else light.id },
                )
            }
            if (guideResults.isNotEmpty()) {
                item {
                    Text(
                        "Guías",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                items(guideResults, key = { "guia_${it.id}" }) { guide ->
                    val id = "guia_${guide.id}"
                    GuideRow(
                        guide = guide,
                        expanded = expandedId == id,
                        onClick = { expandedId = if (expandedId == id) null else id },
                    )
                }
            }
            item { Disclaimer(Modifier.padding(horizontal = 16.dp)) }
        }
    }
}

@Composable
private fun WarningLightRow(
    light: WarningLight,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val status = LocalStatusColors.current
    val color = when (light.severity) {
        Severity.CRITICO -> MaterialTheme.colorScheme.error
        Severity.PRECAUCION -> status.caution
        Severity.INFORMACION -> status.info
    }

    Column {
        ListItem(
            modifier = Modifier.clickable(onClick = onClick).expandedState(expanded),
            leadingContent = {
                Surface(shape = CircleShape, color = status.cluster, contentColor = light.lamp.color) {
                    Icon(
                        painterResource(light.icon),
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp).size(32.dp),
                    )
                }
            },
            headlineContent = { Text(light.title) },
            supportingContent = {
                Text(light.severity.label, color = color, style = MaterialTheme.typography.labelLarge)
            },
            trailingContent = { ExpandIcon(expanded) },
        )

        if (expanded) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                Text(light.description, style = MaterialTheme.typography.bodyLarge)
                if (light.actions.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Qué hacer", style = MaterialTheme.typography.titleMedium, color = color)
                }
                light.actions.forEachIndexed { index, action -> NumberedStep(index + 1, action) }
            }
        }
    }
}
