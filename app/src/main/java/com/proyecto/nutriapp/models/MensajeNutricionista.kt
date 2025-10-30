package com.proyecto.nutriapp.models

data class MensajeNutricionista(
    var id: String? = null,
    val titulo: String? = null,
    val mensaje: String? = null,
    val fecha: Long? = null,
    val leido: Boolean? = false
)