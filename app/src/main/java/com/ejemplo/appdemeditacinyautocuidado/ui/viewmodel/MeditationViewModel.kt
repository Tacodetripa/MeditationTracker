// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// Importa las clases de tus paquetes 'data'
import com.ejemplo.appdemeditacinyautocuidado.data.database.MeditationSession
import com.ejemplo.appdemeditacinyautocuidado.data.database.SessionType
import com.ejemplo.appdemeditacinyautocuidado.data.repository.MeditationRepository
import com.ejemplo.appdemeditacinyautocuidado.data.repository.SessionStatistics
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel principal de la aplicación
 *
 * Responsabilidades:
 * 1. Exponer datos a la UI de forma reactiva (StateFlow)
 * 2. Manejar eventos del usuario (clicks, inputs)
 * 3. Coordinar operaciones con el repositorio
 */
class MeditationViewModel(
    private val repository: MeditationRepository
) : ViewModel() {

    // Lista de todas las sesiones
    val allSessions: StateFlow<List<MeditationSession>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Se mantiene activo 5s
            initialValue = emptyList()
        )

    // Sesiones de la semana
    val weeklySessions: StateFlow<List<MeditationSession>> = repository.getWeeklySessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Datos para gráfico de pastel (últimos 30 días)
    val pieChartData = repository.getPieChartData(30)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Datos para gráfico de barras (últimos 7 días)
    val barChartData = repository.getBarChartData(7)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Estadísticas calculadas
    private val _statistics = MutableStateFlow<SessionStatistics?>(null)
    val statistics: StateFlow<SessionStatistics?> = _statistics.asStateFlow()

    // Estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensajes para el usuario (éxito, error)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        // Calcular estadísticas al iniciar
        calculateStatistics()
    }

    /**
     * Insertar una nueva sesión
     */
    fun insertSession(
        type: SessionType,
        duration: Int,
        mood: Int,
        notes: String = ""
    ) {
        // Validaciones
        if (duration <= 0) {
            _message.value = "La duración debe ser mayor a 0"
            return
        }
        if (mood !in 1..5) {
            _message.value = "El estado de ánimo debe estar entre 1 y 5"
            return
        }

        // Operación asíncrona
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val session = MeditationSession(
                    type = type,
                    durationMinutes = duration,
                    mood = mood,
                    notes = notes
                )
                repository.insertSession(session)
                _message.value = "✓ Sesión guardada exitosamente"
                calculateStatistics() // Recalcular estadísticas
            } catch (e: Exception) {
                _message.value = "Error al guardar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Eliminar una sesión
     */
    fun deleteSession(session: MeditationSession) {
        viewModelScope.launch {
            try {
                repository.deleteSession(session)
                _message.value = "Sesión eliminada"
                calculateStatistics()
            } catch (e: Exception) {
                _message.value = "Error al eliminar: ${e.message}"
            }
        }
    }

    /**
     * Calcular estadísticas generales
     * (Versión mejorada: obtiene los datos más frescos)
     */
    private fun calculateStatistics() {
        viewModelScope.launch {
            // .first() obtiene el valor más reciente del Flow
            val currentSessions = repository.getWeeklySessions().first()
            if (currentSessions.isNotEmpty()) {
                _statistics.value = repository.getStatistics(currentSessions)
            } else {
                // Resetea las estadísticas si no hay sesiones
                _statistics.value = repository.getStatistics(emptyList())
            }
        }
    }

    /**
     * Limpiar mensaje después de mostrarlo
     */
    fun clearMessage() {
        _message.value = null
    }

    /**
     * Obtener sesiones filtradas por tipo
     */
    fun getSessionsByType(type: SessionType): Flow<List<MeditationSession>> {
        return repository.getSessionsByType(type)
    }
}