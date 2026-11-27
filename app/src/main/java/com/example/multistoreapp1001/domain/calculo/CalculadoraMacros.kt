package com.example.multistoreapp1001.domain.calculo

import com.example.multistoreapp1001.domain.model.Alimento
import com.example.multistoreapp1001.domain.model.Consumo
import com.example.multistoreapp1001.domain.model.ResumenDia
import com.example.multistoreapp1001.domain.model.TipoComida

/** Calorías y macronutrientes de una cantidad de alimento. */
data class Macros(
    val calorias: Double = 0.0,
    val proteinas: Double = 0.0,
    val carbohidratos: Double = 0.0,
    val grasas: Double = 0.0
)

/**
 * Cálculo proporcional: los valores base de cada alimento son por 100 g, así que
 * Factor = gramos consumidos ÷ 100 y cada valor consumido = valor base × Factor.
 */
object CalculadoraMacros {

    const val GRAMOS_BASE = 100.0

    fun factor(gramos: Double): Double = gramos / GRAMOS_BASE

    fun calcular(
        caloriasBase: Double,
        proteinasBase: Double,
        carbohidratosBase: Double,
        grasasBase: Double,
        gramos: Double
    ): Macros {
        val f = factor(gramos)
        return Macros(
            calorias = redondear(caloriasBase * f),
            proteinas = redondear(proteinasBase * f),
            carbohidratos = redondear(carbohidratosBase * f),
            grasas = redondear(grasasBase * f)
        )
    }

    fun deAlimento(alimento: Alimento, gramos: Double): Macros =
        calcular(alimento.calorias, alimento.proteinas, alimento.carbohidratos, alimento.grasas, gramos)

    fun deConsumo(consumo: Consumo): Macros =
        calcular(
            consumo.caloriasBase,
            consumo.proteinasBase,
            consumo.carbohidratosBase,
            consumo.grasasBase,
            consumo.gramos
        )

    /** Suma los macros de varios consumos. */
    fun total(consumos: List<Consumo>): Macros {
        val macros = consumos.map { deConsumo(it) }
        return Macros(
            calorias = redondear(macros.sumOf { it.calorias }),
            proteinas = redondear(macros.sumOf { it.proteinas }),
            carbohidratos = redondear(macros.sumOf { it.carbohidratos }),
            grasas = redondear(macros.sumOf { it.grasas })
        )
    }

    /** Resumen del día para los anillos de la pantalla principal. */
    fun resumen(consumos: List<Consumo>): ResumenDia {
        val total = total(consumos)
        val porComida: Map<TipoComida, Double> = TipoComida.entries.associateWith { tipo ->
            total(consumos.filter { it.comida == tipo }).calorias
        }
        return ResumenDia(
            calorias = total.calorias,
            proteinas = total.proteinas,
            carbohidratos = total.carbohidratos,
            grasas = total.grasas,
            caloriasPorComida = porComida
        )
    }

    /** Redondea a 2 decimales para evitar residuos como 3.9000000000000004. */
    private fun redondear(valor: Double): Double = Math.round(valor * 100.0) / 100.0
}
