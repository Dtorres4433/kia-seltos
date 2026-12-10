package com.david.seltos.data

import com.david.seltos.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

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

class ChatClient {
    private val json = Json { ignoreUnknownKeys = true }

    fun systemPrompt(repository: GarageRepository): String {
        val records = repository.loadRecords().sortedByDescending { it.date }
        val historial = if (records.isEmpty()) {
            "Sin servicios registrados."
        } else {
            records.joinToString("\n") { record ->
                val servicios = record.types.joinToString(", ") { taskLabel(it) }
                val nota = if (record.notes.isNotBlank()) " · ${record.notes}" else ""
                "- ${record.date}: $servicios · ${record.km} km · costo ${record.cost}$nota"
            }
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
            |Responde en español, de forma breve y práctica y en texto plano (sin markdown). Usa los datos siguientes cuando sean relevantes.
            |Si la respuesta está en el manual, da el dato concreto y cita su página entre paréntesis; no le digas al usuario que consulte el manual.
            |Si algo no aparece en estos datos ni en el historial, indícalo y sugiere un técnico certificado.
            |
            |Vehículo: Kia Seltos 2025.
            |Odómetro actual: ${repository.odometerKm} km.
            |Historial de servicios:
            |$historial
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
            return@withContext Result.failure(
                IllegalStateException("Agrega nvidia.api.key=... a local.properties y vuelve a compilar.")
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
                return@withContext Result.failure(IOException("HTTP $code: ${body.take(300)}"))
            }

            val content = json.decodeFromString<ChatResponse>(body)
                .choices.firstOrNull()?.message?.content?.trim().orEmpty()
            if (content.isEmpty()) {
                Result.failure(IOException("La IA devolvió una respuesta vacía."))
            } else {
                Result.success(content)
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection.disconnect()
        }
    }

    suspend fun filtrarTrabajos(textoOcr: String): Result<String> {
        val system = """
            |Extrae de un texto obtenido por OCR únicamente las líneas que describan
            |trabajos de mantenimiento a realizar en un vehículo. Ignora totales,
            |fechas, datos del cliente, direcciones, números de factura y cualquier
            |otra sección. Devuelve solo esas líneas, en texto plano, sin explicaciones
            |ni markdown. Si no encuentras ningún trabajo, devuelve un texto vacío.
        """.trimMargin()
        return ask(listOf(ChatMessageDto("system", system), ChatMessageDto("user", textoOcr)))
    }
}
