package com.david.seltos.data

import androidx.annotation.DrawableRes
import com.david.seltos.R
import java.text.Normalizer

/**
 * Contenido tomado del Manual del Propietario Kia Seltos 2025 (SP2I_2025_es_ES.pdf).
 * Vehículo: Smartstream G1.5 de gasolina. Mercado: América Central y del Sur (excepto México y Brasil).
 * Las referencias "p. X-Y" son paginas impresas en el manual.
 */

enum class Severity(val label: String) {
    CRITICO("Crítico"),
    PRECAUCION("Precaución"),
    INFORMACION("Información"),
}

/**
 * Color del testigo en el tablero. El manual solo da el de FCA, LKA, AUTO HOLD y DAW; los demás
 * siguen la convención de los automóviles. BLANCO: sin confirmar en un tablero real.
 */
enum class LampColor { ROJO, AMARILLO, VERDE, AZUL, BLANCO }

data class WarningLight(
    val id: String,
    @param:DrawableRes val icon: Int,
    val title: String,
    val severity: Severity,
    val description: String,
    val actions: List<String>,
    /** Otras palabras con las que un dueño buscaría este testigo. */
    val keywords: String,
    /** Si cambia de color, el que pide atención; la descripción explica los demás. */
    val lamp: LampColor = LampColor.BLANCO,
)

private fun searchable(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** Todas las palabras buscadas deben aparecer; ignora mayúsculas y tildes. */
private fun String.containsAllWords(query: String): Boolean {
    val text = searchable(this)
    return searchable(query).split(Regex("\\s+")).all { it in text }
}

fun WarningLight.matches(query: String): Boolean =
    "$title $description ${actions.joinToString(" ")} $keywords".containsAllWords(query)

fun Guide.matches(query: String): Boolean =
    "$title $summary ${steps.joinToString(" ")} ${warning.orEmpty()} $keywords".containsAllWords(query)

val warningLights = listOf(
    WarningLight(
        "presion_aceite", R.drawable.testigo_presion_aceite, "Presión de aceite de motor", Severity.CRITICO,
        "Se enciende cuando la presión de aceite es baja. Detente en cuanto puedas hacerlo con seguridad: seguir conduciendo puede provocar fallos en el motor. (Manual p. 4-74)",
        listOf(
            "Conduce con cuidado hasta el lugar seguro más cercano y detén el vehículo.",
            "Apaga el motor y comprueba el nivel de aceite.",
            "Si el nivel está bajo, añade aceite según sea necesario.",
            "Si el testigo permanece encendido o no dispones de aceite, lleva el vehículo a un taller lo antes posible."
        ),
        "aceitera lubricante motor",
        LampColor.ROJO
    ),
    WarningLight(
        "frenos", R.drawable.testigo_frenos, "Líquido de frenos / freno de estacionamiento", Severity.CRITICO,
        "Se enciende al accionar el freno de estacionamiento. Si permanece encendido con el freno liberado, indica nivel bajo de líquido de frenos. (Manual p. 4-71)",
        listOf(
            "Conduce con cuidado hasta el lugar seguro más cercano y detén el vehículo.",
            "Con el motor parado, comprueba el nivel de líquido de frenos y añade si es necesario.",
            "Revisa los componentes de los frenos para detectar fugas.",
            "Si hay fuga en el sistema, el testigo permanece encendido o los frenos no funcionan correctamente, no conduzcas: haz remolcar el vehículo a un taller."
        ),
        "freno de mano pastillas pedal exclamación",
        LampColor.ROJO
    ),
    WarningLight(
        "bateria", R.drawable.testigo_bateria, "Sistema de carga", Severity.CRITICO,
        "Indica un problema con el alternador o con el sistema de carga eléctrica. (Manual p. 4-73)",
        listOf(
            "Conduce con cuidado hasta el lugar seguro más cercano y detén el vehículo.",
            "Apaga el motor y comprueba si la correa de accionamiento del alternador está floja o rota.",
            "Acude a un taller profesional para que inspeccionen el sistema."
        ),
        "batería alternador carga corriente",
        LampColor.ROJO
    ),
    WarningLight(
        "mil", R.drawable.testigo_mil, "Testigo indicador de avería (MIL)", Severity.PRECAUCION,
        "Se enciende si hay una avería en el sistema de control de emisiones, el motor o el tren de potencia. (Manual p. 4-74)",
        listOf(
            "Conducir con el MIL encendido puede dañar los sistemas de control de emisiones y afectar la conducción y el consumo.",
            "Lleva el vehículo a un taller profesional para su inspección."
        ),
        "check engine motor revisar motor",
        LampColor.AMARILLO
    ),
    WarningLight(
        "airbag", R.drawable.testigo_airbag, "Airbag / SRS", Severity.CRITICO,
        "Se ilumina unos 6 segundos al poner el contacto y se apaga. Si permanece encendido o se enciende en marcha, existe un problema con el SRS. (Manual p. 4-71)",
        listOf(
            "No manipules los conectores ni el sistema por tu cuenta.",
            "Lleva el vehículo a un taller profesional para que lo inspeccionen."
        ),
        "bolsa de aire cojín",
        LampColor.ROJO
    ),
    WarningLight(
        "abs", R.drawable.testigo_abs, "Sistema de frenos antibloqueo (ABS)", Severity.PRECAUCION,
        "Indica un problema con el ABS. El frenado normal sigue funcionando, pero sin la ayuda antibloqueo. (Manual p. 4-72)",
        listOf(
            "Aumenta la distancia de frenado y evita frenadas bruscas.",
            "Lleva el vehículo a un taller profesional para su revisión."
        ),
        "frenos",
        LampColor.AMARILLO
    ),
    WarningLight(
        "mdps", R.drawable.testigo_mdps, "Dirección asistida (MDPS)", Severity.PRECAUCION,
        "Indica un problema con la dirección asistida accionada por motor. (Manual p. 4-73)",
        listOf(
            "Ten cuidado: el volante puede sentirse más pesado.",
            "Lleva el vehículo a un taller profesional para su revisión."
        ),
        "volante timón duro pesado"
    ),
    WarningLight(
        "epb", R.drawable.testigo_epb, "Freno de estacionamiento electrónico (EPB)", Severity.PRECAUCION,
        "Si está equipado: indica un problema con el EPB. También puede aparecer cuando el ESC no funciona correctamente, sin que sea una avería del EPB. (Manual p. 4-73)",
        listOf(
            "Comprueba el mensaje en la pantalla LCD para conocer el detalle.",
            "Si persiste, acude a un taller profesional."
        ),
        "freno de mano parqueo",
        LampColor.AMARILLO
    ),
    WarningLight(
        "tpms", R.drawable.testigo_tpms, "Presión baja de los neumáticos (TPMS)", Severity.PRECAUCION,
        "Si está equipado: uno o más neumáticos están bastante por debajo de la presión correcta. La ubicación se muestra en la pantalla LCD. (Manual p. 4-76)",
        listOf(
            "Detente y revisa la presión de los neumáticos indicados.",
            "Infla a la presión recomendada que figura en la etiqueta del vehículo.",
            "Si el testigo permanece encendido tras parpadear unos 60 segundos, o sigue parpadeando cada 3 segundos, hay un problema con el TPMS: acude a un taller."
        ),
        "llanta llantas rueda goma caucho desinflada pinchada inflar aire",
        LampColor.AMARILLO
    ),
    WarningLight(
        "fca", R.drawable.testigo_fca, "Seguridad frontal (FCA)", Severity.PRECAUCION,
        "Si está equipado. Amarillo: asistencia de prevención de colisión frontal desactivada o con mal funcionamiento. Rojo intermitente: la asistencia está actuando. (Manual p. 4-78)",
        listOf(
            "Comprueba que el sistema no esté desactivado.",
            "Si el testigo amarillo permanece, lleva el vehículo a un taller profesional."
        ),
        "choque colisión frenado automático radar",
        LampColor.ROJO
    ),
    WarningLight(
        "esc", R.drawable.testigo_esc, "Control electrónico de estabilidad (ESC)", Severity.PRECAUCION,
        "Se ilumina unos 3 segundos al poner el contacto. Parpadea cuando el ESC está funcionando. Si permanece encendido, hay un problema con el sistema. (Manual p. 4-78)",
        listOf(
            "Si permanece encendido, lleva el vehículo a un taller profesional."
        ),
        "derrape patina resbala carro líneas onduladas",
        LampColor.AMARILLO
    ),
    WarningLight(
        "lka", R.drawable.testigo_lka, "Asistencia de mantenimiento de carril (LKA)", Severity.PRECAUCION,
        "Si está equipado. Verde: la asistencia está funcionando. Gris: no se cumplen las condiciones. Amarillo: avería de la asistencia. (Manual p. 4-81)",
        listOf(
            "Si el testigo amarillo permanece encendido, lleva el vehículo a un taller profesional."
        ),
        "líneas carretera volante carril",
        LampColor.AMARILLO
    ),
    WarningLight(
        "auto_hold", R.drawable.testigo_auto_hold, "AUTO HOLD (sujeción automática)", Severity.PRECAUCION,
        "Si está equipado. Blanco: el sistema está activado. Verde: mantiene detenido el vehículo tras pisar el freno. Amarillo: hay un problema con el sistema. (Manual p. 4-82)",
        listOf(
            "Si está en amarillo, lleva el vehículo a un taller profesional."
        ),
        "freno detenido semáforo autohold",
        LampColor.AMARILLO
    ),
    WarningLight(
        "daw", R.drawable.testigo_daw, "Aviso de conducción inatenta (DAW)", Severity.PRECAUCION,
        "Si está equipado. Se ilumina unos 3 segundos al poner el contacto y se apaga. Amarillo intermitente: el sistema recomienda hacer una pausa. Amarillo fijo: el aviso está desactivado o se detecta una avería. (Manual p. 4-81)",
        listOf(
            "Si parpadea, haz una pausa en cuanto puedas detenerte con seguridad.",
            "Si permanece encendido, comprueba que el aviso no esté desactivado y que nada tape la cámara de visión delantera.",
            "Si sigue encendido con la cámara despejada, lleva el vehículo a un taller profesional."
        ),
        "taza café cansancio sueño atención conductor descanso",
        LampColor.AMARILLO
    ),
    WarningLight(
        "gpf", R.drawable.testigo_gpf, "Sistema de escape (GPF)", Severity.PRECAUCION,
        "Si está equipado en motores de gasolina: problema con el filtro de partículas de gasolina. (Manual p. 4-77)",
        listOf(
            "Puede apagarse conduciendo más de 30 minutos a 80 km/h o más, con tercera marcha o superior y entre 1.500 y 4.000 rpm, si las condiciones de seguridad lo permiten.",
            "Si el testigo sigue parpadeando después del procedimiento, solicita revisión del GPF en un taller.",
            "Conducir mucho tiempo con el testigo parpadeando puede dañar el GPF y empeorar el consumo."
        ),
        "humo filtro de partículas exosto",
        LampColor.AMARILLO
    ),
    WarningLight(
        "faros_led", R.drawable.testigo_faros_led, "Faros LED", Severity.PRECAUCION,
        "Se ilumina unos 3 segundos al poner el contacto y se apaga. Si permanece encendido o parpadea, hay un problema con los faros LED o una pieza relacionada. (Manual p. 4-78)",
        listOf(
            "Revisa que los faros funcionen correctamente.",
            "Acude a un taller profesional para su revisión."
        ),
        "luces luz bombillo foco delantera",
        LampColor.AMARILLO
    ),
    WarningLight(
        "maestro", R.drawable.testigo_maestro, "Testigo de advertencia maestro", Severity.PRECAUCION,
        "Informa de una avería del faro LED o de una luz. Consulta el mensaje en la pantalla LCD para conocer el detalle. (Manual p. 4-76)",
        listOf(
            "Lee el mensaje de la pantalla LCD.",
            "El testigo se apaga cuando se resuelve la situación de advertencia."
        ),
        "triángulo exclamación alerta luces luz bombillo"
    ),
    WarningLight(
        "combustible_bajo", R.drawable.testigo_combustible_bajo, "Nivel bajo de combustible", Severity.INFORMACION,
        "El depósito de combustible está casi vacío. (Manual p. 4-75)",
        listOf(
            "Reposta lo antes posible.",
            "Conducir con el nivel por debajo de «E» puede provocar un fallo del motor y dañar el convertidor catalítico."
        ),
        "gasolina tanque bomba nafta",
        LampColor.AMARILLO
    ),
    WarningLight(
        "cinturon", R.drawable.testigo_cinturon, "Cinturón de seguridad", Severity.INFORMACION,
        "Informa al conductor de que el cinturón de seguridad no está abrochado. (Manual p. 4-71)",
        listOf("Abrocha el cinturón del conductor y de los pasajeros."),
        "correa abrochar",
        LampColor.ROJO
    ),
    WarningLight(
        "esc_off", R.drawable.testigo_esc_off, "ESC desactivado (ESC OFF)", Severity.INFORMACION,
        "Si está equipado. Se ilumina unos 3 segundos al poner el contacto y se apaga. Permanece encendido si se desactiva el ESC con el botón ESC OFF. (Manual p. 4-79 y 5-52)",
        listOf(
            "Pulsa de nuevo el botón ESC OFF para activar el sistema: el testigo se apaga."
        ),
        "estabilidad derrape patina resbala carro líneas onduladas",
        LampColor.AMARILLO
    ),
    WarningLight(
        "inmovilizador", R.drawable.testigo_inmovilizador, "Inmovilizador / llave inteligente", Severity.INFORMACION,
        "Con llave inteligente: se enciende 30 segundos al detectar la llave en el vehículo. Parpadea si la llave no está dentro o si la pila de la llave está descargada. (Manual p. 4-79 y 4-80)",
        listOf(
            "Si la pila de la llave está descargada, puedes arrancar pulsando el botón ENGINE START/STOP con la llave inteligente.",
            "Si el testigo parpadea por un problema del inmovilizador, acude a un taller."
        ),
        "llave no arranca candado control"
    ),
    WarningLight(
        "intermitentes", R.drawable.testigo_intermitentes, "Intermitentes", Severity.INFORMACION,
        "Parpadean al accionar los intermitentes. (Manual p. 4-80)",
        listOf(
            "Si el testigo no se enciende, se queda encendido sin parpadear o parpadea más rápido de lo normal, hay un fallo en el sistema: acude a un taller."
        ),
        "direccionales flechas luces guiño",
        LampColor.VERDE
    ),
    WarningLight(
        "luces_cruce", R.drawable.testigo_luces_cruce, "Luces de cruce", Severity.INFORMACION,
        "Si está equipado: los faros están encendidos. (Manual p. 4-80)",
        emptyList(),
        "luz baja bajas cortas faro",
        LampColor.VERDE
    ),
    WarningLight(
        "luces_carretera", R.drawable.testigo_luces_carretera, "Luces de carretera", Severity.INFORMACION,
        "Los faros están en la posición de luces de carretera, o se hacen ráfagas con la palanca de los intermitentes. (Manual p. 4-80)",
        emptyList(),
        "luz alta altas largas plenas faro",
        LampColor.AZUL
    ),
    WarningLight(
        "hba", R.drawable.testigo_hba, "Asistencia de luces de carretera (HBA)", Severity.INFORMACION,
        "Si está equipado: las luces de carretera están encendidas con el interruptor en AUTO. Cambian solas a luces de cruce cuando se detecta un vehículo que se acerca o que va delante. (Manual p. 4-81)",
        emptyList(),
        "luz alta altas largas automáticas faro",
        LampColor.VERDE
    ),
    WarningLight(
        "luces_encendidas", R.drawable.testigo_luces_encendidas, "Luces encendidas", Severity.INFORMACION,
        "Los pilotos traseros o los faros están encendidos. (Manual p. 4-81)",
        emptyList(),
        "luz posición cocuyos estacionamiento",
        LampColor.VERDE
    ),
    WarningLight(
        "antiniebla_delantera", R.drawable.testigo_antiniebla_delantera, "Faros antiniebla delanteros", Severity.INFORMACION,
        "Si está equipado: las luces antiniebla delanteras están encendidas. (Manual p. 4-81)",
        emptyList(),
        "luz neblina exploradoras",
        LampColor.VERDE
    ),
    WarningLight(
        "antiniebla_trasera", R.drawable.testigo_antiniebla_trasera, "Luces antiniebla traseras", Severity.INFORMACION,
        "Si está equipado: las luces antiniebla traseras están encendidas. (Manual p. 4-82)",
        emptyList(),
        "luz neblina",
        LampColor.AMARILLO
    ),
    WarningLight(
        "crucero", R.drawable.testigo_crucero, "Control de crucero", Severity.INFORMACION,
        "Si está equipado: el control de crucero está activado. (Manual p. 4-82)",
        emptyList(),
        "velocidad cruise"
    ),
    WarningLight(
        "velocidad", R.drawable.testigo_velocidad, "Exceso de velocidad", Severity.INFORMACION,
        "Si está equipado: parpadea si se conduce a más de 120 km/h. La señal acústica suena unos 5 segundos. (Manual p. 4-83)",
        listOf("Reduce la velocidad."),
        "rápido límite pito 120"
    ),
)

data class MaintenanceTask(
    val id: String,
    val title: String,
    val intervalKm: Int,
    val intervalMonths: Int,
    val detail: String,
    /** Primer servicio de un vehículo nuevo, cuando el manual da un plazo distinto. */
    val firstKm: Int = intervalKm,
    val firstMonths: Int = intervalMonths,
)

/**
 * Calendario normal de mantenimiento (manual p. 8-11 a 8-16) para Smartstream G1.5 de gasolina
 * en América Central y del Sur, excepto México y Brasil.
 */
val maintenanceTasks = listOf(
    MaintenanceTask(
        "aceite", "Cambiar aceite y filtro", 10000, 12,
        "Usa la especificación de aceite recomendada y no añadas aditivos. En condiciones de uso adversas (A-L, p. 8-16) el manual indica cada 5.000 km o 6 meses. Manual p. 8-12 y 8-15."
    ),
    MaintenanceTask(
        "filtro_cabina", "Cambiar filtro del climatizador", 15000, 12,
        "Se cambia en todas las revisiones del calendario. Manual p. 8-14."
    ),
    MaintenanceTask(
        "refrigerante", "Cambiar refrigerante del motor", 30000, 24,
        "El primer cambio es a los 180.000 km o 120 meses; después, cada 30.000 km o 24 meses. Al rellenar usa solo agua desionizada o blanda, nunca agua dura. Manual p. 8-11 y 8-12.",
        firstKm = 180000, firstMonths = 120,
    ),
    MaintenanceTask(
        "frenos", "Revisar pastillas y discos de freno", 30000, 24,
        "Revisa también los conductos, mangueras y conexiones de freno. Manual p. 8-14."
    ),
    MaintenanceTask(
        "liquido_frenos", "Cambiar líquido de embrague/frenos", 45000, 36,
        "Se revisa cada 15.000 km o 12 meses y se cambia en la tercera revisión. Manual p. 8-14."
    ),
    MaintenanceTask(
        "filtro_aire", "Cambiar filtro del depurador de aire", 45000, 36,
        "Se revisa cada 15.000 km o 12 meses y se cambia en la tercera revisión. Válido para mercados distintos de China, India y Oriente Medio. Manual p. 8-14."
    ),
    MaintenanceTask(
        "correas", "Revisar correas de transmisión", 30000, 24,
        "Incluye ajustar las del alternador, la bomba de agua y el aire acondicionado, y revisar el tensor, piñón loco y polea del alternador. Manual p. 8-11 y 8-12."
    ),
    MaintenanceTask(
        "refrigeracion", "Revisar sistema de refrigeración", 15000, 12,
        "Se revisa en todas las revisiones del calendario. Manual p. 8-14."
    ),
    MaintenanceTask(
        "neumaticos", "Revisar neumáticos: presión y desgaste", 15000, 12,
        "Revisa la presión con más frecuencia, en frío, según la etiqueta del vehículo. Manual p. 8-14."
    ),
    MaintenanceTask(
        "rotacion", "Rotar los neumáticos", 10000, 0,
        "Hazlo antes si el desgaste es irregular. Aprovecha para comprobar que las ruedas estén equilibradas y para revisar el desgaste de las pastillas de freno. Si los neumáticos son radiales de dibujo asimétrico, cámbialos solo de adelante hacia atrás, nunca de un lado al otro. Manual p. 8-42 y 8-43."
    ),
    MaintenanceTask(
        "bateria", "Revisar estado de la batería de 12 V", 30000, 24,
        "Válido para mercados distintos de Oriente Medio. Manual p. 8-14."
    ),
    MaintenanceTask(
        "direccion_suspension", "Revisar dirección y rótulas", 15000, 12,
        "Incluye la cremallera, conexiones y fundas de dirección, y rótulas de suspensión. Manual p. 8-14."
    ),
    MaintenanceTask(
        "escape", "Revisar sistema de escape", 30000, 24,
        "Manual p. 8-14."
    ),
    MaintenanceTask(
        "combustible", "Revisar conductos de combustible", 60000, 48,
        "El filtro de combustible de gasolina normalmente no requiere mantenimiento, pero se recomienda revisarlo por calidad del combustible. Manual p. 8-13 y 8-14.",
    ),
    MaintenanceTask(
        "filtro_combustible", "Cambiar filtro de aire del depósito de combustible", 60000, 48,
        "Se revisa a los 30.000 y 90.000 km y se cambia a los 60.000 y 120.000 km. Válido para mercados distintos de China. Manual p. 8-13.",
    ),
    MaintenanceTask(
        "bujias", "Cambiar bujías", 150000, 0,
        "Bujías para gasolina sin plomo: cada 150.000 km. Con gasolina con plomo: cada 30.000 km. Manual p. 8-13."
    ),
)

fun taskLabel(id: String): String =
    maintenanceTasks.firstOrNull { it.id == id }?.title ?: "Otro servicio"

data class Guide(
    val id: String,
    @param:DrawableRes val icon: Int,
    val title: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val warning: String? = null,
    /** Otras palabras con las que un dueño buscaría esta guía. */
    val keywords: String = "",
)

val guides = listOf(
    Guide(
        "niveles", R.drawable.testigo_presion_aceite, "Revisar los niveles básicos", "Mantenimiento",
        "Chequeo rápido con el vehículo nivelado. El manual recomienda comprobar periódicamente el nivel de aceite. (Manual p. 8-11, 8-20 y 8-21)",
        listOf(
            "Estaciona en una superficie plana y activa el freno de estacionamiento.",
            "Aceite: retira la varilla, límpiala, vuelve a insertarla y verifica que el nivel esté entre las marcas.",
            "Refrigerante: mira el depósito sin abrir el tapón del radiador con el motor caliente.",
            "Líquido de frenos y embrague: comprueba que esté entre MIN y MAX.",
            "Limpiaparabrisas: rellena el depósito si está bajo.",
            "Cierra bien todos los tapones y anota cualquier consumo anormal."
        ),
        keywords = "agua aceitera revisión viaje",
    ),
    Guide(
        "llantas", R.drawable.testigo_tpms, "Presión correcta de los neumáticos", "Mantenimiento",
        "El TPMS (si está equipado) muestra la presión en la pantalla LCD. (Manual p. 7-10 y 8-42)",
        listOf(
            "Mide la presión con los neumáticos fríos.",
            "Usa el valor recomendado indicado en la etiqueta del vehículo.",
            "La presión se visualiza en la pantalla LCD 1 o 2 minutos después de empezar a conducir.",
            "Si aparece el mensaje «Conduzca para que se muestren», circula y vuelve a comprobarla.",
            "Revisa también el desgaste de la banda de rodadura."
        ),
        keywords = "llanta rueda goma caucho inflar aire desinflada",
    ),
    Guide(
        "cambiar_llanta", R.drawable.guia_rueda, "Cambiar un neumático pinchado", "Emergencia",
        "Procedimiento básico para colocar la rueda de repuesto de forma segura. (Manual p. 7-15 a 7-18)",
        listOf(
            "Sal de la calzada y detén el vehículo en un lugar plano; enciende las luces de emergencia.",
            "Coloca los triángulos señalizadores y usa el chaleco reflectivo.",
            "Activa el freno de estacionamiento y coloca la palanca en P (automática/IVT/DCT) o en R (manual).",
            "Haz salir a todos los ocupantes y mantén a los niños lejos de la carretera y del vehículo.",
            "Bloquea la rueda diagonalmente opuesta a la que vas a cambiar.",
            "Afloja apenas las tuercas con la rueda apoyada en el suelo.",
            "Coloca el gato en el punto de levante indicado en el manual y eleva el vehículo.",
            "Retira las tuercas, saca la rueda pinchada y coloca la de repuesto.",
            "Aprieta las tuercas en forma cruzada, sin exceder la fuerza de la llave.",
            "Baja el vehículo, ajusta las tuercas y revisa la presión de la rueda colocada.",
            "Conduce a baja velocidad hasta un taller para reparar la rueda pinchada."
        ),
        warning = "Nunca te coloques debajo del vehículo elevado ni arranques el motor mientras esté sobre el gato: puede soltarse y causar heridas graves o la muerte. Con la rueda de repuesto, respeta el límite de velocidad grabado en ella.",
        keywords = "llanta goma caucho ponchada desinflada",
    ),
    Guide(
        "bateria", R.drawable.testigo_bateria, "Arranque con pinzas de puente", "Emergencia",
        "Procedimiento del manual para arrancar con la batería descargada. (Manual p. 7-6 y 7-7)",
        listOf(
            "Comprueba que la batería de refuerzo sea de 12 V y que su terminal negativo esté conectado a masa. Si está en otro vehículo, no permitas que los dos vehículos se toquen.",
            "Apaga todas las cargas eléctricas innecesarias.",
            "Abre el capó y extrae la cubierta de servicio y la tapa de la caja de fusibles del lado del pasajero delantero.",
            "Retira el tapón del terminal positivo dentro de la caja de fusibles y el tapón del terminal negativo cercano a la carrocería.",
            "Conecta un extremo del cable al borne positivo de la batería descargada (1).",
            "Conecta el otro extremo al borne positivo de la batería de refuerzo (2).",
            "Conecta un extremo del cable negativo al terminal negativo de la batería de refuerzo (3).",
            "Conecta el otro extremo del cable negativo a un punto metálico sólido y alejado de la batería, como el soporte de elevación del motor (4).",
            "Retira los cables en orden inverso una vez arrancado el motor."
        ),
        warning = "No conectes el cable negativo al terminal negativo de la batería descargada: puede sobrecalentarse o agrietarse y liberar ácido. Nunca empujes ni remolques el vehículo para arrancarlo.",
        keywords = "cables pasar corriente iniciar",
    ),
    Guide(
        "no_arranca", R.drawable.guia_llave, "Si el motor no arranca", "Emergencia",
        "Comprobaciones iniciales del manual. (Manual p. 7-5)",
        listOf(
            "Comprueba primero el nivel de combustible y si la batería está descargada.",
            "Si el motor no gira o lo hace despacio: revisa que las conexiones de la batería estén limpias y bien sujetas.",
            "Enciende la luz interior: si se apaga al intentar arrancar, la batería está descargada.",
            "Comprueba que las conexiones de arranque estén bien sujetas.",
            "Si el motor gira normalmente pero no arranca: revisa el nivel de combustible, los conectores de bobinas y bujías, y la manguera de combustible.",
            "Si persiste, llama a un taller profesional."
        ),
        warning = "No empujes, no tires ni remolques el vehículo para arrancarlo: puede dañar el convertidor catalítico y provocar un incendio.",
        keywords = "prende prender enciende encender carro",
    ),
    Guide(
        "temperatura", R.drawable.guia_termometro, "Si el motor se sobrecalienta", "Emergencia",
        "Procedimiento del manual ante una señal de sobrecalentamiento. (Manual p. 7-8)",
        listOf(
            "Sal de la carretera y detén el vehículo en cuanto sea seguro.",
            "Coloca la palanca en P (automática/IVT/DCT) o en punto muerto (manual) y acciona el freno de estacionamiento.",
            "Si el aire acondicionado está encendido, apágalo.",
            "Si hay pérdida de refrigerante o sale vapor del capó, apaga el motor y no abras el capó hasta que cese el vapor.",
            "Si no hay fugas ni humo, deja el motor en marcha y comprueba que el ventilador funciona. Si no funciona, apaga el motor.",
            "Revisa la correa de la bomba de agua y busca fugas en radiador, mangueras y debajo del vehículo.",
            "Si la correa está rota o hay fuga de refrigerante, detén el motor y llama al servicio autorizado.",
            "Espera a que la temperatura baje. Si falta refrigerante, añádelo lentamente al depósito hasta la marca de mitad.",
            "Si el sobrecalentamiento vuelve a aparecer, llama a un centro de servicio autorizado."
        ),
        warning = "No extraigas el tapón del radiador con el motor caliente: el refrigerante podría salir disparado y causar quemaduras graves. Mantén pelo, manos y ropa lejos del ventilador y las correas.",
        keywords = "temperatura caliente calienta recalienta recalentado hierve humo",
    ),
    Guide(
        "conectividad", R.drawable.guia_telefono, "Bluetooth, Android Auto y CarPlay", "Conectividad",
        "Emparejamiento inicial del teléfono. El manual remite al manual específico del sistema de infoentretenimiento.",
        listOf(
            "Activa el Bluetooth del teléfono y mantén la pantalla desbloqueada.",
            "En el vehículo, entra al menú de ajustes del sistema de infoentretenimiento.",
            "Selecciona «Agregar dispositivo» y elige tu teléfono en la lista.",
            "Confirma el código PIN en ambos dispositivos y acepta los permisos solicitados.",
            "Para Android Auto o CarPlay, conecta el cable USB al puerto designado y acepta los permisos en el teléfono.",
            "Prueba una llamada y una pista de audio antes de conducir."
        ),
        keywords = "celular música",
    ),
    Guide(
        "kit", R.drawable.guia_kit, "Qué llevar siempre en el carro", "Emergencia",
        "Kit básico recomendado para cualquier conductor.",
        listOf(
            "Triángulos de señalización y chaleco reflectivo.",
            "Extintor vigente y linterna con baterías.",
            "Gato hidráulico, llave de tuercas y rueda de repuesto inflada.",
            "Cables de arranque de 12 V y guantes de trabajo.",
            "Copia de los documentos del vehículo y del seguro.",
            "Agua potable, paños y un cargador de celular."
        ),
        keywords = "herramientas viaje",
    ),
)
