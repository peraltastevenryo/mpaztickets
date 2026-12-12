package com.example.mpaztickets.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current_weather") clima: Boolean = true
    ): ClimaResponse
}

data class ClimaResponse(
    @SerializedName("current_weather") val currentWeather: ClimaActual? = null
)

data class ClimaActual(
    val temperature: Double = 0.0,
    val windspeed: Double = 0.0,
    val time: String = ""
)