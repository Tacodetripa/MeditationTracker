// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
// Importa la clase de tu paquete 'repository'
import com.ejemplo.appdemeditacinyautocuidado.data.repository.SessionStatistics

/**
 * Card que muestra estadísticas generales
 * Muestra métricas importantes de un vistazo
 */
@Composable
fun StatisticsCard(
    statistics: SessionStatistics,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp), // Espacio alrededor de la tarjeta
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer // Un color suave del tema
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp) // Espacio dentro de la tarjeta
        ) {
            Text(
                text = "📊 Esta Semana",
                style = MaterialTheme.typography.headlineSmall, // Estilo de título
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Fila para las 3 estadísticas principales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly // Distribuye el espacio
            ) {
                // Columna para "Sesiones"
                StatisticItem(
                    value = statistics.totalSessions.toString(),
                    label = "Sesiones",
                    modifier = Modifier.weight(1f) // Ocupa 1/3 del espacio
                )

                // Divisor vertical
                Divider(
                    modifier = Modifier
                        .height(60.dp)
                        .width(1.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
                )

                // Columna para "Minutos"
                StatisticItem(
                    value = statistics.totalMinutes.toString(),
                    label = "Minutos",
                    modifier = Modifier.weight(1f) // Ocupa 1/3 del espacio
                )

                // Divisor vertical
                Divider(
                    modifier = Modifier
                        .height(60.dp)
                        .width(1.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
                )

                // Columna para "Promedio"
                StatisticItem(
                    value = statistics.averageMinutes.toString(),
                    label = "Promedio",
                    modifier = Modifier.weight(1f) // Ocupa 1/3 del espacio
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila para el estado de ánimo promedio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estado de ánimo promedio: ",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                // Muestra las estrellas
                repeat(5) { index ->
                    Text(
                        // Muestra estrella llena (⭐) o vacía (☆)
                        text = if (index < statistics.averageMood.toInt()) "⭐" else "☆",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

/**
 * Componente interno (privado) para mostrar un solo número y etiqueta
 */
@Composable
private fun StatisticItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall, // Estilo de número grande
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}