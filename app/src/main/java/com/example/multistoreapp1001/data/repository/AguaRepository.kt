package com.example.multistoreapp1001.data.repository

import android.util.Log
import com.example.multistoreapp1001.domain.model.RegistroAgua
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ResultadoAgua {
    data class Exito(val registros: List<RegistroAgua>) : ResultadoAgua
    data class Fallo(val mensaje: String) : ResultadoAgua
}

/**
 * Registros de agua consumida, guardados en Firestore en usuarios/{uid}/registrosAgua/{id},
 * uno por cada vez que el usuario agrega agua (igual que los consumos de comida). El total de
 * un día se calcula sumando los litros de todos los registros con esa fecha, lo que permite
 * eliminar uno en particular y que el total se recalcule solo.
 */
@Singleton
class AguaRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    private fun coleccion(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("usuarios").document(uid).collection("registrosAgua")
    }

    /** Emite los registros de [fecha] y se vuelve a emitir con cada cambio (también sin conexión). */
    fun observarAgua(fecha: String): Flow<ResultadoAgua> = callbackFlow {
        val coleccion = coleccion()
        if (coleccion == null) {
            trySend(ResultadoAgua.Fallo("Inicia sesión para ver tu consumo de agua."))
            close()
            return@callbackFlow
        }

        val registro = coleccion.whereEqualTo("fecha", fecha)
            .addSnapshotListener { instantanea, error ->
                if (error != null) {
                    trySend(ResultadoAgua.Fallo(mensajeDeError(error)))
                    return@addSnapshotListener
                }
                val lista = instantanea?.documents?.mapNotNull { it.aRegistro() } ?: emptyList()
                trySend(ResultadoAgua.Exito(lista))
            }
        awaitClose { registro.remove() }
    }

    /** Agrega un nuevo registro de [litros] en [fecha]. Devuelve false si no hay sesión iniciada. */
    fun agregarAgua(fecha: String, litros: Double): Boolean {
        val coleccion = coleccion() ?: return false
        val datos = mapOf(
            "fecha" to fecha,
            "litros" to litros,
            "creadoEn" to FieldValue.serverTimestamp()
        )
        coleccion.add(datos)
            .addOnFailureListener { Log.e("AguaRepository", "No se pudo registrar el agua", it) }
        return true
    }

    /** Elimina un registro de agua. Devuelve false si no hay sesión iniciada. */
    fun eliminarRegistro(id: String): Boolean {
        val coleccion = coleccion() ?: return false
        coleccion.document(id).delete()
            .addOnFailureListener { Log.e("AguaRepository", "No se pudo eliminar el registro de agua", it) }
        return true
    }

    private fun DocumentSnapshot.aRegistro(): RegistroAgua? {
        val litros = getDouble("litros") ?: return null
        return RegistroAgua(
            id = id,
            fecha = getString("fecha") ?: "",
            litros = litros
        )
    }

    private fun mensajeDeError(error: FirebaseFirestoreException): String = when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sin permiso para leer tu consumo de agua. Revisa las reglas de Firestore y que hayas iniciado sesión."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "No se encontró la base de datos. Verifica que creaste Cloud Firestore en la consola de Firebase."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sin conexión. Se muestra el agua guardada en el dispositivo."
        else -> "No se pudo cargar el consumo de agua. Inténtalo de nuevo."
    }
}
