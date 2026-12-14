package com.example.mpaztickets

import com.example.mpaztickets.validacion.validarContrasena
import com.example.mpaztickets.validacion.validarCorreo
import com.example.mpaztickets.validacion.validarDescripcion
import com.example.mpaztickets.validacion.validarNombre
import com.example.mpaztickets.validacion.validarObligatorio
import com.example.mpaztickets.validacion.validarSeleccion
import com.example.mpaztickets.validacion.validarTitulo
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun validarObligatorioDaErrorSiEstaVacio() {
        assertNotNull(validarObligatorio("", "El título"))
    }

    @Test
    fun validarCorreoAceptaCorreoValido() {
        assertNull(validarCorreo("ana@mpaz.cl"))
    }

    @Test
    fun validarContrasenaDaErrorSiEsCorta() {
        assertNotNull(validarContrasena("123"))
    }

    @Test
    fun validarNombreDaErrorConNumeros() {
        assertNotNull(validarNombre("Ana2"))
    }

    @Test
    fun validarTituloAceptaTituloValido() {
        assertNull(validarTitulo("Proyector no enciende"))
    }

    @Test
    fun validarDescripcionDaErrorSiEsCorta() {
        assertNotNull(validarDescripcion("malo"))
    }

    @Test
    fun validarContrasenaAceptaContrasenaValida() {
        assertNull(validarContrasena("clave123"))
    }

    @Test
    fun validarContrasenaDaErrorSiEstaVacia() {
        assertNotNull(validarContrasena(""))
    }

    @Test
    fun validarSeleccionDaErrorSiNoHayOpcion() {
        assertNotNull(validarSeleccion("", "una categoría"))
    }

    @Test
    fun validarCorreoDaErrorSinArroba() {
        assertNotNull(validarCorreo("anampaz.cl"))
    }

    @Test
    fun validarCorreoDaErrorSiEstaVacio() {
        assertNotNull(validarCorreo(""))
    }

    @Test
    fun validarObligatorioAceptaTextoNormal() {
        assertNull(validarObligatorio("Hola", "El título"))
    }

    @Test
    fun validarNombreAceptaNombreConEspacio() {
        assertNull(validarNombre("Ana Soto"))
    }

    @Test
    fun validarTituloDaErrorSiEstaVacio() {
        assertNotNull(validarTitulo(""))
    }

    @Test
    fun validarDescripcionAceptaDescripcionLarga() {
        assertNull(validarDescripcion("El proyector de la sala no enciende"))
    }

    @Test
    fun validarSeleccionAceptaOpcionElegida() {
        assertNull(validarSeleccion("Tecnología", "una categoría"))
    }
}