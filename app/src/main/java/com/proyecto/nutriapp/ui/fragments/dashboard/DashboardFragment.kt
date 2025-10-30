package com.proyecto.nutriapp.ui.fragments.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.Receta
import com.proyecto.nutriapp.ui.fragments.recetas.RecetasAdapter
import com.proyecto.nutriapp.utils.ProgressDialogUtil

class DashboardFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var txtMensajeVacio: TextView
    private lateinit var dbRefFavoritos: DatabaseReference
    private lateinit var dbRefRecetas: DatabaseReference
    private val listaFavoritos = mutableListOf<Receta>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        recyclerView = view.findViewById(R.id.recyclerFavoritos)
        txtMensajeVacio = view.findViewById(R.id.txtMensajeVacio)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return view

        dbRefFavoritos = FirebaseDatabase.getInstance().getReference("favoritos").child(uid)
        dbRefRecetas = FirebaseDatabase.getInstance().getReference("recetas")

        return view
    }

    override fun onResume() {
        super.onResume()
        cargarFavoritos()
    }

    private fun cargarFavoritos() {
        ProgressDialogUtil.show(requireContext(), "Cargando tus recetas favoritas...")
        dbRefFavoritos.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaFavoritos.clear()

                if (!snapshot.exists()) {
                    ProgressDialogUtil.hide()
                    mostrarMensajeVacio(true)
                    return
                }

                val favoritosIds = snapshot.children.mapNotNull { it.key }
                val categorias = listOf("baja_azucar", "oncologicos", "sin_gluten", "balanceadas")

                var recetasEncontradas = 0
                var categoriasCargadas = 0

                categorias.forEach { categoria ->
                    dbRefRecetas.child(categoria)
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(data: DataSnapshot) {
                                categoriasCargadas++

                                for (recetaSnap in data.children) {
                                    if (favoritosIds.contains(recetaSnap.key)) {
                                        val receta = recetaSnap.getValue(Receta::class.java)
                                        receta?.let {
                                            it.id = recetaSnap.key
                                            listaFavoritos.add(it)
                                            recetasEncontradas++
                                        }
                                    }
                                }

                                // Solo actualiza al finalizar la carga de todas las categorías
                                if (categoriasCargadas == categorias.size) {
                                    ProgressDialogUtil.hide()
                                    if (recetasEncontradas > 0) {
                                        mostrarMensajeVacio(false)
                                        recyclerView.adapter = RecetasAdapter(listaFavoritos, "favoritos")
                                    } else {
                                        mostrarMensajeVacio(true)
                                    }
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                ProgressDialogUtil.hide()
                            }
                        })
                }
            }

            override fun onCancelled(error: DatabaseError) {
                ProgressDialogUtil.hide()
            }
        })
    }

    private fun mostrarMensajeVacio(visible: Boolean) {
        txtMensajeVacio.visibility = if (visible) View.VISIBLE else View.GONE
        recyclerView.visibility = if (visible) View.GONE else View.VISIBLE
    }
}
