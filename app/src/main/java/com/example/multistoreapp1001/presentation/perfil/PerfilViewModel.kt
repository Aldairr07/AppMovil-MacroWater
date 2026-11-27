package com.example.multistoreapp1001.presentation.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.local.ThemePreferences
import com.example.multistoreapp1001.data.repository.AuthRepository
import com.example.multistoreapp1001.data.repository.PerfilRepository
import com.example.multistoreapp1001.data.repository.ResultadoPerfil
import com.example.multistoreapp1001.domain.model.Perfil
import com.example.multistoreapp1001.domain.validacion.ValidadorAlimento
import com.example.multistoreapp1001.domain.validacion.ValidadorPerfil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PerfilUiState(
    val cargando: Boolean = true,
    val correo: String? = null,
    val nombre: String = "",
    val edad: String = "",
    val pesoKg: String = "",
    val estaturaCm: String = "",
    val modoOscuro: Boolean? = null,
    val error: String? = null,
    val guardado: Boolean = false
)

/** Datos personales del usuario y preferencia de apariencia (modo oscuro / claro). */
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val perfilRepositorio: PerfilRepository,
    private val authRepository: AuthRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState(correo = authRepository.usuarioActual?.email))
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    private var cargaInicialHecha = false

    init {
        viewModelScope.launch {
            combine(
                perfilRepositorio.observarPerfil(),
                themePreferences.modoOscuro
            ) { perfil, modoOscuro -> Pair(perfil, modoOscuro) }
                .collect { (perfil, modoOscuro) ->
                    when (perfil) {
                        is ResultadoPerfil.Exito -> _estado.update {
                            if (!cargaInicialHecha) {
                                cargaInicialHecha = true
                                it.copy(
                                    cargando = false,
                                    nombre = perfil.perfil.nombre,
                                    edad = perfil.perfil.edad?.toString() ?: "",
                                    pesoKg = perfil.perfil.pesoKg?.let(::formatearSimple) ?: "",
                                    estaturaCm = perfil.perfil.estaturaCm?.let(::formatearSimple) ?: "",
                                    modoOscuro = modoOscuro
                                )
                            } else {
                                it.copy(cargando = false, modoOscuro = modoOscuro)
                            }
                        }
                        is ResultadoPerfil.Fallo -> _estado.update {
                            it.copy(cargando = false, error = perfil.mensaje, modoOscuro = modoOscuro)
                        }
                    }
                }
        }
    }

    fun onNombre(valor: String) = _estado.update { it.copy(nombre = valor, error = null, guardado = false) }
    fun onEdad(valor: String) = _estado.update { it.copy(edad = valor, error = null, guardado = false) }
    fun onPeso(valor: String) = _estado.update { it.copy(pesoKg = valor, error = null, guardado = false) }
    fun onEstatura(valor: String) = _estado.update { it.copy(estaturaCm = valor, error = null, guardado = false) }

    fun cambiarModoOscuro(valor: Boolean) {
        themePreferences.establecerModoOscuro(valor)
    }

    fun guardar() {
        val actual = _estado.value
        val error = ValidadorPerfil.validar(actual.nombre, actual.edad, actual.pesoKg, actual.estaturaCm)
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }

        val perfil = Perfil(
            nombre = actual.nombre.trim(),
            edad = actual.edad.trim().toIntOrNull(),
            pesoKg = ValidadorAlimento.parsearNumero(actual.pesoKg),
            estaturaCm = ValidadorAlimento.parsearNumero(actual.estaturaCm)
        )

        if (perfilRepositorio.guardarPerfil(perfil)) {
            _estado.update { it.copy(guardado = true) }
        } else {
            _estado.update { it.copy(error = "Inicia sesión para guardar tu perfil.") }
        }
    }

    private fun formatearSimple(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toInt().toString() else valor.toString()
}
