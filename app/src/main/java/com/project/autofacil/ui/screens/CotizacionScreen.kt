package com.project.autofacil.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.CotizacionViewModel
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
    cotizacionViewModel: CotizacionViewModel,
    autoId: String?
) {
    val auto by autoViewModel.autoSeleccionado.collectAsState()
    val cliente by usuarioViewModel.cliente.collectAsState()
    val valorUF by cotizacionViewModel.valorUF.collectAsState()

    // DEBUG: Verificamos qué está llegando
    val autoIdReal = autoId ?: "NULO"
    val autoEstado = if (auto != null) "Listo (ID: ${auto!!.id})" else "Cargando/Null"
    val clienteEstado = if (cliente != null) "Listo (${cliente!!.nombre})" else "Cargando/Null"

    LaunchedEffect(autoId) {
        if (autoId != null) {
            // Forzamos la búsqueda del auto
            autoViewModel.getAutoById(autoId)
        }
        cotizacionViewModel.cargarIndicadoresEconomicos()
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
            // --- DIAGNÓSTICO DE CARGA ---
            // Hemos relajado la condición. Si falta algo, mostramos el reporte de error en vez del círculo infinito.
            if (auto == null || cliente == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Esperando datos...", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    // ESTO ES LO IMPORTANTE: Nos dirá qué falla
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("REPORTE DE ESTADO:", fontWeight = FontWeight.Bold, color = Color.Red)
                            Text("• ID Recibido: $autoIdReal")
                            Text("• Auto en ViewModel: $autoEstado")
                            Text("• Cliente en ViewModel: $clienteEstado")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        // Botón de emergencia para reintentar buscar el auto
                        if (autoId != null) autoViewModel.getAutoById(autoId)
                    }) {
                        Text("Reintentar Carga")
                    }
                }
            } else {
                // Si todo está bien, mostramos el contenido normal
                ContenidoCotizacion(
                    auto = auto!!,
                    cliente = cliente!!,
                    valorUF = valorUF
                )
            }
        }
    }
}

@Composable
fun ContenidoCotizacion(
    auto: Auto,
    cliente: Cliente,
    valorUF: Double?
) {
    val precioFinanciado = auto.precio * 0.90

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

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                InfoLinea("Vehículo:", "${auto.marca} ${auto.modelo}")
                InfoLinea("Año:", auto.anio.toString())

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                InfoLinea("Precio Lista:", currencyFormat.format(auto.precio))

                if (valorUF != null && valorUF > 0) {
                    val precioEnUF = auto.precio / valorUF
                    InfoLinea(
                        texto = "Precio en UF (Ref):",
                        valor = String.format(Locale.US, "%.2f UF", precioEnUF)
                    )
                    Text(
                        text = "Valor UF hoy (API): ${currencyFormat.format(valorUF)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }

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