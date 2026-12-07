# Seltos · Mi carro

Aplicación **Android nativa** (Kotlin + Jetpack Compose) para un dueño primerizo de un Kia Seltos.
Toda la información vive en el dispositivo: funciona sin conexión.

## Qué resuelve

| Pantalla | Problema del dueño primerizo |
|---|---|
| **Testigos** | Ve una luz en el tablero y no sabe qué significa ni qué hacer. Buscador por síntoma, filtro por gravedad y pasos concretos. |
| **Mantenimiento** | No recuerda cuándo toca el cambio de aceite, la rotación de llantas, los frenos, etc. Ingresa su kilómetro actual y ve el estado de cada intervalo. |
| **Registros** | Pierde facturas y no recuerda qué se hizo ni cuándo. Guarda fecha, km, tipo de servicio, costo y notas. |
| **Guías** | No sabe revisar niveles, inflar llantas, cambiar una llanta, hacer un puente de batería o emparejar Bluetooth. Procedimientos paso a paso. |

## Estado del MVP

- Kotlin + Jetpack Compose (Material 3).
- AGP 9 con Kotlin integrado; sin plugins de Kotlin Android.
- Datos tomados del manual del propietario `SP2I_2025_es_ES.pdf` (Kia Seltos 2025, español) para **Smartstream G1.5 de gasolina**, mercado **América Central y del Sur excepto México y Brasil**. Incluye referencias a las páginas impresas del manual.
- Persistencia en `SharedPreferences` + `kotlinx.serialization` (sin base de datos ni backend).
- Idioma: español neutro de Latinoamérica. Unidades en kilómetros y formato de fecha `dd/MM/yyyy`.

## Compilar

Requiere JDK 17 o superior y Android SDK con **API 37** y **Build Tools 36.0.0**.

```powershell
.\gradlew assembleDebug
```

El APK queda en `app\build\outputs\apk\debug\app-debug.apk`.
Para instalar en un dispositivo conectado:

```powershell
.\gradlew installDebug
```

También puedes abrir la carpeta en Android Studio y ejecutar la configuración `app`.

## Agregar la información real del vehículo

1. Edita `app/src/main/java/com/david/seltos/data/Content.kt`.
2. Las listas `warningLights`, `maintenanceTasks` y `guides` ya están tomadas del manual incluido en la raíz (`SP2I_2025_es_ES.pdf`). Cada entrada indica la página impresa de origen.
3. Si cambias de motorización o de mercado, revisa sobre todo el aceite (p. 8-11): para G1.5 gasolina en LatAm salvo México/Brasil es **10.000 km o 12 meses**; en México es 10.000 km/6 meses y en otros mercados puede ser 15.000 km/12 meses.
4. El PDF no se usa en tiempo de ejecución: la app funciona sin él y sin internet.

## Alcance futuro (no incluido)

- Consumo de combustible y autonomía.
- Recordatorios de documentos (seguro, revisión técnica) y garantía.
- Lectura de códigos OBD-II por Bluetooth.
- Respaldo y exportación del historial.

## Aviso

Esta app entrega información **de referencia** y no reemplaza el manual del propietario ni el criterio de un técnico certificado. Ante un testigo rojo, ruidos anormales o pérdida de líquidos, detén el vehículo y busca asistencia.
