// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
// Importa todas las clases que creamos
import com.ejemplo.appdemeditacinyautocuidado.data.database.MeditationDatabase
import com.ejemplo.appdemeditacinyautocuidado.data.repository.MeditationRepository
import com.ejemplo.appdemeditacinyautocuidado.navigation.NavigationGraph
import com.ejemplo.appdemeditacinyautocuidado.ui.theme.MeditationTrackerTheme
import com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel.MeditationViewModel
import com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel.MeditationViewModelFactory

/**
 * MainActivity: El corazón de la aplicación Android
 *
 * Responsabilidades:
 * 1. Inicializar la base de datos
 * 2. Crear el repositorio
 * 3. Configurar el ViewModel
 * 4. Establecer el contenido de Compose
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que la app se dibuje "de borde a borde" (detrás de la barra de estado)
        enableEdgeToEdge()

        /**
         * Inicialización de la arquitectura (Inyección de Dependencias Manual)
         * Esto se hace aquí para que solo exista una instancia
         */
        // 1. Inicializar la base de datos (el "edificio")
        val database = MeditationDatabase.getDatabase(applicationContext)
        // 2. Crear el repositorio (el "gerente"), pasándole el DAO (el "bibliotecario")
        val repository = MeditationRepository(database.meditationDao())

        /**
         * setContent: Define la UI de Compose
         * Reemplaza el antiguo setContentView(R.layout.activity_main)
         */
        setContent {
            // 3. Aplicar el tema (colores y fuentes) que definimos
            MeditationTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 4. Crear el ViewModel (el "cerebro")
                    // Usamos nuestra Factory para pasarle el repositorio
                    val viewModel: MeditationViewModel = viewModel(
                        factory = MeditationViewModelFactory(repository)
                    )

                    // 5. Iniciar el sistema de navegación (las "carreteras")
                    NavigationGraph(viewModel = viewModel)
                }
            }
        }
    }
}