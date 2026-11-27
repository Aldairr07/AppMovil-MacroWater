package com.example.multistoreapp1001.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Acceso a Firebase Authentication y al documento del usuario en Firestore.
 * Las pantallas nunca llaman a Firebase directamente, solo a este repositorio.
 *
 * Cada operación avisa su resultado con [onResult]: null si salió bien,
 * o el mensaje de error en español si falló.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    val usuarioActual: FirebaseUser?
        get() = auth.currentUser

    fun iniciarSesion(correo: String, contrasena: String, onResult: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) onResult(null)
                else onResult(mensajeDeError(tarea.exception))
            }
    }

    fun registrar(correo: String, contrasena: String, onResult: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    // Se crea el documento del usuario en Firestore: usuarios/{uid}
                    val uid = tarea.result?.user?.uid
                    if (uid != null) {
                        firestore.collection("usuarios").document(uid).set(
                            mapOf(
                                "correo" to correo,
                                "creadoEn" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    onResult(null)
                } else {
                    onResult(mensajeDeError(tarea.exception))
                }
            }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    private fun mensajeDeError(e: Exception?): String = when (e) {
        // WeakPassword hereda de InvalidCredentials, por eso va primero.
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Usa al menos 6 caracteres."
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo."
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera un momento e inténtalo de nuevo."
        is FirebaseNetworkException -> "Sin conexión a internet. Revisa tu red e inténtalo de nuevo."
        else -> "No se pudo completar la operación. Inténtalo de nuevo."
    }
}
