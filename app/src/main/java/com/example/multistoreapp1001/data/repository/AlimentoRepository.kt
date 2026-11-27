package com.example.multistoreapp1001.data.repository

import android.util.Log
import com.example.multistoreapp1001.domain.model.Alimento
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ResultadoAlimentos {
    data class Exito(val alimentos: List<Alimento>) : ResultadoAlimentos
    data class Fallo(val mensaje: String) : ResultadoAlimentos
}

/**
 * Catálogo de alimentos de cada usuario, guardado en Firestore en
 * usuarios/{uid}/alimentos/{idAlimento}.
 */
@Singleton
class AlimentoRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    private fun coleccion(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("usuarios").document(uid).collection("alimentos")
    }

    /** Emite la lista completa y se vuelve a emitir cada vez que algo cambia (también sin internet). */
    fun observarAlimentos(): Flow<ResultadoAlimentos> = callbackFlow {
        val coleccion = coleccion()
        if (coleccion == null) {
            trySend(ResultadoAlimentos.Fallo("Inicia sesión para ver tus alimentos."))
            close()
            return@callbackFlow
        }

        val registro = coleccion.addSnapshotListener { instantanea, error ->
            if (error != null) {
                trySend(ResultadoAlimentos.Fallo(mensajeDeError(error)))
                return@addSnapshotListener
            }
            val lista = instantanea?.documents
                ?.mapNotNull { it.aAlimento() }
                ?.sortedBy { it.nombre.lowercase() }
                ?: emptyList()
            trySend(ResultadoAlimentos.Exito(lista))
        }
        awaitClose { registro.remove() }
    }

    fun obtenerAlimento(id: String, onResult: (Alimento?) -> Unit) {
        val coleccion = coleccion()
        if (coleccion == null) {
            onResult(null)
            return
        }
        coleccion.document(id).get()
            .addOnSuccessListener { documento -> onResult(documento.aAlimento()) }
            .addOnFailureListener { onResult(null) }
    }

    /**
     * Crea el alimento (si [Alimento.id] está vacío) o actualiza el existente.
     * Devuelve false si no hay sesión iniciada. La escritura se guarda de inmediato en el
     * dispositivo y Firestore la sincroniza cuando hay conexión.
     */
    fun guardarAlimento(alimento: Alimento): Boolean {
        val coleccion = coleccion() ?: return false
        val datos = mutableMapOf<String, Any>(
            "nombre" to alimento.nombre.trim(),
            "calorias" to alimento.calorias,
            "proteinas" to alimento.proteinas,
            "carbohidratos" to alimento.carbohidratos,
            "grasas" to alimento.grasas,
            "actualizadoEn" to FieldValue.serverTimestamp()
        )
        val tarea = if (alimento.id.isEmpty()) {
            datos["creadoEn"] = FieldValue.serverTimestamp()
            coleccion.add(datos)
        } else {
            coleccion.document(alimento.id).set(datos, SetOptions.merge())
        }
        tarea.addOnFailureListener { Log.e("AlimentoRepository", "No se pudo guardar el alimento", it) }
        return true
    }

    /** Elimina un alimento del catálogo. Devuelve false si no hay sesión iniciada. */
    fun eliminarAlimento(id: String): Boolean {
        val coleccion = coleccion() ?: return false
        coleccion.document(id).delete()
            .addOnFailureListener { Log.e("AlimentoRepository", "No se pudo eliminar el alimento", it) }
        return true
    }

    private fun DocumentSnapshot.aAlimento(): Alimento? {
        val nombre = getString("nombre") ?: return null
        return Alimento(
            id = id,
            nombre = nombre,
            calorias = getDouble("calorias") ?: 0.0,
            proteinas = getDouble("proteinas") ?: 0.0,
            carbohidratos = getDouble("carbohidratos") ?: 0.0,
            grasas = getDouble("grasas") ?: 0.0
        )
    }

    private fun mensajeDeError(error: FirebaseFirestoreException): String = when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sin permiso para leer tus alimentos. Revisa las reglas de Firestore y que hayas iniciado sesión."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "No se encontró la base de datos. Verifica que creaste Cloud Firestore en la consola de Firebase."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sin conexión. Se muestran los datos guardados en el dispositivo."
        else -> "No se pudieron cargar los alimentos. Inténtalo de nuevo."
    }
}
