package com.project.autofacil.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.project.autofacil.ViewModels.UsuarioViewModel

@Composable
fun MapaScreen(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel
) {
    val sucursales = remember {
        listOf(
            Triple(LatLng(-33.45694, -70.64827), "AutoFácil Santiago Centro", "Nuestra sucursal principal"),
            Triple(LatLng(-33.4316, -70.6112), "AutoFácil Providencia", "Sucursal cerca del Costanera Center"),
            Triple(LatLng(-33.4130, -70.5746), "AutoFácil Las Condes", "Sucursal en Av. Apoquindo")
        )
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-33.43, -70.61), 12f)
    }

    AppScaffold(
        navController = navController,
        usuarioViewModel = usuarioViewModel,
        title = "Nuestras Sucursales"
    ) { modifier ->
        GoogleMap(
            modifier = modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            sucursales.forEach { (coordenadas, titulo, descripcion) ->
                Marker(
                    state = MarkerState(position = coordenadas),
                    title = titulo,
                    snippet = descripcion
                )
            }
        }
    }
}
