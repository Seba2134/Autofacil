package com.project.autofacil.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Modelo de datos para la respuesta (Simplificado)
data class IndicadorResponse(
    val serie: List<SerieData>
)

data class SerieData(
    val fecha: String,
    val valor: Double
)

// 2. Interfaz de la API
interface ExternalApiService {
    @GET("uf") // Traemos la UF
    suspend fun obtenerUF(): IndicadorResponse
}

// 3. Cliente Singleton separado
object ExternalApiClient {
    private const val BASE_URL = "https://mindicador.cl/api/"

    val service: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}