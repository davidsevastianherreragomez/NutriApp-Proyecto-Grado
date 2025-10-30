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
import com.proyecto.nutriapp.models.AlimentoReceta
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

    private lateinit var etNombreAlimento: EditText
    private lateinit var etCaloriasAlimento: EditText
    private lateinit var etProteinasAlimento: EditText
    private lateinit var btnAgregarAlimento: Button
    private lateinit var txtListaAlimentos: TextView

    private val dbRef = FirebaseDatabase.getInstance().getReference("recetas")
    private val listaRecetas = mutableListOf<Receta>()
    private val listaIds = mutableListOf<String>()
    private val alimentosReceta = mutableListOf<AlimentoReceta>()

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

        etNombreAlimento = findViewById(R.id.etNombreAlimento)
        etCaloriasAlimento = findViewById(R.id.etCaloriasAlimento)
        etProteinasAlimento = findViewById(R.id.etProteinasAlimento)
        btnAgregarAlimento = findViewById(R.id.btnAgregarAlimento)
        txtListaAlimentos = findViewById(R.id.txtListaAlimentos)

        val categorias = listOf("baja_azucar", "balanceadas", "oncologicos", "sin_gluten")
        spinnerCategoria.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)

        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                categoriaSeleccionada = categorias[position]
                cargarRecetas(categoriaSeleccionada)
                limpiarCampos()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        listViewRecetas.setOnItemClickListener { _, _, position, _ ->
            recetaSeleccionadaIndex = position
            val receta = listaRecetas[position]
            val recetaId = listaIds[position]

            etNombre.setText(receta.nombre)
            etDescripcion.setText(receta.descripcion)
            etIngredientes.setText(receta.ingredientes)
            imageUrlActual = receta.imagenUrl
            imageUri = null

            cargarAlimentosDeReceta(categoriaSeleccionada, recetaId)

            Toast.makeText(this, "Seleccionaste: ${receta.nombre}", Toast.LENGTH_SHORT).show()
        }

        btnSeleccionarImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        btnAgregarAlimento.setOnClickListener {
            agregarAlimentoALista()
        }

        btnActualizar.setOnClickListener {
            if (recetaSeleccionadaIndex == -1) {
                Toast.makeText(this, "Selecciona una receta para actualizar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (etNombre.text.toString().trim().isEmpty() ||
                etDescripcion.text.toString().trim().isEmpty() ||
                etIngredientes.text.toString().trim().isEmpty()
            ) {
                Toast.makeText(this, "Completa los campos de la receta", Toast.LENGTH_SHORT).show()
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
                        adapter = ArrayAdapter(
                            this@EditRecipeActivity,
                            android.R.layout.simple_list_item_1,
                            nombres
                        )
                        listViewRecetas.adapter = adapter
                    } else {
                        listViewRecetas.adapter = null
                        Toast.makeText(
                            this@EditRecipeActivity,
                            "No hay recetas en esta categoría",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    hideProgressDialog()
                    Toast.makeText(
                        this@EditRecipeActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun cargarAlimentosDeReceta(categoria: String, recetaId: String) {
        alimentosReceta.clear()
        actualizarVistaAlimentos()

        dbRef.child(categoria)
            .child(recetaId)
            .child("alimentos")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    alimentosReceta.clear()

                    for (alimentoSnap in snapshot.children) {
                        val alimento = alimentoSnap.getValue(AlimentoReceta::class.java)
                        alimento?.let {
                            alimentosReceta.add(it)
                        }
                    }

                    actualizarVistaAlimentos()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@EditRecipeActivity,
                        "Error al cargar alimentos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun agregarAlimentoALista() {
        val nombre = etNombreAlimento.text.toString().trim()
        val caloriasTexto = etCaloriasAlimento.text.toString().trim()
        val proteinasTexto = etProteinasAlimento.text.toString().trim()

        if (nombre.isEmpty() || caloriasTexto.isEmpty() || proteinasTexto.isEmpty()) {
            Toast.makeText(this, "Completa los datos del alimento", Toast.LENGTH_SHORT).show()
            return
        }

        val calorias = caloriasTexto.toDoubleOrNull()
        val proteinas = proteinasTexto.toDoubleOrNull()

        if (calorias == null || proteinas == null) {
            Toast.makeText(this, "Calorías y proteínas deben ser números válidos", Toast.LENGTH_SHORT).show()
            return
        }

        alimentosReceta.add(
            AlimentoReceta(
                nombre = nombre,
                calorias = calorias,
                proteinas = proteinas
            )
        )

        etNombreAlimento.text.clear()
        etCaloriasAlimento.text.clear()
        etProteinasAlimento.text.clear()

        actualizarVistaAlimentos()
    }

    private fun actualizarVistaAlimentos() {
        if (alimentosReceta.isEmpty()) {
            txtListaAlimentos.text = "No has agregado alimentos."
            return
        }

        txtListaAlimentos.text = alimentosReceta.joinToString("\n") {
            "• ${it.nombre}: ${it.calorias} kcal / ${it.proteinas} g proteína"
        }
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
                    Toast.makeText(
                        this,
                        "Error al subir imagen: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun actualizarReceta(nuevaUrl: String?) {
        showProgressDialog()

        val recetaId = listaIds[recetaSeleccionadaIndex]

        val updatedData = hashMapOf<String, Any?>(
            "nombre" to etNombre.text.toString().trim(),
            "descripcion" to etDescripcion.text.toString().trim(),
            "ingredientes" to etIngredientes.text.toString().trim(),
            "imagenUrl" to nuevaUrl
        )

        if (alimentosReceta.isNotEmpty()) {
            val alimentosMap = alimentosReceta.associate { alimento ->
                val key = alimento.nombre
                    ?.lowercase()
                    ?.replace(" ", "_")
                    ?.replace(".", "")
                    ?.replace("#", "")
                    ?.replace("$", "")
                    ?.replace("[", "")
                    ?.replace("]", "")
                    ?: UUID.randomUUID().toString()

                key to alimento
            }

            updatedData["alimentos"] = alimentosMap
        } else {
            updatedData["alimentos"] = null
        }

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
        imageUrlActual = null
        recetaSeleccionadaIndex = -1

        etNombreAlimento.text.clear()
        etCaloriasAlimento.text.clear()
        etProteinasAlimento.text.clear()
        alimentosReceta.clear()
        actualizarVistaAlimentos()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data?.data != null) {
            imageUri = data.data
            ivPreview.setImageURI(imageUri)
        }
    }
}