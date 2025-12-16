package com.project.autofacil.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// IMPORTS DEL PROYECTO
import com.project.autofacil.data.AppDatabase
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.CotizacionViewModel
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.ui.screens.*
import com.project.autofacil.ui.theme.AutoFacilTheme

@Composable
fun appNavigation(usuarioViewModel: UsuarioViewModel, autoViewModel: AutoViewModel) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    AutoFacilTheme {
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route
        ) {
            // --- PANTALLAS PRINCIPALES ---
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

            // --- DETALLE DEL AUTO ---
            composable(
                route = Screen.AutoDetail.route, // Ruta limpia (el parámetro ya viene en Screen.kt)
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

            // --- COTIZACIÓN (CON DIAGNÓSTICO) ---
            composable(
                route = Screen.CotizacionScreen.route, // Ruta limpia (sin agregar /{autoId} extra)
                arguments = listOf(navArgument("autoId") {
                    type = NavType.StringType
                })
            ) { backStackEntry ->
                val autoId = backStackEntry.arguments?.getString("autoId") ?: "0"
                val context = LocalContext.current
                val db = AppDatabase.getDatabase(context, scope)

                // Obtenemos el estado del usuario
                val usuarioActual = usuarioViewModel.usuarioActual.collectAsState().value

                if (usuarioActual != null) {
                    // --- CAMINO FELIZ: Tenemos usuario, cargamos la pantalla ---
                    val factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            // Asegúrate de pasar el DAO y el USUARIO, tal como pide tu clase arriba
                            return CotizacionViewModel(db.cotizacionDao(), usuarioActual) as T
                        }
                    }
                    val cotizacionViewModel: CotizacionViewModel = viewModel(factory = factory)

                    CotizacionScreen(
                        navController = navController,
                        autoViewModel = autoViewModel,
                        usuarioViewModel = usuarioViewModel,
                        cotizacionViewModel = cotizacionViewModel,
                        autoId = autoId
                    )
                } else {
                    // --- CAMINO DE ERROR: Usuario es NULL ---
                    // Mostramos esto para saber que el problema es la sesión y no la carga de datos
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(24.dp))

                            // MENSAJE DE DIAGNÓSTICO
                            Text(
                                text = "¡ALERTA: USUARIO NULL!",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.Red,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No se puede generar la cotización sin sesión.")
                            Text("El sistema no detecta un usuario logueado.")

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(onClick = {
                                // Redirigir al login para arreglarlo
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            }) {
                                Text("Ir a Iniciar Sesión")
                            }
                        }
                    }
                }
            }

            // --- OTRAS PANTALLAS ---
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