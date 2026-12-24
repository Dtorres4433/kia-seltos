package com.david.seltos.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** En orden de urgencia: [servicesByUrgency] ordena por él. */
enum class ServiceState(val label: String) {
    VENCIDO("Vencido"),
    /** Ya pasó su kilometraje y no consta que se hiciera. */
    POR_CONFIRMAR("Por confirmar"),
    PROXIMO("Próximo"),
    SIN_REGISTRO("Sin registro"),
    AL_DIA("Al día"),
}

data class ServiceStatus(
    val task: MaintenanceTask,
    val state: ServiceState,
    val lastRecord: ServiceRecord?,
    /** Parte del intervalo ya consumida, por km o por tiempo; pasa de 1 si está vencido. */
    val usedFraction: Float,
    val summary: String,
)

/** El manual pide el servicio al cumplirse los km o los meses, lo que ocurra primero. */
fun serviceStatus(
    task: MaintenanceTask,
    odometerKm: Int,
    records: List<ServiceRecord>,
    today: LocalDate = LocalDate.now(),
): ServiceStatus {
    val last = records.filter { task.id in it.types }
        .maxWithOrNull(compareBy({ it.date }, { it.km }))
    val limitKm = if (last == null) task.firstKm else task.intervalKm
    val usedKm = (odometerKm - (last?.km ?: 0)).coerceAtLeast(0)
    val remainingKm = limitKm - usedKm
    val kmFraction = usedKm.toFloat() / limitKm

    if (last == null && (odometerKm == 0 || remainingKm <= 0)) {
        val state = if (odometerKm == 0) ServiceState.SIN_REGISTRO else ServiceState.POR_CONFIRMAR
        val summary = if (odometerKm == 0) "Registra tu odómetro para calcularlo."
        else "Tocaba a los ${formatKm(limitKm)}. Regístralo si ya está hecho."
        return ServiceStatus(task, state, null, kmFraction, summary)
    }

    val lastDate = last?.let { parseDate(it.date) }
    val dueDate = lastDate?.takeIf { task.intervalMonths > 0 }
        ?.plusMonths(task.intervalMonths.toLong())
    val timeFraction = if (lastDate == null || dueDate == null) 0f else
        ChronoUnit.DAYS.between(lastDate, today).toFloat() / ChronoUnit.DAYS.between(lastDate, dueDate)

    val kmOverdue = remainingKm <= 0
    val dateOverdue = dueDate != null && !today.isBefore(dueDate)
    val usedFraction = maxOf(kmFraction, timeFraction)
    val state = when {
        kmOverdue || dateOverdue -> ServiceState.VENCIDO
        usedFraction >= 0.8f -> ServiceState.PROXIMO
        else -> ServiceState.AL_DIA
    }
    val summary = listOfNotNull(
        when {
            remainingKm < 0 -> "Pasado por ${formatKm(-remainingKm)}"
            remainingKm == 0 -> "Toca ahora por kilometraje"
            dateOverdue -> null
            else -> "Faltan ${formatKm(remainingKm)}"
        },
        when {
            dueDate == null -> null
            dateOverdue -> "Fecha límite cumplida: ${formatDate(dueDate)}"
            kmOverdue -> null
            else -> "Fecha límite: ${formatDate(dueDate)}"
        },
    ).joinToString(" · ")
    return ServiceStatus(task, state, last, usedFraction, summary)
}

fun servicesByUrgency(odometerKm: Int, records: List<ServiceRecord>, today: LocalDate): List<ServiceStatus> =
    maintenanceTasks.map { serviceStatus(it, odometerKm, records, today) }
        .sortedWith(compareBy<ServiceStatus> { it.state }.thenByDescending { it.usedFraction })
