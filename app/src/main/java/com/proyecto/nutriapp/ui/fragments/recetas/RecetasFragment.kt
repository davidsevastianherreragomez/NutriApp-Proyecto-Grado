package com.proyecto.nutriapp.ui.fragments.recetas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.database.*
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.Receta

class RecetasFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dbRef: DatabaseReference
    private lateinit var listaRecetas: MutableList<Receta>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_recetas, container, false)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbarRecetas)
        toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        recyclerView = view.findViewById(R.id.recyclerRecetas)
        recyclerView.layoutManager = LinearLayoutManager(context)
        listaRecetas = mutableListOf()

        // Obtener la categoría desde el bundle
        val categoria = arguments?.getString("categoria") ?: "baja_azucar"
        println("🔥 CATEGORÍA ENVIADA AL ADAPTADOR: $categoria")

        toolbar.title = when (categoria) {
            "baja_azucar" -> "Recetas bajas en azúcar"
            "oncologicos" -> "Alimentacion Saludable Oncológica"
            "sin_gluten" -> "Opciones sin gluten"
            "balanceadas" -> "Recetas balanceadas y ligeras"
            else -> "Recetas"
        }

        // Leer desde Firebase
        dbRef = FirebaseDatabase.getInstance().getReference("recetas").child(categoria)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaRecetas.clear()
                for (recetaSnap in snapshot.children) {
                    val receta = recetaSnap.getValue(Receta::class.java)
                    receta?.let {
                        it.id = recetaSnap.key
                        listaRecetas.add(it)
                    }
                }
                recyclerView.adapter = RecetasAdapter(listaRecetas, "recetas")
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Error al cargar recetas", Toast.LENGTH_SHORT).show()
            }
        })

        return view
    }
}
