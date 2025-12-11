package com.project.autofacil.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.project.autofacil.Model.Auto
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.navigation.Screen

@Composable
fun AutosScreen(
    navController: NavController,
    autoViewModel: AutoViewModel,
    usuarioViewModel: UsuarioViewModel
) {
    val autos by autoViewModel.autos.collectAsState()
    val isLoading by autoViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        autoViewModel.cargarAutos()
    }

    AppScaffold(
        navController = navController,
        usuarioViewModel = usuarioViewModel,
        title = "Catálogo de Autos"
    ) { modifier ->
        Box(modifier = modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                autos.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No hay autos disponibles", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { autoViewModel.cargarAutos() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(autos) { autoEntity ->
                            val autoModel = Auto(
                                id = autoEntity.id,
                                marca = autoEntity.marca,
                                modelo = autoEntity.modelo,
                                anio = autoEntity.anio,
                                precio = autoEntity.precio,
                                fotoId = autoEntity.fotoId,
                                fotoUri = autoEntity.fotoUri,
                                kilometraje = autoEntity.kilometraje,
                                disponible = autoEntity.disponible
                            )
                            AutoCard(
                                auto = autoModel,
                                onVerClick = { autoId ->
                                    navController.navigate(Screen.AutoDetail.createRoute(autoId.toString()))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AutoCard(
    auto: Auto,
    onVerClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column {
            if (!auto.fotoUri.isNullOrEmpty()) {
                AsyncImage(
                    model = auto.fotoUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = com.project.autofacil.R.drawable.placeholder_car)
                )
            } else {
                val imageRes = if (auto.fotoId != 0) auto.fotoId else com.project.autofacil.R.drawable.placeholder_car
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "${auto.marca} ${auto.modelo}", fontWeight = FontWeight.Bold)
                Text(text = "$${auto.precio}", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onVerClick(auto.id.toString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver Detalles")
                }
            }
        }
    }
}
