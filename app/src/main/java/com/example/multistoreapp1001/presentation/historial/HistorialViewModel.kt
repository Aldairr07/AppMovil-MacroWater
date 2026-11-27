package com.example.multistoreapp1001.presentation.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.repository.AguaRepository
import com.example.multistoreapp1001.data.repository.ConsumoRepository
import com.example.multistoreapp1001.data.repository.MetasRepository
import com.example.multistoreapp1001.data.repository.ResultadoAgua
import com.example.multistoreapp1001.data.repository.ResultadoConsumos
import com.example.multistoreapp1001.data.repository.ResultadoMetas
import com.example.multistoreapp1001.domain.calculo.CalculadoraMacros
import com.example.multistoreapp1001.domain.model.Metas
import com.example.multistoreapp1001.domain.model.ResumenDia
import com.example.multistoreapp1001.domain.model.fechaDeHoyIso
import com.example.multistoreapp1001.domain.model.fechaSumarDias
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorialUiState(
    val cargando: Boolean = true,
    val fecha: String = fechaDeHoyIso(),
    val esHoy: Boolean = true,
    val resumen: ResumenDia = ResumenDia(),
    val metas: Metas = Metas(),
    val error: String? = null
)

/** Permite navegar día por día (sin pasarse de hoy) y consultar lo consumido cada día. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistorialViewModel @Inject constructor(
    private val consumoRepositorio: ConsumoRepository,
    private val aguaRepositorio: AguaRepository,
    private val metasRepositorio: MetasRepository
) : ViewModel() {

    private val _fecha = MutableStateFlow(fechaDeHoyIso())

    private val _estado = MutableStateFlow(HistorialUiState())
    val estado: StateFlow<HistorialUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            _fecha.flatMapLatest { fecha ->
                combine(
                    consumoRepositorio.observarConsumos(fecha),
                    aguaRepositorio.observarAgua(fecha),
                    metasRepositorio.observarMetas()
                ) { consumos, agua, metas -> Triple(consumos, agua, metas) }
            }.collect { (consumos, agua, metas) ->
                val error = (consumos as? ResultadoConsumos.Fallo)?.mensaje
                    ?: (agua as? ResultadoAgua.Fallo)?.mensaje
                    ?: (metas as? ResultadoMetas.Fallo)?.mensaje
                val resumenConsumos = (consumos as? ResultadoConsumos.Exito)?.consumos.orEmpty()
                val litrosAgua = (agua as? ResultadoAgua.Exito)?.registros?.sumOf { it.litros } ?: 0.0

                _estado.value = HistorialUiState(
                    cargando = false,
                    fecha = _fecha.value,
                    esHoy = _fecha.value == fechaDeHoyIso(),
                    resumen = CalculadoraMacros.resumen(resumenConsumos).copy(aguaLitros = litrosAgua),
                    metas = (metas as? ResultadoMetas.Exito)?.metas ?: Metas(),
                    error = error
                )
            }
        }
    }

    fun diaAnterior() {
        _fecha.value = fechaSumarDias(_fecha.value, -1)
        _estado.update { it.copy(cargando = true) }
    }

    fun diaSiguiente() {
        val siguiente = fechaSumarDias(_fecha.value, 1)
        if (siguiente <= fechaDeHoyIso()) {
            _fecha.value = siguiente
            _estado.update { it.copy(cargando = true) }
        }
    }
}
