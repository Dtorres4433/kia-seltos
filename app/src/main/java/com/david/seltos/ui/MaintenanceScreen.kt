package com.david.seltos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.MaintenanceTask
import com.david.seltos.data.ServiceRecord
import com.david.seltos.data.maintenanceTasks
import com.david.seltos.ui.theme.AmberStrong
import com.david.seltos.ui.theme.SignalGreen
import com.david.seltos.ui.theme.SignalRed
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("es-419"))

private enum class MaintenanceSection { CALENDARIO, HISTORIAL }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceScreen(repository: GarageRepository) {
    var section by rememberSaveable { mutableStateOf(MaintenanceSection.CALENDARIO) }
    var records by remember { mutableStateOf(repository.loadRecords()) }
    var odometerText by rememberSaveable { mutableStateOf(repository.odometerKm.toString()) }
    var savedKm by rememberSaveable { mutableStateOf(repository.odometerKm) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = section == MaintenanceSection.CALENDARIO,
                onClick = { section = MaintenanceSection.CALENDARIO },
                label = { Text("Calendario") },
            )
            FilterChip(
                selected = section == MaintenanceSection.HISTORIAL,
                onClick = { section = MaintenanceSection.HISTORIAL },
                label = { Text("Historial") },
            )
        }

        Box(Modifier.weight(1f)) {
            when (section) {
                MaintenanceSection.CALENDARIO -> {
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Tu kilómetro actual", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Se usa para calcular cuándo toca cada servicio.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = odometerText,
                                        onValueChange = { value -> odometerText = value.filter { it.isDigit() } },
                                        label = { Text("Kilómetros") },
                                        suffix = { Text("km") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Button(onClick = {
                                        val km = odometerText.toIntOrNull() ?: 0
                                        savedKm = km
                                        repository.odometerKm = km
                                    }) {
                                        Text("Guardar")
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("Próximos mantenimientos", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(maintenanceTasks, key = { it.id }) { task ->
                                MaintenanceTaskCard(task, savedKm, records)
                            }
                        }

                        Disclaimer()
                    }
                }

                MaintenanceSection.HISTORIAL -> RecordsScreen(
                    repository = repository,
                    records = records,
                    onRecordsChanged = { records = repository.loadRecords() },
                )
            }
        }
    }
}

@Composable
private fun MaintenanceTaskCard(
    task: MaintenanceTask,
    currentKm: Int,
    records: List<ServiceRecord>,
) {
    val lastService = records
        .filter { task.id in it.types }
        .maxByOrNull { it.km }

    val baseKm = lastService?.km ?: 0
    val usedKm = (currentKm - baseKm).coerceAtLeast(0)
    val remainingKm = (task.intervalKm - usedKm).coerceAtLeast(0)
    val progress = (usedKm.toFloat() / task.intervalKm).coerceIn(0f, 1f)

    val hasTimeInterval = task.intervalMonths > 0
    val dueDate = if (hasTimeInterval) {
        lastService?.date?.let { date ->
            runCatching { LocalDate.parse(date).plusMonths(task.intervalMonths.toLong()) }
                .getOrNull()
                ?.format(dateFormat)
        }
    } else {
        null
    }

    val status = when {
        remainingKm == 0 -> "Vencido"
        usedKm >= task.intervalKm * 0.8f -> "Próximo"
        else -> "Al día"
    }
    val statusColor = when (status) {
        "Vencido" -> SignalRed
        "Próximo" -> AmberStrong
        else -> SignalGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Text(task.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(status, color = statusColor, style = MaterialTheme.typography.labelMedium)
            }

            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor,
            )

            Spacer(Modifier.height(8.dp))
            val intervalLabel = if (hasTimeInterval) {
                "Cada ${task.intervalKm} km o ${task.intervalMonths} meses, lo que ocurra primero."
            } else {
                "Cada ${task.intervalKm} km."
            }
            Text(text = intervalLabel, style = MaterialTheme.typography.bodySmall)

            val next = buildString {
                if (remainingKm > 0) append("Faltan $remainingKm km")
                else append("Supera el intervalo por ${usedKm - task.intervalKm} km")
                dueDate?.let { append(" · fecha estimada: $it") }
            }
            Text(next, style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(4.dp))
            Text(
                text = if (lastService != null)
                    "Último registro: ${lastService.km} km el ${LocalDate.parse(lastService.date).format(dateFormat)}"
                else "Sin servicios registrados: el conteo parte desde 0 km.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))
            Text(task.detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}
