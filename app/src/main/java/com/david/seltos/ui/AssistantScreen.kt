package com.david.seltos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.david.seltos.data.ChatMessageDto
import com.david.seltos.data.GarageRepository

@Composable
fun AssistantScreen(repository: GarageRepository, assistant: AssistantViewModel) {
    val messages = assistant.messages
    val busy = assistant.busy
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        // La introducción ocupa la posición 0; el último mensaje, la número messages.size.
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Dentro de la lista: fijo, dejaba sin sitio al campo y a las respuestas con el teclado abierto.
            item {
                Column {
                    Text(
                        "La IA conoce tu Kia Seltos 2025, el odómetro y tus servicios. Para responder, los envía con tu pregunta a un servicio de NVIDIA.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (messages.isEmpty()) {
                item {
                    Text(
                        "Por ejemplo: ¿Cuándo fue el último cambio de aceite?",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            items(messages) { message ->
                ChatBubble(message)
            }
            if (busy) {
                item {
                    CircularProgressIndicator(
                        Modifier.size(24.dp).semantics { contentDescription = "Esperando respuesta" },
                    )
                }
            }
            item {
                Disclaimer(text = "La IA puede equivocarse. Ante una falla o un tema de seguridad, confírmalo con el manual o con un técnico certificado.")
            }
        }

        assistant.error?.let { message ->
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = assistant.input,
                onValueChange = { assistant.input = it },
                label = { Text("Tu pregunta") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { assistant.send(repository) }),
                enabled = !busy,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = { assistant.send(repository) },
                enabled = assistant.input.isNotBlank() && !busy,
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar pregunta")
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageDto) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = MaterialTheme.shapes.large,
            color = if (isUser) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                message.content,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
