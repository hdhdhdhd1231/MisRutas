package com.example.misrutas.datos

import com.example.misrutas.modelo.LugarComun


object LugarComunRepository {
    private val lugares = listOf(
        LugarComun(
            nombre = "Sierra Nevada",
            zona = "Granada",
            categoria = "Montaña",
            valoracion = 5,
            descripcion = "Rutas de alta montaña con vistas a todo el sur. En invierno hay nieve."
        ),
        LugarComun(
            nombre = "Picos de Europa",
            zona = "Asturias",
            categoria = "Montaña",
            valoracion = 4,
            descripcion = "Lagos, desfiladeros y senderos para todos los niveles."
        ),
        LugarComun(
            nombre = "Playa de Bolonia",
            zona = "Cádiz",
            categoria = "Playa",
            valoracion = 5,
            descripcion = "Gran duna y aguas claras. Muy recomendable ir temprano."
        ),
        LugarComun(
            nombre = "Playa de los Muertos",
            zona = "Almería",
            categoria = "Playa",
            valoracion = 4,
            descripcion = "Cala virgen con bajada a pie. Llevar agua y calzado cómodo."
        ),
        LugarComun(
            nombre = "Alhambra",
            zona = "Granada",
            categoria = "Ciudad",
            valoracion = 5,
            descripcion = "Palacios y jardines nazaríes. Hay que reservar la entrada."
        ),
        LugarComun(
            nombre = "Mezquita de Córdoba",
            zona = "Córdoba",
            categoria = "Ciudad",
            valoracion = 4,
            descripcion = "Monumento imprescindible en pleno casco histórico."
        )
    )

    fun obtenerLugares(): List<LugarComun> = lugares
}