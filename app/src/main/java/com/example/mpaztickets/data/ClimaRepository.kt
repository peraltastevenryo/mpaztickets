package com.example.mpaztickets.data

import com.example.mpaztickets.data.remote.ClimaActual
import com.example.mpaztickets.data.remote.ClimaApi
import com.example.mpaztickets.data.remote.ClimaRetrofit

class ClimaRepository(private val api: ClimaApi = ClimaRetrofit.api) {

    suspend fun obtenerClimaSantiago(): ClimaActual? {
        return api.obtenerClima(-33.45, -70.67).currentWeather
    }
}