// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
// Importa tus clases
import com.ejemplo.appdemeditacinyautocuidado.data.database.SessionType
import com.ejemplo.appdemeditacinyautocuidado.ui.theme.*
import com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel.MeditationViewModel

/**
 * Pantalla para agregar una nueva sesión
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class) // Para FlowRow y TopAppBar
@Composable
fun AddSessionScreen(
    viewModel: MeditationViewModel,
    onNavigateBack: () -> Unit // Función para regresar
) {
    /**
     * Estados locales del formulario
     * 'remember' guarda el estado entre redibujos
     */
    var selectedType by remember { mutableStateOf(SessionType.MEDITATION) }
    var duration by remember { mutableStateOf("10") }
    var selectedMood by remember { mutableStateOf(3) } // Neutral por defecto
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Observamos el estado de carga y el mensaje del ViewModel
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    /**
     * Observar mensajes de éxito
     * Cuando 'message' cambia y contiene "exitosamente",
     * limpiamos el mensaje y navegamos hacia atrás.
     */
    LaunchedEffect(message) {
        if (message?.contains("exitosamente") == true) {
            viewModel.clearMessage() // Limpia el mensaje para no volver a activarlo
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Sesión") },
                navigationIcon = {
                    // Botón para volver atrás
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        // Columna principal con scroll vertical
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()) // Permite scrollear si el formulario es largo
                .padding(16.dp) // Espacio interior
        ) {
            // --- Sección 1: Tipo de sesión ---
            Text(
                text = "Tipo de Práctica",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // FlowRow acomoda los chips automáticamente
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Crea un chip por cada tipo de sesión
                SessionType.values().forEach { type ->
                    SessionTypeChip(
                        type = type,
                        isSelected = selectedType == type,
                        onClick = { selectedType = type }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sección 2: Duración ---
            Text(
                text = "Duración (minutos)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = duration,
                onValueChange = { newValue ->
                    // Validar que solo sean números
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        duration = newValue
                        showError = false
                    }
                },
                label = { Text("Minutos") },
                placeholder = { Text("Ej: 15") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = showError, // Muestra el error
                supportingText = if (showError) { // Muestra el mensaje de error
                    { Text(errorMessage) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Teclado numérico
            )

            // Botones rápidos de duración
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickDurationButton(5) { duration = "5" }
                QuickDurationButton(10) { duration = "10" }
                QuickDurationButton(15) { duration = "15" }
                QuickDurationButton(20) { duration = "20" }
                QuickDurationButton(30) { duration = "30" }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sección 3: Estado de ánimo ---
            Text(
                text = "¿Cómo te sientes?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            MoodSelector(
                selectedMood = selectedMood,
                onMoodSelected = { selectedMood = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sección 4: Notas opcionales ---
            Text(
                text = "Notas (opcional)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Reflexiones") },
                placeholder = { Text("¿Cómo fue tu práctica?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp), // Campo de texto más alto
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- Botón de guardar ---
            Button(
                onClick = {
                    // Validar antes de guardar
                    val durationInt = duration.toIntOrNull()

                    when {
                        duration.isEmpty() -> {
                            showError = true
                            errorMessage = "Ingresa la duración"
                        }
                        durationInt == null || durationInt <= 0 -> {
                            showError = true
                            errorMessage = "La duración debe ser mayor a 0"
                        }
                        durationInt > 180 -> {
                            showError = true
                            errorMessage = "La duración máxima es 180 minutos"
                        }
                        else -> {
                            // Si todo está bien, llamar al ViewModel
                            viewModel.insertSession(
                                type = selectedType,
                                duration = durationInt,
                                mood = selectedMood,
                                notes = notes.trim()
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading // Deshabilitar el botón mientras carga
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Guardar Sesión",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Componente privado para los chips de tipo de sesión
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionTypeChip(
    type: SessionType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = when(type) {
                    SessionType.MEDITATION -> "🧘 Meditación"
                    SessionType.BREATHING -> "🌬️ Respiración"
                    SessionType.YOGA -> "🤸 Yoga"
                    SessionType.JOURNALING -> "📓 Diario"
                    SessionType.GRATITUDE -> "💖 Gratitud"
                }
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = getColorForSessionType(type).copy(alpha = 0.3f),
            selectedLabelColor = getColorForSessionType(type)
        )
    )
}

/**
 * Componente privado para los botones rápidos de duración
 */
@Composable
private fun RowScope.QuickDurationButton(
    minutes: Int,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.weight(1f)
    ) {
        Text("$minutes")
    }
}


/**
 * Componente privado para el selector de estado de ánimo
 */
@Composable
private fun MoodSelector(
    selectedMood: Int,
    onMoodSelected: (Int) -> Unit
) {
    // Lista de datos de los moods
    val moods = listOf(
        MoodData(1, "😢", "Muy mal", MoodVeryBad),
        MoodData(2, "😕", "Mal", MoodBad),
        MoodData(3, "😐", "Normal", MoodNeutral),
        MoodData(4, "😊", "Bien", MoodGood),
        MoodData(5, "😄", "Excelente", MoodExcellent)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        moods.forEach { mood ->
            MoodButton(
                moodData = mood,
                isSelected = selectedMood == mood.value,
                onClick = { onMoodSelected(mood.value) }
            )
        }
    }
}

// Data class interna para el selector de mood
private data class MoodData(
    val value: Int,
    val emoji: String,
    val label: String,
    val color: androidx.compose.ui.graphics.Color
)

/**
 * Componente privado para un solo botón de mood
 */
@Composable
private fun MoodButton(
    moodData: MoodData,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // El botón cambia de estilo si está seleccionado
        if (isSelected) {
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.size(64.dp), // Más grande
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = moodData.color.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = moodData.emoji,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        } else {
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.size(56.dp) // Más pequeño
            ) {
                Text(
                    text = moodData.emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // El texto también cambia de color
        Text(
            text = moodData.label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected)
                moodData.color
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}