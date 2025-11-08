// Asegúrate de que este paquete coincida con el tuyo
package com.ejemplo.appdemeditacinyautocuidado.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
// Importa tus pantallas
import com.ejemplo.appdemeditacinyautocuidado.ui.screens.AddSessionScreen
import com.ejemplo.appdemeditacinyautocuidado.ui.screens.HomeScreen
// Importa tu ViewModel
import com.ejemplo.appdemeditacinyautocuidado.ui.viewmodel.MeditationViewModel

/**
 * Rutas de navegación
 * Sealed class: Define una lista fija y segura de "direcciones"
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddSession : Screen("add_session")
}

/**
 * Configuración del grafo de navegación
 *
 * NavHost: Contenedor que muestra la pantalla actual
 */
@Composable
fun NavigationGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: MeditationViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route // Pantalla inicial
    ) {
        /**
         * Pantalla principal (Home)
         */
        composable(route = Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddSessionClick = {
                    // Navegar a pantalla de agregar sesión
                    navController.navigate(Screen.AddSession.route)
                }
            )
        }

        /**
         * Pantalla de agregar sesión
         */
        composable(route = Screen.AddSession.route) {
            AddSessionScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    // Regresar a pantalla anterior
                    navController.popBackStack()
                }
            )
        }
    }
}