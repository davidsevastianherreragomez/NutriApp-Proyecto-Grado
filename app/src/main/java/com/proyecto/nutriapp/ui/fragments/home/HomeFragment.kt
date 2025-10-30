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
        binding.textHome.text = "¡Hola, ${user.firstname}! 👋"
        binding.layoutCategories.removeAllViews()

        if (!user.enfermedades.isNullOrEmpty()) {
            user.enfermedades.forEach { enfermedad ->

                val cardView = androidx.cardview.widget.CardView(requireContext()).apply {
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 28, 0, 28)
                    layoutParams = params
                    radius = 45f
                    cardElevation = 10f
                    setCardBackgroundColor(Color.WHITE)
                    useCompatPadding = true
                    preventCornerOverlap = true
                    isClickable = true
                    isFocusable = true
                    foreground = android.graphics.drawable.RippleDrawable(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#22000000")),
                        null,
                        null
                    )
                }

                // Layout interno centrado
                val innerLayout = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(40, 40, 40, 40)
                    gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL
                }

                val icon = ImageView(requireContext()).apply {
                    val size = 110
                    val params = LinearLayout.LayoutParams(size, size)
                    params.setMargins(0, 0, 35, 0)
                    layoutParams = params
                    setImageResource(
                        when (enfermedad) {
                            "Diabetes" -> R.drawable.ic_diabetes
                            "Oncologicos" -> R.drawable.ic_heart
                            "Celiaquía" -> R.drawable.ic_gluten_free
                            "Obesidad" -> R.drawable.ic_weight
                            else -> R.drawable.ic_food
                        }
                    )
                }

                val text = TextView(requireContext()).apply {
                    textSize = 20f
                    setTextColor(Color.parseColor("#222222"))
                    setLineSpacing(6f, 1f)
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(10, 0, 10, 0)
                    setMaxLines(2)
                    isSingleLine = false
                    ellipsize = null
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                    text = when (enfermedad) {
                        "Diabetes" -> "Recetas bajas en azúcar"
                        "Oncologicos" -> "Alimentacion Saludable Oncologica"
                        "Celiaquía" -> "Opciones sin gluten"
                        "Obesidad" -> "Recetas balanceadas y ligeras"
                        else -> "Recomendaciones generales"
                    }
                }

                innerLayout.addView(icon)
                innerLayout.addView(text)
                cardView.addView(innerLayout)
                binding.layoutCategories.addView(cardView)

                cardView.setOnClickListener {
                    val categoria = when (enfermedad) {
                        "Diabetes" -> "baja_azucar"
                        "Oncologicos" -> "oncologicos"
                        "Celiaquía" -> "sin_gluten"
                        "Obesidad" -> "balanceadas"
                        else -> "general"
                    }

                    val bundle = Bundle().apply { putString("categoria", categoria) }
                    findNavController().navigate(
                        R.id.action_homeFragment_to_recetasFragment,
                        bundle
                    )
                }
            }
        } else {
            val noDataText = TextView(requireContext()).apply {
                text = "Aún no has seleccionado tus condiciones. Ve a Configuración ⚙️"
                setPadding(16, 16, 16, 16)
                textSize = 16f
                setTextColor(Color.parseColor("#555555"))
            }
            binding.layoutCategories.addView(noDataText)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
