// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
// Importa las clases de tu paquete 'data'
import com.ejemplo.appdemeditacinyautocuidado.data.database.SessionType
import com.ejemplo.appdemeditacinyautocuidado.data.database.TypeDuration
// Importa las funciones de tu paquete 'theme'
import com.ejemplo.appdemeditacinyautocuidado.ui.theme.getColorForSessionType
import kotlin.math.cos
import kotlin.math.sin

/**
 * Componente que muestra un gráfico de pastel dentro de una tarjeta
 */
@Composable
fun PieChartCard(
    data: List<TypeDuration>,
    modifier: Modifier = Modifier
) {
    // 1. Manejar estado sin datos
    if (data.isEmpty()) {
        EmptyChartMessage("No hay datos suficientes para mostrar el gráfico")
        return
    }

    // 2. Calcular el total
    val total = data.sumOf { it.total }

    // 3. Manejar estado con datos pero total es 0
    if (total == 0) {
        EmptyChartMessage("Aún no has registrado sesiones")
        return
    }

    // 4. Dibujar la tarjeta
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
                text = "📈 Distribución de Actividades",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Últimos 30 días",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 5. El Gráfico
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                PieChart(
                    data = data,
                    total = total,
                    modifier = Modifier.size(220.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. La Leyenda
            Legend(data = data, total = total)
        }
    }
}

/**
 * El componente Canvas que dibuja el gráfico de pastel
 */
@Composable
private fun PieChart(
    data: List<TypeDuration>,
    total: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Empezamos a dibujar desde arriba (-90 grados)
        var startAngle = -90f

        data.forEach { item ->
            // Calcular el ángulo de este segmento
            val sweepAngle = (item.total.toFloat() / total.toFloat()) * 360f
            val color = getColorForSessionType(item.type)

            // Dibujar el segmento de color
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true, // Forma de pastel, no de dona
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // Dibujar un borde blanco entre segmentos
            drawArc(
                color = Color.White,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 2f) // Estilo de línea
            )

            // Dibujar el porcentaje (solo si el segmento es > 20 grados)
            if (sweepAngle > 20f) {
                // Calcular la posición del texto (trigonometría)
                val angle = Math.toRadians((startAngle + sweepAngle / 2).toDouble())
                val textRadius = radius * 0.7f // 70% del radio
                val textX = center.x + (textRadius * cos(angle)).toFloat()
                val textY = center.y + (textRadius * sin(angle)).toFloat()

                val percentage = ((item.total.toFloat() / total.toFloat()) * 100).toInt()

                // Usar el canvas nativo para dibujar texto centrado
                drawContext.canvas.nativeCanvas.apply {
                    val paint = Paint().apply {
                        this.color = Color.White.toArgb()
                        textSize = 32f // Tamaño del texto
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }

                    drawText(
                        "$percentage%",
                        textX,
                        textY + 12f, // Ajuste vertical
                        paint
                    )
                }
            }

            // Mover el ángulo de inicio para el siguiente segmento
            startAngle += sweepAngle
        }
    }
}

/**
 * La leyenda que va debajo del gráfico
 */
@Composable
private fun Legend(
    data: List<TypeDuration>,
    total: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        data.forEach { item ->
            val percentage = ((item.total.toFloat() / total.toFloat()) * 100).toInt()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cuadro de color
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(getColorForSessionType(item.type))
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Nombre de la actividad
                Text(
                    text = getSessionTypeName(item.type),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )

                // Minutos y porcentaje
                Text(
                    text = "${item.total} min ($percentage%)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = getColorForSessionType(item.type)
                )
            }
        }
    }
}

/**
 * Mensaje para cuando el gráfico está vacío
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

/**
 * Helper para obtener el nombre legible del tipo de sesión
 */
private fun getSessionTypeName(type: SessionType): String {
    return when(type) {
        SessionType.MEDITATION -> "Meditación"
        SessionType.BREATHING -> "Respiración"
        SessionType.YOGA -> "Yoga"
        SessionType.JOURNALING -> "Diario"
        SessionType.GRATITUDE -> "Gratitud"
    }
}