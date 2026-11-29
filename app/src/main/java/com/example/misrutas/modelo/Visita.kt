package com.example.misrutas.modelo

import java.util.UUID


data class Visita(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val fecha: String,
    val categoria: String,
    val valoracion: Int,
    val notas: String
)

val categorias = listOf("Montaña", "Playa", "Ciudad")