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
    val typeId: String,
    val cost: Double,
    val notes: String,
)

/** Guarda el odómetro y el historial de servicios en SharedPreferences. Todo funciona sin internet. */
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

    fun addRecord(date: String, km: Int, typeId: String, cost: Double, notes: String) {
        val record = ServiceRecord(UUID.randomUUID().toString(), date, km, typeId, cost, notes)
        saveRecords(loadRecords() + record)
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
