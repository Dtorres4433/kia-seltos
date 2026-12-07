package com.david.seltos.data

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

data class WarningLight(
    val id: String,
    val glyph: String,
    val title: String,
    val severity: Severity,
    val description: String,
    val actions: List<String>,
)

val warningLights = listOf(
    WarningLight(
        "presion_aceite", "🛢️", "Presión de aceite de motor", Severity.CRITICO,
        "Se enciende cuando la presión de aceite es baja. Si el motor está en marcha, detente de inmediato. Conducir así puede provocar fallos en el motor. (Manual p. 4-75)",
        listOf(
            "Conduzca con cuidado hasta el lugar seguro más cercano y detenga el vehículo.",
            "Apague el motor y compruebe el nivel de aceite.",
            "Si el nivel está bajo, añada aceite según sea necesario.",
            "Si el testigo permanece encendido o no dispone de aceite, lleve el vehículo a un taller lo antes posible."
        )
    ),
    WarningLight(
        "frenos", "🛑", "Líquido de frenos / freno de estacionamiento", Severity.CRITICO,
        "Se enciende al accionar el freno de estacionamiento. Si permanece encendido con el freno liberado, indica nivel bajo de líquido de frenos. (Manual p. 4-71)",
        listOf(
            "Conduzca con cuidado hasta el lugar seguro más cercano y detenga el vehículo.",
            "Con el motor parado, compruebe el nivel de líquido de frenos y añada si es necesario.",
            "Revise los componentes de los frenos para detectar fugas.",
            "Si hay fuga en el sistema, el testigo permanece encendido o los frenos no funcionan correctamente, no conduzca: haga remolcar el vehículo a un taller."
        )
    ),
    WarningLight(
        "bateria", "🔋", "Sistema de carga", Severity.PRECAUCION,
        "Indica un problema con el alternador o con el sistema de carga eléctrica. (Manual p. 4-74)",
        listOf(
            "Conduzca con cuidado hasta el lugar seguro más cercano y detenga el vehículo.",
            "Apague el motor y compruebe si la correa de accionamiento del alternador está floja o rota.",
            "Acuda a un taller profesional para que inspeccionen el sistema."
        )
    ),
    WarningLight(
        "mil", "⚙️", "Testigo indicador de avería (MIL)", Severity.PRECAUCION,
        "Se enciende si hay una avería en el sistema de control de emisiones, el motor o el tren de potencia. (Manual p. 4-74)",
        listOf(
            "Conducir con el MIL encendido puede dañar los sistemas de control de emisiones y afectar la conducción y el consumo.",
            "Si parpadea en un motor diésel, puede haber pérdida de potencia y mala combustión.",
            "Lleve el vehículo a un taller profesional para su inspección."
        )
    ),
    WarningLight(
        "airbag", "🛡️", "Airbag / SRS", Severity.CRITICO,
        "Se ilumina unos 6 segundos al poner el contacto y se apaga. Si permanece encendido o se enciende en marcha, existe un problema con el SRS. (Manual p. 4-71)",
        listOf(
            "No manipule los conectores ni el sistema por su cuenta.",
            "Lleve el vehículo a un taller profesional para que lo inspeccionen."
        )
    ),
    WarningLight(
        "abs", "🛞", "Sistema de frenos antibloqueo (ABS)", Severity.PRECAUCION,
        "Indica un problema con el ABS. El frenado normal sigue funcionando, pero sin la ayuda antibloqueo. (Manual p. 4-73)",
        listOf(
            "Aumente la distancia de frenado y evite frenadas bruscas.",
            "Lleve el vehículo a un taller profesional para su revisión."
        )
    ),
    WarningLight(
        "mdps", "🧭", "Dirección asistida (MDPS)", Severity.PRECAUCION,
        "Indica un problema con la dirección asistida accionada por motor. (Manual p. 4-73)",
        listOf(
            "Tenga cuidado: el volante puede sentirse más pesado.",
            "Lleve el vehículo a un taller profesional para su revisión."
        )
    ),
    WarningLight(
        "epb", "🅿️", "Freno de estacionamiento electrónico (EPB)", Severity.PRECAUCION,
        "Si está equipado: indica un problema con el EPB. También puede aparecer cuando el ESC no funciona correctamente, sin que sea una avería del EPB. (Manual p. 4-73)",
        listOf(
            "Compruebe el mensaje en la pantalla LCD para conocer el detalle.",
            "Si persiste, acuda a un taller profesional."
        )
    ),
    WarningLight(
        "tpms", "⭕", "Presión baja de los neumáticos (TPMS)", Severity.PRECAUCION,
        "Si está equipado: uno o más neumáticos están bastante por debajo de la presión correcta. La ubicación se muestra en la pantalla LCD. (Manual p. 4-76)",
        listOf(
            "Detente y revise la presión de los neumáticos indicados.",
            "Infla a la presión recomendada que figura en la etiqueta del vehículo.",
            "Si el testigo permanece encendido tras parpadear unos 60 segundos, o sigue parpadeando cada 3 segundos, hay un problema con el TPMS: acuda a un taller."
        )
    ),
    WarningLight(
        "fca", "🚗", "Seguridad frontal (FCA)", Severity.PRECAUCION,
        "Si está equipado. Amarillo: asistencia de prevención de colisión frontal desactivada o con mal funcionamiento. Rojo intermitente: la asistencia está actuando. (Manual p. 4-79)",
        listOf(
            "Compruebe que el sistema no esté desactivado.",
            "Si el testigo amarillo permanece, lleve el vehículo a un taller profesional."
        )
    ),
    WarningLight(
        "gpf", "♨️", "Sistema de escape (GPF)", Severity.PRECAUCION,
        "Si está equipado en motores de gasolina: problema con el filtro de partículas de gasolina. (Manual p. 4-78)",
        listOf(
            "Puede apagarse conduciendo más de 30 minutos a 80 km/h o más, con tercera marcha o superior y entre 1.500 y 4.000 rpm, si las condiciones de seguridad lo permiten.",
            "Si el testigo sigue parpadeando después del procedimiento, solicite revisión del GPF en un taller.",
            "Conducir mucho tiempo con el testigo parpadeando puede dañar el GPF y empeorar el consumo."
        )
    ),
    WarningLight(
        "faros_led", "💡", "Faros LED", Severity.PRECAUCION,
        "Se ilumina unos 3 segundos al poner el contacto y se apaga. Si permanece encendido o parpadea, hay un problema con los faros LED o una pieza relacionada. (Manual p. 4-79)",
        listOf(
            "Revise que los faros funcionen correctamente.",
            "Acuda a un taller profesional para su revisión."
        )
    ),
    WarningLight(
        "maestro", "⚠️", "Testigo de advertencia maestro", Severity.INFORMACION,
        "Informa de una avería del faro LED o de una luz. Consulte el mensaje en la pantalla LCD para conocer el detalle. (Manual p. 4-77)",
        listOf(
            "Lea el mensaje de la pantalla LCD.",
            "El testigo se apaga cuando se resuelve la situación de advertencia."
        )
    ),
    WarningLight(
        "combustible_bajo", "⛽", "Nivel bajo de combustible", Severity.INFORMACION,
        "El depósito de combustible está casi vacío. (Manual p. 4-76)",
        listOf(
            "Reposte lo antes posible.",
            "Conducir con el nivel por debajo de «E» puede provocar un fallo del motor y dañar el convertidor catalítico."
        )
    ),
    WarningLight(
        "cinturon", "🔗", "Cinturón de seguridad", Severity.INFORMACION,
        "Informa al conductor de que el cinturón de seguridad no está abrochado. (Manual p. 4-71)",
        listOf("Abroche el cinturón del conductor y de los pasajeros.")
    ),
    WarningLight(
        "esc", "🌀", "Control electrónico de estabilidad (ESC)", Severity.INFORMACION,
        "Se ilumina unos 3 segundos al poner el contacto. Parpadea cuando el ESC está funcionando. (Manual p. 4-78)",
        listOf(
            "Si permanece encendido, hay un problema con el sistema: acuda a un taller.",
            "El testigo ESC OFF se enciende al desactivar el sistema con el botón correspondiente."
        )
    ),
    WarningLight(
        "inmovilizador", "🔑", "Inmovilizador / llave inteligente", Severity.INFORMACION,
        "Con llave inteligente: se enciende 30 segundos al detectar la llave en el vehículo. Parpadea si la llave no está dentro o si la pila de la llave está descargada. (Manual p. 4-79)",
        listOf(
            "Si la pila de la llave está descargada, puede arrancar pulsando el botón ENGINE START/STOP con la llave inteligente.",
            "Si el testigo parpadea por un problema del inmovilizador, acuda a un taller."
        )
    ),
    WarningLight(
        "intermitentes", "➡️", "Intermitentes", Severity.INFORMACION,
        "Parpadean al accionar los intermitentes. (Manual p. 4-80)",
        listOf(
            "Si el testigo no parpadea, permanece encendido o parpadea más rápido de lo normal, hay una fallo en el sistema: acuda a un taller."
        )
    ),
    WarningLight(
        "lka", "🛣️", "Asistencia de mantenimiento de carril (LKA)", Severity.INFORMACION,
        "Si está equipado. Verde: la asistencia está funcionando. Gris: no se cumplen las condiciones. Amarillo: avería de la asistencia. (Manual p. 4-82)",
        listOf(
            "Si el testigo amarillo permanece encendido, lleve el vehículo a un taller profesional."
        )
    ),
    WarningLight(
        "velocidad", "🔢", "Exceso de velocidad", Severity.INFORMACION,
        "Si está equipado: parpadea si se conduce a más de 120 km/h. La señal acústica suena unos 5 segundos. (Manual p. 4-83)",
        listOf("Reduzca la velocidad.")
    ),
)

data class MaintenanceTask(
    val id: String,
    val title: String,
    val intervalKm: Int,
    val intervalMonths: Int,
    val detail: String,
)

/**
 * Calendario normal de mantenimiento (manual p. 8-11 a 8-16) para Smartstream G1.5 de gasolina
 * en América Central y del Sur, excepto México y Brasil.
 * I = inspeccionar; R = reemplazar.
 */
val maintenanceTasks = listOf(
    MaintenanceTask(
        "aceite", "Cambiar aceite y filtro (R)", 10000, 12,
        "R cada 10.000 km o 12 meses, lo que ocurra primero. Use la especificación de aceite recomendada y no añada aditivos. En condiciones de uso adversas (A-L, p. 8-16) el manual indica cada 5.000 km o 6 meses. Manual p. 8-11."
    ),
    MaintenanceTask(
        "filtro_cabina", "Cambiar filtro del climatizador (R)", 15000, 12,
        "R en cada intervalo del calendario: cada 15.000 km o 12 meses. Manual p. 8-14."
    ),
    MaintenanceTask(
        "refrigerante", "Cambiar refrigerante del motor (R)", 30000, 24,
        "Primero cambiar a los 180.000 km o 120 meses; después cada 30.000 km o 24 meses. Al rellenar use solo agua desionizada o blanda, nunca agua dura. Manual p. 8-11."
    ),
    MaintenanceTask(
        "frenos", "Revisar pastillas y discos de freno (I)", 30000, 24,
        "I cada 30.000 km o 24 meses. Revise también los conductos, mangueras y conexiones de freno. Manual p. 8-14."
    ),
    MaintenanceTask(
        "liquido_frenos", "Cambiar líquido de embrague/frenos (R)", 45000, 36,
        "I, I, R, I, I, R...: reemplazar cada 45.000 km o 36 meses. Manual p. 8-15."
    ),
    MaintenanceTask(
        "filtro_aire", "Cambiar filtro del depurador de aire (R)", 45000, 36,
        "I, I, R, I, I, R...: reemplazar cada 45.000 km o 36 meses para mercados distintos de China, India y Oriente Medio. Manual p. 8-14."
    ),
    MaintenanceTask(
        "correas", "Revisar correas de transmisión (I)", 30000, 24,
        "I cada 30.000 km o 24 meses. Ajustar alternador, bomba de agua y aire acondicionado; revisar tensor, piñón loco y polea del alternador. Manual p. 8-11."
    ),
    MaintenanceTask(
        "refrigeracion", "Revisar sistema de refrigeración (I)", 15000, 12,
        "I en cada intervalo: cada 15.000 km o 12 meses. Manual p. 8-14."
    ),
    MaintenanceTask(
        "neumaticos", "Revisar neumáticos: presión y desgaste (I)", 15000, 12,
        "I en cada intervalo: cada 15.000 km o 12 meses. Revise también la presión con más frecuencia, en frío, según la etiqueta del vehículo. Manual p. 8-15."
    ),
    MaintenanceTask(
        "bateria", "Revisar estado de la batería de 12 V (I)", 30000, 24,
        "I cada 30.000 km o 24 meses (excepto Oriente Medio). Manual p. 8-15."
    ),
    MaintenanceTask(
        "direccion_suspension", "Revisar dirección y rótulas (I)", 15000, 12,
        "I en cada intervalo: cremallera, conexiones y fundas de dirección, y rótulas de suspensión. Manual p. 8-15."
    ),
    MaintenanceTask(
        "escape", "Revisar sistema de escape (I)", 30000, 24,
        "I cada 30.000 km o 24 meses. Manual p. 8-14."
    ),
    MaintenanceTask(
        "combustible", "Revisar conductos de combustible (I)", 60000, 48,
        "I a los 60.000 km/48 meses y a los 120.000 km/96 meses. El filtro de combustible de gasolina normalmente no requiere mantenimiento, pero se recomienda revisarlo por calidad del combustible. Manual p. 8-13 y 8-15.",
    ),
    MaintenanceTask(
        "filtro_combustible", "Cambiar filtro del depósito de combustible (R)", 60000, 48,
        "I a los 30.000/90.000 km y R a los 60.000/120.000 km para mercados distintos de China. Manual p. 8-13.",
    ),
    MaintenanceTask(
        "bujias", "Cambiar bujías (R)", 150000, 0,
        "Bujías para gasolina sin plomo: cada 150.000 km. Con gasolina con plomo: cada 30.000 km. Manual p. 8-13."
    ),
)

fun taskLabel(id: String): String =
    maintenanceTasks.firstOrNull { it.id == id }?.title ?: "Otro servicio"

data class Guide(
    val id: String,
    val glyph: String,
    val title: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val warning: String? = null,
)

val guides = listOf(
    Guide(
        "niveles", "🔧", "Revisar los niveles básicos", "Mantenimiento",
        "Chequeo rápido con el vehículo nivelado. El manual recomienda comprobar periódicamente el nivel de aceite. (Manual p. 8-11 y 8-19)",
        listOf(
            "Estacione en una superficie plana y active el freno de estacionamiento.",
            "Aceite: retire la varilla, límpiela, vuelva a insertarla y verifique que el nivel esté entre las marcas.",
            "Refrigerante: mire el depósito sin abrir el tapón del radiador con el motor caliente.",
            "Líquido de frenos y embrague: compruebe que esté entre MIN y MAX.",
            "Limpiaparabrisas: rellene el depósito si está bajo.",
            "Cierre bien todos los tapones y anote cualquier consumo anormal."
        )
    ),
    Guide(
        "llantas", "⭕", "Presión correcta de los neumáticos", "Mantenimiento",
        "El TPMS (si está equipado) muestra la presión en la pantalla LCD. (Manual p. 7-10 y 8-42)",
        listOf(
            "Mida la presión con los neumáticos fríos.",
            "Use el valor recomendado indicado en la etiqueta del vehículo.",
            "La presión se visualiza en la pantalla LCD 1 o 2 minutos después de empezar a conducir.",
            "Si aparece el mensaje «Conduzca para que se muestren», circule y vuelva a comprobarla.",
            "Revise también el desgaste de la banda de rodadura."
        )
    ),
    Guide(
        "cambiar_llanta", "🛞", "Cambiar un neumático pinchado", "Emergencia",
        "Procedimiento básico para colocar la rueda de repuesto de forma segura.",
        listOf(
            "Salga de la calzada y detenga el vehículo en un lugar plano; encienda las luces de emergencia.",
            "Coloque los triángulos señalizadores y use el chaleco reflectivo.",
            "Active el freno de estacionamiento.",
            "Afloje apenas las tuercas con la rueda apoyada en el suelo.",
            "Coloque el gato en el punto de levante indicado en el manual y eleve el vehículo.",
            "Retire las tuercas, saque la rueda pinchada y coloque la de repuesto.",
            "Apriete las tuercas en forma cruzada, sin exceder la fuerza de la llave.",
            "Baje el vehículo, ajuste las tuercas y revise la presión de la rueda colocada.",
            "Conduzca a baja velocidad hasta un taller para reparar la rueda pinchada."
        ),
        warning = "Respete el límite de velocidad grabado en la rueda de repuesto."
    ),
    Guide(
        "bateria", "🔋", "Arranque con pinzas de puente", "Emergencia",
        "Procedimiento del manual para arrancar con la batería descargada. (Manual p. 7-6)",
        listOf(
            "Compruebe que la batería de refuerzo sea de 12 V y que su terminal negativo esté conectado a masa. Si está en otro vehículo, no permita que los dos vehículos se toquen.",
            "Apague todas las cargas eléctricas innecesarias.",
            "Abra el capó y extraiga la cubierta de servicio y la tapa de la caja de fusibles del lado del pasajero delantero.",
            "Retire el tapón del terminal positivo dentro de la caja de fusibles y el tapón del terminal negativo cercano a la carrocería.",
            "Conecte un extremo del cable al borne positivo de la batería descargada (1).",
            "Conecte el otro extremo al borne positivo de la batería de refuerzo (2).",
            "Conecte un extremo del cable negativo al terminal negativo de la batería de refuerzo (3).",
            "Conecte el otro extremo del cable negativo a un punto metálico sólido y alejado de la batería, como el soporte de elevación del motor (4).",
            "Retire los cables en orden inverso una vez arrancado el motor."
        ),
        warning = "No conecte el cable negativo al terminal negativo de la batería descargada: puede sobrecalentarse o agrietarse y liberar ácido. Nunca empuje ni remolque el vehículo para arrancarlo."
    ),
    Guide(
        "no_arranca", "🔑", "Si el motor no arranca", "Emergencia",
        "Comprobaciones iniciales del manual. (Manual p. 7-5)",
        listOf(
            "Compruebe primero el nivel de combustible y si la batería está descargada.",
            "Si el motor no gira o lo hace despacio: revise que las conexiones de la batería estén limpias y bien sujetas.",
            "Encienda la luz interior: si se apaga al intentar arrancar, la batería está descargada.",
            "Compruebe que las conexiones de arranque estén bien sujetas.",
            "Si el motor gira normalmente pero no arranca: revise el nivel de combustible, los conectores de bobinas y bujías, y la manguera de combustible.",
            "Si persiste, llame a un taller profesional."
        ),
        warning = "No empuje, no tire ni remolque el vehículo para arrancarlo: puede dañar el convertidor catalítico y provocar un incendio."
    ),
    Guide(
        "temperatura", "🌡️", "Si el motor se sobrecalienta", "Emergencia",
        "Procedimiento del manual ante una señal de sobrecalentamiento. (Manual p. 7-8)",
        listOf(
            "Salga de la carretera y detenga el vehículo en cuanto sea seguro.",
            "Coloque la palanca en P (automática/IVT/DCT) o en punto muerto (manual) y accione el freno de estacionamiento.",
            "Si el aire acondicionado está encendido, apáguelo.",
            "Si hay pérdida de refrigerante o sale vapor del capó, pare el motor y no abra el capó hasta que cese el vapor.",
            "Si no hay fugas ni humo, deje el motor en marcha y compruebe que el ventilador funciona. Si no funciona, apague el motor.",
            "Revise la correa de la bomba de agua y busque fugas en radiador, mangueras y debajo del vehículo.",
            "Si la correa está rota o hay fuga de refrigerante, detenga el motor y llame al servicio autorizado.",
            "Espere a que la temperatura baje. Si falta refrigerante, añádalo lentamente al depósito hasta la marca de mitad.",
            "Si el sobrecalentamiento vuelve a aparecer, llame a un centro de servicio autorizado."
        ),
        warning = "No extraiga el tapón del radiador con el motor caliente: el refrigerante podría salir disparado y causar quemaduras graves. Mantenga pelo, manos y ropa lejos del ventilador y las correas."
    ),
    Guide(
        "conectividad", "📱", "Bluetooth, Android Auto y CarPlay", "Conectividad",
        "Emparejamiento inicial del teléfono. El manual remite al manual específico del sistema de infoentretenimiento.",
        listOf(
            "Active el Bluetooth del teléfono y mantenga la pantalla desbloqueada.",
            "En el vehículo, entre al menú de ajustes del sistema de infoentretenimiento.",
            "Seleccione «Agregar dispositivo» y elija su teléfono en la lista.",
            "Confirme el código PIN en ambos dispositivos y acepte los permisos solicitados.",
            "Para Android Auto o CarPlay, conecte el cable USB al puerto designado y acepte los permisos en el teléfono.",
            "Pruebe una llamada y una pista de audio antes de conducir."
        )
    ),
    Guide(
        "kit", "🧰", "Qué llevar siempre en el carro", "Emergencia",
        "Kit básico recomendado para cualquier conductor.",
        listOf(
            "Triángulos de señalización y chaleco reflectivo.",
            "Extintor vigente y linterna con baterías.",
            "Gato hidráulico, llave de tuercas y rueda de repuesto inflada.",
            "Cables de arranque de 12 V y guantes de trabajo.",
            "Copia de los documentos del vehículo y del seguro.",
            "Agua potable, paños y un cargador de celular."
        )
    ),
)
