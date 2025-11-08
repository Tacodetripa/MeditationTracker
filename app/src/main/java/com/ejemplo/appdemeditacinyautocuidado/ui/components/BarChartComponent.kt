// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
// Importa la clase de tu paquete 'data'
import com.ejemplo.appdemeditacinyautocuidado.data.database.DailyMinutes
import java.text.SimpleDateFormat
import java.util.*

/**
 * Componente que muestra un gráfico de barras dentro de una tarjeta
 */
@Composable
fun BarChartCard(
    data: List<DailyMinutes>,
    modifier: Modifier = Modifier
) {
    // 1. Manejar estado sin datos
    if (data.isEmpty()) {
        EmptyChartMessage("No hay datos para mostrar en el gráfico de barras")
        return
    }

    // 2. Completar días faltantes con 0 minutos
    val completeData = fillMissingDays(data, 7)

    // 3. Dibujar la tarjeta
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "📊 Progreso Semanal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Minutos diarios de práctica",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 4. El Gráfico
            BarChart(
                data = completeData,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        }
    }
}

/**
 * El componente Canvas que dibuja el gráfico de barras
 */
@Composable
private fun BarChart(
    data: List<DailyMinutes>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier.padding(16.dp)) {
        // Configuración del gráfico
        val canvasWidth = size.width
        val canvasHeight = size.height
        val labelSpace = 60f // Espacio para etiquetas (eje X)
        val chartHeight = canvasHeight - labelSpace

        // Encontrar el valor máximo para escalar
        val maxValue = data.maxOfOrNull { it.totalMinutes }?.toFloat() ?: 1f
        val safeMaxValue = if (maxValue > 0) maxValue else 1f // Evitar división por cero

        // Calcular dimensiones de las barras
        val barCount = data.size
        val totalBarSpacing = canvasWidth * 0.2f // 20% del ancho para espacios
        val spaceBetweenBars = totalBarSpacing / (barCount + 1)
        val barWidth = (canvasWidth - totalBarSpacing) / barCount

        // Dibujar líneas de cuadrícula (guías horizontales)
        val gridLines = 5
        for (i in 0..gridLines) {
            val y = (chartHeight / gridLines) * i

            // Línea gris
            drawLine(
                color = Color.Gray.copy(alpha = 0.2f),
                start = Offset(0f, y),
                end = Offset(canvasWidth, y),
                strokeWidth = 1f
            )

            // Etiqueta de valor (ej: 60, 45, 30, 15, 0)
            val value = (safeMaxValue * (gridLines - i) / gridLines).toInt()
            drawContext.canvas.nativeCanvas.apply {
                val paint = Paint().apply {
                    color = Color.Gray.toArgb()
                    textSize = 28f
                    textAlign = Paint.Align.LEFT
                }
                drawText(
                    "$value",
                    10f,
                    y + 10f,
                    paint
                )
            }
        }

        // Dibujar las barras
        data.forEachIndexed { index, dailyMinutes ->
            val x = spaceBetweenBars + (index * (barWidth + spaceBetweenBars))

            // Calcular altura de la barra
            val barHeight = if (safeMaxValue > 0) {
                (dailyMinutes.totalMinutes.toFloat() / safeMaxValue) * chartHeight * 0.9f
            } else {
                0f
            }

            val barY = chartHeight - barHeight

            // Color (primario si > 0, gris si es 0)
            val barColor = if (dailyMinutes.totalMinutes > 0) {
                primaryColor
            } else {
                Color.Gray.copy(alpha = 0.3f)
            }

            // Dibujar la barra con esquinas redondeadas
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, barY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Dibujar el valor encima de la barra (si hay valor)
            if (dailyMinutes.totalMinutes > 0) {
                drawContext.canvas.nativeCanvas.apply {
                    val paint = Paint().apply {
                        color = primaryColor.toArgb()
                        textSize = 32f
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }

                    drawText(
                        "${dailyMinutes.totalMinutes}",
                        x + (barWidth / 2),
                        barY - 10f, // Un poco encima de la barra
                        paint
                    )
                }
            }

            // Etiqueta del día (eje X)
            val dayLabel = getDayLabel(dailyMinutes.date)
            drawContext.canvas.nativeCanvas.apply {
                val paint = Paint().apply {
                    color = Color.DarkGray.toArgb()
                    textSize = 32f
                    textAlign = Paint.Align.CENTER
                }

                drawText(
                    dayLabel,
                    x + (barWidth / 2),
                    canvasHeight - 10f, // Abajo del todo
                    paint
                )
            }
        }
    }
}

/**
 * Llenar días faltantes con 0 minutos
 * Asegura que siempre mostremos 7 días completos
 */
private fun fillMissingDays(data: List<DailyMinutes>, days: Int): List<DailyMinutes> {
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis

    // Crear un mapa de los datos existentes
    val dataMap = data.associateBy {
        normalizeDate(it.date)
    }

    val result = mutableListOf<DailyMinutes>()

    // Generar lista completa de días (de -6 días hasta hoy)
    for (i in (days - 1) downTo 0) {
        calendar.timeInMillis = today
        calendar.add(Calendar.DAY_OF_YEAR, -i)
        val normalizedDate = normalizeDate(calendar.timeInMillis)

        // Si existe dato para ese día, usarlo; si no, crear uno con 0
        result.add(
            dataMap[normalizedDate] ?: DailyMinutes(
                date = normalizedDate,
                totalMinutes = 0
            )
        )
    }

    return result
}

/**
 * Normalizar fecha al inicio del día (00:00:00)
 */
private fun normalizeDate(timestamp: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

/**
 * Obtener etiqueta del día (Lun, Mar, Mié, etc.)
 */
private fun getDayLabel(timestamp: Long): String {
    val sdf = SimpleDateFormat("EEE", Locale.getDefault()) // Formato de 3 letras para día
    return sdf.format(Date(timestamp)).take(3)
}

/**
 * Mensaje para cuando el gráfico está vacío (reutilizado de PieChart)
 */
@Composable
private fun EmptyChartMessage(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}