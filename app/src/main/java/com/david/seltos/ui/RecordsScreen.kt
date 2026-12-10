package com.david.seltos.ui

import android.R
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.core.content.FileProvider
import com.david.seltos.data.ChatClient
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.ServiceRecord
import com.david.seltos.data.maintenanceTasks
import com.david.seltos.data.taskLabel
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("es-419"))

@Composable
fun RecordsScreen(
    repository: GarageRepository,
    records: List<ServiceRecord>,
    onRecordsChanged: () -> Unit,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<ServiceRecord?>(null) }
    var recordToView by remember { mutableStateOf<ServiceRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<ServiceRecord?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("Historial de servicios", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Registra cada servicio con su fecha, kilómetro y costo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            val sorted = records.sortedByDescending { it.date }

            if (sorted.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Text(
                        "Aún no hay servicios registrados. Usa el botón «Nuevo servicio» para empezar.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sorted, key = { it.id }) { record ->
                    RecordCard(
                        record = record,
                        onView = { recordToView = record },
                        onEdit = { recordToEdit = record },
                        onDelete = { recordToDelete = record },
                    )
                }
            }

            Disclaimer()
        }

        ExtendedFloatingActionButton(
            onClick = { showDialog = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nuevo servicio") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }

    if (showDialog) {
        AddRecordDialog(
            onDismiss = { showDialog = false },
            onSave = { date, km, typeIds, cost, notes ->
                repository.addRecord(date, km, typeIds, cost, notes)
                onRecordsChanged()
            },
        )
    }

    recordToEdit?.let { record ->
        AddRecordDialog(
            record = record,
            onDismiss = { recordToEdit = null },
            onSave = { date, km, typeIds, cost, notes ->
                repository.updateRecord(record.id, date, km, typeIds, cost, notes)
                onRecordsChanged()
            },
        )
    }

    recordToView?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToView = null },
            title = { Text("Detalle del servicio") },
            text = {
                Column {
                    Text("Servicios: ${record.types.joinToString(" · ") { taskLabel(it) }}")
                    Spacer(Modifier.height(4.dp))
                    Text("Fecha: ${runCatching { LocalDate.parse(record.date).format(dateFormat) }.getOrDefault(record.date)}")
                    Text("Kilómetro: ${record.km} km")
                    Text(String.format(Locale.forLanguageTag("es-419"), "Costo: $%.2f", record.cost))
                    if (record.notes.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Notas: ${record.notes}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { recordToView = null }) { Text("Cerrar") }
            },
        )
    }

    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Eliminar registro") },
            text = { Text("¿Está seguro que desea eliminar el registro?") },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            confirmButton = {
                TextButton(onClick = {
                    repository.deleteRecord(record.id)
                    onRecordsChanged()
                    recordToDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun RecordCard(
    record: ServiceRecord,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onView,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    record.types.joinToString(" · ") { taskLabel(it) },
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${runCatching { LocalDate.parse(record.date).format(dateFormat) }.getOrDefault(record.date)}  ·  ${record.km} km",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (record.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(record.notes, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    String.format(Locale.forLanguageTag("es-419"), "$%.2f", record.cost),
                    style = MaterialTheme.typography.titleMedium,
                )
                Box {
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Opciones del servicio",
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar") },
                            onClick = {
                                expanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar") },
                            onClick = {
                                expanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddRecordDialog(
    record: ServiceRecord? = null,
    onDismiss: () -> Unit,
    onSave: (date: String, km: Int, typeIds: List<String>, cost: Double, notes: String) -> Unit,
) {
    var date by rememberSaveable {
        mutableStateOf(record?.date ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    }
    var km by rememberSaveable { mutableStateOf(record?.km?.toString() ?: "") }
    var cost by rememberSaveable {
        mutableStateOf(record?.let { String.format(Locale.forLanguageTag("es-419"), "%.2f", it.cost) } ?: "")
    }
    var notes by rememberSaveable { mutableStateOf(record?.notes ?: "") }
    val initialTypes = record?.types?.takeIf { it.isNotEmpty() } ?: listOf(maintenanceTasks.first().id)
    val selectedTypeIds = rememberSaveable { mutableStateListOf<String>().apply { addAll(initialTypes) } }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val chatClient = remember { ChatClient() }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    DisposableEffect(recognizer) {
        onDispose { recognizer.close() }
    }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var transcribiendo by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = photoUri
        if (uri != null) {
            if (success) {
                transcribiendo = true
                photoError = null
                scope.launch {
                    val resultado = withContext(Dispatchers.IO) {
                        try {
                            val image = InputImage.fromFilePath(context, uri)
                            val textoOcr = Tasks.await(recognizer.process(image)).text
                            if (textoOcr.isBlank()) {
                                Result.failure<String>(IllegalStateException("No se detectó texto en la foto."))
                            } else {
                                chatClient.filtrarTrabajos(textoOcr)
                            }
                        } catch (e: Exception) {
                            Result.failure<String>(e)
                        }
                    }
                    resultado.onSuccess { texto ->
                        notes = if (notes.isBlank()) texto else "$notes\n$texto"
                    }.onFailure { e ->
                        photoError = e.message ?: "No se pudo transcribir la foto."
                    }
                    transcribiendo = false
                    pendingPhotoFile?.delete()
                    pendingPhotoFile = null
                    photoUri = null
                }
            } else {
                pendingPhotoFile?.delete()
                pendingPhotoFile = null
                photoUri = null
            }
        }
    }

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            date = Instant.ofEpochMilli(millis)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
            showDatePicker = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (record == null) "Registrar servicio" else "Editar servicio") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Tipo de servicio", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    maintenanceTasks.forEach { task ->
                        FilterChip(
                            selected = task.id in selectedTypeIds,
                            onClick = {
                                if (task.id in selectedTypeIds) {
                                    selectedTypeIds.remove(task.id)
                                } else {
                                    selectedTypeIds.add(task.id)
                                }
                            },
                            label = { Text(task.title) },
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Box {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Fecha (AAAA-MM-DD)") },
                        singleLine = true,
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = !showDatePicker }) {
                                Icon(
                                    painter = rememberVectorPainter(Icons.Outlined.DateRange),
                                    contentDescription = "Seleccione Fecha"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (showDatePicker) {
                        Popup(
                            onDismissRequest = { showDatePicker = false },
                            alignment = Alignment.TopStart,
                            offset = IntOffset(x = 0, y = with(LocalDensity.current) { 72.dp.roundToPx() })
                        ) {
                            Surface(
                                modifier = Modifier.width(360.dp),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 6.dp
                            ) {
                                DatePicker(
                                    state = datePickerState,
                                    title = null,
                                    headline = null,
                                    showModeToggle = false,
                                    colors = DatePickerDefaults.colors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = km,
                    onValueChange = { km = it.filter { char -> char.isDigit() } },
                    label = { Text("Kilómetro") },
                    suffix = { Text("km") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    prefix = { Text("$") },
                    label = { Text("Costo (opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = {
                        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
                        val file = File(dir, "servicio_${System.currentTimeMillis()}.jpg")
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file,
                        )
                        pendingPhotoFile = file
                        photoUri = uri
                        takePicture.launch(uri)
                    },
                    enabled = !transcribiendo,
                ) {
                    Text(if (transcribiendo) "Transcribiendo…" else "Tomar foto")
                }
                photoError?.let { mensaje ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        mensaje,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                error?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull()
                val parsedKm = km.toIntOrNull()
                val parsedCost = cost.toDoubleOrNull() ?: 0.0

                when {
                    parsedDate == null || parsedKm == null ->
                        error = "Revisa la fecha (AAAA-MM-DD) y el kilometraje."

                    selectedTypeIds.isEmpty() ->
                        error = "Selecciona al menos un tipo de servicio."

                    else -> {
                        onSave(date, parsedKm, selectedTypeIds.toList(), parsedCost, notes)
                        onDismiss()
                    }
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
