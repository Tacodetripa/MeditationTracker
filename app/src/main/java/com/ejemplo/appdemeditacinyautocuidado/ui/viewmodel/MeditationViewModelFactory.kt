// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
// Importa tu Repositorio
import com.ejemplo.appdemeditacinyautocuidado.data.repository.MeditationRepository

/**
 * Factory para crear ViewModels con parámetros
 *
 * ¿Por qué necesitamos esto?
 * - Nuestro ViewModel necesita el repositorio
 * - Esta Factory le "inyecta" el repositorio al crearlo
 */
class MeditationViewModelFactory(
    private val repository: MeditationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MeditationViewModel::class.java)) {
            return MeditationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}