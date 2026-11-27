package com.example.multistoreapp1001.domain.model

/**
 * Un alimento del catálogo del usuario.
 * Todos los valores nutricionales son por cada 100 g de alimento.
 * [id] viene vacío mientras el alimento todavía no se ha guardado.
 */
data class Alimento(
    val id: String = "",
    val nombre: String = "",
    val calorias: Double = 0.0,
    val proteinas: Double = 0.0,
    val carbohidratos: Double = 0.0,
    val grasas: Double = 0.0
)
