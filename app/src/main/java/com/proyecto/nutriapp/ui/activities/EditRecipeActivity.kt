package com.proyecto.nutriapp.ui.activities.nutricionista

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.models.Receta
import java.util.UUID

class EditRecipeActivity : BaseActivity() {

    private lateinit var spinnerCategoria: Spinner
    private lateinit var listViewRecetas: ListView
    private lateinit var etNombre: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etIngredientes: EditText
    private lateinit var ivPreview: ImageView
    private lateinit var btnSeleccionarImagen: Button
    private lateinit var btnActualizar: Button

    private val dbRef = FirebaseDatabase.getInstance().getReference("recetas")
    private val listaRecetas = mutableListOf<Receta>()
    private val listaIds = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    private var categoriaSeleccionada: String = ""
    private var recetaSeleccionadaIndex: Int = -1
    private var imageUri: Uri? = null
    private var imageUrlActual: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_recipe)

        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        listViewRecetas = findViewById(R.id.listViewRecetas)
        etNombre = findViewById(R.id.etNombreReceta)
        etDescripcion = findViewById(R.id.etDescripcion)
        etIngredientes = findViewById(R.id.etIngredientes)
        ivPreview = findViewById(R.id.ivPreview)
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen)
        btnActualizar = findViewById(R.id.btnActualizarReceta)

        // 🔹 Spinner categorías
        val categorias = listOf("baja_azucar", "balanceadas", "oncologicos", "sin_gluten")
        spinnerCategoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)

        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                categoriaSeleccionada = categorias[position]
                cargarRecetas(categoriaSeleccionada)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        listViewRecetas.setOnItemClickListener { _, _, position, _ ->
            recetaSeleccionadaIndex = position
            val receta = listaRecetas[position]

            etNombre.setText(receta.nombre)
            etDescripcion.setText(receta.descripcion)
            etIngredientes.setText(receta.ingredientes)
            imageUrlActual = receta.imagenUrl

            Toast.makeText(this, "Seleccionaste: ${receta.nombre}", Toast.LENGTH_SHORT).show()
        }

        btnSeleccionarImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        btnActualizar.setOnClickListener {
            if (recetaSeleccionadaIndex == -1) {
                Toast.makeText(this, "Selecciona una receta para actualizar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (imageUri != null) {
                subirNuevaImagen()
            } else {
                actualizarReceta(imageUrlActual)
            }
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
                        adapter = ArrayAdapter(this@EditRecipeActivity, android.R.layout.simple_list_item_1, nombres)
                        listViewRecetas.adapter = adapter
                    } else {
                        Toast.makeText(this@EditRecipeActivity, "No hay recetas en esta categoría", Toast.LENGTH_SHORT).show()
                        listViewRecetas.adapter = null
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    hideProgressDialog()
                    Toast.makeText(this@EditRecipeActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun subirNuevaImagen() {
        showProgressDialog()
        val fileName = "recetas/${UUID.randomUUID()}.jpg"
        val storageRef = FirebaseStorage.getInstance().reference.child(fileName)

        imageUri?.let { uri ->
            storageRef.putFile(uri)
                .addOnSuccessListener {
                    storageRef.downloadUrl.addOnSuccessListener { uriDescargada ->
                        actualizarReceta(uriDescargada.toString())
                    }
                }
                .addOnFailureListener {
                    hideProgressDialog()
                    Toast.makeText(this, "Error al subir imagen: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun actualizarReceta(nuevaUrl: String?) {
        showProgressDialog()
        val recetaId = listaIds[recetaSeleccionadaIndex]

        val updatedData = mapOf(
            "nombre" to etNombre.text.toString().trim(),
            "descripcion" to etDescripcion.text.toString().trim(),
            "ingredientes" to etIngredientes.text.toString().trim(),
            "imagenUrl" to nuevaUrl
        )

        dbRef.child(categoriaSeleccionada).child(recetaId)
            .updateChildren(updatedData)
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Receta actualizada correctamente", Toast.LENGTH_SHORT).show()
                cargarRecetas(categoriaSeleccionada)
                limpiarCampos()
            }
            .addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(this, "Error al actualizar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun limpiarCampos() {
        etNombre.text.clear()
        etDescripcion.text.clear()
        etIngredientes.text.clear()
        ivPreview.setImageResource(R.drawable.ic_add)
        imageUri = null
        recetaSeleccionadaIndex = -1
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data?.data != null) {
            imageUri = data.data
            ivPreview.setImageURI(imageUri)
        }
    }
}
