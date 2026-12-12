package com.example.mpaztickets

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.mpaztickets.data.UsuarioRepository
import com.example.mpaztickets.ui.LoginScreen
import com.example.mpaztickets.ui.UsuarioViewModel
import com.example.mpaztickets.ui.UsuarioViewModelFactory
import com.example.mpaztickets.ui.theme.MpazticketsTheme
import com.example.mpaztickets.util.Sesion

class LoginActivity : ComponentActivity() {

    private val usuarioViewModel: UsuarioViewModel by viewModels {
        UsuarioViewModelFactory(UsuarioRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nombreGuardado = Sesion.nombre(this)
        val rolGuardado = Sesion.rol(this)
        if (nombreGuardado != null && rolGuardado != null) {
            irATickets(rolGuardado, nombreGuardado)
            return
        }

        setContent {
            MpazticketsTheme {
                LoginScreen(
                    viewModel = usuarioViewModel,
                    onLoginExitoso = { rol, nombre ->
                        Sesion.guardar(this, nombre, rol)
                        irATickets(rol, nombre)
                    },
                    onIrARegistro = {
                        startActivity(Intent(this, RegistroActivity::class.java))
                    }
                )
            }
        }
    }

    private fun irATickets(rol: String, nombre: String) {
        val intent = Intent(this, TicketsActivity::class.java).apply {
            putExtra("ROL_USUARIO", rol)
            putExtra("NOMBRE_USUARIO", nombre)
        }
        startActivity(intent)
        finish()
    }
}
