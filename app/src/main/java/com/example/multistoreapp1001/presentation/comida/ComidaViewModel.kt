package com.example.multistoreapp1001.presentation.comida

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.repository.AlimentoRepository
import com.example.multistoreapp1001.data.repository.ConsumoRepository
import com.example.multistoreapp1001.data.repository.ResultadoAlimentos
import com.example.multistoreapp1001.data.repository.ResultadoConsumos
import com.example.multistoreapp1001.domain.model.Alimento
import com.example.multistoreapp1001.domain.model.Consumo
import com.example.multistoreapp1001.domain.model.TipoComida
import com.example.multistoreapp1001.domain.model.fechaDeHoyIso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ComidaUiState(
    val cargando: Boolean = true,
    /** Alimentos ya agregados a esta comida hoy. */
    val consumos: List<Consumo> = emptyList(),
    /** Catálogo completo, para elegir qué agregar. */
    val alimentos: List<Alimento> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ComidaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val consumoRepositorio: ConsumoRepository,
    alimentoRepositorio: AlimentoRepository
) : ViewModel() {

    val tipo: TipoComida =
        TipoComida.entries.firstOrNull { it.nombre == savedStateHandle.get<String>("nombre") }
            ?: TipoComida.DESAYUNO

    private val fecha = fechaDeHoyIso()

    private val _estado = MutableStateFlow(ComidaUiState())
    val estado: StateFlow<ComidaUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                consumoRepositorio.observarConsumos(fecha),
                alimentoRepositorio.observarAlimentos()
            ) { consumos, alimentos -> Pair(consumos, alimentos) }
                .collect { (consumos, alimentos) ->
                    val error = (consumos as? ResultadoConsumos.Fallo)?.mensaje
                        ?: (alimentos as? ResultadoAlimentos.Fallo)?.mensaje
                    _estado.value = ComidaUiState(
                        cargando = false,
                        consumos = (consumos as? ResultadoConsumos.Exito)?.consumos.orEmpty()
                            .filter { it.comida == tipo }
                            .sortedBy { it.nombre.lowercase() },
                        alimentos = (alimentos as? ResultadoAlimentos.Exito)?.alimentos.orEmpty(),
                        error = error
                    )
                }
        }
    }

    /** Agrega [gramos] de [alimento] a esta comida; se copian sus valores base por 100 g. */
    fun agregar(alimento: Alimento, gramos: Double) {
        val consumo = Consumo(
            fecha = fecha,
            comida = tipo,
            alimentoId = alimento.id,
            nombre = alimento.nombre,
            gramos = gramos,
            caloriasBase = alimento.calorias,
            proteinasBase = alimento.proteinas,
            carbohidratosBase = alimento.carbohidratos,
            grasasBase = alimento.grasas
        )
        avisarSiFalla(consumoRepositorio.agregarConsumo(consumo))
    }

    fun cambiarGramos(consumo: Consumo, gramos: Double) {
        avisarSiFalla(consumoRepositorio.actualizarGramos(consumo.id, gramos))
    }

    fun eliminar(consumo: Consumo) {
        avisarSiFalla(consumoRepositorio.eliminarConsumo(consumo.id))
    }

    private fun avisarSiFalla(exito: Boolean) {
        if (!exito) _estado.update { it.copy(error = "Inicia sesión para guardar tus consumos.") }
    }
}
