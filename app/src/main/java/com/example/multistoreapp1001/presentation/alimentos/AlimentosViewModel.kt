package com.example.multistoreapp1001.presentation.alimentos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.repository.AlimentoRepository
import com.example.multistoreapp1001.data.repository.ResultadoAlimentos
import com.example.multistoreapp1001.domain.model.Alimento
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AlimentosUiState(
    val cargando: Boolean = true,
    val alimentos: List<Alimento> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AlimentosViewModel @Inject constructor(
    private val repositorio: AlimentoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AlimentosUiState())
    val estado: StateFlow<AlimentosUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarAlimentos().collect { resultado ->
                when (resultado) {
                    is ResultadoAlimentos.Exito ->
                        _estado.value = AlimentosUiState(cargando = false, alimentos = resultado.alimentos)
                    is ResultadoAlimentos.Fallo ->
                        _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
                }
            }
        }
    }

    /** Elimina el alimento del catálogo; no afecta los consumos ya registrados con él. */
    fun eliminar(alimento: Alimento) {
        if (!repositorio.eliminarAlimento(alimento.id)) {
            _estado.update { it.copy(error = "Inicia sesión para eliminar alimentos.") }
        }
    }
}
