package com.david.seltos.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.david.seltos.data.ChatClient
import com.david.seltos.data.ChatMessageDto
import com.david.seltos.data.GarageRepository
import kotlinx.coroutines.launch

/** Conserva la conversación y la consulta en curso al cambiar de pestaña o girar el teléfono. */
class AssistantViewModel : ViewModel() {
    private val client = ChatClient()

    val messages = mutableStateListOf<ChatMessageDto>()
    var input by mutableStateOf("")
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun send(repository: GarageRepository) {
        val question = input.trim()
        if (question.isEmpty() || busy) return
        input = ""
        error = null
        messages.add(ChatMessageDto("user", question))
        busy = true
        viewModelScope.launch {
            client.ask(listOf(ChatMessageDto("system", client.systemPrompt(repository))) + messages)
                .onSuccess { messages.add(ChatMessageDto("assistant", it)) }
                .onFailure {
                    // La pregunta vuelve al campo para reenviarla sin escribirla otra vez.
                    messages.removeAt(messages.lastIndex)
                    input = question
                    error = it.message
                }
            busy = false
        }
    }
}
