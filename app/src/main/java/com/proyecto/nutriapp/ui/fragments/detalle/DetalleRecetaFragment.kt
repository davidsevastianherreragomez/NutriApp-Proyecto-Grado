package com.proyecto.nutriapp.ui.fragments.detalle

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.proyecto.nutriapp.R
import androidx.navigation.fragment.findNavController

class DetalleRecetaFragment : Fragment() {

    private lateinit var imgReceta: ImageView
    private lateinit var txtNombre: TextView
    private lateinit var txtDescripcion: TextView
    private lateinit var txtIngredientes: TextView
    private lateinit var btnFavorito: Button
    private lateinit var toolbar: MaterialToolbar
    private lateinit var favoritosRef: DatabaseReference
    private var idReceta: String? = null
    private var uid: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_detalle_receta, container, false)

        toolbar = view.findViewById(R.id.toolbarDetalle)
        imgReceta = view.findViewById(R.id.imgDetalleReceta)
        txtNombre = view.findViewById(R.id.txtDetalleNombre)
        txtDescripcion = view.findViewById(R.id.txtDetalleDescripcion)
        txtIngredientes = view.findViewById(R.id.txtDetalleIngredientes)
        btnFavorito = view.findViewById(R.id.btnAgregarFavorito)

        toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val nombre = arguments?.getString("nombre")
        val descripcion = arguments?.getString("descripcion")
        val ingredientes = arguments?.getString("ingredientes")
        val imagenUrl = arguments?.getString("imagenUrl")
        idReceta = arguments?.getString("idReceta")

        toolbar.title = nombre
        txtNombre.text = nombre
        txtDescripcion.text = descripcion
        txtIngredientes.text = ingredientes

        Glide.with(this)
            .load(imagenUrl)
            .into(imgReceta)

        uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null && idReceta != null) {
            favoritosRef = FirebaseDatabase.getInstance()
                .getReference("favoritos")
                .child(uid!!)

            verificarFavorito()
        }

        btnFavorito.setOnClickListener {
            if (uid != null && idReceta != null) {
                favoritosRef.child(idReceta!!).get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        favoritosRef.child(idReceta!!).removeValue()
                        btnFavorito.text = "❤️ Agregar a favoritos"
                    } else {
                        favoritosRef.child(idReceta!!).setValue(true)
                        btnFavorito.text = "💚 En favoritos"
                    }
                }
            }
        }

        return view
    }

    private fun verificarFavorito() {
        favoritosRef.child(idReceta!!).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                btnFavorito.text =
                    if (snapshot.exists()) "💚 En favoritos" else "❤️ Agregar a favoritos"
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
