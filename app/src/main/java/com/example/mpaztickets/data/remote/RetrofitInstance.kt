package com.example.mpaztickets.data.remote

import com.example.mpaztickets.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private val HOST = BuildConfig.HOST
    private val URL_USUARIOS = "http://$HOST:8081/"
    private val URL_TICKETS = "http://$HOST:8082/"

    private fun retrofit(baseUrl: String) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuarios: UsuarioApi by lazy { retrofit(URL_USUARIOS).create(UsuarioApi::class.java) }
    val tickets: TicketApi by lazy { retrofit(URL_TICKETS).create(TicketApi::class.java) }
}