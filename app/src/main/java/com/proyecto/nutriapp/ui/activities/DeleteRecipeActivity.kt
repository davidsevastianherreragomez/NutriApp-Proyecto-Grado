package com.proyecto.nutriapp.ui.activities.nutricionista

import android.os.Bundle
import android.widget.*
import com.google.firebase.database.*
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.models.Receta

class DeleteRecipeActivity : BaseActivity() {

    private lateinit var spinnerCategoria: Spinner
    private lateinit var listViewRecetas: ListView
    private lateinit var btnEliminar: Button

    private val dbRef = FirebaseDatabase.getInstance().getReference("recetas")
    private var categoriaSeleccionada: String = ""
    private val listaRecetas = mutableListOf<Receta>()
    private val listaIds = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private var recetaSeleccionadaIndex: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_recipe)

        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        listViewRecetas = findViewById(R.id.listViewRecetas)
        btnEliminar = findViewById(R.id.btnEliminarReceta)

        // Cargar categorías
        val categorias = listOf("baja_azucar", "balanceadas", "oncologicos", "sin_gluten")
        spinnerCategoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)

        // Cuando cambia la categoría, cargar recetas
        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                categoriaSeleccionada = categorias[position]
                cargarRecetas(categoriaSeleccionada)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Manejar selección de receta
        listViewRecetas.setOnItemClickListener { _, _, position, _ ->
            recetaSeleccionadaIndex = position
            Toast.makeText(this, "Seleccionaste: ${listaRecetas[position].nombre}", Toast.LENGTH_SHORT).show()
        }

        // Eliminar receta seleccionada
        btnEliminar.setOnClickListener {
            if (recetaSeleccionadaIndex == -1) {
                Toast.makeText(this, "Selecciona una receta para eliminar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val recetaId = listaIds[recetaSeleccionadaIndex]

            val alerta = android.app.AlertDialog.Builder(this)
                .setTitle("Eliminar receta")
                .setMessage("¿Estás seguro de eliminar '${listaRecetas[recetaSeleccionadaIndex].nombre}'?")
                .setPositiveButton("Sí") { _, _ -> eliminarReceta(categoriaSeleccionada, recetaId) }
                .setNegativeButton("Cancelar", null)
                .create()

            alerta.show()
        }
    }

    private fun cargarRecetas(categoria: String) {
        showProgressDialog()
        listaRecetas.clear()
        listaIds.clear()

        dbRef.child(categoria)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    hideProgressDialog()
                    if (snapshot.exists()) {
                        for (recetaSnap in snapshot.children) {
                            val receta = recetaSnap.getValue(Receta::class.java)
                            receta?.let {
                                listaRecetas.add(it)
                                listaIds.add(recetaSnap.key!!)
                            }
                        }
                        val nombres = listaRecetas.map { it.nombre ?: "Sin nombre" }
                        adapter = ArrayAdapter(this@DeleteRecipeActivity, android.R.layout.simple_list_item_1, nombres)
                        listViewRecetas.adapter = adapter
                    } else {
                        Toast.makeText(this@DeleteRecipeActivity, "No hay recetas en esta categoría", Toast.LENGTH_SHORT).show()
                        listViewRecetas.adapter = null
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    hideProgressDialog()
                    Toast.makeText(this@DeleteRecipeActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun eliminarReceta(categoria: String, recetaId: String) {
        showProgressDialog()
        dbRef.child(categoria).child(recetaId)
            .removeValue()
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Receta eliminada correctamente", Toast.LENGTH_SHORT).show()
                cargarRecetas(categoriaSeleccionada)
                recetaSeleccionadaIndex = -1
            }
            .addOnFailureListener { e ->
                hideProgressDialog()
                Toast.makeText(this, "Error al eliminar: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
