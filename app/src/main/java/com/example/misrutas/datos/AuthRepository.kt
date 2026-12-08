package com.example.misrutas.datos

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.misrutas.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider


object AuthRepository {
    private val auth = FirebaseAuth.getInstance()

    fun haySesion(): Boolean = auth.currentUser != null

    fun correoActual(): String = auth.currentUser?.email ?: ""

    fun iniciarSesion(email: String, clave: String, alTerminar: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, clave).addOnCompleteListener { tarea ->
            alTerminar(if (tarea.isSuccessful) null else mensajeError(tarea.exception))
        }
    }

    suspend fun iniciarSesionConGoogle(context: Context, alTerminar: (String?) -> Unit) {
        try {
            val opcion = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id)).build()
            val peticion = GetCredentialRequest.Builder().addCredentialOption(opcion).build()
            val resultado = CredentialManager.create(context).getCredential(context, peticion)
            val token = GoogleIdTokenCredential.createFrom(resultado.credential.data).idToken
            auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).addOnCompleteListener { tarea ->
                alTerminar(if (tarea.isSuccessful) null else mensajeError(tarea.exception))
            }
        } catch (e: GetCredentialCancellationException) {
            alTerminar("Has cancelado el inicio de sesión con Google")
        } catch (e: Exception) {
            alTerminar("No se ha podido iniciar sesión con Google")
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

    suspend fun cerrarSesion(context: Context) {
        auth.signOut()
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            auth.signOut()
        }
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