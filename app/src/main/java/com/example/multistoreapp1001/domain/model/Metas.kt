package com.example.multistoreapp1001.domain.model

/**
 * Metas diarias del usuario. Los valores por defecto son los mismos que usaba
 * la versión de Wear OS (calorías, proteínas, carbohidratos y grasas).
 */
data class Metas(
    val calorias: Double = 2259.0,
    val proteinas: Double = 152.0,
    val carbohidratos: Double = 265.0,
    val grasas: Double = 65.0,
    val aguaLitros: Double = 2.0
)
