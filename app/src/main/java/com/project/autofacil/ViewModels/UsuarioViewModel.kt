package com.project.autofacil.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.autofacil.Model.Cliente
import com.project.autofacil.Model.UsuarioErrores
import com.project.autofacil.Model.UsuarioUiState
import com.project.autofacil.data.UsuarioDao
import com.project.autofacil.data.UsuarioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado

    private val _cliente = MutableStateFlow<Cliente?>(null)

    // Esta es la variable CLAVE para la navegación. Antes se quedaba null al registrar.
    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    val cliente: StateFlow<Cliente?> = _cliente.asStateFlow()

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onDireccionChange(valor: String) {
        _estado.update { it.copy(direccion = valor, errores = it.errores.copy(direccion = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onAceptacionChange(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor) }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val errores = UsuarioErrores(
            nombre = if (estadoActual.nombre.isBlank()) "Campo Obligatorio" else null,
            correo = if (!estadoActual.correo.contains("@") || !estadoActual.correo.contains(".")) "Correo Invalido" else null,
            clave = if (estadoActual.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (estadoActual.direccion.isBlank()) "Campo obligatorio" else null
        )
        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.direccion
        ).isNotEmpty()
        _estado.update { it.copy(errores = errores) }
        return !hayErrores
    }

    fun registrarUsuario(nombre: String, correo: String, contrasena: String, direccion: String) {
        viewModelScope.launch {
            // 1) Verificar si ya existe un usuario con ese correo
            val usuarioExistente = usuarioDao.obtenerPorCorreo(correo)

            if (usuarioExistente != null) {
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        errores = estadoActual.errores.copy(
                            correo = "Ya existe un usuario registrado con este correo"
                        )
                    )
                }
                return@launch
            }

            // 2) Si no existe, creamos el usuario normalmente
            val nuevoUsuario = UsuarioEntity(
                nombre = nombre,
                correo = correo,
                contrasena = contrasena,
                direccion = direccion,
                rol = "cliente"
            )
            try {
                val nuevoId = usuarioDao.registrar(nuevoUsuario)

                // --- ¡CORRECCIÓN AQUÍ! ---
                // Ahora creamos el objeto con el ID real que nos dio la base de datos
                val usuarioRegistrado = nuevoUsuario.copy(id = nuevoId.toInt())

                // IMPORTANTE: Actualizamos _usuarioActual para que la app sepa que estamos logueados
                _usuarioActual.value = usuarioRegistrado

                // Actualizamos _cliente también para mantener compatibilidad
                _cliente.value = Cliente(
                    idCliente = nuevoId.toInt(),
                    nombre = nombre,
                    rut = "Sin RUT",
                    telefono = "Sin Teléfono",
                    email = correo,
                    password = contrasena,
                    rol = "cliente"
                )
            } catch (e: Exception) {
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        errores = estadoActual.errores.copy(
                            correo = "Error al registrar el usuario"
                        )
                    )
                }
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        viewModelScope.launch {
            val usuario = usuarioDao.login(correo, contrasena)

            if (usuario != null) {
                _usuarioActual.value = usuario
                _loginError.value = null

                _cliente.value = Cliente(
                    idCliente = usuario.id,
                    nombre = usuario.nombre,
                    rut = "Sin RUT",
                    telefono = "Sin Teléfono",
                    email = usuario.correo,
                    password = usuario.contrasena,
                    rol = usuario.rol
                )
            } else {
                _usuarioActual.value = null
                _loginError.value = "Correo o contraseña incorrectos"
            }
        }
    }

    val todosLosUsuarios: StateFlow<List<UsuarioEntity>> = usuarioDao.obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun cerrarSesion() {
        _cliente.value = null
        _usuarioActual.value = null
        _loginError.value = null
    }
}