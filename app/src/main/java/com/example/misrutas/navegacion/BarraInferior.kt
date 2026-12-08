package com.example.misrutas.navegacion

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavDestination


@Composable
fun BarraInferior(
    destino: NavDestination?,
    alPulsarSeccion: (Seccion) -> Unit
) {
    NavigationBar {
        for (seccion in seccionesMenu) {
            NavigationBarItem(
                selected = destino.esSeccion(seccion),
                onClick = { alPulsarSeccion(seccion) },
                icon = { Icon(seccion.icono, contentDescription = null) },
                label = { Text(seccion.titulo) }
            )
        }
    }
}