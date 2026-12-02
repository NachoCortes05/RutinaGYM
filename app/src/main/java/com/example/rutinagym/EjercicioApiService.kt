package com.example.rutinagym

import retrofit2.http.GET
import retrofit2.http.Query

interface EjercicioApiService {

    @GET("exerciseinfo/")
    suspend fun getEjercicios(
        @Query("language") idioma: Int = 4,
        @Query("limit") limite: Int = 30
    ): WgerResponse
}