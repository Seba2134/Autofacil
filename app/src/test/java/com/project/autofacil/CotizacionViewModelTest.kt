package com.project.autofacil

import com.project.autofacil.ViewModels.CotizacionViewModel
import com.project.autofacil.data.CotizacionDao
import com.project.autofacil.data.UsuarioEntity
import com.project.autofacil.network.ExternalApiClient
import com.project.autofacil.network.ExternalApiService
import com.project.autofacil.network.IndicadorResponse
import com.project.autofacil.network.SerieData
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CotizacionViewModelTest {

    // 1. LA REGLA MÁGICA: Esto reemplaza todo el código manual de Dispatchers
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mocks
    private val cotizacionDao = mockk<CotizacionDao>(relaxed = true)
    private val apiServiceMock = mockk<ExternalApiService>()

    // Usuario dummy necesario para instanciar el ViewModel
    private val usuarioDummy = UsuarioEntity(1, "Test", "test@mail.com", "123", "Dir", "cliente")

    private lateinit var viewModel: CotizacionViewModel

    @Before
    fun setup() {
        // Mockeamos el Singleton de Red
        mockkObject(ExternalApiClient)
        coEvery { ExternalApiClient.service } returns apiServiceMock
    }

    @After
    fun tearDown() {
        unmockkAll() // Limpieza
    }

    @Test
    fun `cargarIndicadores obtiene UF correctamente de la API`() = runTest {
        // GIVEN: La API responde que la UF vale 36.000
        val respuestaExitosa = IndicadorResponse(
            serie = listOf(SerieData("2025-12-16", 36000.0))
        )
        coEvery { apiServiceMock.obtenerUF() } returns respuestaExitosa

        // WHEN: Inicializamos el ViewModel (esto dispara la carga automáticamente en el init)
        viewModel = CotizacionViewModel(cotizacionDao, usuarioDummy)

        // THEN: El valor debe ser el de la API
        assertEquals(36000.0, viewModel.valorUF.value)
    }

    @Test
    fun `cargarIndicadores usa respaldo cuando la API falla`() = runTest {
        // GIVEN: La API explota
        coEvery { apiServiceMock.obtenerUF() } throws Exception("Sin internet")

        // WHEN: Inicializamos
        viewModel = CotizacionViewModel(cotizacionDao, usuarioDummy)

        // THEN: Debe usar el valor de respaldo (38.000)
        assertEquals(38000.0, viewModel.valorUF.value)
    }
}