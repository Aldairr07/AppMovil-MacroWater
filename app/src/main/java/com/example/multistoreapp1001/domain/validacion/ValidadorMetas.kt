package com.example.multistoreapp1001.domain.validacion

/** Validación del formulario de Requerimientos (metas diarias de calorías, macros y agua). */
object ValidadorMetas {

    const val MAX_CALORIAS = 10000.0
    const val MAX_GRAMOS = 1000.0
    const val MAX_AGUA_LITROS = 20.0

    private fun validarNumeroPositivo(campo: String, texto: String, maximo: Double): String? {
        if (texto.isBlank()) return "$campo: escribe un valor."
        val numero = ValidadorAlimento.parsearNumero(texto)
            ?: return "$campo: escribe un número válido (por ejemplo 150)."
        if (numero <= 0) return "$campo: debe ser mayor a 0."
        if (numero > maximo) return "$campo: el máximo es ${maximo.toInt()}."
        return null
    }

    /** Revisa todo el formulario. Devuelve el primer error que encuentre, o null si es válido. */
    fun validar(
        calorias: String,
        proteinas: String,
        carbohidratos: String,
        grasas: String,
        aguaLitros: String
    ): String? {
        validarNumeroPositivo("Calorías", calorias, MAX_CALORIAS)?.let { return it }
        validarNumeroPositivo("Proteínas", proteinas, MAX_GRAMOS)?.let { return it }
        validarNumeroPositivo("Carbohidratos", carbohidratos, MAX_GRAMOS)?.let { return it }
        validarNumeroPositivo("Grasas", grasas, MAX_GRAMOS)?.let { return it }
        validarNumeroPositivo("Agua", aguaLitros, MAX_AGUA_LITROS)?.let { return it }
        return null
    }
}
