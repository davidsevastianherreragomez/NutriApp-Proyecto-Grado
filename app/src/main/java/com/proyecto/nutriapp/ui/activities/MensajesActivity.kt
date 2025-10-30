package com.proyecto.nutriapp.ui.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityMensajesBinding
import com.proyecto.nutriapp.models.MensajeNutricionista
import com.proyecto.nutriapp.ui.adapters.MensajesAdapter

class MensajesActivity : BaseActivity() {

    private lateinit var binding: ActivityMensajesBinding
    private val listaMensajes = mutableListOf<MensajeNutricionista>()
    private lateinit var adapter: MensajesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMensajesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupActionBar()

        // Configuración del RecyclerView
        binding.recyclerMensajes.layoutManager = LinearLayoutManager(this)
        adapter = MensajesAdapter(listaMensajes)
        binding.recyclerMensajes.adapter = adapter

        cargarMensajes()
    }

    /**
     * Configura la barra de herramientas y el botón de retroceso.
     */
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarMensajes)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(com.proyecto.nutriapp.R.drawable.ic_arrow_back)
            // Quitamos el título por defecto de la Toolbar para usar el TextView personalizado
            actionBar.title = ""
        }

        binding.toolbarMensajes.setNavigationOnClickListener { onBackPressed() }
    }

    private fun cargarMensajes() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        showProgressDialog()

        FirebaseDatabase.getInstance()
            .getReference("mensajes")
            .child(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    hideProgressDialog()
                    listaMensajes.clear()

                    for (mensajeSnap in snapshot.children) {
                        val mensaje = mensajeSnap.getValue(MensajeNutricionista::class.java)
                        mensaje?.let {
                            it.id = mensajeSnap.key
                            listaMensajes.add(it)
                        }
                    }

                    // Ordenar por fecha (más reciente primero)
                    listaMensajes.sortByDescending { it.fecha ?: 0L }
                    adapter.notifyDataSetChanged()

                    // CONTROL DEL ESTADO VACÍO:
                    // Ahora se controla la visibilidad del contenedor completo (layoutEmptyState)
                    if (listaMensajes.isEmpty()) {
                        binding.layoutEmptyState.visibility = View.VISIBLE
                        binding.recyclerMensajes.visibility = View.GONE
                    } else {
                        binding.layoutEmptyState.visibility = View.GONE
                        binding.recyclerMensajes.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    hideProgressDialog()
                    Toast.makeText(
                        this@MensajesActivity,
                        "Error al cargar mensajes: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}