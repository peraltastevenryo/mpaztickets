package com.example.mpaztickets.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpaztickets.data.ResultadoLogin
import com.example.mpaztickets.ui.componentes.CampoTexto
import com.example.mpaztickets.validacion.validarCorreo
import com.example.mpaztickets.validacion.validarObligatorio
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: UsuarioViewModel,
    onLoginExitoso: (String, String) -> Unit,
    onIrARegistro: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var intentoIngresar by remember { mutableStateOf(false) }
    var errorCredenciales by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val errorCorreo = validarCorreo(correo)
    val errorContrasena = validarObligatorio(contrasena, "La contraseña")
    val textoErrorAbajo = errorCredenciales ?: errorContrasena

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "MPAZ Ticket", style = MaterialTheme.typography.headlineLarge)
        Text(text = "Inicio de sesion", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(32.dp))

        CampoTexto(
            valor = correo,
            onValorChange = {
                correo = it
                errorCredenciales = null
            },
            etiqueta = "Correo electronico",
            error = errorCorreo,
            mostrarError = intentoIngresar,
            forzarErrorVisual = errorCredenciales != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoTexto(
            valor = contrasena,
            onValorChange = {
                contrasena = it
                errorCredenciales = null
            },
            etiqueta = "Contraseña",
            error = textoErrorAbajo,
            mostrarError = intentoIngresar || errorCredenciales != null,
            esContrasena = true,
            forzarErrorVisual = errorCredenciales != null
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                intentoIngresar = true
                if (validarCorreo(correo) == null && validarObligatorio(contrasena, "La contraseña") == null) {
                    coroutineScope.launch {
                        when (val resultado = viewModel.iniciarSesion(correo.trim(), contrasena)) {
                            is ResultadoLogin.Exito ->
                                onLoginExitoso(resultado.usuario.rol, resultado.usuario.nombre)
                            ResultadoLogin.CredencialesInvalidas -> {
                                errorCredenciales = "Correo o contraseña incorrectos"
                                Toast.makeText(context, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                            }
                            ResultadoLogin.ErrorRed ->
                                Toast.makeText(context, "No se pudo conectar al servidor", Toast.LENGTH_LONG).show()
                            ResultadoLogin.ErrorServidor ->
                                Toast.makeText(context, "Error del servidor, intenta más tarde", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onIrARegistro) {
            Text("¿No tienes cuenta? Crea una aqui")
        }
    }
}