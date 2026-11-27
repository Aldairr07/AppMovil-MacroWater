package com.example.multistoreapp1001.domain.model

/** Las cuatro comidas del día que maneja MacroWater. */
enum class TipoComida(val nombre: String, val emoji: String) {
    DESAYUNO("Desayuno", "🍳"),
    ALMUERZO("Almuerzo", "🥗"),
    COMIDA("Comida", "🍛"),
    CENA("Cena", "🌙")
}
