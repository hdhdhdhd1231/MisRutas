package com.example.misrutas.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun PantallaRegistro(
    cargando: Boolean,
    error: String?,
    alRegistrar: (email: String, clave: String) -> Unit,
    alVolver: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var repetirClave by rememberSaveable { mutableStateOf("") }
    var mostrarErrores by rememberSaveable { mutableStateOf(false) }
    val errorEmail = if (!email.contains("@")) "Introduce un correo válido" else null
    val errorClave = if (clave.length < 6) "La contraseña debe tener al menos 6 caracteres" else null
    val errorRepetir = if (repetirClave != clave) "Las contraseñas no coinciden" else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        CabeceraAcceso()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TituloAcceso(
                titulo = "Crea tu cuenta",
                texto = "Empieza a guardar los sitios que visitas."
            )
            CampoCorreo(
                valor = email,
                alCambiar = { email = it },
                error = if (mostrarErrores) errorEmail else null
            )
            CampoClave(
                valor = clave,
                alCambiar = { clave = it },
                etiqueta = "Contraseña",
                error = if (mostrarErrores) errorClave else null
            )
            CampoClave(
                valor = repetirClave,
                alCambiar = { repetirClave = it },
                etiqueta = "Repetir contraseña",
                error = if (mostrarErrores) errorRepetir else null
            )

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            BotonAcceso(
                texto = "Crear cuenta",
                cargando = cargando,
                alPulsar = {
                    mostrarErrores = true
                    if (errorEmail == null && errorClave == null && errorRepetir == null) alRegistrar(email.trim(), clave)
                }
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("¿Ya tienes cuenta?")
                TextButton(onClick = alVolver) {
                    Text("Inicia sesión")
                }
            }
        }
    }
}