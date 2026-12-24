package com.david.seltos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.ServiceState
import com.david.seltos.data.ServiceStatus
import com.david.seltos.data.formatKm
import com.david.seltos.data.kmDigits
import com.david.seltos.data.servicesByUrgency

private enum class MaintenanceSection { CALENDARIO, HISTORIAL }

@Composable
fun MaintenanceScreen(
    repository: GarageRepository,
    initialTaskId: String?,
    onSectionChange: () -> Unit,
    onMessage: (String) -> Unit,
) {
    var section by rememberSaveable { mutableStateOf(MaintenanceSection.CALENDARIO) }
    var history by remember { mutableStateOf(repository.readRecords()) }
    val records = history.getOrNull().orEmpty()
    // Servicio tocado en Inicio: el calendario se abre en él hasta que se cambia de sección.
    var openTaskId by rememberSaveable { mutableStateOf(initialTaskId) }
    var savedKm by remember { mutableStateOf(repository.odometerKm) }
    var odometerText by rememberSaveable { mutableStateOf(odometerField(savedKm)) }
    var odometerInvalid by rememberSaveable { mutableStateOf(false) }
    val today = rememberToday()
    val services = remember(savedKm, history, today) { servicesByUrgency(savedKm, records, today) }

    var lowerKm by rememberSaveable { mutableStateOf<Int?>(null) }
    var registerTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    val highestRecordKm = records.maxOfOrNull { it.km } ?: 0

    val focus = LocalFocusManager.current

    fun storeOdometer(km: Int) {
        repository.odometerKm = km
        savedKm = km
        onMessage("Guardado: ${formatKm(km)}")
    }

    fun reloadRecords() {
        history = repository.readRecords()
        if (repository.odometerKm != savedKm) {
            savedKm = repository.odometerKm
            odometerText = odometerField(savedKm)
            odometerInvalid = false
        }
    }

    fun saveOdometer() {
        val km = odometerText.toIntOrNull() ?: 0
        odometerInvalid = km == 0
        if (km == 0) return
        // Cierra el teclado, que taparía el aviso.
        focus.clearFocus()
        // Un dígito de menos dejaría todos los servicios «Al día».
        if (km < maxOf(savedKm, highestRecordKm)) lowerKm = km else storeOdometer(km)
    }

    lowerKm?.let { km ->
        AlertDialog(
            onDismissRequest = { lowerKm = null },
            title = { Text("¿Guardar ${formatKm(km)}?") },
            text = {
                Text(
                    if (highestRecordKm > km) "Es menos que los ${formatKm(highestRecordKm)} de un servicio registrado. Con un kilometraje equivocado, la app puede mostrar al día un servicio vencido."
                    else "Es menos que los ${formatKm(savedKm)} guardados. Con un kilometraje equivocado, la app puede mostrar al día un servicio vencido."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    lowerKm = null
                    storeOdometer(km)
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { lowerKm = null }) { Text("Corregir") }
            },
        )
    }

    registerTaskId?.let { taskId ->
        RecordForm(
            initialTypeIds = listOf(taskId),
            onDismiss = { registerTaskId = null },
            onSave = { date, km, typeIds, cost, notes ->
                repository.addRecord(date, km, typeIds, cost, notes)
                reloadRecords()
                // La fila cambia de sitio al guardar: sin aviso, parecería que se perdió.
                onMessage("Servicio registrado")
            },
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SeltosChip(
                selected = section == MaintenanceSection.CALENDARIO,
                onClick = { section = MaintenanceSection.CALENDARIO; openTaskId = null; onSectionChange() },
                label = "Calendario",
            )
            SeltosChip(
                selected = section == MaintenanceSection.HISTORIAL,
                onClick = { section = MaintenanceSection.HISTORIAL; openTaskId = null; onSectionChange() },
                label = "Historial",
            )
        }

        Box(Modifier.weight(1f)) {
            when (section) {
                MaintenanceSection.CALENDARIO -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        // La posición 0 es el odómetro; sin servicio elegido, indexOfFirst da -1.
                        state = rememberLazyListState(services.indexOfFirst { it.task.id == openTaskId } + 1),
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        item {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text("Tu kilómetro actual", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Se usa para calcular cuándo toca cada servicio.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row {
                                    OutlinedTextField(
                                        value = odometerText,
                                        onValueChange = { value ->
                                            odometerText = kmDigits(value)
                                            odometerInvalid = false
                                        },
                                        label = { Text("Kilómetros") },
                                        suffix = { Text("km") },
                                        supportingText = if (odometerInvalid) {
                                            { FieldError("Escribe los kilómetros que marca tu tablero.") }
                                        } else null,
                                        isError = odometerInvalid,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Done,
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { saveOdometer() }),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    // Alinea el botón con la caja del campo, que deja 8 dp arriba para la etiqueta.
                                    Button(onClick = ::saveOdometer, modifier = Modifier.padding(top = 12.dp)) {
                                        Text("Guardar")
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                                Text("Próximos mantenimientos", style = MaterialTheme.typography.titleLarge)
                                if (savedKm == 0 && history.isSuccess) {
                                    Text(ODOMETER_PROMPT, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }

                        if (history.isFailure) {
                            item {
                                Text(
                                    DAMAGED_HISTORY,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        } else {
                            items(services, key = { it.task.id }) { status ->
                                MaintenanceTaskRow(
                                    status,
                                    showStatus = savedKm > 0 || status.lastRecord != null,
                                    onRegister = { registerTaskId = status.task.id },
                                )
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            }
                        }

                        item { Disclaimer(Modifier.padding(horizontal = 16.dp)) }
                    }
                }

                MaintenanceSection.HISTORIAL -> RecordsScreen(
                    repository = repository,
                    history = history,
                    onRecordsChanged = ::reloadRecords,
                )
            }
        }
    }
}

/** Sin un servicio de referencia no hay avance que mostrar. */
private val unknownStates = setOf(ServiceState.SIN_REGISTRO, ServiceState.POR_CONFIRMAR)

private fun odometerField(km: Int) = if (km == 0) "" else km.toString()

@Composable
private fun MaintenanceTaskRow(status: ServiceStatus, showStatus: Boolean, onRegister: () -> Unit) {
    val task = status.task
    val statusColor = status.state.color()
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant

    Column(Modifier.padding(16.dp)) {
        Row {
            Text(task.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (showStatus) {
                Spacer(Modifier.width(8.dp))
                Text(status.state.label, color = statusColor, style = MaterialTheme.typography.labelLarge)
            }
        }
        if (showStatus) Text(status.summary, style = MaterialTheme.typography.bodyLarge)

        if (status.state !in unknownStates) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { status.usedFraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }

        Spacer(Modifier.height(8.dp))
        val firstService = status.lastRecord == null && task.firstKm != task.intervalKm
        Text(
            text = when {
                firstService -> "Primer cambio a los ${formatKm(task.firstKm)} o ${task.firstMonths} meses, lo que ocurra primero."
                task.intervalMonths > 0 -> "Cada ${formatKm(task.intervalKm)} o ${task.intervalMonths} meses, lo que ocurra primero."
                else -> "Cada ${formatKm(task.intervalKm)}."
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        if (showStatus) {
            Text(
                text = status.lastRecord?.let { "Último registro: ${formatKm(it.km)} el ${it.displayDate}" }
                    ?: if (status.state in unknownStates) "Sin servicios registrados."
                    else "Sin servicios registrados: cuenta desde 0 km y no incluye el tiempo transcurrido.",
                style = MaterialTheme.typography.bodyMedium,
                color = quiet,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(task.detail, style = MaterialTheme.typography.bodySmall, color = quiet)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRegister,
            // Hay un botón igual por fila: el lector de pantalla necesita saber de cuál es.
            modifier = Modifier.semantics { contentDescription = "Registrar: ${task.title}" },
        ) { Text("Registrar") }
    }
}
