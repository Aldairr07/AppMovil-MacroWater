package com.example.multistoreapp1001.data.repository

import android.util.Log
import com.example.multistoreapp1001.domain.model.Perfil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ResultadoPerfil {
    data class Exito(val perfil: Perfil) : ResultadoPerfil
    data class Fallo(val mensaje: String) : ResultadoPerfil
}

/**
 * Datos personales del usuario (nombre, edad, peso, estatura), guardados en Firestore
 * en el mismo documento usuarios/{uid} que usan AuthRepository y MetasRepository.
 */
@Singleton
class PerfilRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    /** Emite el perfil actual y se vuelve a emitir cada vez que cambia (también sin conexión). */
    fun observarPerfil(): Flow<ResultadoPerfil> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(ResultadoPerfil.Fallo("Inicia sesión para ver tu perfil."))
            close()
            return@callbackFlow
        }

        val documento = firestore.collection("usuarios").document(uid)
        val registro = documento.addSnapshotListener { instantanea, error ->
            if (error != null) {
                trySend(ResultadoPerfil.Fallo(mensajeDeError(error)))
                return@addSnapshotListener
            }
            trySend(ResultadoPerfil.Exito(instantanea.aPerfil()))
        }
        awaitClose { registro.remove() }
    }

    /** Guarda los datos personales del usuario. Devuelve false si no hay sesión iniciada. */
    fun guardarPerfil(perfil: Perfil): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        val datos = mutableMapOf<String, Any>("nombre" to perfil.nombre.trim())
        if (perfil.edad != null) datos["edad"] = perfil.edad
        if (perfil.pesoKg != null) datos["pesoKg"] = perfil.pesoKg
        if (perfil.estaturaCm != null) datos["estaturaCm"] = perfil.estaturaCm

        firestore.collection("usuarios").document(uid).set(datos, SetOptions.merge())
            .addOnFailureListener { Log.e("PerfilRepository", "No se pudo guardar el perfil", it) }
        return true
    }

    private fun DocumentSnapshot?.aPerfil(): Perfil {
        if (this == null || !exists()) return Perfil()
        return Perfil(
            nombre = getString("nombre") ?: "",
            edad = getLong("edad")?.toInt(),
            pesoKg = getDouble("pesoKg"),
            estaturaCm = getDouble("estaturaCm")
        )
    }

    private fun mensajeDeError(error: FirebaseFirestoreException): String = when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sin permiso para leer tu perfil. Revisa las reglas de Firestore y que hayas iniciado sesión."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "No se encontró la base de datos. Verifica que creaste Cloud Firestore en la consola de Firebase."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sin conexión. Se muestran los datos guardados en el dispositivo."
        else -> "No se pudo cargar tu perfil. Inténtalo de nuevo."
    }
}
