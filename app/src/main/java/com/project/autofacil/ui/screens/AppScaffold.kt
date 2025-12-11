package com.project.autofacil.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel,
    title: String,
    content: @Composable (Modifier) -> Unit
) {
    val cliente by usuarioViewModel.cliente.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menú AutoFácil", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()

                // --- ITEMS DEL MENÚ ---
                NavigationDrawerItem(
                    label = { Text("Inicio") },
                    selected = title == "Catálogo de Autos",
                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.Home.route) }
                )

                // PURIFICAR: Se eliminó el item "Registro".
                // Ahora solo es accesible desde la pantalla de Login.

                NavigationDrawerItem(
                    label = { Text("Sucursales") },
                    selected = title == "Nuestras Sucursales",
                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.Mapa.route) }
                )

                // Lógica de usuario logueado/no logueado
                if (cliente == null) {
                    NavigationDrawerItem(
                        label = { Text("Iniciar sesión") },
                        selected = title == "Iniciar Sesión",
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.Login.route) }
                    )
                } else {
                    NavigationDrawerItem(
                        label = { Text("Perfil") },
                        selected = title == "Mi Perfil",
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.Profile.route) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Cerrar sesión") },
                        selected = false,
                        onClick = {
                            usuarioViewModel.cerrarSesion()
                            scope.launch { drawerState.close() }
                            // Al cerrar sesión, enviamos al Home (modo invitado) o Login según prefieras.
                            // Tal como estaba configurado, va al Home.
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                    // Opciones de Admin
                    if (cliente?.rol == "admin") {
                        NavigationDrawerItem(
                            label = { Text("Usuarios (Admin)") },
                            selected = title == "Lista de Usuarios",
                            onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.ListaUsuarios.route) }
                        )
                        NavigationDrawerItem(
                            label = { Text("Agregar Auto") },
                            selected = title == "Agregar Auto Nuevo",
                            onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.AgregarAuto.route) }
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                        }
                    }
                )
            }
        ) { innerPadding ->
            content(Modifier.padding(innerPadding))
        }
    }
}