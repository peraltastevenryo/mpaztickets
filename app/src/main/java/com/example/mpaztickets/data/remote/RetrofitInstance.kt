package com.example.mpaztickets.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Emulador: "10.0.2.2" | Teléfono real: la IP de tu PC (ej. "192.168.1.50")
    private const val HOST = "10.0.2.2"
    private const val URL_USUARIOS = "http://$HOST:8081/"
    private const val URL_TICKETS = "http://$HOST:8082/"

    private fun retrofit(baseUrl: String) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuarios: UsuarioApi by lazy { retrofit(URL_USUARIOS).create(UsuarioApi::class.java) }
    val tickets: TicketApi by lazy { retrofit(URL_TICKETS).create(TicketApi::class.java) }
}