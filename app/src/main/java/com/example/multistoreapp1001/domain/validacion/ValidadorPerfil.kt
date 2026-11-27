package com.example.multistoreapp1001.domain.validacion

/**
 * Validación del formulario de Perfil. Todos los campos son opcionales excepto el nombre;
 * si se captura edad, peso o estatura, deben ser valores razonables.
 */
object ValidadorPerfil {

    const val MAX_NOMBRE = 60
    const val EDAD_MINIMA = 1
    const val EDAD_MAXIMA = 120
    const val MAX_PESO_KG = 400.0
    const val MAX_ESTATURA_CM = 250.0

    /** Revisa todo el formulario. Devuelve el primer error que encuentre, o null si es válido. */
    fun validar(nombre: String, edad: String, pesoKg: String, estaturaCm: String): String? {
        if (nombre.trim().length > MAX_NOMBRE) {
            return "El nombre es muy largo (máximo $MAX_NOMBRE caracteres)."
        }

        if (edad.isNotBlank()) {
            val numero = edad.trim().toIntOrNull()
                ?: return "Edad: escribe un número válido (por ejemplo 21)."
            if (numero < EDAD_MINIMA || numero > EDAD_MAXIMA) {
                return "Edad: debe estar entre $EDAD_MINIMA y $EDAD_MAXIMA años."
            }
        }

        if (pesoKg.isNotBlank()) {
            val numero = ValidadorAlimento.parsearNumero(pesoKg)
                ?: return "Peso: escribe un número válido (por ejemplo 70.5)."
            if (numero <= 0 || numero > MAX_PESO_KG) {
                return "Peso: debe estar entre 0 y ${MAX_PESO_KG.toInt()} kg."
            }
        }

        if (estaturaCm.isNotBlank()) {
            val numero = ValidadorAlimento.parsearNumero(estaturaCm)
                ?: return "Estatura: escribe un número válido (por ejemplo 170)."
            if (numero <= 0 || numero > MAX_ESTATURA_CM) {
                return "Estatura: debe estar entre 0 y ${MAX_ESTATURA_CM.toInt()} cm."
            }
        }

        return null
    }
}
