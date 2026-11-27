package com.example.multistoreapp1001.domain

import com.example.multistoreapp1001.domain.validacion.ValidadorAlimento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorAlimentoTest {

    @Test
    fun parsearNumero_aceptaComaYPunto() {
        assertEquals(12.5, ValidadorAlimento.parsearNumero("12,5")!!, 0.0001)
        assertEquals(12.5, ValidadorAlimento.parsearNumero("12.5")!!, 0.0001)
    }

    @Test
    fun parsearNumero_rechazaTextoYNegativos() {
        assertNull(ValidadorAlimento.parsearNumero("abc"))
        assertNull(ValidadorAlimento.parsearNumero("-5"))
        assertNull(ValidadorAlimento.parsearNumero("NaN"))
        assertNull(ValidadorAlimento.parsearNumero(""))
    }

    @Test
    fun formularioCompletoYValido_noMarcaError() {
        assertNull(ValidadorAlimento.validar("Pollo", "165", "31", "0", "3.6"))
    }

    @Test
    fun nombreVacio_marcaError() {
        assertNotNull(ValidadorAlimento.validar("  ", "165", "31", "0", "3.6"))
    }

    @Test
    fun campoVacio_marcaError() {
        assertNotNull(ValidadorAlimento.validar("Pollo", "165", "", "0", "3.6"))
    }

    @Test
    fun caloriasExcesivas_marcaError() {
        assertNotNull(ValidadorAlimento.validar("Raro", "1200", "0", "0", "0"))
    }

    @Test
    fun macrosQueSumanMasDe100_marcaError() {
        assertNotNull(ValidadorAlimento.validar("Raro", "400", "50", "50", "20"))
    }

    @Test
    fun macrosQueSuman100_sonValidos() {
        assertNull(ValidadorAlimento.validar("Mezcla", "400", "40", "40", "20"))
    }
}
