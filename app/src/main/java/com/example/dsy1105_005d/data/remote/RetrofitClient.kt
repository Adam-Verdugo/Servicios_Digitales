package com.example.dsy1105_005d.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente Retrofit para consumo de servicios REST (Backend Spring Boot / Microservicios).
 * Arquitectura Offline-First (Room como fuente primaria y sincronización con API REST).
 */
object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val solicitudApiService: SolicitudApiService by lazy {
        retrofit.create(SolicitudApiService::class.java)
    }
}
