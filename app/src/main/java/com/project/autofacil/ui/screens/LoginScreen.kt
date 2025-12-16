package com.project.autofacil.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.navigation.Screen

@Composable
fun LoginScreen(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    val loginError by usuarioViewModel.loginError.collectAsState()
    val usuarioActual by usuarioViewModel.usuarioActual.collectAsState()

    // Contexto necesario para lanzar el Intent de correo
    val context = LocalContext.current

    // Si ya existe un usuario logueado, saltamos automáticamente al Home
    LaunchedEffect(usuarioActual) {
        if (usuarioActual != null) {
            navController.navigate(Screen.Home.route) {
                // Eliminamos el Login del historial para que al volver atrás no regrese al login
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    AppScaffold(
        navController = navController,
        usuarioViewModel = usuarioViewModel,
        title = "Iniciar Sesión"
    ) { modifier ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bienvenido a AutoFácil",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth()
            )

            if (loginError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = loginError ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { usuarioViewModel.iniciarSesion(correo, contrasena) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ingresar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Enlace al Registro
            TextButton(onClick = {
                navController.navigate(Screen.Registro.route)
            }) {
                Text("¿No tienes cuenta? Regístrate")
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // --- RECURSO NATIVO 2: INTENT DE CORREO ---
            // Esto cumple el requisito IE 2.4.1 (Segundo recurso nativo)
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:soporte@autofacil.cl")
                        putExtra(Intent.EXTRA_SUBJECT, "Ayuda con la App AutoFácil")
                    }
                    // Iniciamos la actividad nativa de correo
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Contactar Soporte (Email)")
            }
        }
    }
}