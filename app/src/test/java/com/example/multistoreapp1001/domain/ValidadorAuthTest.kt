package com.example.multistoreapp1001.domain

import com.example.multistoreapp1001.domain.validacion.ValidadorAuth
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorAuthTest {

    @Test
    fun correoValido_noMarcaError() {
        assertNull(ValidadorAuth.validarCorreo("aldair@correo.com"))
    }

    @Test
    fun correoSinArroba_marcaError() {
        assertNotNull(ValidadorAuth.validarCorreo("aldaircorreo.com"))
    }

    @Test
    fun correoVacio_marcaError() {
        assertNotNull(ValidadorAuth.validarCorreo("   "))
    }

    @Test
    fun contrasenaCorta_marcaError() {
        assertNotNull(ValidadorAuth.validarContrasena("12345"))
    }

    @Test
    fun contrasenaDeSeisCaracteres_esValida() {
        assertNull(ValidadorAuth.validarContrasena("123456"))
    }

    @Test
    fun contrasenasDistintas_marcaError() {
        assertNotNull(ValidadorAuth.validarConfirmacion("123456", "654321"))
    }

    @Test
    fun contrasenasIguales_noMarcaError() {
        assertNull(ValidadorAuth.validarConfirmacion("123456", "123456"))
    }
}
