package com.example.multistoreapp1001.data.repository

import android.util.Log
import com.example.multistoreapp1001.domain.model.Consumo
import com.example.multistoreapp1001.domain.model.TipoComida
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

sealed interface ResultadoConsumos {
    data class Exito(val consumos: List<Consumo>) : ResultadoConsumos
    data class Fallo(val mensaje: String) : ResultadoConsumos
}

/**
 * Alimentos consumidos en cada comida, guardados en Firestore en
 * usuarios/{uid}/consumos/{idConsumo}. Cada consumo lleva la fecha (aaaa-MM-dd)
 * para poder consultar un día completo.
 */
@Singleton
class ConsumoRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    private fun coleccion(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("usuarios").document(uid).collection("consumos")
    }

    /** Emite los consumos de [fecha] y vuelve a emitir cada vez que cambian (también sin conexión). */
    fun observarConsumos(fecha: String): Flow<ResultadoConsumos> = callbackFlow {
        val coleccion = coleccion()
        if (coleccion == null) {
            trySend(ResultadoConsumos.Fallo("Inicia sesión para ver tus consumos."))
            close()
            return@callbackFlow
        }

        val registro = coleccion.whereEqualTo("fecha", fecha)
            .addSnapshotListener { instantanea, error ->
                if (error != null) {
                    trySend(ResultadoConsumos.Fallo(mensajeDeError(error)))
                    return@addSnapshotListener
                }
                val lista = instantanea?.documents?.mapNotNull { it.aConsumo() } ?: emptyList()
                trySend(ResultadoConsumos.Exito(lista))
            }
        awaitClose { registro.remove() }
    }

    /** Guarda un consumo nuevo. Devuelve false si no hay sesión iniciada. */
    fun agregarConsumo(consumo: Consumo): Boolean {
        val coleccion = coleccion() ?: return false
        val datos = mapOf(
            "fecha" to consumo.fecha,
            "comida" to consumo.comida.name,
            "alimentoId" to consumo.alimentoId,
            "nombre" to consumo.nombre,
            "gramos" to consumo.gramos,
            "caloriasBase" to consumo.caloriasBase,
            "proteinasBase" to consumo.proteinasBase,
            "carbohidratosBase" to consumo.carbohidratosBase,
            "grasasBase" to consumo.grasasBase,
            "creadoEn" to FieldValue.serverTimestamp(),
            "actualizadoEn" to FieldValue.serverTimestamp()
        )
        coleccion.add(datos)
            .addOnFailureListener { Log.e("ConsumoRepository", "No se pudo guardar el consumo", it) }
        return true
    }

    /** Cambia solo los gramos de un consumo; los totales se recalculan a partir de ellos. */
    fun actualizarGramos(id: String, gramos: Double): Boolean {
        val coleccion = coleccion() ?: return false
        coleccion.document(id)
            .update(mapOf("gramos" to gramos, "actualizadoEn" to FieldValue.serverTimestamp()))
            .addOnFailureListener { Log.e("ConsumoRepository", "No se pudo actualizar el consumo", it) }
        return true
    }

    fun eliminarConsumo(id: String): Boolean {
        val coleccion = coleccion() ?: return false
        coleccion.document(id).delete()
            .addOnFailureListener { Log.e("ConsumoRepository", "No se pudo eliminar el consumo", it) }
        return true
    }

    private fun DocumentSnapshot.aConsumo(): Consumo? {
        val comida = TipoComida.entries.firstOrNull { it.name == getString("comida") } ?: return null
        return Consumo(
            id = id,
            fecha = getString("fecha") ?: "",
            comida = comida,
            alimentoId = getString("alimentoId") ?: "",
            nombre = getString("nombre") ?: "",
            gramos = getDouble("gramos") ?: 0.0,
            caloriasBase = getDouble("caloriasBase") ?: 0.0,
            proteinasBase = getDouble("proteinasBase") ?: 0.0,
            carbohidratosBase = getDouble("carbohidratosBase") ?: 0.0,
            grasasBase = getDouble("grasasBase") ?: 0.0
        )
    }

    private fun mensajeDeError(error: FirebaseFirestoreException): String = when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sin permiso para leer tus consumos. Revisa las reglas de Firestore y que hayas iniciado sesión."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "No se encontró la base de datos. Verifica que creaste Cloud Firestore en la consola de Firebase."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sin conexión. Se muestran los datos guardados en el dispositivo."
        else -> "No se pudieron cargar los consumos. Inténtalo de nuevo."
    }
}
