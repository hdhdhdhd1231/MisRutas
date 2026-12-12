package com.example.misrutas.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.compose.material.icons.filled.Star


data class Seccion(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

val seccionesMenu = listOf(
    Seccion(Rutas.INICIO, "Inicio", Icons.Default.Home),
    Seccion(Rutas.LISTA, "Mis visitas", Icons.Default.DateRange),
    Seccion(Rutas.COMUNES, "Recomendados", Icons.Default.Star)
)

fun NavDestination?.esSeccion(seccion: Seccion): Boolean = this?.route == seccion.ruta

fun NavDestination?.esNivelSuperior(): Boolean = seccionesMenu.any { this.esSeccion(it) }

fun NavController.irASeccion(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}