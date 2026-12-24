package com.david.seltos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.ServiceState
import com.david.seltos.data.ServiceStatus
import com.david.seltos.data.formatKm
import com.david.seltos.data.servicesByUrgency

@Composable
fun HomeScreen(repository: GarageRepository, onOpenCalendar: (taskId: String?) -> Unit) {
    val odometer = repository.odometerKm
    val history = remember { repository.readRecords() }

    val today = rememberToday()
    val upcoming = remember(odometer, history, today) {
        servicesByUrgency(odometer, history.getOrNull().orEmpty(), today)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(
                "Odómetro",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (odometer == 0) "Sin registrar" else formatKm(odometer),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                "Se usa para calcular tus próximos servicios.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            FilledTonalButton(onClick = { onOpenCalendar(null) }) {
                Text("Actualizar kilómetros")
            }

            Spacer(Modifier.height(24.dp))
            Text("Próximos mantenimientos", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
        }

        if (history.isFailure) {
            Text(
                DAMAGED_HISTORY,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else if (odometer == 0 && history.getOrNull().isNullOrEmpty()) {
            Text(
                ODOMETER_PROMPT,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else upcoming.take(5).forEachIndexed { index, item ->
            val open = { onOpenCalendar(item.task.id) }
            // Solo destaca algo que de verdad toca: sin urgencias, la lista queda en calma.
            if (index == 0 && item.state in urgentStates) UrgentService(item, open) else ServiceRow(item, open)
        }
        TextButton(onClick = { onOpenCalendar(null) }, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text("Ver todos los mantenimientos")
        }

        Disclaimer(Modifier.padding(horizontal = 16.dp))
    }
}

private val urgentStates = setOf(ServiceState.VENCIDO, ServiceState.POR_CONFIRMAR, ServiceState.PROXIMO)

@Composable
private fun UrgentService(item: ServiceStatus, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(item.state.label, style = MaterialTheme.typography.labelLarge)
            Text(item.task.title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(item.summary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ServiceRow(item: ServiceStatus, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(item.task.title) },
        supportingContent = { Text(item.summary) },
        trailingContent = {
            Text(item.state.label, color = item.state.color(), style = MaterialTheme.typography.labelMedium)
        },
    )
}
