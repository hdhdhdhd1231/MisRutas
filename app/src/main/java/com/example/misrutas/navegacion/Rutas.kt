package com.example.misrutas.navegacion


object Rutas {
    const val AUTH = "auth"
    const val PRINCIPAL = "principal"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR_CLAVE = "recuperar_clave"
    const val INICIO = "inicio"
    const val LISTA = "lista"
    const val DETALLE = "detalle/{visitaId}"
    const val COMUNES = "comunes"

    fun detalle(visitaId: String) = "detalle/$visitaId"
}