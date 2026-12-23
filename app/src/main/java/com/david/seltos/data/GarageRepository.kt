package com.david.seltos.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class ServiceRecord(
    val id: String,
    val date: String,
    val km: Int,
    val typeIds: List<String> = emptyList(),
    val cost: Double,
    val notes: String,
    @Deprecated("Solo para leer registros guardados antes de la selección múltiple.")
    val typeId: String = "",
) {
    val types: List<String>
        @Suppress("DEPRECATION")
        get() = typeIds.ifEmpty { listOfNotNull(typeId.takeIf { it.isNotBlank() }) }

    val displayDate: String
        get() = parseDate(date)?.let(::formatDate) ?: date
}

/** Guarda el odómetro y el historial de servicios en SharedPreferences. Funciona sin internet. */
class GarageRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("seltos_garage", Context.MODE_PRIVATE)

    private val json = Json { ignoreUnknownKeys = true }

    var odometerKm: Int
        get() = prefs.getInt(KEY_ODOMETER, 0)
        set(value) = prefs.edit().putInt(KEY_ODOMETER, value).apply()

    /** Falla si el historial guardado no se puede leer, para no confundirlo con uno vacío. */
    fun readRecords(): Result<List<ServiceRecord>> = runCatching {
        prefs.getString(KEY_RECORDS, null)
            ?.let { json.decodeFromString<List<ServiceRecord>>(it) }
            .orEmpty()
    }

    /** Aparta los datos ilegibles en otra clave, sin borrarlos, y deja el historial vacío. */
    fun startNewHistory() {
        val raw = prefs.getString(KEY_RECORDS, null)
        prefs.edit()
            .putString("${KEY_RECORDS}_ilegible_${System.currentTimeMillis()}", raw)
            .remove(KEY_RECORDS)
            .apply()
    }

    fun addRecord(date: String, km: Int, typeIds: List<String>, cost: Double, notes: String) {
        val record = ServiceRecord(
            id = UUID.randomUUID().toString(),
            date = date,
            km = km,
            typeIds = typeIds,
            cost = cost,
            notes = notes,
        )
        saveRecords(readRecords().getOrThrow() + record)
        raiseOdometer(km)
    }

    fun updateRecord(
        id: String,
        date: String,
        km: Int,
        typeIds: List<String>,
        cost: Double,
        notes: String,
    ) {
        saveRecords(readRecords().getOrThrow().map { record ->
            if (record.id == id)
                record.copy(date = date, km = km, typeIds = typeIds, cost = cost, notes = notes)
            else record
        })
        raiseOdometer(km)
    }

    fun deleteRecord(id: String) {
        saveRecords(readRecords().getOrThrow().filterNot { it.id == id })
    }

    private fun raiseOdometer(km: Int) {
        if (km > odometerKm) odometerKm = km
    }

    private fun saveRecords(records: List<ServiceRecord>) {
        prefs.edit().putString(KEY_RECORDS, json.encodeToString(records)).apply()
    }

    private companion object {
        const val KEY_ODOMETER = "odometer_km"
        const val KEY_RECORDS = "service_records"
    }
}
