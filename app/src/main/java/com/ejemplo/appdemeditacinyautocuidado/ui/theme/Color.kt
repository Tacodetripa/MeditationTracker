// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.theme

import androidx.compose.ui.graphics.Color
// Importamos el tipo de sesión de nuestra base de datos
import com.ejemplo.appdemeditacinyautocuidado.data.database.SessionType

// Colores primarios (tonos violeta/lavanda)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Colores para tipos de sesiones (importante para gráficos)
val MeditationColor = Color(0xFF9C27B0) // Violeta profundo
val BreathingColor = Color(0xFF2196F3)  // Azul cielo
val YogaColor = Color(0xFF4CAF50)       // Verde naturaleza
val JournalingColor = Color(0xFFFF9800) // Naranja cálido
val GratitudeColor = Color(0xFFE91E63)  // Rosa suave

// Colores para estados de ánimo (usados en indicadores)
val MoodVeryBad = Color(0xFFD32F2F)   // Rojo
val MoodBad = Color(0xFFFF6F00)       // Naranja oscuro
val MoodNeutral = Color(0xFFFFC107)    // Amarillo
val MoodGood = Color(0xFF689F38)      // Verde claro
val MoodExcellent = Color(0xFF388E3C) // Verde brillante

// Función helper para obtener color por tipo de sesión
fun getColorForSessionType(type: SessionType): Color {
    return when(type) {
        SessionType.MEDITATION -> MeditationColor
        SessionType.BREATHING -> BreathingColor
        SessionType.YOGA -> YogaColor
        SessionType.JOURNALING -> JournalingColor
        SessionType.GRATITUDE -> GratitudeColor
    }
}

// Función para obtener color por mood
fun getColorForMood(mood: Int): Color {
    return when(mood) {
        1 -> MoodVeryBad
        2 -> MoodBad
        3 -> MoodNeutral
        4 -> MoodGood
        5 -> MoodExcellent
        else -> MoodNeutral
    }
}