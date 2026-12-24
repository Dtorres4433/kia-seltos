package com.david.seltos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.david.seltos.data.GarageRepository
import com.david.seltos.data.ServiceRecord
import com.david.seltos.data.formatCost
import com.david.seltos.data.formatDate
import com.david.seltos.data.formatKm
import com.david.seltos.data.kmDigits
import com.david.seltos.data.maintenanceTasks
import com.david.seltos.data.parseCost
import com.david.seltos.data.parseDate
import com.david.seltos.data.taskLabel
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun RecordsScreen(
    repository: GarageRepository,
    history: Result<List<ServiceRecord>>,
    onRecordsChanged: () -> Unit,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    // Se guardan los id para que girar el teléfono no cierre el diálogo abierto.
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var viewId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmNewHistory by rememberSaveable { mutableStateOf(false) }
    val records = history.getOrNull().orEmpty()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // El margen inferior deja el último registro por encima del botón flotante.
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
        ) {
            item {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                    Text("Historial de servicios", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Registra cada servicio con su fecha, kilómetro y costo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (history.isFailure) {
                item {
                    Notice("No se pudo leer tu historial. Los datos siguen guardados en el teléfono; prueba a cerrar y abrir la app. Si sigue igual, puedes empezar uno nuevo: el anterior se conserva aparte, sin borrarse.") {
                        TextButton(onClick = { confirmNewHistory = true }) { Text("Empezar un historial nuevo") }
                    }
                }
            } else if (records.isEmpty()) {
                item { Notice("Aún no hay servicios registrados. Usa el botón «Nuevo servicio» para empezar.") }
            }

            items(records.sortedByDescending { it.date }, key = { it.id }) { record ->
                RecordRow(
                    record = record,
                    onView = { viewId = record.id },
                    onEdit = { editId = record.id },
                    onDelete = { deleteId = record.id },
                )
            }

            item { Disclaimer(Modifier.padding(horizontal = 16.dp)) }
        }

        if (history.isSuccess) {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                // Este botón oculta su texto a los lectores de pantalla: el nombre lo da el icono.
                icon = { Icon(Icons.Filled.Add, contentDescription = "Nuevo servicio") },
                text = { Text("Nuevo servicio") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            )
        }
    }

    if (confirmNewHistory) {
        AlertDialog(
            onDismissRequest = { confirmNewHistory = false },
            title = { Text("Empezar un historial nuevo") },
            text = { Text("La app dejará de mostrar el historial que no se puede leer y empezará uno vacío. Los datos anteriores no se borran.") },
            confirmButton = {
                TextButton(onClick = {
                    repository.startNewHistory()
                    onRecordsChanged()
                    confirmNewHistory = false
                }) { Text("Empezar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmNewHistory = false }) { Text("Cancelar") }
            },
        )
    }

    if (showDialog) {
        RecordForm(
            onDismiss = { showDialog = false },
            onSave = { date, km, typeIds, cost, notes ->
                repository.addRecord(date, km, typeIds, cost, notes)
                onRecordsChanged()
            },
        )
    }

    records.find { it.id == editId }?.let { record ->
        RecordForm(
            record = record,
            onDismiss = { editId = null },
            onSave = { date, km, typeIds, cost, notes ->
                repository.updateRecord(record.id, date, km, typeIds, cost, notes)
                onRecordsChanged()
            },
        )
    }

    records.find { it.id == viewId }?.let { record ->
        AlertDialog(
            onDismissRequest = { viewId = null },
            title = { Text("Detalle del servicio") },
            text = {
                Column {
                    Text("Servicios: ${record.types.joinToString(" · ") { taskLabel(it) }}")
                    Spacer(Modifier.height(4.dp))
                    Text("Fecha: ${record.displayDate}")
                    Text("Kilómetro: ${formatKm(record.km)}")
                    Text(if (record.cost > 0) "Costo: $${formatCost(record.cost)}" else "Costo: sin registrar")
                    if (record.notes.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Notas: ${record.notes}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewId = null }) { Text("Cerrar") }
            },
        )
    }

    records.find { it.id == deleteId }?.let { record ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Eliminar registro") },
            text = { Text("Se eliminará ${record.types.joinToString(" · ") { taskLabel(it) }} del ${record.displayDate}. No se puede deshacer.") },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            confirmButton = {
                TextButton(onClick = {
                    repository.deleteRecord(record.id)
                    onRecordsChanged()
                    deleteId = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun Notice(text: String, action: @Composable () -> Unit = {}) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        action()
    }
}

@Composable
private fun RecordRow(
    record: ServiceRecord,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ListItem(
        modifier = Modifier.clickable(onClick = onView),
        headlineContent = { Text(record.types.joinToString(" · ") { taskLabel(it) }) },
        supportingContent = {
            Column {
                Text("${record.displayDate}  ·  ${formatKm(record.km)}")
                if (record.notes.isNotBlank()) Text(record.notes)
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (record.cost > 0) {
                    Text("$${formatCost(record.cost)}", style = MaterialTheme.typography.titleSmall)
                }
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
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RecordForm(
    record: ServiceRecord? = null,
    initialTypeIds: List<String> = record?.types.orEmpty(),
    onDismiss: () -> Unit,
    onSave: (date: String, km: Int, typeIds: List<String>, cost: Double, notes: String) -> Unit,
) {
    val initialDate = rememberSaveable { record?.date ?: LocalDate.now().toString() }
    val initialKm = record?.km?.toString() ?: ""
    val initialCost = record?.cost?.takeIf { it > 0 }?.let(::formatCost) ?: ""
    val initialNotes = record?.notes ?: ""
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var km by rememberSaveable { mutableStateOf(initialKm) }
    var cost by rememberSaveable { mutableStateOf(initialCost) }
    var notes by rememberSaveable { mutableStateOf(initialNotes) }
    val selectedTypeIds = rememberSaveable {
        mutableStateListOf<String>().apply { addAll(initialTypeIds) }
    }
    // Tras el primer intento de guardar, cada error desaparece en cuanto se corrige.
    var submitted by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val changed = date != initialDate || km != initialKm || cost != initialCost || notes != initialNotes ||
        selectedTypeIds.toSet() != initialTypeIds.toSet()
    val scroll = rememberScrollState()
    var typesTop by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val parsedDate = parseDate(date)?.takeIf { it <= LocalDate.now() }
    val parsedKm = km.toIntOrNull()
    val parsedCost = parseCost(cost)
    val typesError = submitted && selectedTypeIds.isEmpty()
    val dateError = submitted && parsedDate == null
    val kmError = submitted && parsedKm == null
    val costError = submitted && parsedCost == null

    fun save() {
        submitted = true
        // Lleva al primer error, de arriba abajo.
        if (parsedDate == null || parsedKm == null) {
            scope.launch { scroll.animateScrollTo(0) }
        } else if (selectedTypeIds.isEmpty()) {
            scope.launch { scroll.animateScrollTo(typesTop) }
        } else if (parsedCost == null) {
            scope.launch { scroll.animateScrollTo(scroll.maxValue) }
        } else {
            onSave(date, parsedKm, selectedTypeIds.toList(), parsedCost, notes)
            onDismiss()
        }
    }

    fun close() {
        if (changed) confirmDiscard = true else onDismiss()
    }

    Dialog(
        onDismissRequest = ::close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // La ventana del diálogo no hereda los iconos oscuros de la barra de estado.
        val view = LocalView.current
        val dark = isSystemInDarkTheme()
        SideEffect {
            val window = (view.parent as DialogWindowProvider).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(if (record == null) "Registrar servicio" else "Editar servicio") },
                    navigationIcon = {
                        IconButton(onClick = ::close) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                        }
                    },
                    actions = { TextButton(onClick = ::save) { Text("Guardar") } },
                )
            },
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .imePadding()
                    .verticalScroll(scroll)
                    .padding(16.dp),
            ) {
                OutlinedTextField(
                    value = parsedDate?.let(::formatDate) ?: date,
                    onValueChange = {},
                    label = { Text("Fecha") },
                    singleLine = true,
                    readOnly = true,
                    isError = dateError,
                    supportingText = if (dateError) {
                        { FieldError("Elige una fecha que no sea futura.") }
                    } else null,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Outlined.DateRange, contentDescription = "Elegir fecha")
                        }
                    },
                    interactionSource = remember { MutableInteractionSource() }.also { source ->
                        LaunchedEffect(source) {
                            source.interactions.collect {
                                if (it is PressInteraction.Release) showDatePicker = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = km,
                    onValueChange = { km = kmDigits(it) },
                    label = { Text("Kilómetro") },
                    suffix = { Text("km") },
                    isError = kmError,
                    supportingText = {
                        if (kmError) FieldError("Escribe el kilometraje del servicio.")
                        else Text("Si supera tu odómetro, también lo actualiza.")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        // «Siguiente» saltaría al costo, por encima de los tipos de servicio.
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Tipo de servicio",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.onPlaced { typesTop = it.positionInParent().y.toInt() },
                )
                if (typesError) FieldError("Selecciona al menos un tipo de servicio.")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    maintenanceTasks.forEach { task ->
                        SeltosChip(
                            selected = task.id in selectedTypeIds,
                            onClick = {
                                if (task.id in selectedTypeIds) {
                                    selectedTypeIds.remove(task.id)
                                } else {
                                    selectedTypeIds.add(task.id)
                                }
                            },
                            label = task.title,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    prefix = { Text("$") },
                    label = { Text("Costo (opcional)") },
                    isError = costError,
                    supportingText = if (costError) {
                        { FieldError("Escribe un monto como 150.000 o 45,50.") }
                    } else null,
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
            }
        }
    }

    // Los diálogos van después del formulario: al girar el teléfono, el último creado queda encima.
    if (showDatePicker) {
        ServiceDatePicker(
            initial = parsedDate ?: LocalDate.now(),
            onPicked = { date = it.toString() },
            onDismiss = { showDatePicker = false },
        )
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("¿Descartar los cambios?") },
            text = { Text("Se perderá lo que escribiste en este servicio.") },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Descartar") } },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) { Text("Seguir editando") }
            },
        )
    }
}

private const val DAY_MILLIS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceDatePicker(initial: LocalDate, onPicked: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    // DatePicker trabaja en milisegundos UTC: un día exacto por cada día del calendario.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.toEpochDay() * DAY_MILLIS,
        selectableDates = remember {
            object : SelectableDates {
                private val today = LocalDate.now()
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis <= today.toEpochDay() * DAY_MILLIS
                override fun isSelectableYear(year: Int) = year <= today.year
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { onPicked(LocalDate.ofEpochDay(it / DAY_MILLIS)) }
                    onDismiss()
                },
                enabled = state.selectedDateMillis != null,
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    ) {
        // En horizontal no cabe entero: sin desplazamiento, las filas se montan unas sobre otras.
        DatePicker(state = state, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
}
