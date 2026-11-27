package com.example.multistoreapp1001.presentation.requerimientos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.repository.MetasRepository
import com.example.multistoreapp1001.data.repository.ResultadoMetas
import com.example.multistoreapp1001.domain.model.Metas
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.domain.validacion.ValidadorAlimento
import com.example.multistoreapp1001.domain.validacion.ValidadorMetas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequerimientosUiState(
    val cargando: Boolean = true,
    val calorias: String = "",
    val proteinas: String = "",
    val carbohidratos: String = "",
    val grasas: String = "",
    val aguaLitros: String = "",
    val error: String? = null,
    val guardado: Boolean = false
)

/** Permite al usuario consultar y modificar sus metas diarias de calorías, macros y agua. */
@HiltViewModel
class RequerimientosViewModel @Inject constructor(
    private val repositorio: MetasRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RequerimientosUiState())
    val estado: StateFlow<RequerimientosUiState> = _estado.asStateFlow()

    /** true mientras no se haya tocado ningún campo, para no pisar lo que el usuario ya escribió. */
    private var cargaInicialHecha = false

    init {
        viewModelScope.launch {
            repositorio.observarMetas().collect { resultado ->
                when (resultado) {
                    is ResultadoMetas.Exito -> {
                        _estado.update {
                            if (!cargaInicialHecha) {
                                cargaInicialHecha = true
                                it.copy(
                                    cargando = false,
                                    calorias = formatearNumero(resultado.metas.calorias),
                                    proteinas = formatearNumero(resultado.metas.proteinas),
                                    carbohidratos = formatearNumero(resultado.metas.carbohidratos),
                                    grasas = formatearNumero(resultado.metas.grasas),
                                    aguaLitros = formatearNumero(resultado.metas.aguaLitros)
                                )
                            } else {
                                it.copy(cargando = false)
                            }
                        }
                    }
                    is ResultadoMetas.Fallo ->
                        _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
                }
            }
        }
    }

    fun onCalorias(valor: String) = _estado.update { it.copy(calorias = valor, error = null, guardado = false) }
    fun onProteinas(valor: String) = _estado.update { it.copy(proteinas = valor, error = null, guardado = false) }
    fun onCarbohidratos(valor: String) = _estado.update { it.copy(carbohidratos = valor, error = null, guardado = false) }
    fun onGrasas(valor: String) = _estado.update { it.copy(grasas = valor, error = null, guardado = false) }
    fun onAgua(valor: String) = _estado.update { it.copy(aguaLitros = valor, error = null, guardado = false) }

    fun restaurarPorDefecto() {
        val porDefecto = Metas()
        _estado.update {
            it.copy(
                calorias = formatearNumero(porDefecto.calorias),
                proteinas = formatearNumero(porDefecto.proteinas),
                carbohidratos = formatearNumero(porDefecto.carbohidratos),
                grasas = formatearNumero(porDefecto.grasas),
                aguaLitros = formatearNumero(porDefecto.aguaLitros),
                error = null,
                guardado = false
            )
        }
    }

    fun guardar() {
        val actual = _estado.value
        val error = ValidadorMetas.validar(
            actual.calorias, actual.proteinas, actual.carbohidratos, actual.grasas, actual.aguaLitros
        )
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }

        val metas = Metas(
            calorias = ValidadorAlimento.parsearNumero(actual.calorias) ?: 0.0,
            proteinas = ValidadorAlimento.parsearNumero(actual.proteinas) ?: 0.0,
            carbohidratos = ValidadorAlimento.parsearNumero(actual.carbohidratos) ?: 0.0,
            grasas = ValidadorAlimento.parsearNumero(actual.grasas) ?: 0.0,
            aguaLitros = ValidadorAlimento.parsearNumero(actual.aguaLitros) ?: 0.0
        )

        if (repositorio.guardarMetas(metas)) {
            _estado.update { it.copy(guardado = true) }
        } else {
            _estado.update { it.copy(error = "Inicia sesión para guardar tus requerimientos.") }
        }
    }
}
