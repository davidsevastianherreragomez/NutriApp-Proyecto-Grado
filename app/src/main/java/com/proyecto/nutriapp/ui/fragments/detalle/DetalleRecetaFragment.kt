package com.proyecto.nutriapp.ui.fragments.detalle

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.AlimentoReceta

class DetalleRecetaFragment : Fragment() {

    private lateinit var imgReceta: ImageView
    private lateinit var txtNombre: TextView
    private lateinit var txtDescripcion: TextView
    private lateinit var txtIngredientes: TextView
    private lateinit var btnFavorito: Button
    private lateinit var toolbar: MaterialToolbar
    private lateinit var favoritosRef: DatabaseReference
    private lateinit var layoutAlimentos: LinearLayout
    private lateinit var txtResumenNutricional: TextView
    private lateinit var btnGuardarConsumo: Button

    private var idReceta: String? = null
    private var uid: String? = null
    private var categoria: String? = null
    private var imagenUrl: String? = null

    private val alimentosSeleccionados = mutableListOf<AlimentoReceta>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_detalle_receta, container, false)

        // Inicialización de componentes
        toolbar = view.findViewById(R.id.toolbarDetalle)
        imgReceta = view.findViewById(R.id.imgDetalleReceta)
        txtNombre = view.findViewById(R.id.txtDetalleNombre)
        txtDescripcion = view.findViewById(R.id.txtDetalleDescripcion)
        txtIngredientes = view.findViewById(R.id.txtDetalleIngredientes)
        btnFavorito = view.findViewById(R.id.btnAgregarFavorito)
        layoutAlimentos = view.findViewById(R.id.layoutAlimentos)
        txtResumenNutricional = view.findViewById(R.id.txtResumenNutricional)
        btnGuardarConsumo = view.findViewById(R.id.btnGuardarConsumo)

        // Configuración de Toolbar
        toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        // Quitamos el título de la toolbar para que no tape la imagen, ya está en el TextView
        toolbar.title = ""

        // Recuperación de argumentos
        val nombre = arguments?.getString("nombre")
        val descripcion = arguments?.getString("descripcion")
        val ingredientes = arguments?.getString("ingredientes")
        imagenUrl = arguments?.getString("imagenUrl")
        idReceta = arguments?.getString("idReceta")
        categoria = arguments?.getString("categoria")

        // Asignación de datos a la UI
        txtNombre.text = nombre
        txtDescripcion.text = descripcion
        txtIngredientes.text = ingredientes

        Glide.with(this)
            .load(imagenUrl)
            .placeholder(R.drawable.ic_user_background) // Placeholder por si falla
            .into(imgReceta)

        uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null && idReceta != null && categoria != null) {
            favoritosRef = FirebaseDatabase.getInstance()
                .getReference("favoritos")
                .child(uid!!)
            verificarFavorito()
        }

        if (idReceta != null && categoria != null) {
            cargarAlimentosReceta()
        } else {
            txtResumenNutricional.text = "No se pudieron cargar los alimentos."
        }

        btnGuardarConsumo.setOnClickListener {
            guardarConsumoDiario()
        }

        btnFavorito.setOnClickListener {
            cambiarEstadoFavorito()
        }

        return view
    }

    private fun obtenerFavoritoKey(): String = "${categoria}_${idReceta}"

    private fun verificarFavorito() {
        val favoritoKey = obtenerFavoritoKey()
        favoritosRef.child(favoritoKey).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                btnFavorito.text = if (snapshot.exists()) "💚 En favoritos" else "❤️ Agregar a favoritos"
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun cambiarEstadoFavorito() {
        if (uid == null || idReceta == null || categoria == null) return

        val favoritoKey = obtenerFavoritoKey()
        favoritosRef.child(favoritoKey).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                favoritosRef.child(favoritoKey).removeValue().addOnSuccessListener {
                    btnFavorito.text = "❤️ Agregar a favoritos"
                    Toast.makeText(requireContext(), "Eliminado de favoritos", Toast.LENGTH_SHORT).show()
                }
            } else {
                val favoritoMap = hashMapOf(
                    "id" to idReceta,
                    "categoria" to categoria,
                    "nombre" to txtNombre.text.toString(),
                    "descripcion" to txtDescripcion.text.toString(),
                    "ingredientes" to txtIngredientes.text.toString(),
                    "imagenUrl" to imagenUrl
                )
                favoritosRef.child(favoritoKey).setValue(favoritoMap).addOnSuccessListener {
                    btnFavorito.text = "💚 En favoritos"
                    Toast.makeText(requireContext(), "Agregado a favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun cargarAlimentosReceta() {
        val ref = FirebaseDatabase.getInstance().getReference("recetas")
            .child(categoria!!).child(idReceta!!).child("alimentos")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                layoutAlimentos.removeAllViews()
                alimentosSeleccionados.clear()

                if (!snapshot.exists()) {
                    txtResumenNutricional.text = "Sin información nutricional detallada."
                    return
                }

                for (alimentoSnap in snapshot.children) {
                    val alimento = alimentoSnap.getValue(AlimentoReceta::class.java)
                    alimento?.let { item ->
                        val checkBox = CheckBox(requireContext()).apply {
                            text = "${item.nombre} (${item.calorias} kcal)"
                            textSize = 14f
                            setTextColor(Color.parseColor("#424242"))
                            setPadding(10, 20, 10, 20) // Más espacio para tocar

                            setOnCheckedChangeListener { _, isChecked ->
                                if (isChecked) alimentosSeleccionados.add(item)
                                else alimentosSeleccionados.remove(item)
                                actualizarResumenNutricional()
                            }
                        }
                        layoutAlimentos.addView(checkBox)
                    }
                }
                actualizarResumenNutricional()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun guardarConsumoDiario() {
        if (alimentosSeleccionados.isEmpty()) {
            Toast.makeText(requireContext(), "Selecciona lo que consumiste", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val fecha = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

        val totalCalorias = alimentosSeleccionados.sumOf { it.calorias ?: 0.0 }
        val totalProteinas = alimentosSeleccionados.sumOf { it.proteinas ?: 0.0 }

        val consumoMap = hashMapOf(
            "idReceta" to (idReceta ?: ""),
            "categoria" to (categoria ?: ""),
            "nombreReceta" to txtNombre.text.toString(),
            "calorias" to totalCalorias,
            "proteinas" to totalProteinas,
            "alimentos" to alimentosSeleccionados.map { it.nombre ?: "" }
        )

        FirebaseDatabase.getInstance().getReference("consumo_diario").child(userId).child(fecha).push()
            .setValue(consumoMap).addOnSuccessListener {
                Toast.makeText(requireContext(), "¡Consumo registrado! 💪", Toast.LENGTH_SHORT).show()
            }
    }

    private fun actualizarResumenNutricional() {
        val totalCal = alimentosSeleccionados.sumOf { it.calorias ?: 0.0 }
        val totalProt = alimentosSeleccionados.sumOf { it.proteinas ?: 0.0 }

        txtResumenNutricional.text = "🔥 Calorías: ${String.format("%.1f", totalCal)} kcal\n💪 Proteínas: ${String.format("%.1f", totalProt)} g"
    }
}