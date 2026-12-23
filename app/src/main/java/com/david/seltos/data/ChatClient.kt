package com.david.seltos.data

import android.util.Log
import com.david.seltos.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.time.LocalDate

@Serializable
data class ChatMessageDto(val role: String, val content: String)

@Serializable
private data class ChatRequest(
    val model: String,
    val messages: List<ChatMessageDto>,
    val max_tokens: Int = 1024,
    val chat_template_kwargs: Map<String, Boolean> = mapOf("enable_thinking" to false),
)

@Serializable
private data class ChatResponse(val choices: List<ChatChoice>)

@Serializable
private data class ChatChoice(val message: ChatMessageDto)

/** Su mensaje se muestra tal cual al usuario. */
private class ChatException(message: String) : IOException(message)

class ChatClient {
    private val json = Json { ignoreUnknownKeys = true }

    fun systemPrompt(repository: GarageRepository): String {
        val history = repository.readRecords()
        val records = history.getOrDefault(emptyList()).sortedByDescending { it.date }
        val historial = when {
            history.isFailure -> "No se pudo leer el historial guardado; no afirmes que está vacío."
            records.isEmpty() -> "Sin servicios registrados."
            else -> records.joinToString("\n") { record ->
                val servicios = record.types.joinToString(", ") { taskLabel(it) }
                val costo = if (record.cost > 0) " · costo $${formatCost(record.cost)}" else ""
                val nota = if (record.notes.isNotBlank()) " · ${record.notes}" else ""
                "- ${record.date}: $servicios · ${formatKm(record.km)}$costo$nota"
            }
        }
        val estado = if (history.isFailure) "No se puede calcular sin el historial." else
            maintenanceTasks.joinToString("\n") { task ->
                val status = serviceStatus(task, repository.odometerKm, records)
                "- ${task.title}: ${status.state.label}. ${status.summary}"
            }
        val mantenimiento = maintenanceTasks.joinToString("\n") { task ->
            "- ${task.title}: ${task.detail}"
        }
        val testigos = warningLights.joinToString("\n") { light ->
            val acciones = light.actions.joinToString(" ") { "· $it" }
            "- ${light.title} [${light.severity.label}]: ${light.description} Acciones: $acciones"
        }
        val guiasTexto = guides.joinToString("\n") { guide ->
            val pasos = guide.steps.joinToString(" ") { "· $it" }
            val aviso = guide.warning?.let { " Aviso: $it" }.orEmpty()
            "- ${guide.title} (${guide.category}): ${guide.summary} Pasos: $pasos$aviso"
        }

        return """
            |Eres el asistente del propietario de un Kia Seltos 2025 (Smartstream G1.5 de gasolina).
            |Responde en español, tratando al usuario de tú, de forma breve y práctica y en texto plano (sin markdown). Usa los datos siguientes cuando sean relevantes.
            |Si la respuesta está en el manual, da el dato concreto y cita su página entre paréntesis; no le digas al usuario que consulte el manual.
            |Si algo no aparece en estos datos ni en el historial, indícalo y sugiere un técnico certificado.
            |
            |Fecha de hoy: ${LocalDate.now()}.
            |Vehículo: Kia Seltos 2025.
            |Odómetro actual: ${if (repository.odometerKm == 0) "sin registrar" else formatKm(repository.odometerKm)}.
            |Historial de servicios:
            |$historial
            |Estado de cada servicio, ya calculado por la app:
            |$estado
            |
            |MANUAL DEL PROPIETARIO (extracto del manual impreso, páginas indicadas):
            |Mantenimiento:
            |$mantenimiento
            |Testigos:
            |$testigos
            |Guías:
            |$guiasTexto
        """.trimMargin()
    }

    suspend fun ask(history: List<ChatMessageDto>): Result<String> = withContext(Dispatchers.IO) {
        if (BuildConfig.NVIDIA_API_KEY.isBlank()) {
            Log.w(TAG, "Falta nvidia.api.key en local.properties (ver README).")
            return@withContext Result.failure(
                ChatException("El asistente no está disponible en esta versión de la app.")
            )
        }

        val connection = URL("https://integrate.api.nvidia.com/v1/chat/completions")
            .openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer ${BuildConfig.NVIDIA_API_KEY}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.outputStream.use { stream ->
                stream.write(json.encodeToString(ChatRequest(BuildConfig.NVIDIA_MODEL, history)).toByteArray())
            }

            val code = connection.responseCode
            val body = if (code in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            }
            if (code !in 200..299) {
                Log.w(TAG, "HTTP $code: ${body.take(300)}")
                throw ChatException(
                    when (code) {
                        401, 403 -> "El asistente no está disponible: el servicio rechazó el acceso de la app."
                        429 -> "El asistente tiene demasiadas consultas. Espera un minuto y vuelve a enviar tu pregunta."
                        else -> "El asistente no pudo responder (error $code). Vuelve a enviar tu pregunta en unos minutos."
                    }
                )
            }

            val content = json.decodeFromString<ChatResponse>(body)
                .choices.firstOrNull()?.message?.content?.trim().orEmpty()
            if (content.isEmpty()) throw ChatException(UNREADABLE)
            Result.success(content)
        } catch (e: ChatException) {
            Result.failure(e)
        } catch (e: Exception) {
            Log.w(TAG, "Consulta fallida", e)
            Result.failure(
                ChatException(
                    when (e) {
                        is SocketTimeoutException -> "El asistente tardó demasiado. Vuelve a enviar tu pregunta."
                        is IOException -> "No hay conexión con el asistente. Revisa tu internet y vuelve a enviar tu pregunta."
                        else -> UNREADABLE
                    }
                )
            )
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TAG = "ChatClient"
        const val UNREADABLE = "El asistente envió una respuesta vacía o ilegible. Vuelve a enviar tu pregunta."
    }
}
