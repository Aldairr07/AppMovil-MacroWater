package com.example.multistoreapp1001.data.repository

import android.util.Log
import com.example.multistoreapp1001.domain.model.Metas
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

sealed interface ResultadoMetas {
    data class Exito(val metas: Metas) : ResultadoMetas
    data class Fallo(val mensaje: String) : ResultadoMetas
}

/**
 * Metas diarias del usuario (calorías, macronutrientes y agua), guardadas en Firestore
 * en el mismo documento usuarios/{uid} que usa AuthRepository. Si el usuario nunca las
 * configuró, se usan los valores por defecto de [Metas].
 */
@Singleton
class MetasRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    /** Emite las metas actuales y se vuelve a emitir cada vez que cambian (también sin conexión). */
    fun observarMetas(): Flow<ResultadoMetas> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(ResultadoMetas.Fallo("Inicia sesión para ver tus requerimientos."))
            close()
            return@callbackFlow
        }

        val documento = firestore.collection("usuarios").document(uid)
        val registro = documento.addSnapshotListener { instantanea, error ->
            if (error != null) {
                trySend(ResultadoMetas.Fallo(mensajeDeError(error)))
                return@addSnapshotListener
            }
            trySend(ResultadoMetas.Exito(instantanea.aMetas()))
        }
        awaitClose { registro.remove() }
    }

    /** Guarda las nuevas metas configuradas por el usuario. Devuelve false si no hay sesión iniciada. */
    fun guardarMetas(metas: Metas): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        val datos = mapOf(
            "metaCalorias" to metas.calorias,
            "metaProteinas" to metas.proteinas,
            "metaCarbohidratos" to metas.carbohidratos,
            "metaGrasas" to metas.grasas,
            "metaAguaLitros" to metas.aguaLitros
        )
        firestore.collection("usuarios").document(uid).set(datos, SetOptions.merge())
            .addOnFailureListener { Log.e("MetasRepository", "No se pudieron guardar las metas", it) }
        return true
    }

    private fun DocumentSnapshot?.aMetas(): Metas {
        val porDefecto = Metas()
        if (this == null || !exists()) return porDefecto
        return Metas(
            calorias = getDouble("metaCalorias") ?: porDefecto.calorias,
            proteinas = getDouble("metaProteinas") ?: porDefecto.proteinas,
            carbohidratos = getDouble("metaCarbohidratos") ?: porDefecto.carbohidratos,
            grasas = getDouble("metaGrasas") ?: porDefecto.grasas,
            aguaLitros = getDouble("metaAguaLitros") ?: porDefecto.aguaLitros
        )
    }

    private fun mensajeDeError(error: FirebaseFirestoreException): String = when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sin permiso para leer tus requerimientos. Revisa las reglas de Firestore y que hayas iniciado sesión."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "No se encontró la base de datos. Verifica que creaste Cloud Firestore en la consola de Firebase."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sin conexión. Se muestran los requerimientos guardados en el dispositivo."
        else -> "No se pudieron cargar los requerimientos. Inténtalo de nuevo."
    }
}
