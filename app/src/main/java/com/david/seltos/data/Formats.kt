package com.david.seltos.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

// Separadores fijos: con el locale del teléfono cambiarían y no coincidirían con lo que lee parseCost.
private fun number(pattern: String, value: Number): String =
    DecimalFormat(pattern, DecimalFormatSymbols(Locale.ROOT).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }).format(value)

fun formatKm(km: Int): String = "${number("#,##0", km)} km"

/** Sin el signo "$", para poder usarlo también dentro del campo de costo. */
fun formatCost(cost: Double): String =
    number(if (cost % 1.0 == 0.0) "#,##0" else "#,##0.00", cost)

fun formatDate(date: LocalDate): String = date.format(dateFormat)

fun parseDate(iso: String): LocalDate? = runCatching { LocalDate.parse(iso) }.getOrNull()

/** Deja solo dígitos y hasta 7 cifras, que caben en un Int. */
fun kmDigits(text: String): String = text.filter { it in '0'..'9' }.take(7)

private val plainCost = Regex("""\d+(?:[.,]\d{1,2})?""")
private val groupedCost = Regex("""[1-9]\d{0,2}([.,])\d{3}(?:\1\d{3})*(?:(?!\1)[.,]\d{1,2})?""")

/** Acepta "150,50", "150.50", "150.000" y "1.234,50". Vacío es 0; null si no se entiende. */
fun parseCost(text: String): Double? {
    val value = text.trim()
    if (value.isEmpty()) return 0.0
    if (plainCost.matches(value)) return value.replace(',', '.').toDouble()
    val separator = groupedCost.matchEntire(value)?.groupValues?.get(1) ?: return null
    return value.replace(separator, "").replace(',', '.').toDouble()
}
