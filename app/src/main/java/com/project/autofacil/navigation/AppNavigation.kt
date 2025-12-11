package com.project.autofacil.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.ui.screens.*
import com.project.autofacil.ui.theme.AutoFacilTheme

@Composable
fun appNavigation(usuarioViewModel: UsuarioViewModel, autoViewModel: AutoViewModel) {
    val navController = rememberNavController()

    AutoFacilTheme {
        NavHost(
            navController = navController,
            // PURIFICAR: Cambiamos el inicio. Ahora la app arranca obligatoriamente en el Login.
            startDestination = Screen.Login.route
        ) {
            composable(Screen.Home.route) {
                AutosScreen(navController = navController, autoViewModel = autoViewModel, usuarioViewModel = usuarioViewModel)
            }
            composable(Screen.Registro.route) {
                RegistroScreen(navController = navController, viewModel = usuarioViewModel)
            }
            composable(Screen.Resumen.route) {
                ResumenScreen(navController = navController, viewModel = usuarioViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(navController = navController, viewModel = usuarioViewModel)
            }
            composable(
                route = Screen.AutoDetail.route,
                arguments = listOf(navArgument("autoId") {
                    type = NavType.StringType
                    nullable = true
                })
            ) { backStackEntry ->
                val autoId = backStackEntry.arguments?.getString("autoId")

                AutoDetailScreen(
                    navController = navController,
                    autoViewModel = autoViewModel,
                    usuarioViewModel = usuarioViewModel,
                    autoId = autoId
                )
            }
            composable(
                route = Screen.CotizacionScreen.route,
                arguments = listOf(navArgument("autoId") {
                    type = NavType.StringType
                })
            ) { backStackEntry ->
                val autoId = backStackEntry.arguments?.getString("autoId") ?: "0"
                CotizacionScreen(
                    navController = navController,
                    autoViewModel = autoViewModel,
                    usuarioViewModel = usuarioViewModel,
                    autoId = autoId
                )
            }
            composable(Screen.Mapa.route) {
                MapaScreen(navController = navController, usuarioViewModel = usuarioViewModel)
            }
            composable(Screen.Login.route) {
                LoginScreen(navController = navController, usuarioViewModel = usuarioViewModel)
            }
            composable(Screen.ListaUsuarios.route) {
                ListaUsuariosScreen(
                    navController = navController,
                    usuarioViewModel = usuarioViewModel
                )
            }
            composable(Screen.AgregarAuto.route) {
                AgregarAutoScreen(
                    navController = navController,
                    autoViewModel = autoViewModel,
                    usuarioViewModel = usuarioViewModel
                )
            }
        }
    }
}