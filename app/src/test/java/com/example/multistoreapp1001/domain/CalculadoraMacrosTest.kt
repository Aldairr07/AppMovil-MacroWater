package com.example.multistoreapp1001.domain

import com.example.multistoreapp1001.domain.calculo.CalculadoraMacros
import com.example.multistoreapp1001.domain.model.Consumo
import com.example.multistoreapp1001.domain.model.TipoComida
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraMacrosTest {

    private val delta = 0.0001

    // CP-09: pechuga base 100 g = 150 kcal, P 20, C 1, G 3; se consumen 130 g.
    @Test
    fun cp09_130gDePechuga() {
        val m = CalculadoraMacros.calcular(150.0, 20.0, 1.0, 3.0, 130.0)
        assertEquals(195.0, m.calorias, delta)
        assertEquals(26.0, m.proteinas, delta)
        assertEquals(1.3, m.carbohidratos, delta)
        assertEquals(3.9, m.grasas, delta)
    }

    // CP-11: al editar a 200 g se recalcula.
    @Test
    fun cp11_200gDePechuga() {
        val m = CalculadoraMacros.calcular(150.0, 20.0, 1.0, 3.0, 200.0)
        assertEquals(300.0, m.calorias, delta)
        assertEquals(40.0, m.proteinas, delta)
        assertEquals(2.0, m.carbohidratos, delta)
        assertEquals(6.0, m.grasas, delta)
    }

    // Ejemplo del usuario: 120 kcal, 21 g de proteína, 0 carbohidratos y 3 g de grasa por 100 g; consume 150 g.
    @Test
    fun ejemploDe150gDePechuga() {
        val m = CalculadoraMacros.calcular(120.0, 21.0, 0.0, 3.0, 150.0)
        assertEquals(180.0, m.calorias, delta)
        assertEquals(31.5, m.proteinas, delta)
        assertEquals(0.0, m.carbohidratos, delta)
        assertEquals(4.5, m.grasas, delta)
    }

    @Test
    fun resumen_sumaTotalesYCaloriasPorComida() {
        val consumos = listOf(
            Consumo(id = "1", comida = TipoComida.DESAYUNO, gramos = 150.0,
                caloriasBase = 120.0, proteinasBase = 21.0, carbohidratosBase = 0.0, grasasBase = 3.0),
            Consumo(id = "2", comida = TipoComida.CENA, gramos = 50.0,
                caloriasBase = 200.0, proteinasBase = 10.0, carbohidratosBase = 30.0, grasasBase = 4.0)
        )
        val r = CalculadoraMacros.resumen(consumos)
        assertEquals(280.0, r.calorias, delta)
        assertEquals(36.5, r.proteinas, delta)
        assertEquals(15.0, r.carbohidratos, delta)
        assertEquals(6.5, r.grasas, delta)
        assertEquals(180.0, r.caloriasPorComida[TipoComida.DESAYUNO]!!, delta)
        assertEquals(100.0, r.caloriasPorComida[TipoComida.CENA]!!, delta)
        assertEquals(0.0, r.caloriasPorComida[TipoComida.COMIDA]!!, delta)
    }

    @Test
    fun resumen_sinConsumos_esCero() {
        val r = CalculadoraMacros.resumen(emptyList())
        assertEquals(0.0, r.calorias, delta)
        assertEquals(0.0, r.proteinas, delta)
    }
}
