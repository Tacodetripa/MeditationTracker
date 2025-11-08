// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
// Importa todos tus componentes y el ViewModel
import com.ejemplo.appdemeditacinyautocuidado.ui.components.*
import com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel.MeditationViewModel

/**
 * Pantalla principal de la aplicación (Dashboard)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MeditationViewModel,
    onAddSessionClick: () -> Unit // Función para navegar a la siguiente pantalla
) {
    /**
     * Observar estados del ViewModel
     * collectAsState() convierte un Flow en un State de Compose,
     * lo que hace que la UI se redibuje automáticamente cuando los datos cambian.
     */
    val sessions by viewModel.weeklySessions.collectAsState()
    val statistics by viewModel.statistics.collectAsState()
    val pieChartData by viewModel.pieChartData.collectAsState()
    val barChartData by viewModel.barChartData.collectAsState()
    val message by viewModel.message.collectAsState()

    /**
     * Scaffold: Es la estructura básica de una pantalla de Material Design.
     * Nos da espacios listos para la barra superior (topBar) y el botón flotante (FAB).
     */
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "🧘 Meditación",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Tu viaje de autocuidado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            // FAB: El botón flotante para la acción principal
            FloatingActionButton(
                onClick = onAddSessionClick, // Llama a la función de navegación
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar sesión"
                )
            }
        }
    ) { paddingValues ->
        /**
         * LazyColumn: Es una lista eficiente (como un RecyclerView).
         * Solo "dibuja" los elementos que se ven en pantalla,
         * lo que es perfecto para listas largas.
         */
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), // Aplica el padding del Scaffold
            contentPadding = PaddingValues(bottom = 80.dp) // Espacio extra al final para que el FAB no tape nada
        ) {
            // Sección 1: Estadísticas
            item {
                statistics?.let { stats ->
                    // Muestra la tarjeta de estadísticas si los datos están listos
                    StatisticsCard(statistics = stats)
                } ?: run {
                    // Muestra un indicador de carga mientras se calculan las estadísticas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // Sección 2: Gráfico de Pastel
            item {
                Spacer(modifier = Modifier.height(8.dp))
                PieChartCard(data = pieChartData)
            }

            // Sección 3: Gráfico de Barras
            item {
                Spacer(modifier = Modifier.height(8.dp))
                BarChartCard(data = barChartData)
            }

            // Sección 4: Título de "Sesiones Recientes"
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "📝 Sesiones Recientes",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sección 5: Lista de Sesiones
            if (sessions.isEmpty()) {
                // Mensaje si no hay sesiones
                item {
                    EmptySessionsMessage()
                }
            } else {
                // Muestra la lista de SessionCard
                items(
                    items = sessions,
                    key = { it.id } // 'key' es crucial para la eficiencia de LazyColumn
                ) { session ->
                    SessionCard(
                        session = session,
                        onDelete = { viewModel.deleteSession(it) } // Pasamos la función de borrado
                    )
                }
            }
        }
    }

    /**
     * Manejador de mensajes (Snackbar/Toast)
     * LaunchedEffect se usa para ejecutar código "suspend" (como un delay)
     * o código que no debe correr en cada redibujo.
     */
    message?.let { msg ->
        LaunchedEffect(msg) {
            // En una app real, mostrarías un Snackbar aquí.
            // Por ahora, solo lo imprimimos y lo limpiamos.
            println("MENSAJE DEL VIEWMODEL: $msg")
            viewModel.clearMessage()
        }
    }
}

/**
 * Componente privado para mostrar cuando la lista de sesiones está vacía
 */
@Composable
private fun EmptySessionsMessage() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🌱",
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Comienza tu viaje",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Agrega tu primera sesión de meditación usando el botón +",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}