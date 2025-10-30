package com.proyecto.nutriapp.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: String = "",
    val firstname: String = "",
    val lastname: String = "",
    val email: String = "",
    val image: String = "",
    val gender: String = "",
    val profileCompleted: Int = 0,
    val enfermedades: List<String> = emptyList(),
    val peso: Double = 0.0
) : Parcelable

