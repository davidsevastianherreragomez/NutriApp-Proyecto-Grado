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

        val categoria = arguments?.getString("categoria") ?: "baja_azucar"

        toolbar.title = when (categoria) {
            "baja_azucar" -> "Recetas bajas en azúcar"
            "oncologicos" -> "Alimentación saludable oncológica"
            "sin_gluten" -> "Opciones sin gluten"
            "balanceadas" -> "Recetas balanceadas y ligeras"
            "todas" -> "Todas las recetas saludables"
            else -> "Recetas"
        }

        if (categoria == "todas") {
            cargarTodasLasRecetas()
        } else {
            cargarRecetasPorCategoria(categoria)
        }

        return view
    }

    private fun cargarRecetasPorCategoria(categoria: String) {
        val dbRef = FirebaseDatabase.getInstance()
            .getReference("recetas")
            .child(categoria)

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaRecetas.clear()

                for (recetaSnap in snapshot.children) {
                    val receta = recetaSnap.getValue(Receta::class.java)
                    receta?.let {
                        it.id = recetaSnap.key
                        it.categoria = categoria
                        listaRecetas.add(it)
                    }
                }

                recyclerView.adapter = RecetasAdapter(listaRecetas, categoria)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    requireContext(),
                    "Error al cargar recetas",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun cargarTodasLasRecetas() {
        val categorias = listOf(
            "baja_azucar",
            "oncologicos",
            "sin_gluten",
            "balanceadas"
        )

        val dbRef = FirebaseDatabase.getInstance().getReference("recetas")

        listaRecetas.clear()
        var categoriasCargadas = 0

        categorias.forEach { categoriaActual ->
            dbRef.child(categoriaActual)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        categoriasCargadas++

                        for (recetaSnap in snapshot.children) {
                            val receta = recetaSnap.getValue(Receta::class.java)
                            receta?.let {
                                it.id = recetaSnap.key
                                it.categoria = categoriaActual
                                listaRecetas.add(it)
                            }
                        }

                        if (categoriasCargadas == categorias.size) {
                            recyclerView.adapter = RecetasAdapter(listaRecetas, "todas")
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        categoriasCargadas++

                        Toast.makeText(
                            requireContext(),
                            "Error al cargar recetas",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (categoriasCargadas == categorias.size) {
                            recyclerView.adapter = RecetasAdapter(listaRecetas, "todas")
                        }
                    }
                })
        }
    }
}