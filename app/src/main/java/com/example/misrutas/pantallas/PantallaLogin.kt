package com.example.misrutas.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
fun PantallaLogin(
    cargando: Boolean,
    error: String?,
    alEntrar: (email: String, clave: String) -> Unit,
    alEntrarConGoogle: () -> Unit,
    alIrARegistro: () -> Unit,
    alIrARecuperar: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var mostrarErrores by rememberSaveable { mutableStateOf(false) }
    val errorEmail = if (!email.contains("@")) "Introduce un correo válido" else null
    val errorClave = if (clave.length < 6) "La contraseña debe tener al menos 6 caracteres" else null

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
                titulo = "Inicia sesión",
                texto = "Entra para ver y apuntar tus visitas."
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

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            BotonAcceso(
                texto = "Entrar",
                cargando = cargando,
                alPulsar = {
                    mostrarErrores = true
                    if (errorEmail == null && errorClave == null) alEntrar(email.trim(), clave)
                }
            )

            SeparadorO()

            OutlinedButton(
                onClick = alEntrarConGoogle,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Continuar con Google")
            }

            TextButton(onClick = alIrARecuperar) {
                Text("¿Has olvidado la contraseña?")
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("¿No tienes cuenta?")
                TextButton(onClick = alIrARegistro) {
                    Text("Crear una cuenta")
                }
            }
        }
    }
}