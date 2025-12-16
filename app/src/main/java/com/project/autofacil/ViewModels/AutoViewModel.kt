package com.project.autofacil.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.autofacil.Model.Auto
import com.project.autofacil.data.AutoDao
import com.project.autofacil.data.AutoEntity
import com.project.autofacil.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AutoViewModel(private val autoDao: AutoDao) : ViewModel() {

    private val _autos = MutableStateFlow<List<AutoEntity>>(emptyList())
    val autos: StateFlow<List<AutoEntity>> = _autos

    private val _autoSeleccionado = MutableStateFlow<Auto?>(null)
    val autoSeleccionado: StateFlow<Auto?> = _autoSeleccionado

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        cargarAutos()
    }

    fun cargarAutos() {
        viewModelScope.launch {
            _isLoading.value = true

            // 1. Carga inicial rápida desde BD local
            val listaLocal = autoDao.obtenerTodos()
            _autos.value = listaLocal

            try {
                // 2. Intentar actualizar desde API
                val response = RetrofitClient.apiService.obtenerAutos()

                if (response.isSuccessful) {
                    val listaRemota = response.body() ?: emptyList()

                    val entidades = listaRemota.map { autoApi ->
                        AutoEntity(
                            id = autoApi.id.toString().toIntOrNull() ?: 0,
                            marca = autoApi.marca,
                            modelo = autoApi.modelo,
                            anio = autoApi.anio,
                            precio = autoApi.precio,
                            kilometraje = autoApi.kilometraje,
                            fotoId = autoApi.fotoId,
                            fotoUri = autoApi.fotoUri
                        )
                    }

                    for (entidad in entidades) {
                        autoDao.insertar(entidad)
                    }
                    _autos.value = autoDao.obtenerTodos()
                }
            } catch (e: Exception) {
                println("Error de conexión: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // PURIFICAR: Función blindada para encontrar el auto sí o sí
    fun getAutoById(autoId: String?) {
        viewModelScope.launch {
            try {
                val idNumerico = autoId?.toIntOrNull() ?: return@launch

                // 1. Buscamos en la lista que tenemos en memoria
                var autoEntity = _autos.value.find { it.id == idNumerico }

                // 2. PLAN B: Si no está en memoria (lista vacía), buscamos en la BD urgentemente
                if (autoEntity == null) {
                    val listaActualizada = autoDao.obtenerTodos()
                    _autos.value = listaActualizada // Actualizamos la memoria ya que estamos
                    autoEntity = listaActualizada.find { it.id == idNumerico }
                }

                // 3. Mapeamos a la clase Modelo
                val autoModel = autoEntity?.let {
                    Auto(
                        id = it.id,
                        marca = it.marca,
                        modelo = it.modelo,
                        anio = it.anio,
                        precio = it.precio,
                        fotoId = it.fotoId,
                        kilometraje = it.kilometraje,
                        fotoUri = it.fotoUri
                    )
                }
                _autoSeleccionado.value = autoModel
            } catch (e: Exception) {
                _autoSeleccionado.value = null
            }
        }
    }

    fun agregarAuto(autoEntity: AutoEntity) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val nuevoAutoApi = Auto(
                    marca = autoEntity.marca,
                    modelo = autoEntity.modelo,
                    anio = autoEntity.anio,
                    precio = autoEntity.precio,
                    kilometraje = autoEntity.kilometraje,
                    fotoId = autoEntity.fotoId,
                    fotoUri = autoEntity.fotoUri
                )

                val response = RetrofitClient.apiService.crearAuto(nuevoAutoApi)

                if (response.isSuccessful) {
                    val autoCreado = response.body()
                    if (autoCreado != null) {
                        val entidadGuardar = autoEntity.copy(id = autoCreado.id)
                        autoDao.insertar(entidadGuardar)
                    } else {
                        autoDao.insertar(autoEntity)
                    }
                    cargarAutos()
                } else {
                    autoDao.insertar(autoEntity)
                    _autos.value = autoDao.obtenerTodos()
                }

            } catch (e: Exception) {
                println("Error al subir auto: ${e.message}")
                autoDao.insertar(autoEntity)
                _autos.value = autoDao.obtenerTodos()
            } finally {
                _isLoading.value = false
            }
        }
    }
}