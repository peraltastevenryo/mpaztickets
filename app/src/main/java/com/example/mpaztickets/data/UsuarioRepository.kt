package com.example.mpaztickets.data

import com.example.mpaztickets.data.remote.LoginRequest
import com.example.mpaztickets.data.remote.RetrofitInstance
import com.example.mpaztickets.data.remote.UsuarioApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class UsuarioRepository(
    private val api: UsuarioApi = RetrofitInstance.usuarios
) {

    suspend fun registrarUsuario(usuario: Usuario): ResultadoRegistro {
        return try {
            api.registrar(usuario)
            ResultadoRegistro.Exito
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 409) ResultadoRegistro.CorreoDuplicado
            else ResultadoRegistro.ErrorServidor
        } catch (e: IOException) {
            ResultadoRegistro.ErrorRed
        } catch (e: Exception) {
            e.printStackTrace()
            ResultadoRegistro.ErrorServidor
        }
    }

    suspend fun iniciarSesion(correo: String, contrasena: String): ResultadoLogin {
        return try {
            ResultadoLogin.Exito(api.login(LoginRequest(correo, contrasena)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) ResultadoLogin.CredencialesInvalidas
            else ResultadoLogin.ErrorServidor
        } catch (e: IOException) {
            ResultadoLogin.ErrorRed
        } catch (e: Exception) {
            e.printStackTrace()
            ResultadoLogin.ErrorServidor
        }
    }

    suspend fun buscarPorCorreo(correo: String): Usuario? {
        return try {
            api.buscarPorCorreo(correo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    suspend fun actualizarUsuario(usuario: Usuario) {
        try {
            api.actualizar(usuario.id, usuario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun obtenerResponsables(): Flow<List<Usuario>> = flow {
        val lista = try {
            api.listarPorRol("Responsable")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
        emit(lista)
    }
}