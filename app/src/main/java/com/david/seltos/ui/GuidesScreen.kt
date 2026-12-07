package com.david.seltos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.david.seltos.data.Guide
import com.david.seltos.data.guides
import com.david.seltos.ui.theme.AmberStrong

@Composable
fun GuidesScreen() {
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Guías rápidas", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Procedimientos básicos para cuando los necesitas. Funcionan sin internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(guides, key = { it.id }) { guide ->
            GuideCard(
                guide = guide,
                expanded = expandedId == guide.id,
                onClick = { expandedId = if (expandedId == guide.id) null else guide.id },
            )
        }

        item { Disclaimer() }
    }
}

@Composable
private fun GuideCard(guide: Guide, expanded: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Text(guide.glyph, fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        guide.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(if (expanded) "▲" else "▼", style = MaterialTheme.typography.labelMedium)
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                Text(guide.summary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                guide.steps.forEachIndexed { index, step ->
                    Row {
                        Text("${index + 1}.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(6.dp))
                        Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(4.dp))
                }
                guide.warning?.let { warning ->
                    Spacer(Modifier.height(6.dp))
                    Text("⚠ $warning", color = AmberStrong, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
