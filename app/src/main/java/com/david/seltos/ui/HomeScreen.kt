package com.david.seltos.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.MaintenanceTask
import com.david.seltos.data.maintenanceTasks
import com.david.seltos.ui.theme.AmberStrong
import com.david.seltos.ui.theme.SignalGreen
import com.david.seltos.ui.theme.SignalRed

private data class UpcomingService(
    val task: MaintenanceTask,
    val kmUntilDue: Int,
    val status: String,
    val statusColor: Color,
)

@Composable
fun HomeScreen(repository: GarageRepository, onNavigate: (Tab) -> Unit) {
    val odometer = repository.odometerKm
    val records = remember { repository.loadRecords() }

    val upcoming = remember(odometer, records) {
        maintenanceTasks.map { task ->
            val baseKm = records.filter { task.id in it.types }.maxByOrNull { it.km }?.km ?: 0
            val usedKm = (odometer - baseKm).coerceAtLeast(0)
            val kmUntilDue = task.intervalKm - usedKm
            val status = when {
                kmUntilDue < 0 -> "Vencido"
                kmUntilDue <= task.intervalKm * 0.2f -> "Próximo"
                else -> "Al día"
            }
            val statusColor = when (status) {
                "Vencido" -> SignalRed
                "Próximo" -> AmberStrong
                else -> SignalGreen
            }
            UpcomingService(task, kmUntilDue, status, statusColor)
        }.sortedBy { it.kmUntilDue }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text("Resumen de tu Seltos", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Odómetro", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (odometer == 0) "Sin registrar" else "$odometer km",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Se usa para calcular tus próximos servicios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { onNavigate(Tab.MANTENIMIENTO) }) {
                    Text("Actualizar kilómetros")
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Próximos mantenimientos", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        upcoming.take(5).forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.task.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (item.kmUntilDue < 0)
                                "Vencido hace ${-item.kmUntilDue} km"
                            else "Faltan ${item.kmUntilDue} km",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        item.status,
                        color = item.statusColor,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        TextButton(onClick = { onNavigate(Tab.MANTENIMIENTO) }) {
            Text("Ver todos los mantenimientos")
        }

        Disclaimer()
    }
}
