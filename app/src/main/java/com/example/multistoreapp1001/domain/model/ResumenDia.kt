package com.example.multistoreapp1001.domain.model

/** Totales consumidos en el día. Por ahora todo inicia en cero. */
data class ResumenDia(
    val calorias: Double = 0.0,
    val proteinas: Double = 0.0,
    val carbohidratos: Double = 0.0,
    val grasas: Double = 0.0,
    val aguaLitros: Double = 0.0,
    val caloriasPorComida: Map<TipoComida, Double> = emptyMap()
)

/** Avance entre 0 y 1 de lo consumido respecto a la meta. */
fun progreso(consumido: Double, meta: Double): Float =
    if (meta > 0) (consumido / meta).toFloat().coerceIn(0f, 1f) else 0f

/** Muestra enteros sin decimales y el resto con un decimal (ej. 2259, 1.5). */
fun formatearNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toInt().toString() else String.format(java.util.Locale.US, "%.1f", valor)
