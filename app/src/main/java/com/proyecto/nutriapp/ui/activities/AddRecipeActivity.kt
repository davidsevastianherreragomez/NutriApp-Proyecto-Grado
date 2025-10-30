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
import com.proyecto.nutriapp.models.Receta
import java.util.UUID

class AddRecipeActivity : BaseActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private var imageUri: Uri? = null
    private var imageUrlUploaded: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Spinner con categorías
        val categorias = listOf("baja_azucar", "balanceadas", "oncologicos", "sin_gluten")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategoria.adapter = adapter

        // Seleccionar imagen
        binding.btnSeleccionarImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        // Guardar receta
        binding.btnGuardarReceta.setOnClickListener {
            if (imageUri == null) {
                Toast.makeText(this, "Por favor selecciona una imagen", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            subirImagenYGuardarReceta()
        }
    }

    // Subir imagen al Storage antes de guardar receta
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
                    Toast.makeText(this, "Error al subir la imagen: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    // Guardar receta en Realtime Database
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

        val receta = Receta(
            nombre = nombre,
            descripcion = descripcion,
            ingredientes = ingredientes,
            imagenUrl = imageUrlUploaded
        )

        val dbRef = FirebaseDatabase.getInstance().getReference("recetas").child(categoria)
        val recetaId = dbRef.push().key ?: UUID.randomUUID().toString()

        dbRef.child(recetaId).setValue(receta)
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Receta agregada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(this, "Error al guardar la receta: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    // Obtener imagen seleccionada
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data?.data != null) {
            imageUri = data.data
            binding.ivPreview.setImageURI(imageUri)
        }
    }
}
