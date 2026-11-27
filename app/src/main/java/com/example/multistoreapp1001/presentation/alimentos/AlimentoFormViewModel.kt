package com.example.multistoreapp1001.presentation.alimentos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.multistoreapp1001.data.repository.AlimentoRepository
import com.example.multistoreapp1001.domain.model.Alimento
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.domain.validacion.ValidadorAlimento
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class AlimentoFormState(
    val nombre: String = "",
    val calorias: String = "",
    val proteinas: String = "",
    val carbohidratos: String = "",
    val grasas: String = "",
    val error: String? = null,
    val cargando: Boolean = false,
    val guardado: Boolean = false
)

@HiltViewModel
class AlimentoFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorio: AlimentoRepository
) : ViewModel() {

    /** Id del alimento que se edita, o null cuando se está creando uno nuevo. */
    private val idEdicion: String? = savedStateHandle.get<String>("id")?.takeIf { it != "nuevo" }
    val esEdicion: Boolean = idEdicion != null

    private val _estado = MutableStateFlow(AlimentoFormState())
    val estado: StateFlow<AlimentoFormState> = _estado.asStateFlow()

    init {
        if (idEdicion != null) {
            _estado.update { it.copy(cargando = true) }
            repositorio.obtenerAlimento(idEdicion) { alimento ->
                if (alimento != null) {
                    _estado.update {
                        it.copy(
                            nombre = alimento.nombre,
                            calorias = formatearNumero(alimento.calorias),
                            proteinas = formatearNumero(alimento.proteinas),
                            carbohidratos = formatearNumero(alimento.carbohidratos),
                            grasas = formatearNumero(alimento.grasas),
                            cargando = false
                        )
                    }
                } else {
                    _estado.update { it.copy(cargando = false, error = "No se encontró el alimento.") }
                }
            }
        }
    }

    fun onNombre(valor: String) = _estado.update { it.copy(nombre = valor, error = null) }
    fun onCalorias(valor: String) = _estado.update { it.copy(calorias = valor, error = null) }
    fun onProteinas(valor: String) = _estado.update { it.copy(proteinas = valor, error = null) }
    fun onCarbohidratos(valor: String) = _estado.update { it.copy(carbohidratos = valor, error = null) }
    fun onGrasas(valor: String) = _estado.update { it.copy(grasas = valor, error = null) }

    fun guardar() {
        val actual = _estado.value
        val error = ValidadorAlimento.validar(
            actual.nombre, actual.calorias, actual.proteinas, actual.carbohidratos, actual.grasas
        )
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }

        val alimento = Alimento(
            id = idEdicion ?: "",
            nombre = actual.nombre.trim(),
            calorias = ValidadorAlimento.parsearNumero(actual.calorias) ?: 0.0,
            proteinas = ValidadorAlimento.parsearNumero(actual.proteinas) ?: 0.0,
            carbohidratos = ValidadorAlimento.parsearNumero(actual.carbohidratos) ?: 0.0,
            grasas = ValidadorAlimento.parsearNumero(actual.grasas) ?: 0.0
        )

        if (repositorio.guardarAlimento(alimento)) {
            _estado.update { it.copy(guardado = true) }
        } else {
            _estado.update { it.copy(error = "Inicia sesión para guardar alimentos.") }
        }
    }
}
