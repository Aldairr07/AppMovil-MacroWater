package com.example.multistoreapp1001.domain.model

/**
 * Un registro individual de agua consumida (por ejemplo, un vaso agregado desde Home).
 * El total del día se obtiene sumando los litros de todos los registros de esa fecha.
 */
data class RegistroAgua(
    val id: String = "",
    val fecha: String = "",
    val litros: Double = 0.0
)
