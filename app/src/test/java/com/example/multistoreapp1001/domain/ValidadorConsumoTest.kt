package com.example.multistoreapp1001.domain

import com.example.multistoreapp1001.domain.validacion.ValidadorConsumo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorConsumoTest {

    @Test
    fun gramosValidos_noMarcaError() {
        assertNull(ValidadorConsumo.validarGramos("150"))
        assertNull(ValidadorConsumo.validarGramos("120,5"))
    }

    @Test
    fun campoVacio_marcaError() {
        assertNotNull(ValidadorConsumo.validarGramos(""))
    }

    @Test
    fun cero_marcaError() {
        assertNotNull(ValidadorConsumo.validarGramos("0"))
    }

    @Test
    fun textoONegativo_marcaError() {
        assertNotNull(ValidadorConsumo.validarGramos("abc"))
        assertNotNull(ValidadorConsumo.validarGramos("-20"))
    }

    @Test
    fun masDelMaximo_marcaError() {
        assertNotNull(ValidadorConsumo.validarGramos("6000"))
    }

    @Test
    fun parsearGramos_devuelveElNumero() {
        assertEquals(120.5, ValidadorConsumo.parsearGramos("120,5")!!, 0.0001)
    }
}
