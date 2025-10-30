package com.proyecto.nutriapp.ui.activities.nutricionista

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityAddRecipeBinding
import com.proyecto.nutriapp.models.AlimentoReceta
import java.util.UUID

class AddRecipeActivity : BaseActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private var imageUri: Uri? = null
    private var imageUrlUploaded: String? = null

    private val alimentosReceta = mutableListOf<AlimentoReceta>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categorias = listOf("baja_azucar", "balanceadas", "oncologicos", "sin_gluten")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategoria.adapter = adapter

        binding.btnSeleccionarImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        binding.btnAgregarAlimento.setOnClickListener {
            agregarAlimentoALista()
        }

        binding.btnGuardarReceta.setOnClickListener {
            if (imageUri == null) {
                Toast.makeText(this, "Por favor selecciona una imagen", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            subirImagenYGuardarReceta()
        }
    }

    private fun agregarAlimentoALista() {
        val nombre = binding.etNombreAlimento.text.toString().trim()
        val caloriasTexto = binding.etCaloriasAlimento.text.toString().trim()
        val proteinasTexto = binding.etProteinasAlimento.text.toString().trim()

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

        val alimento = AlimentoReceta(
            nombre = nombre,
            calorias = calorias,
            proteinas = proteinas
        )

        alimentosReceta.add(alimento)

        binding.etNombreAlimento.text.clear()
        binding.etCaloriasAlimento.text.clear()
        binding.etProteinasAlimento.text.clear()

        actualizarVistaAlimentos()
    }

    private fun actualizarVistaAlimentos() {
        if (alimentosReceta.isEmpty()) {
            binding.txtListaAlimentos.text = "No has agregado alimentos."
            return
        }

        binding.txtListaAlimentos.text = alimentosReceta.joinToString("\n") {
            "• ${it.nombre}: ${it.calorias} kcal / ${it.proteinas} g proteína"
        }
    }

    private fun subirImagenYGuardarReceta() {
        showProgressDialog()

        val fileName = "recetas/${UUID.randomUUID()}.jpg"
        val storageRef = FirebaseStorage.getInstance().reference.child(fileName)

        imageUri?.let { uri ->
            storageRef.putFile(uri)
                .addOnSuccessListener {
                    storageRef.downloadUrl.addOnSuccessListener { uriDescargada ->
                        imageUrlUploaded = uriDescargada.toString()
                        guardarRecetaEnDatabase()
                    }
                }
                .addOnFailureListener {
                    hideProgressDialog()
                    Toast.makeText(
                        this,
                        "Error al subir la imagen: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun guardarRecetaEnDatabase() {
        val categoria = binding.spinnerCategoria.selectedItem.toString()
        val nombre = binding.etNombreReceta.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val ingredientes = binding.etIngredientes.text.toString().trim()

        if (nombre.isEmpty() || descripcion.isEmpty() || ingredientes.isEmpty()) {
            hideProgressDialog()
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val recetaMap = hashMapOf<String, Any?>(
            "nombre" to nombre,
            "descripcion" to descripcion,
            "ingredientes" to ingredientes,
            "imagenUrl" to imageUrlUploaded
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

            recetaMap["alimentos"] = alimentosMap
        }

        val dbRef = FirebaseDatabase.getInstance()
            .getReference("recetas")
            .child(categoria)

        val recetaId = dbRef.push().key ?: UUID.randomUUID().toString()

        dbRef.child(recetaId).setValue(recetaMap)
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Receta agregada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(
                    this,
                    "Error al guardar la receta: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data?.data != null) {
            imageUri = data.data
            binding.ivPreview.setImageURI(imageUri)
        }
    }
}