package com.david.seltos.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.david.seltos.data.ServiceState
import com.david.seltos.ui.theme.LocalStatusColors
import java.time.LocalDate

const val DAMAGED_HISTORY =
    "No se pudo leer tu historial de servicios, así que no se puede calcular qué toca. Tus datos siguen guardados. Mira qué hacer en Mantenimiento › Historial."

const val ODOMETER_PROMPT = "Registra tu odómetro para saber qué servicio toca."

@Composable
fun Disclaimer(
    modifier: Modifier = Modifier,
    text: String = "Información de referencia. Confirma los intervalos y valores con el manual del propietario de tu vehículo y acude a un técnico certificado ante cualquier duda.",
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(vertical = 12.dp),
    )
}

/** La fecha de hoy, al día también si la app vuelve tras pasar la noche en segundo plano. */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose {}
    }
    return today
}

/** Chip con marca de verificación: la selección no depende solo del color. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeltosChip(selected: Boolean, onClick: () -> Unit, label: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
        } else null,
    )
}

@Composable
fun ExpandIcon(expanded: Boolean) {
    Icon(
        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
        contentDescription = null,
    )
}

fun Modifier.expandedState(expanded: Boolean): Modifier =
    semantics { stateDescription = if (expanded) "Desplegado" else "Contraído" }

@Composable
fun ServiceState.color(): Color = when (this) {
    ServiceState.VENCIDO -> MaterialTheme.colorScheme.error
    ServiceState.POR_CONFIRMAR, ServiceState.PROXIMO -> LocalStatusColors.current.caution
    ServiceState.AL_DIA -> LocalStatusColors.current.ok
    ServiceState.SIN_REGISTRO -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun FieldError(message: String) {
    Text(
        message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun NumberedStep(number: Int, text: String) {
    Row(Modifier.padding(top = 8.dp)) {
        Text("$number.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
