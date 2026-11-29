package com.example.misrutas.datos

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException


object AuthRepository {
    private val auth = FirebaseAuth.getInstance()

    fun haySesion(): Boolean = auth.currentUser != null

    fun correoActual(): String = auth.currentUser?.email ?: ""

    fun iniciarSesion(email: String, clave: String, alTerminar: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, clave).addOnCompleteListener { tarea ->
            alTerminar(if (tarea.isSuccessful) null else mensajeError(tarea.exception))
        }
    }

    fun registrar(email: String, clave: String, alTerminar: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, clave).addOnCompleteListener { tarea ->
            alTerminar(if (tarea.isSuccessful) null else mensajeError(tarea.exception))
        }
    }

    fun recuperarClave(email: String, alTerminar: (String?) -> Unit) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener { tarea ->
            alTerminar(if (tarea.isSuccessful) null else mensajeError(tarea.exception))
        }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    private fun mensajeError(error: Exception?): String = when (error) {
        is FirebaseAuthWeakPasswordException -> "La contraseña es demasiado débil"
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo"
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo"
        is FirebaseNetworkException -> "Sin conexión a internet"
        is FirebaseTooManyRequestsException -> "Demasiados intentos, espera un momento"
        else -> "No se ha podido completar la operación"
    }
}