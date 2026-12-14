package com.example.mpaztickets.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mpaztickets.data.ResultadoLogin
import com.example.mpaztickets.data.ResultadoRegistro
import com.example.mpaztickets.data.Usuario
import com.example.mpaztickets.data.UsuarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UsuarioViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual

    val listaResponsables: Flow<List<Usuario>> = repository.obtenerResponsables()

    suspend fun registrarUsuario(nombre: String, correo: String, contrasena: String, rol: String): ResultadoRegistro {
        val nuevoUsuario = Usuario(nombre = nombre, correo = correo, contrasena = contrasena, rol = rol)
        return repository.registrarUsuario(nuevoUsuario)
    }

    suspend fun iniciarSesion(correo: String, contrasena: String): ResultadoLogin {
        val resultado = repository.iniciarSesion(correo, contrasena)
        if (resultado is ResultadoLogin.Exito) {
            _usuarioActual.value = resultado.usuario
        }
        return resultado
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }
}

class UsuarioViewModelFactory(private val repository: UsuarioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel no encontrado")
    }
}