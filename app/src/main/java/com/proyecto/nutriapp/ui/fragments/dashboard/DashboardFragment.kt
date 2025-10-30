package com.proyecto.nutriapp.ui.fragments.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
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
    private lateinit var layoutMensajeVacio: LinearLayout // Cambiado para manejar el contenedor completo
    private lateinit var dbRefFavoritos: DatabaseReference
    private val listaFavoritos = mutableListOf<Receta>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        // Inicialización de vistas con los nuevos IDs del diseño
        recyclerView = view.findViewById(R.id.recyclerFavoritos)
        layoutMensajeVacio = view.findViewById(R.id.layoutMensajeVacio)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return view
        dbRefFavoritos = FirebaseDatabase.getInstance()
            .getReference("favoritos")
            .child(uid)

        return view
    }

    override fun onResume() {
        super.onResume()
        cargarFavoritos()
    }

    private fun cargarFavoritos() {
        // Usamos el ProgressDialog adaptado para el nuevo estilo
        ProgressDialogUtil.show(requireContext(), "Cargando tus favoritas...")

        dbRefFavoritos.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaFavoritos.clear()
                ProgressDialogUtil.hide()

                if (!snapshot.exists()) {
                    actualizarEstadoInterfaz(true)
                    return
                }

                for (favSnap in snapshot.children) {
                    val receta = favSnap.getValue(Receta::class.java)

                    receta?.let {
                        // Aseguramos que el ID y categoría se mantengan consistentes
                        it.id = favSnap.child("id").getValue(String::class.java)
                        it.categoria = favSnap.child("categoria").getValue(String::class.java)
                        listaFavoritos.add(it)
                    }
                }

                if (listaFavoritos.isNotEmpty()) {
                    actualizarEstadoInterfaz(false)
                    recyclerView.adapter = RecetasAdapter(listaFavoritos, "favoritos")
                } else {
                    actualizarEstadoInterfaz(true)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                ProgressDialogUtil.hide()
                actualizarEstadoInterfaz(true)
            }
        })
    }

    /**
     * Controla la visibilidad de los elementos según si hay datos o no.
     */
    private fun actualizarEstadoInterfaz(estaVacia: Boolean) {
        if (estaVacia) {
            layoutMensajeVacio.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            layoutMensajeVacio.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
}