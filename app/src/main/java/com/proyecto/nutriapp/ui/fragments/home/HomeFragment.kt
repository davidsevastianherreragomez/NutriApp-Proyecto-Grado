package com.proyecto.nutriapp.ui.fragments.home

import com.proyecto.nutriapp.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.proyecto.nutriapp.databinding.FragmentHomeBinding
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User
import androidx.navigation.fragment.findNavController
import android.graphics.Color
import android.widget.ImageView
import android.view.Gravity
import com.google.android.material.card.MaterialCardView

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        FireStoreClass().getUserDetails(this)
        return binding.root
    }

    fun userDetailsSuccess(user: User) {
        // Saludo personalizado
        binding.textHome.text = "¡Hola, ${user.firstname}! 👋"
        binding.layoutCategories.removeAllViews()

        if (!user.enfermedades.isNullOrEmpty()) {
            user.enfermedades.forEach { enfermedad ->

                // Tarjeta contenedora con estilo Material 3
                val cardView = MaterialCardView(requireContext()).apply {
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 40) // Margen inferior entre tarjetas
                    layoutParams = params
                    radius = 60f // Bordes redondeados
                    cardElevation = 4f
                    setCardBackgroundColor(Color.WHITE)
                    strokeWidth = 0
                    isClickable = true
                    isFocusable = true

                    // Efecto Ripple (al tocar)
                    val outValue = android.util.TypedValue()
                    context.theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
                    foreground = context.getDrawable(outValue.resourceId)
                }

                // Layout interno horizontal
                val innerLayout = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(50, 60, 50, 60)
                    gravity = Gravity.CENTER_VERTICAL
                }

                // Icono representativo
                val icon = ImageView(requireContext()).apply {
                    val size = 100
                    val params = LinearLayout.LayoutParams(size, size)
                    params.setMargins(0, 0, 45, 0)
                    layoutParams = params

                    // Color de la app para los iconos
                    setColorFilter(Color.parseColor("#2E7D32"))

                    setImageResource(
                        when (enfermedad) {
                            "Diabetes" -> R.drawable.ic_diabetes
                            "Oncologicos" -> R.drawable.ic_heart
                            "Celiaquía" -> R.drawable.ic_gluten_free
                            "Obesidad" -> R.drawable.ic_weight
                            "Ninguna" -> R.drawable.ic_food
                            else -> R.drawable.ic_food
                        }
                    )
                }

                // Contenedor de textos (Título y Subtítulo)
                val textContainer = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.VERTICAL // CORREGIDO: En mayúsculas
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                // Título: Aquí es donde cambiamos "Ninguna" por "Saludable" visualmente
                val title = TextView(requireContext()).apply {
                    textSize = 18f
                    setTextColor(Color.parseColor("#1A1C1E"))
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    text = if (enfermedad == "Ninguna") "Saludable" else enfermedad
                }

                // Subtítulo con descripción amigable
                val subText = TextView(requireContext()).apply {
                    textSize = 13f
                    setTextColor(Color.parseColor("#74777F"))
                    text = when (enfermedad) {
                        "Ninguna" -> "Platos equilibrados para todos"
                        "Diabetes" -> "Recetas bajas en azúcar"
                        "Oncologicos" -> "Alimentación oncológica"
                        "Celiaquía" -> "Opciones sin gluten"
                        "Obesidad" -> "Balanceadas y ligeras"
                        else -> "Explora nuestras recetas"
                    }
                }

                // Montaje de la vista
                textContainer.addView(title)
                textContainer.addView(subText)

                innerLayout.addView(icon)
                innerLayout.addView(textContainer)
                cardView.addView(innerLayout)
                binding.layoutCategories.addView(cardView)

                // Acción al hacer clic
                cardView.setOnClickListener {
                    val categoria = when (enfermedad) {
                        "Diabetes" -> "baja_azucar"
                        "Oncologicos" -> "oncologicos"
                        "Celiaquía" -> "sin_gluten"
                        "Obesidad" -> "balanceadas"
                        "Ninguna" -> "todas"
                        else -> "todas"
                    }

                    val bundle = Bundle().apply { putString("categoria", categoria) }
                    findNavController().navigate(
                        R.id.action_homeFragment_to_recetasFragment,
                        bundle
                    )
                }
            }
        } else {
            // Caso en el que el usuario no tenga enfermedades seleccionadas
            val noDataText = TextView(requireContext()).apply {
                text = "Personaliza tu plan en Configuración ⚙️"
                gravity = Gravity.CENTER
                setPadding(0, 100, 0, 0)
                textSize = 15f
                setTextColor(Color.parseColor("#74777F"))
            }
            binding.layoutCategories.addView(noDataText)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}