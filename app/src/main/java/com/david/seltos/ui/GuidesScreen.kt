package com.david.seltos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.david.seltos.data.Guide
import com.david.seltos.data.guides
import com.david.seltos.ui.theme.LocalStatusColors

@Composable
fun GuidesScreen() {
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        item {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                Text("Guías rápidas", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Procedimientos básicos para cuando los necesitas. Funcionan sin internet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(guides, key = { it.id }) { guide ->
            GuideRow(
                guide = guide,
                expanded = expandedId == guide.id,
                onClick = { expandedId = if (expandedId == guide.id) null else guide.id },
            )
        }

        item { Disclaimer(Modifier.padding(horizontal = 16.dp)) }
    }
}

@Composable
internal fun GuideRow(guide: Guide, expanded: Boolean, onClick: () -> Unit) {
    Column {
        ListItem(
            modifier = Modifier.clickable(onClick = onClick).expandedState(expanded),
            leadingContent = { Icon(painterResource(guide.icon), contentDescription = null) },
            headlineContent = { Text(guide.title) },
            supportingContent = { Text(guide.category) },
            trailingContent = { ExpandIcon(expanded) },
        )

        if (expanded) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                // La advertencia va antes de los pasos: después ya sería tarde.
                guide.warning?.let { warning ->
                    Row {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = LocalStatusColors.current.caution,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            warning,
                            color = LocalStatusColors.current.caution,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                Text(guide.summary, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                guide.steps.forEachIndexed { index, step -> NumberedStep(index + 1, step) }
            }
        }
    }
}
