package com.example.multistoreapp1001.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp1001.data.repository.AguaRepository
import com.example.multistoreapp1001.data.repository.ConsumoRepository
import com.example.multistoreapp1001.data.repository.MetasRepository
import com.example.multistoreapp1001.data.repository.PerfilRepository
import com.example.multistoreapp1001.data.repository.ResultadoAgua
import com.example.multistoreapp1001.data.repository.ResultadoConsumos
import com.example.multistoreapp1001.data.repository.ResultadoMetas
import com.example.multistoreapp1001.data.repository.ResultadoPerfil
import com.example.multistoreapp1001.domain.calculo.CalculadoraMacros
import com.example.multistoreapp1001.domain.model.Metas
import com.example.multistoreapp1001.domain.model.RegistroAgua
import com.example.multistoreapp1001.domain.model.ResumenDia
import com.example.multistoreapp1001.domain.model.fechaDeHoyIso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Calcula el resumen del día (anillos, calorías por comida y agua) a partir de los consumos
 * de hoy, y expone las metas configuradas por el usuario en Requerimientos.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val consumoRepositorio: ConsumoRepository,
    private val metasRepositorio: MetasRepository,
    private val aguaRepositorio: AguaRepository,
    private val perfilRepositorio: PerfilRepository
) : ViewModel() {

    private val fecha = fechaDeHoyIso()

    private val _resumen = MutableStateFlow(ResumenDia())
    val resumen: StateFlow<ResumenDia> = _resumen.asStateFlow()

    private val _metas = MutableStateFlow(Metas())
    val metas: StateFlow<Metas> = _metas.asStateFlow()

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _registrosAgua = MutableStateFlow<List<RegistroAgua>>(emptyList())
    val registrosAgua: StateFlow<List<RegistroAgua>> = _registrosAgua.asStateFlow()

    private data class Combinado(
        val resumen: ResumenDia,
        val metas: Metas,
        val nombre: String,
        val registrosAgua: List<RegistroAgua>
    )

    init {
        viewModelScope.launch {
            combine(
                consumoRepositorio.observarConsumos(fecha),
                metasRepositorio.observarMetas(),
                aguaRepositorio.observarAgua(fecha),
                perfilRepositorio.observarPerfil()
            ) { consumos, metas, agua, perfil ->
                val resumenConsumos = (consumos as? ResultadoConsumos.Exito)?.consumos.orEmpty()
                val registros = (agua as? ResultadoAgua.Exito)?.registros.orEmpty()
                val litrosAgua = registros.sumOf { it.litros }
                val metasActuales = (metas as? ResultadoMetas.Exito)?.metas ?: Metas()
                val nombreActual = (perfil as? ResultadoPerfil.Exito)?.perfil?.nombre.orEmpty()
                Combinado(
                    resumen = CalculadoraMacros.resumen(resumenConsumos).copy(aguaLitros = litrosAgua),
                    metas = metasActuales,
                    nombre = nombreActual,
                    registrosAgua = registros
                )
            }.collect { combinado ->
                _resumen.value = combinado.resumen
                _metas.value = combinado.metas
                _nombre.value = combinado.nombre
                _registrosAgua.value = combinado.registrosAgua
            }
        }
    }

    /** Registra [litros] de agua consumida hoy (por ejemplo 0.25 por un vaso). */
    fun agregarAgua(litros: Double) {
        aguaRepositorio.agregarAgua(fecha, litros)
    }

    /** Elimina un registro de agua de hoy; el total y el porcentaje se recalculan solos. */
    fun eliminarAgua(registro: RegistroAgua) {
        aguaRepositorio.eliminarRegistro(registro.id)
    }
}
