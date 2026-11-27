package com.example.multistoreapp1001.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Preferencia local (no se guarda en Firestore) de si la app se muestra en modo oscuro.
 * null significa "seguir el tema del sistema operativo".
 */
@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferencias: SharedPreferences =
        context.getSharedPreferences("MacroWaterPrefs", Context.MODE_PRIVATE)

    /** Emite el valor actual y se vuelve a emitir cada vez que cambia. */
    val modoOscuro: Flow<Boolean?> = callbackFlow {
        trySend(leerModoOscuro())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, clave ->
            if (clave == CLAVE_MODO_OSCURO) trySend(leerModoOscuro())
        }
        preferencias.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { preferencias.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    /** Guarda la preferencia explícita del usuario (true = oscuro, false = claro). */
    fun establecerModoOscuro(valor: Boolean) {
        preferencias.edit().putBoolean(CLAVE_MODO_OSCURO, valor).apply()
    }

    /** Vuelve a seguir el tema del sistema operativo. */
    fun seguirSistema() {
        preferencias.edit().remove(CLAVE_MODO_OSCURO).apply()
    }

    private fun leerModoOscuro(): Boolean? =
        if (preferencias.contains(CLAVE_MODO_OSCURO)) preferencias.getBoolean(CLAVE_MODO_OSCURO, false) else null

    companion object {
        private const val CLAVE_MODO_OSCURO = "modo_oscuro"
    }
}
