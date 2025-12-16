package com.project.autofacil

import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.data.UsuarioDao
import com.project.autofacil.data.UsuarioEntity
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    // 1. Usamos la Regla Mágica para manejar las corrutinas automáticamente
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dao: UsuarioDao
    private lateinit var viewModel: UsuarioViewModel

    @Before
    fun setUp() {
        // Solo inicializamos los mocks, la regla se encarga de los Dispatchers
        dao = mockk(relaxed = true)
        viewModel = UsuarioViewModel(dao)
    }

    @Test
    fun `login correcto llena cliente y usuarioActual`() = runTest {
        // GIVEN: Un usuario que existe en la BD
        val adminEntity = UsuarioEntity(
            id = 1,
            nombre = "Admin",
            correo = "admin@autofacil.cl",
            contrasena = "admin123",
            direccion = "Oficina",
            rol = "admin"
        )

        coEvery { dao.login("admin@autofacil.cl", "admin123") } returns adminEntity

        // WHEN: Iniciamos sesión
        viewModel.iniciarSesion("admin@autofacil.cl", "admin123")

        // (La regla MainDispatcherRule con UnconfinedTestDispatcher ejecuta esto inmediatamente,
        // por lo que a veces no es necesario advanceUntilIdle, pero no hace daño dejarlo si usas Standard)

        // THEN: Verificamos que se hayan cargado los datos de sesión
        assertNotNull("El cliente no debería ser nulo", viewModel.cliente.value)
        assertNotNull("El usuario actual no debería ser nulo", viewModel.usuarioActual.value)
    }

    @Test
    fun `login incorrecto no llena cliente`() = runTest {
        // GIVEN: La BD dice que no existe (null)
        coEvery { dao.login("alguien@correo.cl", "mala") } returns null

        // WHEN: Intentamos entrar
        viewModel.iniciarSesion("alguien@correo.cl", "mala")

        // THEN: Los datos de sesión deben seguir vacíos
        assertNull(viewModel.cliente.value)
        assertNull(viewModel.usuarioActual.value)
    }
}