package com.example.mpaztickets.util

import android.content.Context

object Sesion {
    private fun prefs(c: Context) = c.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(c: Context, nombre: String, rol: String) {
        prefs(c).edit().putString("nombre", nombre).putString("rol", rol).apply()
    }

    fun nombre(c: Context): String? = prefs(c).getString("nombre", null)
    fun rol(c: Context): String? = prefs(c).getString("rol", null)

    fun cerrar(c: Context) {
        prefs(c).edit().clear().apply()
    }
}