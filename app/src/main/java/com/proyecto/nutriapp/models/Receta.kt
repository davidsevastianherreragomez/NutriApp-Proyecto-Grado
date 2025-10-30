// com.proyecto.nutriapp.models.Receta.kt
package com.proyecto.nutriapp.models

data class Receta(
    var id: String? = null,
    var categoria: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val ingredientes: String? = null,
    val imagenUrl: String? = null
)