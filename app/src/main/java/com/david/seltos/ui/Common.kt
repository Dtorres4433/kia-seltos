package com.david.seltos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
