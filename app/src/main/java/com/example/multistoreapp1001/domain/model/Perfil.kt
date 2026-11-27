package com.example.multistoreapp1001.domain.model

/**
 * Datos personales del usuario. Son informativos (para personalizar la app), no se usan
 * todavía para calcular metas automáticamente.
 */
data class Perfil(
    val nombre: String = "",
    val edad: Int? = null,
    val pesoKg: Double? = null,
    val estaturaCm: Double? = null
)
