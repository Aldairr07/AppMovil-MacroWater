package com.example.multistoreapp1001.presentation.auth

import androidx.lifecycle.ViewModel
import com.example.multistoreapp1001.data.repository.AuthRepository
import com.example.multistoreapp1001.domain.validacion.ValidadorAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class AuthUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val sesionIniciada: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repositorio: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    fun iniciarSesion(correo: String, contrasena: String) {
        val error = ValidadorAuth.validarCorreo(correo) ?: ValidadorAuth.validarContrasena(contrasena)
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        repositorio.iniciarSesion(correo.trim(), contrasena) { mensaje -> resolver(mensaje) }
    }

    fun registrar(correo: String, contrasena: String, confirmacion: String) {
        val error = ValidadorAuth.validarCorreo(correo)
            ?: ValidadorAuth.validarContrasena(contrasena)
            ?: ValidadorAuth.validarConfirmacion(contrasena, confirmacion)
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        repositorio.registrar(correo.trim(), contrasena) { mensaje -> resolver(mensaje) }
    }

    private fun resolver(mensajeError: String?) {
        _estado.update {
            if (mensajeError == null) it.copy(cargando = false, error = null, sesionIniciada = true)
            else it.copy(cargando = false, error = mensajeError)
        }
    }

    fun limpiarError() {
        _estado.update { it.copy(error = null) }
    }

    /** Se llama después de navegar, para no repetir la navegación. */
    fun sesionAtendida() {
        _estado.update { it.copy(sesionIniciada = false) }
    }

    fun correoActual(): String? = repositorio.usuarioActual?.email

    fun cerrarSesion() = repositorio.cerrarSesion()
}
