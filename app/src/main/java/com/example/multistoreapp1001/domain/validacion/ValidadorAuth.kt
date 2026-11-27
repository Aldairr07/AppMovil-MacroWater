package com.example.multistoreapp1001.domain.validacion

/** Validaciones de los datos de inicio de sesión y registro. Devuelven el mensaje de error, o null si todo está bien. */
object ValidadorAuth {

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    const val LONGITUD_MINIMA_CONTRASENA = 6

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Escribe tu correo electrónico."
        !REGEX_CORREO.matches(correo.trim()) -> "El correo no tiene un formato válido."
        else -> null
    }

    fun validarContrasena(contrasena: String): String? = when {
        contrasena.isEmpty() -> "Escribe tu contraseña."
        contrasena.length < LONGITUD_MINIMA_CONTRASENA ->
            "La contraseña debe tener al menos $LONGITUD_MINIMA_CONTRASENA caracteres."
        else -> null
    }

    fun validarConfirmacion(contrasena: String, confirmacion: String): String? =
        if (contrasena != confirmacion) "Las contraseñas no coinciden." else null
}
