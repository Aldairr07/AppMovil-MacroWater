package com.example.multistoreapp1001.domain.validacion

/** Validación de los gramos que el usuario captura al agregar o editar un alimento de una comida. */
object ValidadorConsumo {

    const val MAX_GRAMOS = 5000.0

    /** Devuelve los gramos como número, o null si no son válidos (vacío, texto o menores o iguales a 0). */
    fun parsearGramos(texto: String): Double? =
        ValidadorAlimento.parsearNumero(texto)?.takeIf { it > 0 }

    fun validarGramos(texto: String): String? {
        if (texto.isBlank()) return "Escribe los gramos consumidos."
        val numero = ValidadorAlimento.parsearNumero(texto)
            ?: return "Escribe un número válido (por ejemplo 150)."
        if (numero <= 0) return "Los gramos deben ser mayores a 0."
        if (numero > MAX_GRAMOS) return "El máximo es ${MAX_GRAMOS.toInt()} g."
        return null
    }
}
