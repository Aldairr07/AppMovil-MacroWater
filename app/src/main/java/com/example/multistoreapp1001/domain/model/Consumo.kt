package com.example.multistoreapp1001.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Un alimento que el usuario comió en una comida de un día.
 * Guarda una copia de los valores base (por 100 g) que tenía el alimento en ese momento,
 * así, si después se edita el catálogo, los consumos anteriores conservan sus valores.
 */
data class Consumo(
    val id: String = "",
    val fecha: String = "",
    val comida: TipoComida = TipoComida.DESAYUNO,
    val alimentoId: String = "",
    val nombre: String = "",
    val gramos: Double = 0.0,
    val caloriasBase: Double = 0.0,
    val proteinasBase: Double = 0.0,
    val carbohidratosBase: Double = 0.0,
    val grasasBase: Double = 0.0
)

/** Fecha de hoy con el formato en que se guardan los consumos (por ejemplo, 2026-11-05). */
fun fechaDeHoyIso(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun formatoIso() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

/** Suma (o resta, con un valor negativo) [dias] a una fecha en formato aaaa-MM-dd. */
fun fechaSumarDias(fechaIso: String, dias: Int): String {
    val fecha = formatoIso().parse(fechaIso) ?: Date()
    val calendario = Calendar.getInstance().apply {
        time = fecha
        add(Calendar.DAY_OF_MONTH, dias)
    }
    return formatoIso().format(calendario.time)
}

/** Muestra una fecha aaaa-MM-dd de forma legible, por ejemplo "05 nov 2026". */
fun fechaLegible(fechaIso: String): String {
    val fecha = formatoIso().parse(fechaIso) ?: return fechaIso
    val formato = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-MX"))
    return formato.format(fecha)
}
