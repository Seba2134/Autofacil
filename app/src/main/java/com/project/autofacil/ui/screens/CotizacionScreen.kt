package com.project.autofacil.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.Model.Auto
import com.project.autofacil.Model.Cliente
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CotizacionScreen(
    navController: NavController,
    autoViewModel: AutoViewModel,
    usuarioViewModel: UsuarioViewModel,
    autoId: String?
) {
    val auto by autoViewModel.autoSeleccionado.collectAsState()
    val cliente by usuarioViewModel.cliente.collectAsState()

    LaunchedEffect(autoId) {
        if (autoId != null) {
            autoViewModel.getAutoById(autoId)
        }
    }

    AppScaffold(
        navController = navController,
        usuarioViewModel = usuarioViewModel,
        title = "Cotización"
    ) { modifier ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (auto == null || cliente == null || auto?.id.toString() != autoId) {
                CircularProgressIndicator()
            } else {
                auto?.let { autoActual ->
                    cliente?.let { clienteActual ->
                        ContenidoCotizacion(auto = autoActual, cliente = clienteActual)
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoCotizacion(auto: Auto, cliente: Cliente) {
    val precioFinanciado = auto.precio * 0.90 // Descuento del 10%

    // PURIFICAR: Uso moderno de Locale para evitar warnings de deprecación
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
    currencyFormat.maximumFractionDigits = 0

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("¡Felicitaciones, ${cliente.nombre}!", style = MaterialTheme.typography.headlineSmall)
        Text("Has cotizado el siguiente vehículo:", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                InfoLinea("Cliente:", cliente.nombre)
                InfoLinea("Email:", cliente.email)

                // PURIFICAR: Reemplazado Divider por HorizontalDivider
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                InfoLinea("Vehículo:", "${auto.marca} ${auto.modelo}")
                InfoLinea("Año:", auto.anio.toString())

                // PURIFICAR: Reemplazado Divider por HorizontalDivider
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                InfoLinea("Precio Lista:", currencyFormat.format(auto.precio))
                InfoLinea(
                    texto = "Precio con Financiamiento:",
                    valor = currencyFormat.format(precioFinanciado),
                    isHighlight = true
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Un ejecutivo se pondrá en contacto contigo.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun InfoLinea(texto: String, valor: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else LocalContentColor.current
        )
    }
}