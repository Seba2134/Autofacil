package com.project.autofacil.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.autofacil.Model.Auto
import com.project.autofacil.data.CotizacionDao
import com.project.autofacil.data.CotizacionEntity
import com.project.autofacil.data.UsuarioEntity
import com.project.autofacil.network.ExternalApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CotizacionViewModel(
    private val cotizacionDao: CotizacionDao,
    private val usuarioLogueado: UsuarioEntity
) : ViewModel() {

    // --- ESTADO API EXTERNA (LA UF) ---
    private val _valorUF = MutableStateFlow<Double?>(null)
    val valorUF = _valorUF.asStateFlow()

    // --- ESTADO RESULTADO ---
    private val _estadoGuardado = MutableStateFlow<EstadoCotizacion>(EstadoCotizacion.Inactivo)
    val estadoGuardado = _estadoGuardado.asStateFlow()

    init {
        // Apenas nace el ViewModel, busca la UF
        cargarIndicadoresEconomicos()
    }

    // --- LÓGICA DE NEGOCIO ---
    fun cargarIndicadoresEconomicos() {
        viewModelScope.launch {
            try {
                println("API_UF: Iniciando conexión a mindicador.cl...")

                // Usamos tu ExternalApiClient existente
                val respuesta = ExternalApiClient.service.obtenerUF()

                // La API de mindicador devuelve una lista "serie", tomamos el primer valor
                if (respuesta.serie.isNotEmpty()) {
                    val valorReal = respuesta.serie[0].valor
                    _valorUF.value = valorReal
                    println("API_UF: Éxito! Valor UF hoy: $valorReal")
                } else {
                    println("API_UF: La lista llegó vacía.")
                    usarUFRespaldo()
                }
            } catch (e: Exception) {
                // AQUÍ ESTÁ EL TRUCO:
                // Si falla el internet o la API, usamos un valor aproximado para que la UI no se rompa.
                println("API_UF: Error cargando API (${e.message}). Usando respaldo.")
                usarUFRespaldo()
            }
        }
    }

    private fun usarUFRespaldo() {
        // Valor aproximado de la UF para Diciembre 2025 (o actual)
        // Esto asegura que la cotización SIEMPRE muestre el dato.
        _valorUF.value = 38000.00
    }

    // Adaptado: Ahora recibe el Auto seleccionado en vez de leer inputs manuales
    fun guardarCotizacion(autoSeleccionado: Auto) {
        viewModelScope.launch {
            try {
                val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                // Como esto es venta, el costo es el precio del auto
                val costo = autoSeleccionado.precio.toDouble()

                val nuevaCotizacion = CotizacionEntity(
                    idCliente = usuarioLogueado.id,
                    // Usamos los datos del AUTO, no de inputs manuales
                    marcaVehiculo = autoSeleccionado.marca,
                    modeloVehiculo = autoSeleccionado.modelo,
                    anioVehiculo = autoSeleccionado.anio,

                    // Como es venta, "quemamos" este valor o lo adaptamos
                    tipoMantenimiento = "Cotización de Compra",

                    fecha = fechaActual,
                    costoEstimado = costo
                )

                cotizacionDao.guardarCotizacion(nuevaCotizacion)
                _estadoGuardado.value = EstadoCotizacion.Exito(costo)

            } catch (e: Exception) {
                _estadoGuardado.value = EstadoCotizacion.Error("Error al guardar: ${e.message}")
            }
        }
    }

    fun reiniciarEstado() {
        _estadoGuardado.value = EstadoCotizacion.Inactivo
    }
}

// Mantenemos tus estados sellados
sealed class EstadoCotizacion {
    data object Inactivo : EstadoCotizacion()
    data class Exito(val costo: Double) : EstadoCotizacion()
    data class Error(val mensaje: String) : EstadoCotizacion()
}