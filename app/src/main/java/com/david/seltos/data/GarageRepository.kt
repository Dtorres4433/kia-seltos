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
}

/** Guarda el odómetro y el historial de servicios en SharedPreferences.  funciona sin internet. */
class GarageRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("seltos_garage", Context.MODE_PRIVATE)

    private val json = Json { ignoreUnknownKeys = true }

    var odometerKm: Int
        get() = prefs.getInt(KEY_ODOMETER, 0)
        set(value) = prefs.edit().putInt(KEY_ODOMETER, value).apply()

    fun loadRecords(): List<ServiceRecord> {
        val raw = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<ServiceRecord>>(raw) }
            .getOrDefault(emptyList())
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
        saveRecords(loadRecords() + record)
    }

    fun updateRecord(
        id: String,
        date: String,
        km: Int,
        typeIds: List<String>,
        cost: Double,
        notes: String,
    ) {
        saveRecords(loadRecords().map { record ->
            if (record.id == id)
                record.copy(date = date, km = km, typeIds = typeIds, cost = cost, notes = notes)
            else record
        })
    }

    fun deleteRecord(id: String) {
        saveRecords(loadRecords().filterNot { it.id == id })
    }

    private fun saveRecords(records: List<ServiceRecord>) {
        prefs.edit().putString(KEY_RECORDS, json.encodeToString(records)).apply()
    }

    private companion object {
        const val KEY_ODOMETER = "odometer_km"
        const val KEY_RECORDS = "service_records"
    }
}
