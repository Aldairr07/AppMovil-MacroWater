package com.example.multistoreapp1001.domain.validacion

/** Validaciones del formulario de alimentos. Devuelven el mensaje de error, o null si todo está bien. */
object ValidadorAlimento {

    const val MAX_NOMBRE = 60
    const val MAX_CALORIAS = 900.0   // la grasa pura aporta cerca de 900 kcal por 100 g
    const val MAX_GRAMOS = 100.0     // por cada 100 g de alimento

    private val REGEX_NUMERO = Regex("^\\d+([.,]\\d+)?$")

    /** Convierte "12,5" o "12.5" a 12.5. Devuelve null si no es un número válido y no negativo. */
    fun parsearNumero(texto: String): Double? {
        val limpio = texto.trim()
        if (!REGEX_NUMERO.matches(limpio)) return null
        return limpio.replace(',', '.').toDoubleOrNull()
    }

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Escribe el nombre del alimento."
        nombre.trim().length > MAX_NOMBRE -> "El nombre es muy largo (máximo $MAX_NOMBRE caracteres)."
        else -> null
    }

    fun validarNumero(campo: String, texto: String, maximo: Double): String? {
        if (texto.isBlank()) return "$campo: escribe un valor."
        val numero = parsearNumero(texto) ?: return "$campo: escribe un número válido (por ejemplo 12.5)."
        if (numero > maximo) return "$campo: el máximo es ${maximo.toInt()}."
        return null
    }

    /** Revisa todo el formulario. Devuelve el primer error que encuentre, o null si es válido. */
    fun validar(
        nombre: String,
        calorias: String,
        proteinas: String,
        carbohidratos: String,
        grasas: String
    ): String? {
        validarNombre(nombre)?.let { return it }
        validarNumero("Calorías", calorias, MAX_CALORIAS)?.let { return it }
        validarNumero("Proteínas", proteinas, MAX_GRAMOS)?.let { return it }
        validarNumero("Carbohidratos", carbohidratos, MAX_GRAMOS)?.let { return it }
        validarNumero("Grasas", grasas, MAX_GRAMOS)?.let { return it }

        val suma = (parsearNumero(proteinas) ?: 0.0) +
            (parsearNumero(carbohidratos) ?: 0.0) +
            (parsearNumero(grasas) ?: 0.0)
        if (suma > MAX_GRAMOS) {
            return "Proteínas, carbohidratos y grasas no pueden sumar más de 100 g por cada 100 g de alimento."
        }
        return null
    }
}
